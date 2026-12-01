package com.example.adventdesktop.data

import com.example.adventdesktop.domain.AppLanguage
import com.example.adventdesktop.domain.Message
import com.example.adventdesktop.domain.Role
import com.example.adventdesktop.domain.TaskContext
import com.example.adventdesktop.domain.TaskOrchestrator
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Живая проверка языка ответа: промпты ролей русские, а отвечать модель должна на выбранном языке.
 * Ходит в настоящую модель ключом из `~/.adventai/config.json` (только чтение), поэтому без переменной
 * окружения `LANG_LIVE` пропускается:
 *
 *   $env:LANG_LIVE = "1"; .\gradlew.bat :core:data:test --tests "*LanguageLiveTest*" --offline
 *
 * Ответы складываются в `core/data/build/lang-live/<код>.txt` — их стоит прочитать глазами.
 */
class LanguageLiveTest {

    @Test
    fun `interviewer answers in the chosen language`() {
        assumeTrue(System.getenv("LANG_LIVE") != null, "LANG_LIVE не задана — живой прогон не нужен")
        val config = ConfigStore(FileStore(appHomeDir())).load()
        val llm = resolveLlmConfig(Models.byId("deepseek-chat"), config)
        assumeTrue(llm != null, "нет ключа DeepSeek — проверять нечем")
        HttpProxy.url = config.httpProxy

        val out = File("build/lang-live").apply { deleteRecursively(); mkdirs() }
        val questions = mapOf(
            AppLanguage.En to "Hi! I am a US citizen and I want to visit Spain as a tourist for two weeks in May. What do I need?",
            AppLanguage.Es to "¡Hola! Soy ciudadano de México y quiero viajar a España como turista dos semanas en mayo. ¿Qué necesito?",
        )
        val client = LlmClient(llm!!)
        try {
            questions.forEach { (language, question) ->
                val reply = runBlocking {
                    TaskOrchestrator(client, serviceGateway = client, language = language)
                        .intake(TaskContext(task = question), listOf(Message(Role.User, question)), profile = null)
                        .getOrThrow().reply.text
                }
                File(out, "${language.code}.txt").writeText(reply)
                val letters = reply.count { it.isLetter() }
                val cyrillic = reply.count { it in 'А'..'я' || it == 'ё' || it == 'Ё' }
                assertTrue(letters > 0, "пустой ответ на ${language.code}")
                // Допуск на статусы чек-листа («нужен») — они по правилам остаются русскими.
                assertTrue(cyrillic * 10 < letters, "ответ на ${language.code} ушёл в русский: $cyrillic из $letters букв")
            }
        } finally {
            client.close()
        }
    }
}
