package com.example.adventdesktop.cli

import java.io.ByteArrayOutputStream
import java.io.File
import java.io.PrintStream
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Команда `visa-cli docs` целиком (разбор аргументов → DocStore → PdfText → вывод), в процессе теста.
 * Охраняет исходный дефект: в новом диалоге навык проверял документы ВСЕХ прошлых поездок аккаунта.
 */
class VisaCliDocsTest {

    /** Запустить настоящий `main` CLI и вернуть его stdout. */
    private fun cli(vararg args: String): String {
        IsolatedHome.appHome()
        val buffer = ByteArrayOutputStream()
        val original = System.out
        System.setOut(PrintStream(buffer, true, Charsets.UTF_8))
        // В пакете несколько `main(Array<String>)` (харнессы) — берём именно CLI, по имени класса файла.
        val cliMain = Class.forName("com.example.adventdesktop.cli.VisaCliMainKt").getMethod("main", Array<String>::class.java)
        try { cliMain.invoke(null, arrayOf(*args)) } finally { System.setOut(original) }
        return buffer.toString(Charsets.UTF_8).trim()
    }

    private fun passport(file: File, surname: String, given: String) =
        PdfFixtures.text(file, listOf("INTERNATIONAL PASSPORT", "Surname: $surname", "Given name: $given"))

    @Test
    fun `в выдачу попадают только документы текущего дела`() {
        val acc = IsolatedHome.newAccount()
        passport(File(IsolatedHome.caseDir(acc, "conv-spain"), "passport.pdf"), "IVANOV", "IVAN")
        passport(File(IsolatedHome.caseDir(acc, "conv-uk"), "old_passport.pdf"), "PETROV", "PETR")
        PdfFixtures.text(File(IsolatedHome.docsDir(acc), "HOTEL LONDON.pdf"), listOf("Arosfa Hotel London"))

        val out = cli("docs", "check", "--account", acc, "--conv", "conv-spain")

        assertTrue("Surname: IVANOV" in out)
        assertFalse("PETROV" in out, "документ другого дела")
        assertFalse("London" in out, "документ из архива аккаунта")
        assertTrue("текущего дела (диалог conv-spain): 1" in out, out)
    }

    @Test
    fun `список показывает имена и размеры, но не содержимое`() {
        val acc = IsolatedHome.newAccount()
        passport(File(IsolatedHome.caseDir(acc, "conv-1"), "passport.pdf"), "IVANOV", "IVAN")

        val out = cli("docs", "--account", acc, "--conv", "conv-1")

        assertTrue(Regex("- passport\\.pdf \\(\\d").containsMatchIn(out), out)
        assertFalse("IVANOV" in out)
        assertEquals(out, cli("docs", "list", "--account", acc, "--conv", "conv-1"), "list — то же, что без подкоманды")
    }

    @Test
    fun `пустое дело так и называется пустым, архив не подмешивается`() {
        val acc = IsolatedHome.newAccount()
        PdfFixtures.text(File(IsolatedHome.docsDir(acc), "HOTEL LONDON.pdf"), listOf("Arosfa Hotel London"))

        val out = cli("docs", "check", "--account", acc, "--conv", "conv-new")

        assertEquals("Документы не приложены — текущего дела (диалог conv-new).", out)
    }

    @Test
    fun `без conv отдаётся архив с явной пометкой, что это прошлые дела`() {
        val acc = IsolatedHome.newAccount()
        PdfFixtures.text(File(IsolatedHome.docsDir(acc), "HOTEL LONDON.pdf"), listOf("Arosfa Hotel London"))
        passport(File(IsolatedHome.caseDir(acc, "conv-1"), "passport.pdf"), "IVANOV", "IVAN")

        val out = cli("docs", "check", "--account", acc)

        assertTrue("АРХИВА аккаунта" in out && "ПРОШЛЫХ дел" in out, out)
        assertTrue("Arosfa Hotel London" in out)
        assertFalse("IVANOV" in out, "документы дел в архив не попадают")
    }

    @Test
    fun `check предупреждает, что имя файла не доказательство, и честно помечает скан`() {
        val acc = IsolatedHome.newAccount()
        PdfFixtures.scan(File(IsolatedHome.caseDir(acc, "conv-1"), "PASSPORT RUS IVAN.pdf"))

        val out = cli("docs", "check", "--account", acc, "--conv", "conv-1")

        assertTrue("имя файла — НЕ доказательство" in out, out)
        assertTrue("=== PASSPORT RUS IVAN.pdf" in out)
        assertTrue("(текст не извлечён" in out)
    }

    @Test
    fun `данные из глубины документа доходят до вывода`() {
        val acc = IsolatedHome.newAccount()
        val lines = PdfFixtures.filler(24) + listOf("CHECK-IN 25 JULY 2026", "CHECK-OUT 29 JULY 2026")
        PdfFixtures.text(File(IsolatedHome.caseDir(acc, "conv-1"), "booking.pdf"), lines)

        val out = cli("docs", "check", "--account", acc, "--conv", "conv-1")

        assertTrue("CHECK-IN 25 JULY 2026 CHECK-OUT 29 JULY 2026" in out)
    }

    @Test
    fun `id дела с обходом каталога не выводит за docs`() {
        val acc = IsolatedHome.newAccount()
        val secret = File(IsolatedHome.appHome(), "accounts/$acc/secret.pdf")
        PdfFixtures.text(secret, listOf("TOP SECRET"))

        val out = cli("docs", "check", "--account", acc, "--conv", "..")

        assertFalse("TOP SECRET" in out, out)
        assertTrue(out.startsWith("Документы не приложены"), out)
    }

    @Test
    fun `неизвестная подкоманда и неизвестная команда не падают`() {
        val acc = IsolatedHome.newAccount()

        assertTrue("неизвестная подкоманда «delete»" in cli("docs", "delete", "--account", acc))
        assertTrue(cli("format-disk").startsWith("Неизвестная команда: format-disk"))
        assertTrue(cli("version").startsWith("visa-cli "))
    }

    @Test
    fun `без аккаунта CLI сообщает об этом, а не читает чужие данные`() {
        IsolatedHome.appHome()   // accounts.json в песочнице нет → активного аккаунта нет
        assertEquals("Аккаунт не найден. Укажите --account <id>.", cli("docs", "check", "--conv", "conv-1"))
    }
}
