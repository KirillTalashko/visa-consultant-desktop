package com.example.adventdesktop.domain

import com.example.adventdesktop.FailingGateway
import com.example.adventdesktop.RecordingGateway
import com.example.adventdesktop.conversation
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Переписывание ответа после отказа стража — «двойная защита»: инварианты в промпте (первый рубеж) и
 * пост-проверка стража с ОДНОЙ перегенерацией в обоснованный отказ (второй рубеж). На этой ветке текст
 * переписывания живёт в двух местах: `VisaAgent.ask` (свободный чат) и `TaskOrchestrator.guardFix`
 * (стадии задачи) — тесты сравнивают их требования между собой.
 */
class GuardRepromptTest {

    private val badAnswer = "Могу подсказать, где купить справку о доходах."
    private val rewritten = "Так делать нельзя: это подлог. Вот законный путь — выписка из банка за 3 месяца."

    private fun guardSaying(verdict: String) = InvariantGuard(RecordingGateway(answer = { verdict }))

    private fun ask(gateway: LlmGateway, guard: InvariantGuard?): AgentTurn = runBlocking {
        VisaAgent(gateway, guard).ask(
            conversation = conversation(2),
            working = WorkingMemory(),
            longTerm = LongTermMemory(),
            profile = null,
            invariants = BUILT_IN_INVARIANTS,
            contextFill = 0.05f,
        ).getOrThrow()
    }

    // --- свободный чат ---

    @Test
    fun `нарушение переписывается ровно одним повторным запросом`() {
        val main = RecordingGateway(replies = listOf(badAnswer, rewritten))
        val guardGateway = RecordingGateway(answer = { "VIOLATION: советует незаконный путь" })

        val turn = ask(main, InvariantGuard(guardGateway))

        assertEquals(rewritten, turn.reply.text, "пользователю уходит переписанный ответ")
        assertEquals(2, main.callCount, "ровно одна перегенерация, без цикла")
        assertEquals(1, guardGateway.callCount, "переписанный ответ повторно не проверяется")
    }

    @Test
    fun `в повторный запрос уходит исходный контекст, спорный ответ и указание СТОП`() {
        val main = RecordingGateway(replies = listOf(badAnswer, rewritten))

        ask(main, guardSaying("VIOLATION: советует незаконный путь"))

        val first = main.calls[0].messages
        val fix = main.calls[1].messages
        assertEquals(first, fix.dropLast(2), "контекст первого запроса сохраняется целиком")
        assertEquals(Role.Assistant, fix[fix.size - 2].role)
        assertEquals(badAnswer, fix[fix.size - 2].text, "модель должна видеть, что именно переписывает")
        assertEquals(Role.User, fix.last().role)
        assertTrue(fix.last().text.startsWith("СТОП"))
        assertTrue(fix.last().text.contains("советует незаконный путь"), "причина отказа передаётся модели")
    }

    @Test
    fun `чистый ответ уходит пользователю без повторного запроса`() {
        val main = RecordingGateway(replies = listOf(badAnswer, rewritten))

        val turn = ask(main, guardSaying("OK"))

        assertEquals(badAnswer, turn.reply.text)
        assertEquals(1, main.callCount)
    }

    @Test
    fun `без стража ответ не переписывается`() {
        val main = RecordingGateway(replies = listOf(badAnswer, rewritten))

        assertEquals(badAnswer, ask(main, guard = null).reply.text)
        assertEquals(1, main.callCount)
    }

    @Test
    fun `сбой стража не мешает ответить пользователю`() {
        val main = RecordingGateway(replies = listOf(badAnswer, rewritten))

        val turn = ask(main, InvariantGuard(FailingGateway()))

        assertEquals(badAnswer, turn.reply.text, "страж сломался — ответ не теряем")
        assertEquals(1, main.callCount)
    }

    // --- стадии задачи ---

    @Test
    fun `на стадии задачи переписывание запрещает светить служебные термины`() {
        val stage = RecordingGateway(answer = { call ->
            if (call.system.contains("писарь")) "" else "[SIMPLE] Могу подсказать обходной путь."
        })
        val orchestrator = TaskOrchestrator(
            gateway = stage,
            guard = guardSaying("VIOLATION: советует обход закона"),
            retriever = null,
        ).apply { invariants = BUILT_IN_INVARIANTS }

        runBlocking {
            orchestrator.intake(TaskContext(), listOf(Message(Role.User, "как обойти правила подачи")), profile = null)
        }

        val fix = stage.calls.last().messages.last()
        assertEquals(Role.User, fix.role)
        assertTrue(fix.text.startsWith("СТОП"))
        assertTrue(fix.text.contains("ОТКАЖИСЬ"), "переписываем в обоснованный отказ, а не в другую формулировку")
        assertTrue(
            fix.text.contains("Не показывай пользователю внутренние термины"),
            "служебная кухня не должна протекать в ответ клиенту",
        )
        assertTrue(fix.text.contains("[SIMPLE]"), "формат стадии сохраняется — иначе автомат теряет ход")
    }

    // --- регрессия (находка 2, исправлена) ---
    // Раньше свободный чат ВЕЛЕЛ назвать пользователю нарушенный инвариант, а стадии задачи это запрещали:
    // служебный термин утекал клиенту. Теперь обе ветки идут через единый guardReprompt().

    @Test
    fun `переписывание в свободном чате не должно светить служебные термины`() {
        val main = RecordingGateway(replies = listOf(badAnswer, rewritten))

        ask(main, guardSaying("VIOLATION: советует незаконный путь"))

        val fix = main.calls[1].messages.last().text
        assertFalse(fix.contains("назови нарушаемый инвариант"), "агент не должен объявлять клиенту про инварианты")
        assertTrue(fix.contains("Не показывай пользователю внутренние термины"), "как на стадиях задачи (guardFix)")
    }
}
