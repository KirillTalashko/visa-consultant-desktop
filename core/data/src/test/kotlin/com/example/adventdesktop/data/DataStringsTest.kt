package com.example.adventdesktop.data

import com.example.adventdesktop.domain.AppLanguage
import java.io.File
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Тексты слоя данных для человека (ошибки клиентов, демо-запросы) обязаны иметь перевод: забытый ключ
 * не падает, а молча показывает русскую строку в английском интерфейсе — тест делает дыру видимой.
 */
class DataStringsTest {

    @AfterTest
    fun resetLanguage() {
        AppLanguage.current = AppLanguage.Ru
    }

    @Test
    fun `every dataText key is translated and keeps its placeholders`() {
        val call = Regex("""\bdataText\(\s*"((?:[^"\\]|\\.)*)"""")
        val missing = File("src/main/kotlin").walkTopDown().filter { it.extension == "kt" }
            .flatMap { file -> call.findAll(file.readText()).map { it.groupValues[1].replace("\\\"", "\"") } }
            .filterNot { it in DATA_STRINGS }
            .toList()
        assertEquals(emptyList(), missing, "строки без перевода в DATA_STRINGS")

        val placeholder = Regex("""\{\d+}""")
        DATA_STRINGS.forEach { (ru, tr) ->
            assertTrue(tr.en.isNotBlank() && tr.es.isNotBlank(), "пустой перевод: $ru")
            val expected = placeholder.findAll(ru).map { it.value }.toSet()
            assertEquals(expected, placeholder.findAll(tr.en).map { it.value }.toSet(), "плейсхолдеры EN: $ru")
            assertEquals(expected, placeholder.findAll(tr.es).map { it.value }.toSet(), "плейсхолдеры ES: $ru")
        }
    }

    @Test
    fun `data layer text follows the process language`() {
        assertEquals("Ошибка 401: bad key", dataText("Ошибка {0}: {1}", 401, "bad key"))
        AppLanguage.current = AppLanguage.Es
        assertEquals("error de red: timeout", dataText("ошибка сети: {0}", "timeout"))
    }

    @Test
    fun `local model demo prompts are no longer pinned to russian`() {
        assertEquals(LOCAL_LLM_SYSTEM, localLlmSystem(AppLanguage.Ru))
        assertContains(localLlmSystem(AppLanguage.En), "по-английски (in English)")
        assertFalse(localLlmSystem(AppLanguage.En).contains("на русском"))

        assertEquals(OPT_TASK_PROMPT, optTaskPrompt(AppLanguage.Ru))
        assertContains(optTaskPrompt(AppLanguage.Es), "SOLO en español")

        val english = localLlmSamples(AppLanguage.En)
        assertEquals(LOCAL_LLM_SAMPLES.size, english.size)
        assertEquals("simple fact", english.first().level)
        assertTrue(english.none { sample -> sample.prompt.any { it in 'а'..'я' } }, "демо-запросы переведены целиком")
    }
}
