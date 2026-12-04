package com.example.adventdesktop.data

/** Вариант модели для выбора в композере. Цена — USD за 1M токенов (0 = бесплатная). */
data class ModelOption(
    val id: String,
    val title: String,
    val provider: String,          // "openrouter" | "deepseek" | "ollama" (локально)
    val priceInPerMillion: Double,
    val priceOutPerMillion: Double,
    val contextLimit: Int          // лимит контекстного окна (токенов) — для расчёта заполнения
) {
    val free: Boolean get() = priceInPerMillion == 0.0 && priceOutPerMillion == 0.0

    /** Локальная модель через Ollama (День 27): своя ветка сборки шлюза, ключ не нужен, работает без облака. */
    val local: Boolean get() = provider == "ollama"

    fun costUsd(promptTokens: Int, completionTokens: Int): Double =
        promptTokens / 1_000_000.0 * priceInPerMillion + completionTokens / 1_000_000.0 * priceOutPerMillion
}

object Models {
    val all: List<ModelOption> = listOf(
        ModelOption("deepseek-chat", "DeepSeek Chat", "deepseek", 0.27, 1.10, 65_536),
        ModelOption("deepseek-reasoner", "DeepSeek Reasoner", "deepseek", 0.55, 2.19, 65_536),
        // Бесплатные модели OpenRouter. Каталог `:free` у них текучий: снятая модель отвечает 404, а не 401.
        // Сверено с https://openrouter.ai/api/v1/models 04.12.2026 — все три умеют tool-calling.
        ModelOption("nvidia/nemotron-3-ultra-550b-a55b:free", "Nemotron 3 Ultra (free)", "openrouter", 0.0, 0.0, 1_000_000),
        ModelOption("nvidia/nemotron-3.5-super-vl:free", "Nemotron 3.5 Super VL (free)", "openrouter", 0.0, 0.0, 1_000_000),
        ModelOption("nvidia/nemotron-3.5-lightning:free", "Nemotron 3.5 Lightning (free)", "openrouter", 0.0, 0.0, 1_000_000),
        // День 27 — локальные модели через Ollama (localhost, без облака, ключ не нужен). Цена 0.
        ModelOption("qwen2.5:7b", "Qwen2.5 7B · локально", "ollama", 0.0, 0.0, 32_768),
        ModelOption("llama3.2:3b", "Llama 3.2 3B · локально", "ollama", 0.0, 0.0, 131_072)
    )
    val default: ModelOption = all.first()

    fun byId(id: String?): ModelOption = all.firstOrNull { it.id == id } ?: default
}

internal fun baseUrlFor(provider: String): String = when (provider) {
    "deepseek" -> "https://api.deepseek.com/chat/completions"
    else -> "https://openrouter.ai/api/v1/chat/completions"
}

/** Конфиг обращения к выбранной модели; null — нет ключа для её провайдера. */
fun resolveLlmConfig(model: ModelOption, config: DesktopConfig): LlmConfig? {
    val key = config.keyFor(model.provider)
    if (key.isBlank()) return null
    return LlmConfig(baseUrl = baseUrlFor(model.provider), apiKey = key, model = model.id)
}
