package com.example.adventdesktop.domain.rag

import com.example.adventdesktop.RecordingGateway
import kotlinx.coroutines.runBlocking
import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Тот же класс дефекта, что чинил коммит 156d53f, но в ДРУГОМ месте: [RagAnswerer] режет текст чанка слепым
 * `take()` — и в контексте для модели (`CHUNK_CAP` = 700), и в дословной цитате (`QUOTE_CAP` = 320), которую
 * UI показывает пользователю как гарантированно настоящую. Ссылка на границе усечения превращается в обрезок.
 */
class RagAnswererTruncationTest {

    private val url = "https://consulate.example/visa/spain/requirements-2026"
    private val question = "какие документы нужны для визы"
    private val chunkCap = 700
    private val quoteCap = 320

    private fun scored(text: String) = Scored(
        chunk = Chunk(
            text = text,
            meta = ChunkMetadata(
                source = "visa-spain.md", title = "Виза в Испанию", section = "Документы",
                chunkId = "visa-spain#structural#1", strategy = "structural", ordinal = 1,
                charStart = 0, charEnd = text.length, approxTokens = approxTokens(text),
            ),
        ),
        score = 0.83f,
    )

    /** Заполнитель ровно нужной длины: без «http» и БЕЗ точек (иначе разобьётся на предложения). */
    private fun pad(length: Int): String = buildString {
        while (this.length < length) append("сроки уточняйте заранее и следите за обновлениями ")
    }.take(length)

    /** В тексте не должно быть начатой, но не завершённой ссылки. */
    private fun assertNoBrokenLink(text: String, where: String) {
        val start = text.indexOf("https://")
        if (start < 0) return
        assertTrue(text.substring(start).startsWith(url), "$where содержит обрезок ссылки: ${text.substring(start)}")
    }

    @Ignore(
        "ДЕФЕКТ (находка 1а), воспроизведён: RagAnswerer.withContext режет чанк как text.take(700) — на границе " +
            "остаётся обрезок ссылки (https://co…), тот же баг, что 156d53f починил в TaskOrchestrator через capText. " +
            "Правка (перевести на capText) не вносилась: сначала согласование."
    )
    @Test
    fun `контекст для модели не должен содержать разрезанную ссылку`() {
        val text = pad(chunkCap - 20) + "Источник: " + url + " — там актуальные сборы."
        assertTrue(text.indexOf(url) < chunkCap, "предусловие: ссылка начинается до границы усечения")
        assertTrue(text.indexOf(url) + url.length > chunkCap, "предусловие: ссылка пересекает границу")
        val gateway = RecordingGateway(replies = listOf("ответ по контексту"))

        runBlocking { RagAnswerer(gateway).withContext(question, listOf(scored(text))) }

        assertNoBrokenLink(gateway.calls.single().lastUser, "[КОНТЕКСТ] RAG-ответчика")
    }

    @Ignore(
        "ДЕФЕКТ (находка 1б), воспроизведён: bestQuote(...).take(320) рвёт ссылку внутри ДОСЛОВНОЙ цитаты, которую " +
            "UI показывает пользователю как гарантированно настоящую — клиент видит битый официальный URL. " +
            "Правка не вносилась: сначала согласование."
    )
    @Test
    fun `дословная цитата не должна содержать разрезанную ссылку`() {
        val first = "Документы для визы: загранпаспорт, две фотографии, медицинская страховка и выписка со счёта."
        val lead = "Полный список опубликован на официальной странице консульства "
        // Ссылка должна начинаться за 10 символов до лимита цитаты — тогда обрезка попадёт внутрь неё.
        val filler = pad((quoteCap - 10 - first.length - 1 - lead.length - 1).coerceAtLeast(0)) + " "
        val text = "$first $lead$filler$url и обновляется каждый сезон."
        val gateway = RecordingGateway(replies = listOf("ответ по контексту"))

        val answer = runBlocking { RagAnswerer(gateway).withContext(question, listOf(scored(text))) }

        val quote = answer.citations.single().quote
        assertTrue(quote.length >= quoteCap - 1, "предусловие: цитата упирается в лимит (длина ${quote.length})")
        assertNoBrokenLink(quote, "дословная цитата, показываемая пользователю,")
    }
}
