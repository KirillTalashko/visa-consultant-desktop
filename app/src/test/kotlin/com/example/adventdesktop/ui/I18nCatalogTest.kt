package com.example.adventdesktop.ui

import com.example.adventdesktop.domain.AppLanguage
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Сторож переводов интерфейса. Ключ каталога — русская строка из `tr("…")`, поэтому забытый перевод
 * не ломает сборку: строка просто остаётся русской в английском и испанском интерфейсе. Этот тест
 * превращает такую тихую дыру в упавшую сборку.
 */
class I18nCatalogTest {

    @AfterTest
    fun resetLanguage() {
        I18n.language = AppLanguage.Ru
    }

    private val sources: List<File>
        get() = File("src/main/kotlin").walkTopDown()
            .filter { it.extension == "kt" && !it.name.startsWith("Strings") && it.name != "I18n.kt" }
            .toList()

    /** Литерал-ключ первого аргумента `tr(` / `exampleText(`: читаем как Kotlin-строку (с экранированием). */
    private val call = Regex("""\b(?:tr|exampleText)\(\s*"((?:[^"\\]|\\.)*)"""")

    private fun unescape(literal: String): String =
        Regex("""\\(u[0-9a-fA-F]{4}|.)""").replace(literal) { m ->
            val e = m.groupValues[1]
            when {
                e.length == 5 -> e.substring(1).toInt(16).toChar().toString()
                e == "n" -> "\n"
                e == "t" -> "\t"
                else -> e
            }
        }

    @Test
    fun `every tr key has english and spanish translations`() {
        val missing = sources.flatMap { file ->
            call.findAll(file.readText()).map { unescape(it.groupValues[1]) }
                .filterNot { it in UI_STRINGS }
                .map { "${file.name}: $it" }
        }
        assertEquals(emptyList(), missing, "строки без перевода — добавьте их в каталог Strings*.kt")
    }

    @Test
    fun `tr keys are plain literals without string templates`() {
        // tr("Привет, $name") собрал бы ключ на лету и никогда не нашёлся бы в каталоге — нужен {0}.
        val templated = sources.flatMap { file ->
            call.findAll(file.readText()).map { it.groupValues[1] }
                .filter { Regex("""(?<!\\)\$[{A-Za-z_]""").containsMatchIn(it) }
                .map { "${file.name}: $it" }
        }
        assertEquals(emptyList(), templated, "в ключе tr() шаблон \$… — замените на {0} и аргумент")
    }

    @Test
    fun `translations keep placeholders and are not blank`() {
        val placeholder = Regex("""\{\d+}|%[.\d]*[dfs]""")
        UI_STRINGS.forEach { (ru, tr) ->
            assertTrue(tr.en.isNotBlank() && tr.es.isNotBlank(), "пустой перевод: $ru")
            val expected = placeholder.findAll(ru).map { it.value }.toSet()
            assertEquals(expected, placeholder.findAll(tr.en).map { it.value }.toSet(), "плейсхолдеры EN: $ru")
            assertEquals(expected, placeholder.findAll(tr.es).map { it.value }.toSet(), "плейсхолдеры ES: $ru")
        }
    }

    @Test
    fun `switching the language switches the text and russian stays the source`() {
        I18n.language = AppLanguage.Ru
        assertEquals("Настройки", tr("Настройки"))
        I18n.language = AppLanguage.En
        assertEquals("Settings", tr("Настройки"))
        assertEquals("Delete account?", tr("Удалить аккаунт?"))
        I18n.language = AppLanguage.Es
        assertEquals("Ajustes", tr("Настройки"))
        // Строки домена (этапы, режимы памяти) берутся из доменного каталога тем же tr().
        assertEquals("Planificación", tr("Планирование"))
        assertEquals("pasos", trn(3, "шаг", "шага", "шагов"))
    }

    @Test
    fun `example text follows the language until the user edits it`() {
        class Panel { var query by exampleText("Сколько дней можно находиться в Шенгене?") }
        val panel = Panel()

        I18n.language = AppLanguage.En
        assertEquals("How many days can I stay in the Schengen area?", panel.query)
        I18n.language = AppLanguage.Es
        assertEquals("¿Cuántos días se puede permanecer en el espacio Schengen?", panel.query)

        panel.query = "свой текст"
        I18n.language = AppLanguage.En
        assertEquals("свой текст", panel.query, "введённое человеком язык не трогает")
    }

    @Test
    fun `interface language is mirrored to the data layer`() {
        I18n.language = AppLanguage.Es
        assertEquals(AppLanguage.Es, AppLanguage.current)
    }
}
