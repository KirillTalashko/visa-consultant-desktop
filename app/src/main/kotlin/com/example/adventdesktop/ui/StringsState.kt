package com.example.adventdesktop.ui

import com.example.adventdesktop.domain.Catalog
import com.example.adventdesktop.domain.Tr

/**
 * Строки, которые рождаются в держателях состояния (`ChatState.kt`, `*PanelState.kt`): ошибки, статусы, служебные реплики.
 *
 * Ключ — русская строка из `tr("…")`, значения — английский и испанский. Каталог порезан на части,
 * чтобы инициализатор не упирался в лимит размера метода JVM. Полноту сторожит `I18nCatalogTest`.
 */
internal val STRINGS_STATE: Catalog by lazy { STATE_1 }

private val STATE_1: Catalog get() = mapOf(
    "локальный подпроцесс (stdio)" to Tr(
        "local subprocess (stdio)",
        "subproceso local (stdio)",
    ),
    "Нет ключа для провайдера «{0}». Откройте «Настройки»." to Tr(
        "No API key for the provider “{0}”. Open “Settings”.",
        "Falta la clave del proveedor «{0}». Abra «Ajustes».",
    ),
    "Ошибка запроса" to Tr(
        "Request error",
        "Error de la consulta",
    ),
    "⚠️ Ошибка ассистента разработчика: {0}" to Tr(
        "⚠️ Developer assistant error: {0}",
        "⚠️ Error del asistente de desarrollo: {0}",
    ),
    "**Ассистент разработчика** — отвечаю на вопросы об этом проекте по его документации." to Tr(
        "**Developer assistant** — I answer questions about this project from its documentation.",
        "**Asistente de desarrollo**: respondo a preguntas sobre este proyecto a partir de su documentación.",
    ),
    "• `/help <вопрос>` — ответ по докам проекта + текущая git-ветка (через MCP)" to Tr(
        "• `/help <question>` — an answer from the project docs + the current git branch (via MCP)",
        "• `/help <pregunta>`: respuesta según la documentación del proyecto + la rama git actual (vía MCP)",
    ),
    "• `/help index` — переиндексировать документацию проекта" to Tr(
        "• `/help index` — re-index the project documentation",
        "• `/help index`: reindexar la documentación del proyecto",
    ),
    "⚠️ Индекс ещё не построен — выполните `/help index`." to Tr(
        "⚠️ The index is not built yet — run `/help index`.",
        "⚠️ El índice aún no está construido: ejecute `/help index`.",
    ),
    "Индекс: **{0} документов**, {1} чанков, эмбеддер `{2}`." to Tr(
        "Index: **{0} documents**, {1} chunks, embedder `{2}`.",
        "Índice: **{0} documentos**, {1} fragmentos, embedder `{2}`.",
    ),
    "Корпус ({0} файлов):" to Tr(
        "Corpus ({0} files):",
        "Corpus ({0} archivos):",
    ),
    "  … и ещё {0}" to Tr(
        "  … and {0} more",
        "  … y {0} más",
    ),
    "✅ Документация проекта проиндексирована: **{0} документов**, {1} чанков за {2} мс (эмбеддер `{3}`)." to Tr(
        "✅ Project documentation indexed: **{0} documents**, {1} chunks in {2} ms (embedder `{3}`).",
        "✅ Documentación del proyecto indexada: **{0} documentos**, {1} fragmentos en {2} ms (embedder `{3}`).",
    ),
    "В индексе:" to Tr(
        "In the index:",
        "En el índice:",
    ),
    "⚠️ Индекс доков проекта пуст — сначала выполните `/help index`." to Tr(
        "⚠️ The project docs index is empty — run `/help index` first.",
        "⚠️ El índice de la documentación está vacío: ejecute primero `/help index`.",
    ),
    "🌿 Ветка проекта: `{0}`" to Tr(
        "🌿 Project branch: `{0}`",
        "🌿 Rama del proyecto: `{0}`",
    ),
    "📄 Источники: {0}" to Tr(
        "📄 Sources: {0}",
        "📄 Fuentes: {0}",
    ),
    "Выбран подход: {0}" to Tr(
        "Approach chosen: {0}",
        "Enfoque elegido: {0}",
    ),
    "Не удалось сохранить файл" to Tr(
        "Could not save the file",
        "No se pudo guardar el archivo",
    ),
    "Приложен документ: {0} ({1})" to Tr(
        "Document attached: {0} ({1})",
        "Documento adjuntado: {0} ({1})",
    ),
    "документ" to Tr(
        "document",
        "documento",
    ),
    "Дозагрузить документ: {0}" to Tr(
        "Upload later: {0}",
        "Subir más tarde: {0}",
    ),
    "Шаг {0}: выполнен, ожидает документ «{1}» (приложить позже)" to Tr(
        "Step {0}: done, waiting for the document “{1}” (to be attached later)",
        "Paso {0}: hecho, pendiente del documento «{1}» (se adjuntará más tarde)",
    ),
    "MCP-сервер не ответил за 40 с (недоступен? первый запуск npx мог скачивать пакет — повторите)." to Tr(
        "The MCP server did not respond within 40 s (unavailable? the first npx run may have been downloading the package — try again).",
        "El servidor MCP no respondió en 40 s (¿no disponible? la primera ejecución de npx pudo estar descargando el paquete: vuelva a intentarlo).",
    ),
    "Не удалось подключиться к MCP" to Tr(
        "Could not connect to MCP",
        "No se pudo conectar con MCP",
    ),
    "✓ сервер ответил за {0} мс · инструментов: {1}" to Tr(
        "✓ the server responded in {0} ms · tools: {1}",
        "✓ el servidor respondió en {0} ms · herramientas: {1}",
    ),
    "✗ нет ответа: {0}" to Tr(
        "✗ no response: {0}",
        "✗ sin respuesta: {0}",
    ),
    "ошибка: {0}" to Tr(
        "error: {0}",
        "error: {0}",
    ),
    "✓ за {0} мс:\n{1}" to Tr(
        "✓ in {0} ms:\n{1}",
        "✓ en {0} ms:\n{1}",
    ),
    "детерминированный — код вызывает 3 тула по порядку" to Tr(
        "deterministic — the code calls 3 tools in order",
        "determinista: el código llama a 3 herramientas en orden",
    ),
    "1. visa_search — получить данные" to Tr(
        "1. visa_search — fetch the data",
        "1. visa_search: obtener los datos",
    ),
    "2. visa_summarize — обработать вывод шага 1" to Tr(
        "2. visa_summarize — process the output of step 1",
        "2. visa_summarize: procesar la salida del paso 1",
    ),
    "3. save_report — сохранить вывод шага 2" to Tr(
        "3. save_report — save the output of step 2",
        "3. save_report: guardar la salida del paso 2",
    ),
    "агентный — LLM сам решает и вызывает тулы (tool-loop)" to Tr(
        "agentic — the LLM decides and calls the tools itself (tool-loop)",
        "agéntico: el propio LLM decide y llama a las herramientas (tool-loop)",
    ),
    "(итог)" to Tr(
        "(result)",
        "(resultado)",
    ),
    "Ответ агента" to Tr(
        "Agent's answer",
        "Respuesta del agente",
    ),
    "(ошибка)" to Tr(
        "(error)",
        "(error)",
    ),
    "Сбой пайплайна" to Tr(
        "Pipeline failure",
        "Fallo del pipeline",
    ),
    "неизвестно" to Tr(
        "unknown",
        "desconocido",
    ),
    "Пока нечего предложить — мало сигналов в диалогах." to Tr(
        "Nothing to suggest yet — too few signals in the chats.",
        "Aún no hay nada que proponer: pocas señales en las conversaciones.",
    ),
    "Ошибка анализа: {0}" to Tr(
        "Analysis error: {0}",
        "Error de análisis: {0}",
    ),
    "Персонализация сброшена." to Tr(
        "Personalization reset.",
        "Personalización restablecida.",
    ),
    "Ошибка собеседования" to Tr(
        "Interview error",
        "Error de la entrevista",
    ),
    "Ошибка оценки" to Tr(
        "Evaluation error",
        "Error de la evaluación",
    ),
    "📋 Пройдено пробное собеседование (вне плана)." to Tr(
        "📋 Mock interview completed (outside the plan).",
        "📋 Entrevista de práctica completada (fuera del plan).",
    ),
    "\n\n📚 Источники (наша база знаний):\n" to Tr(
        "\n\n📚 Sources (our knowledge base):\n",
        "\n\n📚 Fuentes (nuestra base de conocimiento):\n",
    ),
    "свой запрос" to Tr(
        "custom prompt",
        "consulta propia",
    ),
    "ошибка" to Tr(
        "error",
        "error",
    ),
    "Локальная модель недоступна. Запусти `ollama serve` и `ollama pull {0}`." to Tr(
        "The local model is unavailable. Run `ollama serve` and `ollama pull {0}`.",
        "El modelo local no está disponible. Ejecute `ollama serve` y `ollama pull {0}`.",
    ),
    "Ошибка оптимизации: {0}" to Tr(
        "Tuning error: {0}",
        "Error de optimización: {0}",
    ),
    "Подготовка…" to Tr(
        "Preparing…",
        "Preparando…",
    ),
    "{0}: {1}/{2} чанков" to Tr(
        "{0}: {1}/{2} chunks",
        "{0}: {1}/{2} fragmentos",
    ),
    "Индекс построен (эмбеддер {0}) для {1} документов." to Tr(
        "Index built (embedder {0}) for {1} documents.",
        "Índice construido (embedder {0}) para {1} documentos.",
    ),
    "\nСовет: запусти Ollama (`ollama serve` + `ollama pull nomic-embed-text`) или выключи Ollama выше — сработает офлайн-фолбэк." to Tr(
        "\nTip: start Ollama (`ollama serve` + `ollama pull nomic-embed-text`) or switch Ollama off above — the offline fallback will kick in.",
        "\nConsejo: inicie Ollama (`ollama serve` + `ollama pull nomic-embed-text`) o desactive Ollama arriba: se usará la alternativa sin conexión.",
    ),
    "Нет ключа LLM — задайте его в «Настройках»." to Tr(
        "No LLM key — set it in “Settings”.",
        "Falta la clave del LLM: defínala en «Ajustes».",
    ),
    "Ошибка ответа: {0}" to Tr(
        "Answer error: {0}",
        "Error de la respuesta: {0}",
    ),
    "Локальная · {0}" to Tr(
        "Local · {0}",
        "Local · {0}",
    ),
    "Облачная · deepseek-chat" to Tr(
        "Cloud · deepseek-chat",
        "Nube · deepseek-chat",
    ),
    "Облачная" to Tr(
        "Cloud",
        "Nube",
    ),
    "Нет облачного ключа — RAG работает и без него, чисто локально." to Tr(
        "No cloud key — RAG works without it too, fully locally.",
        "No hay clave de nube: RAG funciona también sin ella, totalmente en local.",
    ),
    "Ошибка сравнения: {0}" to Tr(
        "Comparison error: {0}",
        "Error de la comparación: {0}",
    ),
    "вопрос {0}/{1}" to Tr(
        "question {0}/{1}",
        "pregunta {0}/{1}",
    ),
    "Ошибка прогона набора: {0}" to Tr(
        "Test set run error: {0}",
        "Error al ejecutar el conjunto: {0}",
    ),
    "Ошибка сравнения поиска: {0}" to Tr(
        "Search comparison error: {0}",
        "Error al comparar la búsqueda: {0}",
    ),
    "Ошибка проверки цитат: {0}" to Tr(
        "Citation check error: {0}",
        "Error al comprobar las citas: {0}",
    ),
    "GET /health → {0} · {1} ({2} мс)" to Tr(
        "GET /health → {0} · {1} ({2} ms)",
        "GET /health → {0} · {1} ({2} ms)",
    ),
    "POST /chat → {0} · {1} ({2} мс)" to Tr(
        "POST /chat → {0} · {1} ({2} ms)",
        "POST /chat → {0} · {1} ({2} ms)",
    ),
    "[{0}] {1} · {2} ({3} мс)" to Tr(
        "[{0}] {1} · {2} ({3} ms)",
        "[{0}] {1} · {2} ({3} ms)",
    ),
    "[{0}] ошибка: {1}" to Tr(
        "[{0}] error: {1}",
        "[{0}] error: {1}",
    ),
    "Нагрузка ×6 → коды: {0}  (200 ответ · 429 rate-limit · 503 занят)" to Tr(
        "Load ×6 → codes: {0}  (200 OK · 429 rate limit · 503 busy)",
        "Carga ×6 → códigos: {0}  (200 respuesta · 429 límite de frecuencia · 503 ocupado)",
    ),
    "  ⚠ токен в поле ≠ LLM_AUTH_TOKEN сервиса" to Tr(
        "  ⚠ the token in the field ≠ the service's LLM_AUTH_TOKEN",
        "  ⚠ el token del campo ≠ LLM_AUTH_TOKEN del servicio",
    ),
)
