package com.example.adventdesktop.data

import com.example.adventdesktop.domain.AppLanguage
import com.example.adventdesktop.domain.Catalog
import com.example.adventdesktop.domain.Tr
import com.example.adventdesktop.domain.text

/**
 * Строка слоя данных на языке приложения. Клиенты (LLM, Ollama, MCP) создаются глубоко и языка не знают,
 * поэтому берут его из [AppLanguage.current]; ключ — русский литерал, как у `tr()` в UI.
 *
 * Сюда идут только тексты ДЛЯ ЧЕЛОВЕКА (ошибки, заглушки). То, что читает модель или код — результаты
 * инструментов («Ошибка инструмента …»), метки содержимого PDF, заголовки файлов памяти — остаётся
 * по-русски: на эти строки завязаны промпты и разбор.
 */
internal fun dataText(ru: String, vararg args: Any?): String = DATA_STRINGS.text(AppLanguage.current, ru, *args)

/** Переводы строк слоя данных: ошибки клиентов и демо-запросы локальной модели. */
val DATA_STRINGS: Catalog by lazy {
    mapOf(
        // --- облачный LLM-клиент ---
        "Модель вернула пустой ответ (возможно, временный лимит). Смените модель или повторите." to Tr(
            "The model returned an empty answer (possibly a temporary limit). Switch the model or try again.",
            "El modelo devolvió una respuesta vacía (quizá un límite temporal). Cambie de modelo o vuelva a intentarlo.",
        ),
        "Не удалось получить финальный ответ после вызова инструментов." to Tr(
            "Could not get a final answer after the tool calls.",
            "No se pudo obtener la respuesta final tras las llamadas a herramientas.",
        ),
        "Ошибка {0}: {1}" to Tr("Error {0}: {1}", "Error {0}: {1}"),

        // --- локальная модель и эмбеддер (Ollama) ---
        "Локальная модель {0} вернула пустой ответ." to
            Tr("The local model {0} returned an empty answer.", "El modelo local {0} devolvió una respuesta vacía."),
        "(пустой ответ)" to Tr("(empty answer)", "(respuesta vacía)"),
        "Локальная LLM недоступна ({0}): {1}. Запусти `ollama serve` и `ollama pull {2}`." to Tr(
            "The local LLM is unavailable ({0}): {1}. Run `ollama serve` and `ollama pull {2}`.",
            "El LLM local no está disponible ({0}): {1}. Ejecute `ollama serve` y `ollama pull {2}`.",
        ),
        "Ollama {0}: {1}. Проверь, что модель есть: `ollama pull {2}`." to Tr(
            "Ollama {0}: {1}. Check that the model is installed: `ollama pull {2}`.",
            "Ollama {0}: {1}. Compruebe que el modelo está instalado: `ollama pull {2}`.",
        ),
        "Ollama недоступна ({0}): {1}. Запусти `ollama serve` и `ollama pull {2}`." to Tr(
            "Ollama is unavailable ({0}): {1}. Run `ollama serve` and `ollama pull {2}`.",
            "Ollama no está disponible ({0}): {1}. Ejecute `ollama serve` y `ollama pull {2}`.",
        ),
        "Ollama вернула пустой эмбеддинг для модели {0}" to
            Tr("Ollama returned an empty embedding for the model {0}", "Ollama devolvió un embedding vacío para el modelo {0}"),

        // --- MCP, HTTP-сервис, RAG ---
        "MCP-клиент не подключён" to Tr("The MCP client is not connected", "El cliente MCP no está conectado"),
        "Нет сервера для инструмента «{0}» (сначала вызови listTools)" to Tr(
            "No server for the tool “{0}” (call listTools first)",
            "No hay servidor para la herramienta «{0}» (llame primero a listTools)",
        ),
        "ошибка сети: {0}" to Tr("network error: {0}", "error de red: {0}"),
        "(ошибка: {0})" to Tr("(error: {0})", "(error: {0})"),

        // --- демо-запросы локальной модели: ключ — сама константа ([localLlmSamples]) ---
        LOCAL_LLM_SAMPLES[0].level to Tr("simple fact", "dato simple"),
        LOCAL_LLM_SAMPLES[0].prompt to Tr(
            "In which city is the headquarters of the European Union? Answer in one sentence.",
            "¿En qué ciudad está la sede de la Unión Europea? Responde en una sola frase.",
        ),
        LOCAL_LLM_SAMPLES[1].level to Tr("reasoning", "razonamiento"),
        LOCAL_LLM_SAMPLES[1].prompt to Tr(
            "A Russian citizen is travelling to Spain for 10 days in July with two children. List exactly 5 key " +
                "documents for a Schengen tourist visa — as a short numbered list, one item per line, no explanations.",
            "Un ciudadano ruso viaja a España 10 días en julio con dos hijos. Enumera exactamente 5 documentos clave " +
                "para el visado Schengen de turismo: en una lista numerada breve, un punto por línea, sin explicaciones.",
        ),
        LOCAL_LLM_SAMPLES[2].level to Tr("structured output (JSON)", "salida estructurada (JSON)"),
        LOCAL_LLM_SAMPLES[2].prompt to Tr(
            "Return only JSON with the fields country, visa_type and documents (an array of strings) for a tourist " +
                "trip to Japan. No explanations around the JSON.",
            "Devuelve solo JSON con los campos country, visa_type y documents (un array de cadenas) para un viaje " +
                "turístico a Japón. Sin explicaciones alrededor del JSON.",
        ),
    )
}
