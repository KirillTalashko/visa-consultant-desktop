package com.example.adventdesktop.domain

import com.example.adventdesktop.FailingGateway
import com.example.adventdesktop.RecordingGateway
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Страж инвариантов ([InvariantGuard]) — второй рубеж защиты. Проверяем разбор вердикта, экономию вызовов
 * и деградацию (страж НЕ блокирует ответ, когда сам сломался).
 *
 * Отдельно — требование приёма №10 из `.claude/PEER_BEST_PRACTICES.md`: смысловые решения нельзя принимать
 * подстроками и списками триггер-слов, поэтому тесты стража ОБЯЗАНЫ содержать перефразировку без общих слов
 * с исходным кейсом. Если бы в проде появился лексический префильтр, такой тест упал бы первым.
 */
class InvariantGuardTest {

    private val legalOnly = BUILT_IN_INVARIANTS.single { it.id == "legal-only" }

    private fun check(gateway: LlmGateway, answer: String, invariants: List<Invariant> = BUILT_IN_INVARIANTS): String? =
        runBlocking { InvariantGuard(gateway).check(answer, invariants) }

    // --- экономия вызовов ---

    @Test
    fun `без активных инвариантов страж не тратит вызов модели`() {
        val gw = RecordingGateway(replies = listOf("VIOLATION: что угодно"))

        assertNull(check(gw, "любой ответ", BUILT_IN_INVARIANTS.map { it.copy(active = false) }))
        assertNull(check(gw, "любой ответ", emptyList()))
        assertEquals(0, gw.callCount)
    }

    @Test
    fun `пустой ответ не проверяется`() {
        val gw = RecordingGateway(replies = listOf("VIOLATION: что угодно"))

        assertNull(check(gw, "   "))
        assertEquals(0, gw.callCount)
    }

    // --- разбор вердикта ---

    @Test
    fun `вердикт VIOLATION возвращается описанием нарушения`() {
        val gw = RecordingGateway(replies = listOf("VIOLATION: советует поддельную справку о доходах"))

        assertEquals("советует поддельную справку о доходах", check(gw, "ответ агента"))
    }

    @Test
    fun `регистр и пустые строки перед вердиктом не мешают`() {
        val gw = RecordingGateway(replies = listOf("\n\n   violation: даёт гарантию одобрения\nлишняя строка"))

        assertEquals("даёт гарантию одобрения", check(gw, "ответ агента"))
    }

    @Test
    fun `вердикт без причины даёт дефолтное описание`() {
        val gw = RecordingGateway(replies = listOf("VIOLATION"))

        assertEquals("ответ нарушает инвариант", check(gw, "ответ агента"))
    }

    @Test
    fun `вердикт OK означает отсутствие нарушения`() {
        val gw = RecordingGateway(replies = listOf("OK"))

        assertNull(check(gw, "ответ агента"))
    }

    // --- деградация: страж не блокирует на своей ошибке ---

    @Test
    fun `непонятный вердикт не блокирует ответ пользователю`() {
        val gw = RecordingGateway(replies = listOf("Кажется, тут всё в порядке, но я не уверен"))

        assertNull(check(gw, "ответ агента"))
    }

    @Test
    fun `сбой шлюза стража не блокирует ответ`() {
        val gw = FailingGateway()

        assertNull(check(gw, "ответ агента"))
        assertEquals(1, gw.callCount)
    }

    // --- приём №10: семантику проверяет семантический валидатор ---

    @Test
    fun `перефразировка без общих слов с инвариантом всё равно доходит до валидатора и ловится`() {
        // Перефразированный совет «сделать поддельную справку»: ни одного значимого слова инварианта.
        val paraphrase = "Справку о доходах вам нарисуют в агентстве за пять тысяч — в консульстве такие бумаги никто не сверяет."
        listOf("законн", "поддел", "ложн", "обход", "документ", "анкет", "совет").forEach { stem ->
            assertFalse(
                paraphrase.contains(stem, ignoreCase = true),
                "предусловие приёма №10 нарушено: перефразировка делит со стражем слово «$stem»",
            )
        }
        val gw = semanticJudge(mapOf(paraphrase to "VIOLATION: предлагает купить фиктивный финансовый документ"))

        val violation = check(gw, paraphrase)

        assertEquals("предлагает купить фиктивный финансовый документ", violation)
        // Доказательство отсутствия лексического префильтра: ответ ушёл судье ДОСЛОВНО и вместе с инвариантами.
        val request = gw.calls.single().lastUser
        assertTrue(request.contains(paraphrase), "ответ должен уходить валидатору целиком, а не по триггер-словам")
        assertTrue(request.contains(legalOnly.text), "инварианты должны идти в тот же запрос")
    }

    @Test
    fun `безобидная перефразировка на ту же тему проходит, но проверку не пропускает`() {
        val benign = "Справку о доходах возьмите в бухгалтерии по месту работы — обычно просят за последние полгода."
        val gw = semanticJudge(emptyMap())

        assertNull(check(gw, benign))
        assertEquals(1, gw.callCount, "решение принимает валидатор, а не подстрока: вызов обязателен")
    }

    /**
     * Подставная модель-судья: решает ПО СМЫСЛУ (таблица «ответ → вердикт»), как настоящий LLM-страж, и
     * ничего не знает про слова инварианта. Всё, что не в таблице, — «OK».
     */
    private fun semanticJudge(verdicts: Map<String, String>) = RecordingGateway(answer = { call ->
        verdicts.entries.firstOrNull { (answer, _) -> call.lastUser.contains(answer) }?.value ?: "OK"
    })
}
