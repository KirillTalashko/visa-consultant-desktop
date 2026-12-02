package com.example.adventdesktop.data

import com.example.adventdesktop.domain.SkillRunner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.example.adventdesktop.domain.runCatchingCancellable

/**
 * Реализация [SkillRunner] (День 20): выполняет наш локальный `visa-cli` отдельным JVM-процессом на текущем
 * classpath (как [McpClient] поднимает локальный сервер). **Безопасность:** исполняем ИСКЛЮЧИТЕЛЬНО `visa-cli`
 * (whitelist), запускаем напрямую через [ProcessBuilder] БЕЗ shell — никакой интерполяции и произвольных
 * команд, поэтому «логическую бомбу» в аргументах исполнить нельзя. Активный аккаунт прокидываем `--account`,
 * текущий диалог — `--conv`.
 *
 * @param accountId аккаунт, чьи данные читает CLI; `null` — CLI сам берёт активный из accounts.json.
 *   `--account` из команды модели игнорируется в любом случае (см. [scopedArgs]).
 * @param conversationId id ОТКРЫТОГО диалога — скоуп документов текущего дела. Читается в момент вызова
 *   (диалог переключается чаще, чем пересобирается агент). Без него CLI отдал бы архив всех прошлых дел.
 */
class CliSkillRunner(
    private val accountId: String?,
    private val conversationId: () -> String? = { null },
) : SkillRunner {

    override suspend fun run(command: String): String = withContext(Dispatchers.IO) {
        val trimmed = command.trim().removePrefix("`").removeSuffix("`").trim()
        // Только наш CLI — ничего больше выполнить нельзя.
        val rest = when {
            trimmed == "visa-cli" -> ""
            trimmed.startsWith("visa-cli ") -> trimmed.removePrefix("visa-cli ").trim()
            else -> return@withContext "⛔ Отказано: разрешён только visa-cli (получено: «${trimmed.take(60)}»)."
        }
        val args = scopedArgs(splitArgs(rest))
        val javaBin = File(File(System.getProperty("java.home"), "bin"), "java").absolutePath
        val classpath = System.getProperty("java.class.path")
        // UTF-8 на дочернем процессе (вывод кириллицы) и при чтении на нашей стороне — иначе кракозябры в результате.
        val cmd = listOf(
            javaBin, "-Dfile.encoding=UTF-8", "-Dstdout.encoding=UTF-8", "-Dstderr.encoding=UTF-8",
            // Глушим логи PDFBox (commons-logging) — иначе font-cache WARNING попадут в вывод и в LLM.
            "-Dorg.apache.commons.logging.Log=org.apache.commons.logging.impl.NoOpLog",
            "-cp", classpath, MAIN_CLASS,
        ) + args
        runCatchingCancellable {
            val proc = ProcessBuilder(cmd).redirectErrorStream(true).start()
            val out = proc.inputStream.bufferedReader(Charsets.UTF_8).readText()
            proc.waitFor()
            out.trim().ifEmpty { "(пустой вывод visa-cli)" }
        }.getOrElse { "Ошибка запуска visa-cli: ${it.message}" }
    }

    /**
     * Скоуп данных задаёт ПРИЛОЖЕНИЕ, а не модель: `--account` и `--conv` из команды модели выбрасываются и
     * заменяются своими. Иначе строка «visa-cli docs check --conv <чужой диалог>» (в т.ч. подсказанная текстом
     * приложенного документа) читала бы документы другой поездки или другого аккаунта.
     */
    internal fun scopedArgs(modelArgs: List<String>): List<String> {
        val args = mutableListOf<String>()
        var i = 0
        while (i < modelArgs.size) {
            val a = modelArgs[i]
            if (a == "--account" || a == "--conv") {
                // Пропустить флаг и его значение (значение — следующий аргумент, если это не другой флаг).
                i += if (modelArgs.getOrNull(i + 1)?.startsWith("--") == false) 2 else 1
            } else { args += a; i++ }
        }
        accountId?.takeIf { it.isNotBlank() }?.let { args += listOf("--account", it) }
        conversationId()?.takeIf { it.isNotBlank() }?.let { args += listOf("--conv", it) }
        return args
    }

    /** Разбивка строки на аргументы с учётом двойных кавычек (без shell-семантики). */
    private fun splitArgs(s: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (c in s) {
            when {
                c == '"' -> inQuotes = !inQuotes
                c.isWhitespace() && !inQuotes -> if (sb.isNotEmpty()) { result += sb.toString(); sb.clear() }
                else -> sb.append(c)
            }
        }
        if (sb.isNotEmpty()) result += sb.toString()
        return result
    }

    private companion object {
        const val MAIN_CLASS = "com.example.adventdesktop.cli.VisaCliMainKt"
    }
}
