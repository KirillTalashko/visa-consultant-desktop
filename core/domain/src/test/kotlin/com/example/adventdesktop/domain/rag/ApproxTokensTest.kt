package com.example.adventdesktop.domain.rag

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Оценка токенов в RAG ([approxTokens] ≈ число слов) — на ней держатся размеры чанков и отчёт о сравнении
 * стратегий. Отдельно проверяем, что метаданные чанка не расходятся с фактическим текстом чанка.
 */
class ApproxTokensTest {

    private val doc = RagDocument(
        id = "visa-spain",
        title = "Виза в Испанию",
        source = "visa-spain.md",
        text = """
            # Виза в Испанию

            ## Документы
            Загранпаспорт, действующий не менее трёх месяцев после возвращения. Две фотографии 35×45.
            Медицинская страховка на 30 000 евро. Выписка со счёта за три месяца.

            ## Сроки
            Подача документов не ранее чем за шесть месяцев и не позднее чем за пятнадцать дней до поездки.
            Обычное рассмотрение занимает десять рабочих дней, в сезон — до тридцати.
        """.trimIndent(),
    )

    @Test
    fun `пустая и пробельная строка дают ноль`() {
        assertEquals(0, approxTokens(""))
        assertEquals(0, approxTokens("   \n\t  "))
    }

    @Test
    fun `считаются слова, разделённые любыми пробелами`() {
        assertEquals(3, approxTokens("паспорт фото страховка"))
        assertEquals(3, approxTokens("паспорт\nфото\tстраховка"))
        assertEquals(3, approxTokens("  паспорт   фото  страховка  "))
    }

    @Test
    fun `кириллица, цифры и пунктуация не ломают счёт`() {
        // Токен — любая непробельная последовательность: «Виза,» «паспорт» «—» «2» «фото.»
        assertEquals(5, approxTokens("Виза, паспорт — 2 фото."))
        assertEquals(1, approxTokens("35×45"))
    }

    @Test
    fun `метаданные чанков стратегии fixed совпадают с их текстом`() {
        val chunks = FixedSizeChunker(targetTokens = 20, overlapTokens = 5).chunk(doc)

        assertTrue(chunks.isNotEmpty())
        chunks.forEach { chunk ->
            assertEquals(
                approxTokens(chunk.text), chunk.meta.approxTokens,
                "статистика чанка ${chunk.meta.chunkId} разошлась с его текстом",
            )
            assertTrue(chunk.meta.approxTokens <= 20, "окно стратегии не должно превышать targetTokens")
        }
    }

    @Test
    fun `метаданные чанков стратегии structural совпадают с их текстом`() {
        val chunks = StructuralChunker().chunk(doc)

        assertTrue(chunks.isNotEmpty())
        chunks.forEach { chunk ->
            assertEquals(approxTokens(chunk.text), chunk.meta.approxTokens, "чанк ${chunk.meta.chunkId}")
            assertTrue(chunk.meta.section.isNotBlank(), "structural сохраняет раздел — иначе нечего показать в источнике")
        }
    }

    @Test
    fun `у contextual-чанка статистика считается без контекстного префикса`() {
        val chunks = ContextualChunker(targetTokens = 40, overlapTokens = 10).chunk(doc)

        assertTrue(chunks.isNotEmpty())
        // ХАРАКТЕРИЗУЕТ ТЕКУЩЕЕ ПОВЕДЕНИЕ: в текст чанка добавлены хлебные крошки (они эмбеддятся вместе с
        // телом), но в approxTokens они не входят — отчёт о размере чанков занижен ровно на длину крошек.
        chunks.forEach { chunk ->
            assertTrue(
                chunk.meta.approxTokens < approxTokens(chunk.text),
                "префикс раздела не учтён в статистике: ${chunk.meta.chunkId}",
            )
        }
    }
}
