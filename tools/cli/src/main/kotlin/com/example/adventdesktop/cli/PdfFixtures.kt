package com.example.adventdesktop.cli

import org.apache.pdfbox.pdmodel.PDDocument
import org.apache.pdfbox.pdmodel.PDPage
import org.apache.pdfbox.pdmodel.PDPageContentStream
import org.apache.pdfbox.pdmodel.common.PDRectangle
import org.apache.pdfbox.pdmodel.font.PDType1Font
import java.io.File

/**
 * Синтетические PDF для харнессов и тестов навыка docs. Настоящие документы пользователя в тесты не идут:
 * в них персональные данные, а сценарий должен воспроизводиться на любой машине.
 */
internal object PdfFixtures {

    /** PDF с текстовым слоем, одна страница. Шрифт Helvetica — только латиница (как в загранпаспорте). */
    fun text(target: File, lines: List<String>): File = target.also {
        PDDocument().use { doc ->
            val page = PDPage(PDRectangle.A4).also(doc::addPage)
            PDPageContentStream(doc, page).use { cs ->
                var y = PDRectangle.A4.height - 40f
                for (line in lines) {
                    cs.beginText()
                    cs.setFont(PDType1Font.HELVETICA, 9f)
                    cs.newLineAtOffset(36f, y)
                    cs.showText(line)
                    cs.endText()
                    y -= 12f
                }
            }
            target.parentFile?.mkdirs()
            doc.save(target)
        }
    }

    /** «Скан»: страница без текстового слоя — ровно то, чем являются фото паспортов (0 символов текста). */
    fun scan(target: File): File = target.also {
        PDDocument().use { doc ->
            val page = PDPage(PDRectangle.A4).also(doc::addPage)
            PDPageContentStream(doc, page).use { cs ->
                cs.addRect(60f, 500f, 400f, 250f)   // рамка «фотографии» — графика, не текст
                cs.stroke()
            }
            target.parentFile?.mkdirs()
            doc.save(target)
        }
    }

    /** Строки-заполнитель: шапка печати и навигация, как в подтверждении Booking.com (~80 символов каждая). */
    fun filler(count: Int): List<String> =
        List(count) { "Booking.com confirmation - manage your booking - help centre - page header $it ......" }
}
