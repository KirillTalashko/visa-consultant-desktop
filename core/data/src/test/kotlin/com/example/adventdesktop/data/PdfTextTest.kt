package com.example.adventdesktop.data

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType1Font
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Извлечение текста PDF для навыка docs. Главное, что здесь охраняется, — лимиты: при 800 символах агент
 * видел только шапку печати Booking.com и выдавал её дату за дату брони (реальный случай).
 */
class PdfTextTest {

    private fun temp(name: String): File {
        val dir = File.createTempFile("pdftext_", "").apply { delete(); mkdirs(); deleteOnExit() }
        return File(dir, name).apply { deleteOnExit() }
    }

    /** PDF с текстовым слоем: каждая внутренняя коллекция — страница, каждая строка — строка текста. */
    private fun pdf(name: String, pages: List<List<String>>): File = temp(name).also { target ->
        PDDocument().use { doc ->
            for (lines in pages) {
                val page = PDPage(PDRectangle.A4).also(doc::addPage)
                PDPageContentStream(doc, page).use { cs ->
                    var y = PDRectangle.A4.height - 40f
                    for (line in lines) {
                        cs.beginText()
                        cs.setFont(PDType1Font.HELVETICA, 8f)
                        cs.newLineAtOffset(30f, y)
                        cs.showText(line)
                        cs.endText()
                        y -= 11f
                    }
                }
            }
            doc.save(target)
        }
    }

    @Test
    fun `текстовый PDF читается`() {
        val file = pdf("passport.pdf", listOf(listOf("Surname: IVANOV", "Given name: IVAN")))

        assertEquals("Surname: IVANOV Given name: IVAN", PdfText.extract(file))
    }

    @Test
    fun `данные за первыми 800 символами не теряются`() {
        // Как в подтверждении Booking.com: ~1900 символов шапки и навигации, и только потом даты.
        val header = List(24) { "Booking.com confirmation page header and navigation filler line number $it ...." }
        val file = pdf("booking.pdf", listOf(header + listOf("CHECK-IN 25 JULY", "CHECK-OUT 29 JULY", "NIGHTS 4")))

        val text = PdfText.extract(file)
        assertTrue(text.indexOf("CHECK-IN") > 800, "проверяем именно хвост за старым лимитом")
        assertTrue("CHECK-IN 25 JULY CHECK-OUT 29 JULY NIGHTS 4" in text)
    }

    @Test
    fun `очень длинный документ обрезается до лимита`() {
        val page = List(60) { "x".repeat(100) }
        val file = pdf("long.pdf", listOf(page, page))

        assertEquals(4_000, PdfText.extract(file).length)
        assertEquals(50, PdfText.extract(file, maxChars = 50).length)
    }

    @Test
    fun `читаются первые пять страниц - шестая уже нет`() {
        val file = pdf("pages.pdf", (1..6).map { listOf("PAGE-$it-MARK") })

        val text = PdfText.extract(file)
        assertTrue("PAGE-5-MARK" in text)
        assertFalse("PAGE-6-MARK" in text)
    }

    @Test
    fun `скан без текстового слоя помечается честно, а не пустой строкой`() {
        val scan = pdf("PASSPORT RUS IVAN.pdf", listOf(emptyList()))

        val text = PdfText.extract(scan)
        assertTrue(text.startsWith("(текст не извлечён"), text)
        assertFalse("IVAN" in text, "имя файла в «содержимое» попадать не должно")
    }

    @Test
    fun `не PDF не читается`() {
        val docx = temp("spravka.docx").apply { writeText("IVANOV IVAN") }

        assertEquals("(не PDF — содержимое не читаю)", PdfText.extract(docx))
    }

    @Test
    fun `расширение в верхнем регистре - тоже PDF`() {
        val file = pdf("SCAN.PDF", listOf(listOf("IVANOV IVAN")))

        assertEquals("IVANOV IVAN", PdfText.extract(file))
    }

    @Test
    fun `битый файл даёт пометку об ошибке, а не исключение`() {
        val broken = temp("broken.pdf").apply { writeText("это не PDF, а мусор") }

        assertTrue(PdfText.extract(broken).startsWith("(ошибка чтения PDF"))
    }
}
