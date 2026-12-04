package com.example.adventdesktop.data

import com.example.adventdesktop.domain.Message
import com.example.adventdesktop.domain.Role
import com.example.adventdesktop.domain.TokenUsage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Учёт токенов: стоимость по прайсу модели ([ModelOption.costUsd]), лимиты окна (делитель заполнения в
 * `ChatState.contextFill`) и СОХРАННОСТЬ `usage` при записи диалога на диск — счётчик сессии складывает
 * именно то, что прочитано из `conversations/<id>.json`.
 */
class TokenAccountingTest {

    private val paid = Models.byId("deepseek-chat")
    private val tolerance = 1e-9

    @Test
    fun `стоимость считается раздельно по входу и выходу`() {
        assertEquals(0.27, paid.costUsd(promptTokens = 1_000_000, completionTokens = 0), tolerance)
        assertEquals(1.10, paid.costUsd(promptTokens = 0, completionTokens = 1_000_000), tolerance)
        assertEquals(0.001285, paid.costUsd(promptTokens = 1_500, completionTokens = 800), tolerance)
        assertEquals(0.0, paid.costUsd(0, 0), tolerance)
    }

    @Test
    fun `бесплатные и локальные модели не стоят ничего`() {
        // Не по id: список бесплатных моделей OpenRouter меняется чаще, чем этот тест.
        val free = Models.all.first { it.free && !it.local }
        val local = Models.byId("qwen2.5:7b")

        assertTrue(free.free)
        assertEquals(0.0, free.costUsd(500_000, 500_000), tolerance)
        assertTrue(local.local, "ollama-провайдер — локальная модель")
        assertTrue(local.free)
        assertEquals(0.0, local.costUsd(500_000, 500_000), tolerance)
    }

    @Test
    fun `неизвестная модель и пустой id откатываются на модель по умолчанию`() {
        assertEquals(Models.default, Models.byId(null))
        assertEquals(Models.default, Models.byId("такой-модели-нет"))
        assertEquals("deepseek-chat", Models.byId("deepseek-chat").id)
    }

    @Test
    fun `у каждой модели ненулевой лимит окна — иначе заполнение не посчитать`() {
        Models.all.forEach { model ->
            assertTrue(model.contextLimit > 0, "нулевой лимит у ${model.id}: деление в contextFill даст мусор")
        }
    }

    @Test
    fun `расход токенов переживает сохранение и загрузку диалога`() {
        val message = Message(Role.Assistant, "ответ", createdAtMs = 42L, usage = TokenUsage(1200, 340, 1540))

        val json = appJson.encodeToString(MessageDto.serializer(), message.toDto())
        val restored = appJson.decodeFromString(MessageDto.serializer(), json).toDomain()

        assertEquals(message, restored)
        val usage = assertNotNull(restored.usage)
        assertEquals(1200, usage.prompt)
        assertEquals(340, usage.completion)
        assertEquals(1540, usage.total)
    }

    @Test
    fun `реплики без расхода токенов читаются как есть и счётчик не ломают`() {
        val legacy = """{"role":"user","text":"привет","createdAtMs":1}"""

        val restored = appJson.decodeFromString(MessageDto.serializer(), legacy).toDomain()

        assertEquals(Role.User, restored.role)
        assertNull(restored.usage, "у реплики пользователя расхода нет — в сумму сессии она не входит")
    }
}
