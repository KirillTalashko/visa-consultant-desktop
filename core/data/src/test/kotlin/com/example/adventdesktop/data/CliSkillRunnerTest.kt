package com.example.adventdesktop.data

import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Whitelist раннера: команду пишет МОДЕЛЬ, поэтому исполняться должен только `visa-cli`. Отказ происходит
 * до запуска процесса — эти тесты ничего не запускают. Сквозной запуск настоящего CLI — в `:tools:cli`.
 */
class CliSkillRunnerTest {

    private fun run(command: String): String = runBlocking { CliSkillRunner(accountId = "acc-test").run(command) }

    @Test
    fun `посторонние команды отклоняются`() {
        val attempts = listOf(
            "rm -rf /",
            "cmd /c visa-cli docs",
            "powershell -c visa-cli",
            "visa-clix docs",          // похожее имя
            "visa-cli;calc.exe",       // склейка без пробела
            "java -jar evil.jar",
            "",
        )
        for (cmd in attempts) {
            assertTrue(run(cmd).startsWith("⛔ Отказано"), "должно быть отклонено: «$cmd»")
        }
    }

    @Test
    fun `аккаунт и диалог подставляет приложение`() {
        val runner = CliSkillRunner(accountId = "acc-1", conversationId = { "conv-1" })

        assertEquals(listOf("docs", "check", "--account", "acc-1", "--conv", "conv-1"), runner.scopedArgs(listOf("docs", "check")))
    }

    @Test
    fun `скоуп из команды модели выбрасывается - чужой диалог и чужой аккаунт не прочитать`() {
        val runner = CliSkillRunner(accountId = "acc-1", conversationId = { "conv-1" })

        val args = runner.scopedArgs(listOf("docs", "check", "--conv", "conv-other", "--account", "acc-other"))

        assertEquals(listOf("docs", "check", "--account", "acc-1", "--conv", "conv-1"), args)
    }

    @Test
    fun `без открытого диалога conv не подставляется, но и модельный не проходит`() {
        val runner = CliSkillRunner(accountId = null, conversationId = { null })

        assertEquals(listOf("docs"), runner.scopedArgs(listOf("docs", "--conv", "conv-x", "--account", "acc-x")))
    }

    @Test
    fun `флаг без значения не съедает соседний аргумент`() {
        val runner = CliSkillRunner(accountId = null, conversationId = { "conv-1" })

        assertEquals(
            listOf("prompt-tune", "apply", "--role", "interviewer", "--conv", "conv-1"),
            runner.scopedArgs(listOf("prompt-tune", "apply", "--conv", "--role", "interviewer")),
        )
    }

    @Test
    fun `диалог читается в момент вызова, а не при создании раннера`() {
        var open: String? = "conv-a"
        val runner = CliSkillRunner(accountId = null, conversationId = { open })

        assertEquals(listOf("docs", "--conv", "conv-a"), runner.scopedArgs(listOf("docs")))
        open = "conv-b"
        assertEquals(listOf("docs", "--conv", "conv-b"), runner.scopedArgs(listOf("docs")))
    }

    @Test
    fun `обёртка в обратные кавычки не помогает обойти whitelist`() {
        assertTrue(run("`rm -rf /`").startsWith("⛔ Отказано"))
    }
}
