package com.example.adventdesktop.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Задание навыка docs и оформление его ответа — то, что реально уходит модели и в чат. */
class DocsSkillTest {

    private fun run(reply: String, vararg commands: String) = SkillEngine.SkillRun(
        reply = reply,
        calls = commands.map { SkillEngine.SkillCall(it, "…") },
        usage = TokenUsage(0, 0, 0),
    )

    @Test
    fun `задание начинается с досье дела и называет приложенный файл`() {
        val goal = DocsSkill.goal("[STATE]\nСтрана: Испания\n[/STATE]", "passport.pdf")

        assertTrue(goal.startsWith("[STATE]"), "досье идёт первым — это источник правды для сверки")
        assertTrue("«passport.pdf»" in goal)
        assertTrue("visa-cli docs check" in goal)
    }

    @Test
    fun `задание несёт все четыре правила доказательства`() {
        val goal = DocsSkill.goal("", "a.pdf")

        assertTrue("Имя файла — НЕ доказательство" in goal)
        assertTrue("«не проверено»" in goal)
        assertTrue("Не пересказывай свои прошлые сообщения" in goal)
        assertTrue("Не считай людей по числу файлов" in goal)
    }

    @Test
    fun `задание разводит три статуса - неполный пакет не называется невалидным`() {
        val goal = DocsSkill.goal("", "a.pdf")

        assertTrue("«⚠️ противоречие»" in goal && "«пакет неполный»" in goal && "«пакет согласован»" in goal)
        assertTrue("НЕ называй такой пакет невалидным" in goal)
        assertTrue("Нехватка документов и скан без текста — это НЕ противоречие" in goal)
        assertTrue(goal.trimEnd().endsWith(DocsSkill.VERDICT_RULES), "правила итога идут последними — ближе всего к ответу")
    }

    @Test
    fun `без досье задание не начинается с пустых строк`() {
        assertTrue(DocsSkill.goal("  ", "a.pdf").startsWith("Пользователь только что приложил"))
    }

    @Test
    fun `сообщение - шапка, след вызовов, ответ`() {
        val text = DocsSkill.render(run("Приложен 1 файл.", "visa-cli docs check"))

        assertEquals("${DocsSkill.HEADER}\n🔧 visa-cli docs check\n\nПриложен 1 файл.", text)
    }

    @Test
    fun `шапка, скопированная моделью из истории, не дублируется`() {
        val echoed = "${DocsSkill.HEADER}\n  ${DocsSkill.HEADER}  \nПриложен 1 файл."
        val text = DocsSkill.render(run(echoed, "visa-cli docs check"))

        assertEquals(1, Regex(Regex.escape(DocsSkill.HEADER)).findAll(text).count())
        assertTrue(text.endsWith("Приложен 1 файл."))
    }

    @Test
    fun `прошлые ответы навыка в его историю не попадают`() {
        val messages = listOf(
            Message(Role.User, "Какие документы нужны?"),
            Message(Role.Assistant, "План готов."),
            Message(Role.User, "Приложен документ: a.pdf (a.pdf)"),
            Message(Role.Assistant, DocsSkill.render(run("⚠️ Бронь на Лондон, 4 человека вместо 3.", "visa-cli docs check"))),
            Message(Role.User, "Приложен документ: b.pdf (b.pdf)"),
        )

        val history = DocsSkill.history(messages)

        assertEquals(4, history.size)
        assertTrue(history.none { "Лондон" in it.text }, "старый вывод навыка — не источник фактов")
        assertEquals("План готов.", history[1].text, "обычные ответы агента остаются")
    }

    @Test
    fun `сообщение пользователя с шапкой навыка из истории не выбрасывается`() {
        val quoted = Message(Role.User, "${DocsSkill.HEADER} — что это за сообщение?")

        assertEquals(listOf(quoted), DocsSkill.history(listOf(quoted)))
    }

    @Test
    fun `без вызовов CLI след не рисуется`() {
        assertEquals("${DocsSkill.HEADER}\nОтвет.", DocsSkill.render(run("Ответ.")))
    }
}
