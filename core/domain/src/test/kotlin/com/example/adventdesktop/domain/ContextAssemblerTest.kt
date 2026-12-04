package com.example.adventdesktop.domain

import com.example.adventdesktop.FailingGateway
import com.example.adventdesktop.RecordingGateway
import com.example.adventdesktop.conversation
import kotlinx.coroutines.runBlocking
import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Сборка контекста ([ContextAssembler]) — единственный конвейер памяти на этой ветке: пока окно свободно,
 * уходит вся история; при заполнении >= 30 % старый хвост сворачивается в двухуровневое резюме, а в `messages`
 * идут последние N реплик (см. `.claude/CONTEXT_WINDOW.md`). Пользовательских режимов/стратегий в коде нет —
 * проверяем то, что есть: границу окна, порог свёртки, порядок реплик, пустую историю и деградацию.
 */
class ContextAssemblerTest {

    private val base = "БАЗОВЫЙ ПРОМПТ"
    private val window = 4

    /** Порог авто-суммаризации `MemoryPlanner.SUMMARY_FILL` — дублируем как ожидание теста. */
    private val summaryFill = 0.30f

    /**
     * Гистерезис свёртки `MemoryPlanner.REFOLD_STEP` — тоже дублируем: хвост сворачивается, только когда
     * он длиннее уже свёрнутого на столько реплик (иначе платный вызов модели шёл бы на каждом ходу).
     */
    private val refoldStep = 6

    private fun assemble(
        gateway: LlmGateway,
        conversation: Conversation,
        fill: Float,
        working: WorkingMemory = WorkingMemory(),
        longTerm: LongTermMemory = LongTermMemory(),
        profile: UserProfile? = null,
        invariants: List<Invariant> = emptyList(),
    ): Assembled = runBlocking {
        ContextAssembler(gateway, base, window).assemble(conversation, working, longTerm, profile, invariants, fill)
    }

    /** Шлюз-суммаризатор: отвечает [summary] только на служебный вызов свёртки, иначе — пусто. */
    private fun summarizer(summary: String) = RecordingGateway(answer = { call ->
        if (call.system.contains("Сожми приведённый диалог")) summary else ""
    })

    private val leveled = "[СТРАТЕГИЧЕСКОЕ]\n- цель: виза в Испанию\n[ТАКТИЧЕСКОЕ]\n- обсудили сроки подачи"

    // --- пустая история и границы окна ---

    @Test
    fun `пустая история — уходит только system, суммаризатор не вызывается`() {
        val gw = RecordingGateway()
        val r = assemble(gw, conversation(0), fill = 0.9f)

        assertEquals(1, r.messages.size)
        assertEquals(Role.System, r.messages.single().role)
        assertTrue(r.messages.single().text.startsWith(base))
        assertEquals(0, r.dropped)
        assertEquals(0, gw.callCount, "на пустой истории свёртка не нужна — лишний вызов модели недопустим")
    }

    @Test
    fun `история короче окна уходит целиком и в исходном порядке, system первым`() {
        val gw = RecordingGateway()
        val r = assemble(gw, conversation(3), fill = 0.05f)

        assertEquals(listOf(Role.System, Role.User, Role.Assistant, Role.User), r.messages.map { it.role })
        assertEquals(listOf("u1", "a2", "u3"), r.messages.drop(1).map { it.text })
        assertEquals(0, r.dropped)
        assertEquals(0, gw.callCount)
    }

    @Test
    fun `окно свободно — вся история уходит даже когда она длиннее окна`() {
        val gw = RecordingGateway()
        val conv = conversation(window * 3)
        val r = assemble(gw, conv, fill = summaryFill - 0.01f)

        assertEquals(conv.messages.size + 1, r.messages.size)
        assertEquals(conv.messages.map { it.text }, r.messages.drop(1).map { it.text })
        assertEquals(0, r.dropped)
        assertEquals(0, gw.callCount)
    }

    @Test
    fun `история ровно в размер окна не сворачивается даже при заполненном окне`() {
        val gw = summarizer(leveled)
        val r = assemble(gw, conversation(window), fill = 0.95f)

        assertEquals(window + 1, r.messages.size)
        assertEquals(0, r.dropped)
        assertEquals(0, gw.callCount, "history.size <= windowSize — сворачивать нечего")
    }

    @Test
    fun `порог 30 процентов — граница включения свёртки`() {
        val below = summarizer(leveled)
        assertEquals(0, assemble(below, conversation(window + refoldStep), fill = summaryFill - 0.001f).dropped)
        assertEquals(0, below.callCount)

        val at = summarizer(leveled)
        assertEquals(refoldStep, assemble(at, conversation(window + refoldStep), fill = summaryFill).dropped)
        assertEquals(1, at.callCount, "ровно на пороге свёртка уже включается")
    }

    // --- свёртка старого хвоста ---

    @Test
    fun `при заполненном окне уходят последние N реплик, хвост сворачивается в два уровня`() {
        val gw = summarizer(leveled)
        val conv = conversation(window + refoldStep)
        val r = assemble(gw, conv, fill = 0.5f)

        assertEquals(refoldStep, r.dropped)
        assertEquals(window + 1, r.messages.size)
        assertEquals(conv.messages.takeLast(window).map { it.text }, r.messages.drop(1).map { it.text })

        val system = r.messages.first().text
        assertTrue(system.startsWith(base))
        assertTrue(system.contains("[СТРАТЕГИЧЕСКАЯ ПАМЯТЬ ДИАЛОГА"), "устойчивые факты идут отдельным уровнем")
        assertTrue(system.contains("- цель: виза в Испанию"))
        assertTrue(system.contains("[ТАКТИЧЕСКОЕ РЕЗЮМЕ"))
        assertTrue(system.contains("- обсудили сроки подачи"))

        assertEquals("- цель: виза в Испанию", r.derived.facts)
        assertEquals("- обсудили сроки подачи", r.derived.summary)
        assertEquals(refoldStep, r.derived.summarizedCount)
        assertEquals(refoldStep, r.derived.factsCount)
    }

    @Test
    fun `сворачивается именно выпавший хвост, последние N реплик в суммаризатор не уходят`() {
        val gw = summarizer(leveled)
        assemble(gw, conversation(window + refoldStep), fill = 0.5f)

        val summary = gw.calls.single { it.system.contains("Сожми приведённый диалог") }
        assertTrue(summary.lastUser.contains("Пользователь: u1"), "старый хвост уходит в свёртку с ролевыми метками")
        assertTrue(summary.lastUser.contains("Агент: a2"))
        assertTrue(summary.lastUser.contains("Агент: a$refoldStep"), "хвост уходит целиком, до границы окна")
        assertFalse(summary.lastUser.contains("u${refoldStep + 1}"), "реплики внутри окна сворачивать нельзя — они идут дословно")
    }

    @Test
    fun `модель не разметила уровни — весь ответ идёт в тактическое резюме`() {
        val gw = summarizer("Обсудили сроки подачи и пакет документов.")
        val r = assemble(gw, conversation(window + refoldStep), fill = 0.5f)

        assertEquals("", r.derived.facts)
        assertEquals("Обсудили сроки подачи и пакет документов.", r.derived.summary)
        val system = r.messages.first().text
        assertFalse(system.contains("[СТРАТЕГИЧЕСКАЯ ПАМЯТЬ ДИАЛОГА"))
        assertTrue(system.contains("[ТАКТИЧЕСКОЕ РЕЗЮМЕ"))
    }

    @Test
    fun `готовое резюме переиспользуется, пока хвост не вырос`() {
        val gw = summarizer(leveled)
        val conv = conversation(
            window + 3,
            derived = Derived(summary = "старое резюме", summarizedCount = 3, facts = "старые факты", factsCount = 3),
        )
        val r = assemble(gw, conv, fill = 0.7f)

        assertEquals(0, gw.callCount, "хвост не вырос — второй раз платить за свёртку незачем")
        assertEquals("старые факты", r.derived.facts)
        assertEquals("старое резюме", r.derived.summary)
        assertTrue(r.messages.first().text.contains("старые факты"))
        assertEquals(3, r.dropped)
    }

    @Test
    fun `сбой суммаризатора не роняет сборку — ход продолжается на последних N репликах`() {
        val gw = FailingGateway()
        val conv = conversation(window + refoldStep)
        val r = assemble(gw, conv, fill = 0.7f)

        assertEquals(1, gw.callCount, "хвост дорос до шага свёртки — суммаризатор действительно вызывался и упал")
        assertEquals(conv.messages.takeLast(window).map { it.text }, r.messages.drop(1).map { it.text })
        assertEquals(Derived(), r.derived, "сбой не портит уже сохранённую производную память")
        // ХАРАКТЕРИЗУЕТ ТЕКУЩЕЕ ПОВЕДЕНИЕ (не «как правильно»): при недоступном суммаризаторе старый хвост
        // выпадает БЕЗ резюме — dropped > 0, а блока памяти в system нет. Молчаливая потеря (см. отчёт, находка 4).
        assertEquals(refoldStep, r.dropped)
        assertFalse(r.messages.first().text.contains("[ТАКТИЧЕСКОЕ РЕЗЮМЕ"))
    }

    // --- гистерезис свёртки ---

    @Test
    fun `хвост короче шага свёртки ещё не сворачивается`() {
        val gw = summarizer(leveled)
        val conv = conversation(window + refoldStep - 1)
        val r = assemble(gw, conv, fill = 0.7f)

        assertEquals(0, gw.callCount, "до шага свёртки модель не дёргаем")
        assertEquals(conv.messages.takeLast(window).map { it.text }, r.messages.drop(1).map { it.text })
        // ХАРАКТЕРИЗУЕТ ТЕКУЩЕЕ ПОВЕДЕНИЕ (не «как правильно»): гистерезис действует и на ПЕРВУЮ свёртку, поэтому
        // первые 1..(шаг-1) выпавших реплик не покрыты ни окном, ни резюме — dropped > 0, блока памяти в system нет.
        assertEquals(refoldStep - 1, r.dropped)
        assertEquals(Derived(), r.derived)
        assertFalse(r.messages.first().text.contains("[ТАКТИЧЕСКОЕ РЕЗЮМЕ"))
    }

    @Test
    fun `готовое резюме пересворачивается, когда хвост подрос на шаг свёртки`() {
        val old = Derived(summary = "старое резюме", summarizedCount = 3, facts = "старые факты", factsCount = 3)

        val early = summarizer(leveled)
        val kept = assemble(early, conversation(window + 3 + refoldStep - 1, derived = old), fill = 0.7f)
        assertEquals(0, early.callCount, "хвост подрос меньше чем на шаг — живём на старом резюме")
        assertEquals("старое резюме", kept.derived.summary)

        val due = summarizer(leveled)
        val refolded = assemble(due, conversation(window + 3 + refoldStep, derived = old), fill = 0.7f)
        assertEquals(1, due.callCount)
        assertEquals("- обсудили сроки подачи", refolded.derived.summary)
        assertEquals("- цель: виза в Испанию", refolded.derived.facts)
        assertEquals(3 + refoldStep, refolded.derived.summarizedCount)
    }

    // --- слои памяти в system-блоке ---

    @Test
    fun `слои памяти, профиль и инварианты подмешиваются в system отдельными блоками`() {
        val gw = RecordingGateway()
        val r = assemble(
            gw, conversation(2), fill = 0.05f,
            working = WorkingMemory(goal = "виза в Испанию", constraints = listOf("подача до 1 сентября")),
            longTerm = LongTermMemory(profile = "Гражданство РФ", decisions = listOf("подаём в Москве")),
            profile = UserProfile(name = "Кирилл"),
            invariants = BUILT_IN_INVARIANTS,
        )
        val system = r.messages.first().text

        assertTrue(system.contains("[ЖЁСТКИЕ ПРАВИЛА"))
        assertTrue(system.contains("[ПРОФИЛЬ ПОЛЬЗОВАТЕЛЯ"))
        assertTrue(system.contains("[ДОЛГОВРЕМЕННАЯ ПАМЯТЬ"))
        assertTrue(system.contains("Гражданство РФ"))
        assertTrue(system.contains("- решение: подаём в Москве"))
        assertTrue(system.contains("[РАБОЧАЯ ПАМЯТЬ"))
        assertTrue(system.contains("Цель: виза в Испанию"))
        assertTrue(system.contains("Ограничение: подача до 1 сентября"))
        assertTrue(system.contains("ТЕКУЩИЙ вопрос"), "память — фон, а не текущий запрос: оговорка обязательна")
    }

    @Test
    fun `пустые слои памяти не создают пустых заголовков`() {
        val gw = RecordingGateway()
        val system = assemble(gw, conversation(2), fill = 0.05f).messages.first().text

        assertEquals(base, system)
        assertFalse(system.contains("[ДОЛГОВРЕМЕННАЯ ПАМЯТЬ"))
        assertFalse(system.contains("[РАБОЧАЯ ПАМЯТЬ"))
        assertFalse(system.contains("[ЖЁСТКИЕ ПРАВИЛА"))
    }

    @Test
    fun `выключенные инварианты в промпт не попадают`() {
        val gw = RecordingGateway()
        val off = BUILT_IN_INVARIANTS.map { it.copy(active = false) }
        val system = assemble(gw, conversation(2), fill = 0.05f, invariants = off).messages.first().text

        assertFalse(system.contains("[ЖЁСТКИЕ ПРАВИЛА"))
    }

    // --- дефект, найденный тестом (правка не вносилась — ждёт согласования) ---

    @Ignore(
        "ДЕФЕКТ (находка 3): разбор уровней в MemoryPlanner.section() обрывает блок на ПЕРВОЙ открывающей " +
            "скобке — любая квадратная скобка внутри резюме (checklist, виза типа D, ссылка S1) молча срезает " +
            "остаток стратегической памяти. Правка не вносилась: сначала согласование."
    )
    @Test
    fun `квадратная скобка внутри уровня не должна обрезать память`() {
        val gw = summarizer("[СТРАТЕГИЧЕСКОЕ]\n- виза типа [D] в Испанию\n- бюджет 1500 евро\n[ТАКТИЧЕСКОЕ]\n- сверили сроки")
        val r = assemble(gw, conversation(window + refoldStep), fill = 0.5f)

        assertTrue(r.derived.facts.contains("Испанию"), "факт обрезан на скобке → уровень памяти потерян")
        assertTrue(r.derived.facts.contains("бюджет 1500 евро"))
        assertEquals("- сверили сроки", r.derived.summary)
    }
}
