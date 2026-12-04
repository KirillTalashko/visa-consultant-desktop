package com.example.adventdesktop.domain

import com.example.adventdesktop.RecordingGateway
import com.example.adventdesktop.domain.rag.KnowledgeHit
import com.example.adventdesktop.domain.rag.KnowledgeRetriever
import com.example.adventdesktop.domain.rag.KnowledgeScope
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Регресс к коммиту 156d53f: усечение [СПРАВКА] (`capResearch`, 3500) и RAG-чанка (450) НЕ должно разрывать
 * URL — иначе агент получает в промпт битую официальную ссылку и цитирует обрезок (против приоритета
 * «гигиена источников»). Проверяем и сам [capText], и точку вызова — сборку блока [БАЗА ЗНАНИЙ].
 */
class CapTextTest {

    private val url = "https://consulate.example/visa/requirements/spain-2026"
    private val tail = "…"

    /** Зеркала private-констант `TaskOrchestrator.RESEARCH_CAP` / `RAG_CHUNK_CAP` — усечение проверяем на боевых. */
    private val researchCap = 3500
    private val ragChunkCap = 450

    /** Текст-заполнитель РОВНО заданной длины (без «http», чтобы не мешать проверке ссылок). */
    private fun filler(length: Int): String = buildString {
        while (this.length < length) append("документы подаются заранее сроки уточняйте ")
    }.take(length)

    @Test
    fun `текст короче лимита не трогается и хвост не приписывается`() {
        val text = "Короткая сводка: $url — официальный источник."

        assertEquals(text, capText(text, cap = 1000, tail = tail))
    }

    @Test
    fun `URL разрезанный границей усечения отбрасывается целиком, а не остаётся обрезком`() {
        val text = "Требования: паспорт, фото, страховка. Официальный источник: $url — там актуальные сборы."
        val cutInsideUrl = text.indexOf(url) + 20

        val capped = capText(text, cutInsideUrl, tail)

        assertFalse(capped.contains("https://"), "обрезок ссылки в промпте недопустим: $capped")
        assertTrue(capped.startsWith("Требования: паспорт"))
        assertTrue(capped.endsWith(tail))
    }

    @Test
    fun `завершённый URL сохраняется целиком, когда граница усечения дальше него`() {
        val text = "$url — официальный источник требований, актуальные данные и сборы находятся именно там."
        val cutAfterUrl = text.length - 15

        val capped = capText(text, cutAfterUrl, tail)

        assertTrue(capped.contains(url), "ссылка была завершена до границы — рвать её нечем")
        assertTrue(capped.endsWith(tail))
    }

    @Test
    fun `из двух ссылок завершённая остаётся, разрезанная отбрасывается`() {
        val first = "https://gov.example/visa/fees"
        val text = "Сборы: $first. Подробности: $url — раздел с требованиями."
        val cutInsideSecond = text.indexOf(url) + 25

        val capped = capText(text, cutInsideSecond, tail)

        assertTrue(capped.contains(first), "первая ссылка завершена пробелом — она валидна")
        assertFalse(capped.contains("https://consulate"), "вторая разрезана → идёт целиком в отброс")
    }

    @Test
    fun `усечение ровняется по границе слова и не рвёт слово посередине`() {
        val text = "Паспорт, фотографии, медицинская страховка, выписка со счёта и бронь авиабилетов."
        val cap = text.indexOf("страховка") + 4

        val body = capText(text, cap, tail).removeSuffix(tail).trim()

        val words = text.split(" ", ",").filter { it.isNotBlank() }
        assertTrue(body.split(" ").last().trim(',') in words.map { it.trim(',') }, "последнее слово обрезано: $body")
    }

    @Test
    fun `боевой лимит справки 3500 не рвёт ссылку на границе`() {
        val head = filler(researchCap - 30)
        val text = "$head Источник: $url — актуальные сборы и сроки."

        val capped = capText(text, researchCap, "\n… (сводка усечена; полные данные — по ссылкам выше)")

        assertTrue(text.indexOf(url) < researchCap, "предусловие: ссылка начинается ДО границы усечения")
        assertTrue(text.indexOf(url) + url.length > researchCap, "предусловие: ссылка пересекает границу")
        assertFalse(capped.contains("https://"), "битая ссылка в [СПРАВКА]: $capped")
    }

    @Test
    fun `боевой лимит RAG-чанка 450 не рвёт ссылку на границе`() {
        val head = filler(ragChunkCap - 30)
        val text = "$head Источник: $url — раздел требований."

        val capped = capText(text, ragChunkCap, tail)

        assertTrue(text.indexOf(url) + url.length > ragChunkCap, "предусловие: ссылка пересекает границу")
        assertFalse(capped.contains("https://"), "битая ссылка в блоке [БАЗА ЗНАНИЙ]: $capped")
    }

    @Test
    fun `процент-кодированный и кириллический URL тоже не рвётся`() {
        val encoded = "https://visa.example/%D0%B2%D0%B8%D0%B7%D0%B0/%D1%82%D1%80%D0%B5%D0%B1%D0%BE%D0%B2%D0%B0%D0%BD%D0%B8%D1%8F"
        val text = "Полный список: $encoded — проверяйте перед подачей."
        val cutInside = text.indexOf(encoded) + 30

        val capped = capText(text, cutInside, tail)

        assertFalse(capped.contains("https://visa"), "обрезок процент-кодированной ссылки: $capped")
    }

    @Test
    fun `точка вызова — блок БАЗА ЗНАНИЙ отдаёт модели чанк без битой ссылки`() {
        val head = filler(ragChunkCap - 30)
        val hit = KnowledgeHit(
            source = "visa-general.md",
            section = "Документы",
            chunkId = "visa-general#structural#3",
            score = 0.81f,
            text = "$head Источник: $url — раздел требований.",
        )
        val gateway = RecordingGateway(answer = { call ->
            if (call.system.contains("писарь")) "" else "[SIMPLE] Список документов ниже."
        })
        val orchestrator = TaskOrchestrator(gateway = gateway, retriever = FixedRetriever(listOf(hit)))

        runBlocking {
            orchestrator.intake(TaskContext(), listOf(Message(Role.User, "какие документы нужны")), profile = null)
        }

        val stage = gateway.calls.first { it.system.contains("[БАЗА ЗНАНИЙ") }
        val knowledge = stage.system.substringAfter("[БАЗА ЗНАНИЙ").substringBefore("[/БАЗА ЗНАНИЙ]")
        assertTrue(knowledge.contains("visa-general.md"), "выдержка попала в промпт")
        assertFalse(knowledge.contains("https://"), "усечение чанка оставило битую ссылку: $knowledge")
    }
}

/** Ретривер-заглушка: отдаёт заранее заданные выдержки, без эмбеддера и индекса. */
private class FixedRetriever(private val hits: List<KnowledgeHit>) : KnowledgeRetriever {
    override suspend fun retrieve(query: String, scope: KnowledgeScope?): List<KnowledgeHit> = hits
}
