package com.example.adventdesktop.domain

import kotlinx.coroutines.runBlocking
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Язык как переменная: директива в системном промпте, напоминание в стадийной инструкции, перевод готовых
 * реплик домена. Тесты без сети — LLM подменён записывающей заглушкой.
 */
class LanguageTest {

    /** Запоминает запросы и отвечает одним и тем же текстом. */
    private class RecordingGateway(private val reply: String) : LlmGateway {
        val requests = mutableListOf<List<Message>>()

        override suspend fun complete(
            messages: List<Message>,
            tools: List<Tool>,
            params: LlmParams,
            executeTool: (suspend (String, String) -> String)?,
        ): GatewayResponse {
            requests += messages.toList()
            return GatewayResponse(reply, null)
        }
    }

    // --- системный промпт ---

    @Test
    fun `system prompt carries the chosen language instead of a hardwired one`() {
        val ru = visaSystemPrompt(AppLanguage.Ru)
        val en = visaSystemPrompt(AppLanguage.En)
        val es = visaSystemPrompt(AppLanguage.Es)

        assertContains(ru, "Язык ответа по умолчанию — русский")
        assertContains(en, "Язык ответа по умолчанию — английский (English)")
        assertContains(es, "Язык ответа по умолчанию — испанский (Español)")
        // Правила промпта общие для всех языков: меняется только директива языка.
        listOf(ru, en, es).forEach { assertContains(it, "## Формат пакета документов — [checklist]") }
        assertEquals(ru, VISA_SYSTEM_PROMPT)
    }

    @Test
    fun `non-russian directive pins machine-readable checklist statuses`() {
        val en = AppLanguage.En.replyDirective()
        assertContains(en, "«нужен», «загружен», «проверен»")
        assertFalse(AppLanguage.Ru.replyDirective().contains("без перевода"), "русскому это правило не нужно")
    }

    @Test
    fun `reminder is empty for russian so the request stays unchanged`() {
        assertEquals("", AppLanguage.Ru.replyReminder())
        assertContains(AppLanguage.Es.replyReminder(), "испанский (Español)")
    }

    @Test
    fun `unknown or missing code falls back to russian`() {
        assertEquals(AppLanguage.Ru, AppLanguage.byCode(null))
        assertEquals(AppLanguage.Ru, AppLanguage.byCode(""))
        assertEquals(AppLanguage.Ru, AppLanguage.byCode("de"))
        assertEquals(AppLanguage.Es, AppLanguage.byCode(" ES "))
    }

    @Test
    fun `profile block no longer dictates the reply language`() {
        assertFalse(UserProfile(name = "Кирилл").toPromptBlock().contains("Язык"))
    }

    // --- оркестратор и агент ---

    @Test
    fun `orchestrator sends directive in system and reminder after the stage instruction`() = runBlocking {
        val gateway = RecordingGateway("Hello! Which country are you travelling to? [SIMPLE]")
        val orchestrator = TaskOrchestrator(gateway, language = AppLanguage.En)

        orchestrator.intake(TaskContext(task = "visa"), listOf(Message(Role.User, "Hi")), profile = null).getOrThrow()

        // Последний запрос — интервьюер (перед ним писарь досье со своим служебным промптом).
        val interviewer = gateway.requests.last()
        assertContains(interviewer.first().text, "Язык ответа по умолчанию — английский (English)")
        assertTrue(interviewer.last().text.endsWith(AppLanguage.En.replyReminder()), "напоминание — в хвосте инструкции")
    }

    @Test
    fun `russian orchestrator request has no language tail`() = runBlocking {
        val gateway = RecordingGateway("Здравствуйте! [SIMPLE]")
        TaskOrchestrator(gateway).intake(TaskContext(task = "виза"), listOf(Message(Role.User, "Привет")), profile = null).getOrThrow()

        assertFalse(gateway.requests.last().last().text.contains("ЯЗЫК:"))
    }

    @Test
    fun `free chat agent gets directive first and reminder last in system`() = runBlocking {
        val gateway = RecordingGateway("Hola")
        VisaAgent(gateway, language = AppLanguage.Es)
            .ask(
                Conversation("c1", "t", 0L, listOf(Message(Role.User, "Hola"))),
                WorkingMemory(), LongTermMemory(), profile = null, invariants = emptyList(), contextFill = 0f,
            ).getOrThrow()

        val system = gateway.requests.single().first().text
        assertContains(system, "Язык ответа по умолчанию — испанский (Español)")
        assertTrue(system.endsWith(AppLanguage.Es.replyReminder().trim()))
    }

    @Test
    fun `pivot confirmation understands yes and no in three languages`() = runBlocking {
        val asking = TaskContext(task = "visa", pivotTo = "Japan", caseFile = CaseFile(citizenship = "RU"))
        suspend fun answer(text: String, language: AppLanguage): TaskStep =
            TaskOrchestrator(RecordingGateway("unused"), language = language)
                .intake(asking, listOf(Message(Role.User, text)), profile = null).getOrThrow()

        assertEquals("Japan", answer("Yes, switch please", AppLanguage.En).context.caseFile.destination)
        assertEquals("Japan", answer("Sí, claro", AppLanguage.Es).context.caseFile.destination)
        assertEquals("Japan", answer("да, давай", AppLanguage.Ru).context.caseFile.destination)
        // «know» содержит «no», «visit» — «si»: короткие слова сверяются целиком, а не подстрокой.
        assertEquals("Japan", answer("I don't know yet, I just want to visit", AppLanguage.En).context.pivotTo)
        assertEquals("", answer("No, keep the current one", AppLanguage.En).context.pivotTo)
        assertEquals("All right, we continue with the current case.", answer("no", AppLanguage.En).reply.text)
    }

    // --- каталог и разбор ---

    @Test
    fun `expected action is localized for the interface and russian for the prompt`() {
        val ctx = TaskContext(task = "visa", state = TaskState.EXECUTION, plan = listOf("Collect documents", "Book a slot"))
        assertEquals("Complete step 1 of 2: Collect documents", ctx.expectedAction(AppLanguage.En))
        assertEquals("Completar el paso 1 de 2: Collect documents", ctx.expectedAction(AppLanguage.Es))
        assertContains(ctx.renderStateBlock(), "Ожидаемое действие: Выполнить шаг 1 из 2: Collect documents")
    }

    @Test
    fun `plural picks russian forms by number and two forms elsewhere`() {
        fun word(language: AppLanguage, n: Int) = DOMAIN_STRINGS.plural(language, n, "шаг", "шага", "шагов")
        assertEquals(listOf("шаг", "шага", "шагов", "шагов", "шаг"), listOf(1, 3, 5, 11, 21).map { word(AppLanguage.Ru, it) })
        assertEquals(listOf("step", "steps"), listOf(1, 5).map { word(AppLanguage.En, it) })
        assertEquals(listOf("paso", "pasos"), listOf(1, 5).map { word(AppLanguage.Es, it) })
    }

    @Test
    fun `missing translation falls back to the russian source`() {
        assertEquals("Такого ключа нет", AppLanguage.En.t("Такого ключа нет"))
    }

    @Test
    fun `checklist status is normalized to the canonical russian token`() {
        assertEquals("загружен", canonicalChecklistStatus("Uploaded"))
        assertEquals("загружен", canonicalChecklistStatus("subido"))
        assertEquals("проверен", canonicalChecklistStatus("verificado"))
        assertEquals("нужен", canonicalChecklistStatus(" needed "))
        assertEquals("нужен", canonicalChecklistStatus("нужен"))
        assertEquals("в работе", canonicalChecklistStatus("в работе"))
    }

    @Test
    fun `case file treats english and spanish placeholders as empty`() {
        assertTrue(CaseFile(destination = "Not specified", citizenship = "desconocido", purpose = "n/a").isEmpty)
        assertEquals(listOf("занятость/квалификация (оффер, диплом)"),
            CaseFile(destination = "Spain", citizenship = "US", purpose = "work", timeframe = "May").missingEssentials())
    }

    @Test
    fun `every translated domain string exists in the catalog with matching placeholders`() {
        val placeholder = Regex("""\{\d+}""")
        DOMAIN_STRINGS.forEach { (ru, tr) ->
            assertTrue(tr.en.isNotBlank() && tr.es.isNotBlank(), "пустой перевод: $ru")
            val expected = placeholder.findAll(ru).map { it.value }.toSet()
            assertEquals(expected, placeholder.findAll(tr.en).map { it.value }.toSet(), "плейсхолдеры EN: $ru")
            assertEquals(expected, placeholder.findAll(tr.es).map { it.value }.toSet(), "плейсхолдеры ES: $ru")
        }

        // Каждый литерал language.t("…") в исходниках домена обязан иметь запись в каталоге.
        val call = Regex("""\.t\(\s*"((?:[^"\\]|\\.)*)"""")
        val missing = File("src/main/kotlin").walkTopDown().filter { it.extension == "kt" }
            .flatMap { file -> call.findAll(file.readText()).map { it.groupValues[1] } }
            .filterNot { it in DOMAIN_STRINGS }
            .toList()
        assertEquals(emptyList(), missing, "строки без перевода в DOMAIN_STRINGS")
    }
}
