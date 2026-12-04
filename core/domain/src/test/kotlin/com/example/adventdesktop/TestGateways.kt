package com.example.adventdesktop

import com.example.adventdesktop.domain.Conversation
import com.example.adventdesktop.domain.Derived
import com.example.adventdesktop.domain.GatewayResponse
import com.example.adventdesktop.domain.LlmGateway
import com.example.adventdesktop.domain.LlmParams
import com.example.adventdesktop.domain.Message
import com.example.adventdesktop.domain.Role
import com.example.adventdesktop.domain.TokenUsage
import com.example.adventdesktop.domain.Tool

/**
 * Тест-дублёры порта [LlmGateway] — общие для всех тестов домена.
 *
 * Домен зависит ТОЛЬКО от этого порта (Clean Architecture), поэтому агента, стража и сборку контекста
 * можно гонять целиком без сети: подставляем скриптованный шлюз и проверяем не только текст ответа, но и
 * то, ЧТО именно ушло в модель (system-блок, порядок реплик, повторный запрос стража).
 */

/** Один запрос к шлюзу целиком — предмет проверки не меньший, чем ответ. */
internal data class GatewayCall(
    val messages: List<Message>,
    val tools: List<Tool>,
    val params: LlmParams,
) {
    val system: String get() = messages.firstOrNull { it.role == Role.System }?.text.orEmpty()
    val lastUser: String get() = messages.lastOrNull { it.role == Role.User }?.text.orEmpty()
}

/**
 * Шлюз, который ЗАПОМИНАЕТ все запросы и отвечает по скрипту: [answer] (решение по содержимому запроса —
 * так различаем стадийный вызов, «писаря» и суммаризатор) либо [replies] по порядку (последний повторяется).
 */
internal class RecordingGateway(
    private val replies: List<String> = listOf("ответ модели"),
    private val usage: TokenUsage? = TokenUsage(prompt = 10, completion = 5, total = 15),
    override val supportsTools: Boolean = true,
    private val answer: ((GatewayCall) -> String?)? = null,
) : LlmGateway {

    val calls = mutableListOf<GatewayCall>()
    val callCount: Int get() = calls.size

    override suspend fun complete(
        messages: List<Message>,
        tools: List<Tool>,
        params: LlmParams,
        executeTool: (suspend (name: String, argsJson: String) -> String)?,
    ): GatewayResponse {
        val call = GatewayCall(messages, tools, params)
        calls += call
        val text = answer?.invoke(call) ?: replies.getOrElse(calls.size - 1) { replies.last() }
        return GatewayResponse(text, usage)
    }
}

/** Шлюз, который всегда падает — проверяем деградацию (сбой не должен ронять ход агента). */
internal class FailingGateway(private val reason: String = "нет сети") : LlmGateway {
    var callCount = 0
        private set

    override suspend fun complete(
        messages: List<Message>,
        tools: List<Tool>,
        params: LlmParams,
        executeTool: (suspend (name: String, argsJson: String) -> String)?,
    ): GatewayResponse {
        callCount++
        throw IllegalStateException(reason)
    }
}

/** Диалог из [n] реплик: «u1», «a2», «u3»… — порядок и границу окна видно по тексту. */
internal fun conversation(n: Int, derived: Derived = Derived()): Conversation = Conversation(
    id = "c1",
    title = "тест",
    createdAtMs = 0L,
    messages = (1..n).map { i -> if (i % 2 == 1) Message(Role.User, "u$i") else Message(Role.Assistant, "a$i") },
    derived = derived,
)
