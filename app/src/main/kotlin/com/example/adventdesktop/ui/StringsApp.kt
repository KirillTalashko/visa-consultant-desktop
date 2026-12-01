package com.example.adventdesktop.ui

import com.example.adventdesktop.domain.Catalog
import com.example.adventdesktop.domain.Tr

/**
 * Строки главного окна и инженерных панелей (`App.kt`).
 *
 * Ключ — русская строка из `tr("…")`, значения — английский и испанский. Каталог порезан на части,
 * чтобы инициализатор не упирался в лимит размера метода JVM. Полноту сторожит `I18nCatalogTest`.
 */
internal val STRINGS_APP: Catalog by lazy { APP_1 + APP_2 + APP_3 + APP_4 }

private val APP_1: Catalog get() = mapOf(
    "Новая сессия" to Tr(
        "New session",
        "Nueva sesión",
    ),
    "ДИАЛОГИ" to Tr(
        "CHATS",
        "CONVERSACIONES",
    ),
    "Правила" to Tr(
        "Rules",
        "Reglas",
    ),
    "Память" to Tr(
        "Memory",
        "Memoria",
    ),
    "Настройки" to Tr(
        "Settings",
        "Ajustes",
    ),
    "Удалить диалог" to Tr(
        "Delete chat",
        "Eliminar conversación",
    ),
    "Профиль" to Tr(
        "Profile",
        "Perfil",
    ),
    "Профиль…" to Tr(
        "Profile…",
        "Perfil…",
    ),
    "Новый аккаунт" to Tr(
        "New account",
        "Nueva cuenta",
    ),
    "Выйти" to Tr(
        "Sign out",
        "Cerrar sesión",
    ),
    "Удалить диалог?" to Tr(
        "Delete chat?",
        "¿Eliminar la conversación?",
    ),
    "Диалог «{0}» будет удалён без возможности восстановления." to Tr(
        "The chat “{0}” will be deleted permanently.",
        "La conversación «{0}» se eliminará sin posibilidad de recuperarla.",
    ),
    "Удалить аккаунт" to Tr(
        "Delete account",
        "Eliminar cuenta",
    ),
    "Удалить аккаунт?" to Tr(
        "Delete account?",
        "¿Eliminar la cuenta?",
    ),
    "Аккаунт «{0}» и все его данные (диалоги, память, профиль, документы) будут удалены без возможности восстановления." to Tr(
        "The account “{0}” and all its data (chats, memory, profile, documents) will be deleted permanently.",
        "La cuenta «{0}» y todos sus datos (conversaciones, memoria, perfil, documentos) se eliminarán sin posibilidad de recuperarlos.",
    ),
    "Удалить" to Tr(
        "Delete",
        "Eliminar",
    ),
    "Отмена" to Tr(
        "Cancel",
        "Cancelar",
    ),
    "· локально, без облака" to Tr(
        "· local, no cloud",
        "· local, sin nube",
    ),
    "Рады снова вас видеть" to Tr(
        "Good to see you again",
        "Nos alegra verle de nuevo",
    ),
    "Рады снова вас видеть, {0}" to Tr(
        "Good to see you again, {0}",
        "Nos alegra verle de nuevo, {0}",
    ),
    "Опишите ситуацию — разберём документы, сроки и риски." to Tr(
        "Describe your situation — we'll go through documents, timing and risks.",
        "Describa su situación: revisaremos documentos, plazos y riesgos.",
    ),
    "Какие документы нужны?" to Tr(
        "Which documents do I need?",
        "¿Qué documentos necesito?",
    ),
    "Сроки оформления" to Tr(
        "Processing times",
        "Plazos de tramitación",
    ),
    "Риски отказа" to Tr(
        "Refusal risks",
        "Riesgos de denegación",
    ),
    "Проверить мой пакет" to Tr(
        "Check my document set",
        "Revisar mi expediente",
    ),
    "Ответьте на уточняющие вопросы…" to Tr(
        "Answer the clarifying questions…",
        "Responda a las preguntas aclaratorias…",
    ),
    "Спросите визового специалиста…" to Tr(
        "Ask the visa specialist…",
        "Pregunte al especialista en visados…",
    ),
    "Инструменты MCP" to Tr(
        "MCP tools",
        "Herramientas MCP",
    ),
    "Коннекторы агента" to Tr(
        "Agent connectors",
        "Conectores del agente",
    ),
    "Индексация знаний (RAG)" to Tr(
        "Knowledge indexing (RAG)",
        "Indexación de conocimiento (RAG)",
    ),
    "Локальная LLM" to Tr(
        "Local LLM",
        "LLM local",
    ),
    "{0} ток.{1}" to Tr(
        "{0} tok.{1}",
        "{0} tok.{1}",
    ),
    "Enter — отправить · Shift+Enter — перенос" to Tr(
        "Enter — send · Shift+Enter — new line",
        "Enter: enviar · Shift+Enter: salto de línea",
    ),
    "Нет ключа — откройте «Настройки» или задайте переменную окружения" to Tr(
        "No API key — open “Settings” or set the environment variable",
        "Falta la clave: abra «Ajustes» o defina la variable de entorno",
    ),
    "· вне окна: {0} реплик" to Tr(
        "· outside the window: {0} messages",
        "· fuera de la ventana: {0} mensajes",
    ),
    "отправить" to Tr(
        "send",
        "enviar",
    ),
    "Закрыть" to Tr(
        "Close",
        "Cerrar",
    ),
    "Локальная LLM (Ollama)" to Tr(
        "Local LLM (Ollama)",
        "LLM local (Ollama)",
    ),
    "Локальная LLM отвечает прямо на вашей машине через Ollama (localhost:11434) — бесплатно и приватно, без облака. Нужны запущенная «ollama serve» и «ollama pull <модель>»." to Tr(
        "The local LLM answers right on your machine through Ollama (localhost:11434) — free and private, no cloud. You need “ollama serve” running and “ollama pull <model>”.",
        "El LLM local responde en su propio equipo mediante Ollama (localhost:11434): gratis y privado, sin nube. Hace falta tener «ollama serve» en marcha y haber hecho «ollama pull <modelo>».",
    ),
    "Модель:" to Tr(
        "Model:",
        "Modelo:",
    ),
    "Модель Ollama (список пуст — впиши вручную)" to Tr(
        "Ollama model (the list is empty — type it in)",
        "Modelo de Ollama (la lista está vacía: escríbalo a mano)",
    ),
    "Ваш запрос" to Tr(
        "Your prompt",
        "Su consulta",
    ),
    "Прогнать 3 запроса" to Tr(
        "Run 3 prompts",
        "Ejecutar 3 consultas",
    ),
    "Спросить своё" to Tr(
        "Ask my own",
        "Preguntar lo mío",
    ),
    "День 29 · Оптимизация под задачу (до vs после)" to Tr(
        "Day 29 · Tuning for the task (before vs after)",
        "Día 29 · Optimización para la tarea (antes vs después)",
    ),
    "Настройте локальную модель под конкретный кейс и сравните ДО/ПОСЛЕ. «До» — общий промпт и дефолты Ollama; «После» — задачный шаблон + ваши параметры (temperature · max tokens · context window). Метрики: задержка, токены, throughput (ток/с). Чтобы сравнить квантование — установите другой квант (напр. ollama pull qwen2.5:7b-instruct-q8_0), выберите его в «Модель» выше и прогоните снова." to Tr(
        "Tune the local model for a specific case and compare BEFORE/AFTER. “Before” is the generic prompt with Ollama defaults; “After” is the task template plus your parameters (temperature · max tokens · context window). Metrics: latency, tokens, throughput (tok/s). To compare quantization, install another quant (e.g. ollama pull qwen2.5:7b-instruct-q8_0), pick it under “Model” above and run again.",
        "Ajuste el modelo local a un caso concreto y compare ANTES/DESPUÉS. «Antes» es el prompt genérico con los valores por defecto de Ollama; «Después» es la plantilla de la tarea más sus parámetros (temperature · max tokens · context window). Métricas: latencia, tokens, rendimiento (tok/s). Para comparar la cuantización, instale otra variante (p. ej. ollama pull qwen2.5:7b-instruct-q8_0), elíjala en «Modelo» arriba y ejecute de nuevo.",
    ),
    "Задача (запрос)" to Tr(
        "Task (prompt)",
        "Tarea (consulta)",
    ),
    "Промпт-шаблон «После» (под кейс)" to Tr(
        "“After” prompt template (for the case)",
        "Plantilla de prompt «Después» (para el caso)",
    ),
    "Сравнить: до vs после" to Tr(
        "Compare: before vs after",
        "Comparar: antes vs después",
    ),
    "До — общий промпт + дефолты" to Tr(
        "Before — generic prompt + defaults",
        "Antes: prompt genérico + valores por defecto",
    ),
    "После — шаблон под кейс + тюнинг" to Tr(
        "After — case template + tuning",
        "Después: plantilla del caso + ajuste",
    ),
    "Разница (до → после)" to Tr(
        "Difference (before → after)",
        "Diferencia (antes → después)",
    ),
    "• Скорость: {0} → {1} мс · throughput {2} → {3} ток/с." to Tr(
        "• Speed: {0} → {1} ms · throughput {2} → {3} tok/s.",
        "• Velocidad: {0} → {1} ms · rendimiento {2} → {3} tok/s.",
    ),
    "• Ресурсы: выход {0} → {1} ток. (лимит max tokens + короткий шаблон обычно снижают расход и ускоряют)." to Tr(
        "• Resources: output {0} → {1} tok. (a max tokens limit plus a short template usually cut usage and speed things up).",
        "• Recursos: salida {0} → {1} tok. (el límite de max tokens y una plantilla corta suelen reducir el consumo y acelerar).",
    ),
    "• Качество — оцените глазами: задачный шаблон даёт строгий формат (нумерованный список без воды)." to Tr(
        "• Quality — judge by eye: the task template gives a strict format (a numbered list with no fluff).",
        "• Calidad: valórela a ojo; la plantilla de la tarea da un formato estricto (lista numerada sin relleno).",
    ),
    "День 30 · Обращение к сервису по HTTP" to Tr(
        "Day 30 · Calling the service over HTTP",
        "Día 30 · Llamada al servicio por HTTP",
    ),
    "Приложение как HTTP-клиент к приватному LLM-сервису. Подними сервис (gradlew runLocalLlmService), укажи URL и токен. URL — любой: localhost, IP в сети (подними с LLM_HOST=0.0.0.0) или домен. «Прогнать 3 вопроса» — батч по сети; «Нагрузка ×6» — лимиты (429 rate-limit / 503 занят)." to Tr(
        "The app as an HTTP client of a private LLM service. Start the service (gradlew runLocalLlmService), enter the URL and token. Any URL works: localhost, an IP on the network (start it with LLM_HOST=0.0.0.0) or a domain. “Run 3 questions” is a batch over the network; “Load ×6” exercises the limits (429 rate limit / 503 busy).",
        "La aplicación como cliente HTTP de un servicio LLM privado. Inicie el servicio (gradlew runLocalLlmService) e indique la URL y el token. Vale cualquier URL: localhost, una IP de la red (inícielo con LLM_HOST=0.0.0.0) o un dominio. «Ejecutar 3 preguntas» es un lote por red; «Carga ×6» pone a prueba los límites (429 límite de frecuencia / 503 ocupado).",
    ),
    "URL сервиса" to Tr(
        "Service URL",
        "URL del servicio",
    ),
    "Токен (LLM_AUTH_TOKEN, если задан)" to Tr(
        "Token (LLM_AUTH_TOKEN, if set)",
        "Token (LLM_AUTH_TOKEN, si está definido)",
    ),
    "Прогнать 3 вопроса" to Tr(
        "Run 3 questions",
        "Ejecutar 3 preguntas",
    ),
    "Нагрузка ×6" to Tr(
        "Load ×6",
        "Carga ×6",
    ),
    "Ответы сервиса (свежие сверху):" to Tr(
        "Service responses (newest first):",
        "Respuestas del servicio (las más recientes arriba):",
    ),
    "очистить" to Tr(
        "clear",
        "limpiar",
    ),
    "Сложность: {0}" to Tr(
        "Difficulty: {0}",
        "Dificultad: {0}",
    ),
    "⏱ {0} мс · токены: вход {1}, выход {2}, всего {3}" to Tr(
        "⏱ {0} ms · tokens: input {1}, output {2}, total {3}",
        "⏱ {0} ms · tokens: entrada {1}, salida {2}, total {3}",
    ),
    "⏱ {0} мс · {1} ток/с · вход {2} / выход {3} ток." to Tr(
        "⏱ {0} ms · {1} tok/s · input {2} / output {3} tok.",
        "⏱ {0} ms · {1} tok/s · entrada {2} / salida {3} tok.",
    ),
    "RAG = агент отвечает по ВАШИМ документам со ссылками, а не из общей памяти модели. Ниже 3 шага." to Tr(
        "RAG = the agent answers from YOUR documents with references, not from the model's general memory. Three steps below.",
        "RAG = el agente responde con SUS documentos y con referencias, no con la memoria general del modelo. Abajo hay 3 pasos.",
    ),
    "Шаг 1 · Построить индекс базы" to Tr(
        "Step 1 · Build the knowledge index",
        "Paso 1 · Construir el índice de la base",
    ),
    "База знаний → чанки → эмбеддинги → SQLite-индекс с метаданными. Документов в корпусе: {0}." to Tr(
        "Knowledge base → chunks → embeddings → SQLite index with metadata. Documents in the corpus: {0}.",
        "Base de conocimiento → fragmentos → embeddings → índice SQLite con metadatos. Documentos en el corpus: {0}.",
    ),
    "Эмбеддер: Ollama (nomic-embed-text)" to Tr(
        "Embedder: Ollama (nomic-embed-text)",
        "Embedder: Ollama (nomic-embed-text)",
    ),
    "локально, 768-мерные вектора; нужна запущенная Ollama" to Tr(
        "local, 768-dimensional vectors; Ollama must be running",
        "local, vectores de 768 dimensiones; Ollama debe estar en marcha",
    ),
    "выключено → офлайн-фолбэк (hashing, без сети)" to Tr(
        "off → offline fallback (hashing, no network)",
        "desactivado → alternativa sin conexión (hashing, sin red)",
    ),
)

private val APP_2: Catalog get() = mapOf(
    "Построить индекс" to Tr(
        "Build index",
        "Construir índice",
    ),
    "Шаг 2 · Спросить — и сравнить два режима" to Tr(
        "Step 2 · Ask — and compare the two modes",
        "Paso 2 · Preguntar y comparar los dos modos",
    ),
    "Один вопрос — два ответа. Без RAG: из общей памяти модели (без источника, может ошибиться или выдумать). С RAG: по найденным фрагментам вашей базы, со ссылками; если данных нет — честно скажет." to Tr(
        "One question, two answers. Without RAG: from the model's general memory (no source, may be wrong or made up). With RAG: from the fragments found in your base, with references; if there is no data, it says so honestly.",
        "Una pregunta, dos respuestas. Sin RAG: de la memoria general del modelo (sin fuente, puede equivocarse o inventar). Con RAG: a partir de los fragmentos hallados en su base, con referencias; si no hay datos, lo dice con honestidad.",
    ),
    "Вопрос" to Tr(
        "Question",
        "Pregunta",
    ),
    "Спросить в обоих режимах" to Tr(
        "Ask in both modes",
        "Preguntar en ambos modos",
    ),
    "Пример: вопрос не из базы" to Tr(
        "Example: a question outside the base",
        "Ejemplo: pregunta que no está en la base",
    ),
    "из общей памяти модели — без источника" to Tr(
        "from the model's general memory — no source",
        "de la memoria general del modelo, sin fuente",
    ),
    "⚠ Похоже на выдумку: в вашей базе данных на этот вопрос нет, но модель всё равно ответила уверенно." to Tr(
        "⚠ Looks made up: your base has no data for this question, yet the model answered confidently.",
        "⚠ Parece inventado: su base no tiene datos para esta pregunta, pero el modelo respondió con seguridad.",
    ),
    "по вашей базе — со ссылками на источники" to Tr(
        "from your base — with source references",
        "de su base, con referencias a las fuentes",
    ),
    "В чём разница" to Tr(
        "What the difference is",
        "En qué se diferencian",
    ),
    "• Этого нет в вашей базе. С RAG честно отказался, а Без RAG выдумал правдоподобный ответ. Ровно ради этого и нужен RAG." to Tr(
        "• This is not in your base. With RAG it honestly declined, while Without RAG it made up a plausible answer. This is exactly what RAG is for.",
        "• Esto no está en su base. Con RAG se negó con honestidad, y Sin RAG inventó una respuesta verosímil. Justo para eso sirve RAG.",
    ),
    "• С RAG опирается на {0} фрагмент(ов) вашей базы (выше). Без RAG — 0 источников, ответ из общей памяти модели." to Tr(
        "• With RAG it relies on {0} fragment(s) of your base (above). Without RAG — 0 sources, the answer comes from the model's general memory.",
        "• Con RAG se apoya en {0} fragmento(s) de su base (arriba). Sin RAG: 0 fuentes, la respuesta sale de la memoria general del modelo.",
    ),
    "• Если ответа в базе нет — С RAG честно откажет, а Без RAG может выдумать. Проверьте кнопкой «Пример: вопрос не из базы»." to Tr(
        "• If the base has no answer, With RAG declines honestly, while Without RAG may make one up. Try the “Example: a question outside the base” button.",
        "• Si la base no tiene respuesta, Con RAG se niega con honestidad y Sin RAG puede inventar. Pruébelo con el botón «Ejemplo: pregunta que no está en la base».",
    ),
    "Шаг 3 · Проверить на 10 контрольных вопросах" to Tr(
        "Step 3 · Check on 10 control questions",
        "Paso 3 · Comprobar con 10 preguntas de control",
    ),
    "А. Насколько хорошо работает ПОИСК (без участия LLM). Прогоняем 10 вопросов и смотрим, находит ли поиск ПРАВИЛЬНЫЙ документ, чтобы по нему ответить. Сравниваем старый поиск (День 22) и новый (День 23: умная нарезка + реранк + порог). Чем лучше поиск — тем реже промахи и меньше мусора на вопросах, которых в базе нет." to Tr(
        "A. How well SEARCH works (no LLM involved). We run 10 questions and see whether search finds the RIGHT document to answer from. We compare the old search (Day 22) with the new one (Day 23: smart chunking + rerank + threshold). The better the search, the fewer misses and the less junk on questions the base cannot answer.",
        "A. Qué tal funciona la BÚSQUEDA (sin LLM). Ejecutamos 10 preguntas y vemos si la búsqueda encuentra el documento CORRECTO para responder. Comparamos la búsqueda antigua (Día 22) con la nueva (Día 23: troceado inteligente + rerank + umbral). Cuanto mejor es la búsqueda, menos fallos y menos ruido en las preguntas que la base no puede responder.",
    ),
    "Сравнить поиск (без/с фильтром)" to Tr(
        "Compare search (without/with filter)",
        "Comparar búsqueda (sin/con filtro)",
    ),
    "Б. Качество ОТВЕТОВ в обоих режимах (нужен LLM): с RAG — ответ со ссылкой + отказ на ловушке; без RAG — без ссылок, на ловушке выдумка." to Tr(
        "B. ANSWER quality in both modes (needs an LLM): with RAG — an answer with a reference plus a refusal on the trap; without RAG — no references, a made-up answer on the trap.",
        "B. Calidad de las RESPUESTAS en ambos modos (requiere LLM): con RAG, respuesta con referencia y negativa ante la trampa; sin RAG, sin referencias y una invención ante la trampa.",
    ),
    "Прогнать ответы (10 вопросов)" to Tr(
        "Run answers (10 questions)",
        "Ejecutar respuestas (10 preguntas)",
    ),
    "День 24 · Цитаты, источники и «не знаю»" to Tr(
        "Day 24 · Citations, sources and “I don't know”",
        "Día 24 · Citas, fuentes y «no lo sé»",
    ),
    "Каждый ответ С RAG обязан нести источники (файл › раздел · chunk_id) и дословные цитаты из базы. Если релевантность ниже порога — ассистент отвечает «не знаю» и просит уточнить (не выдумывает). Прогон проверяет по 10 вопросам: есть ли источники, есть ли цитаты и совпадает ли смысл ответа с цитатами (отдельная модель-судья, метрика Faithfulness)." to Tr(
        "Every answer With RAG must carry sources (file › section · chunk_id) and verbatim quotes from the base. If relevance is below the threshold, the assistant answers “I don't know” and asks to clarify (it does not make things up). The run checks 10 questions: are there sources, are there quotes, and does the meaning of the answer match the quotes (a separate judge model, the Faithfulness metric).",
        "Toda respuesta Con RAG debe llevar fuentes (archivo › sección · chunk_id) y citas literales de la base. Si la relevancia queda por debajo del umbral, el asistente responde «no lo sé» y pide precisar (no inventa). La ejecución comprueba 10 preguntas: si hay fuentes, si hay citas y si el sentido de la respuesta coincide con las citas (un modelo juez aparte, métrica Faithfulness).",
    ),
    "Проверить цитаты и источники (10 вопросов)" to Tr(
        "Check citations and sources (10 questions)",
        "Comprobar citas y fuentes (10 preguntas)",
    ),
    "День 28 · RAG локально vs облако" to Tr(
        "Day 28 · RAG local vs cloud",
        "Día 28 · RAG local vs nube",
    ),
    "Один и тот же ЛОКАЛЬНЫЙ retrieval (эмбеддер nomic-embed-text) → ответ генерируют две модели: локальная (Ollama) и облачная. Локальная колонка — RAG полностью без облака. Сравните качество, скорость (задержку) и стабильность." to Tr(
        "The same LOCAL retrieval (embedder nomic-embed-text) → the answer is generated by two models: a local one (Ollama) and a cloud one. The local column is RAG entirely without the cloud. Compare quality, speed (latency) and stability.",
        "La misma recuperación LOCAL (embedder nomic-embed-text) → la respuesta la generan dos modelos: uno local (Ollama) y otro en la nube. La columna local es RAG totalmente sin nube. Compare calidad, velocidad (latencia) y estabilidad.",
    ),
    "Локальная модель:" to Tr(
        "Local model:",
        "Modelo local:",
    ),
    "Ответить: локаль vs облако" to Tr(
        "Answer: local vs cloud",
        "Responder: local vs nube",
    ),
    "локальная" to Tr(
        "local",
        "local",
    ),
    "облачная" to Tr(
        "cloud",
        "nube",
    ),
    "Оценка" to Tr(
        "Assessment",
        "Valoración",
    ),
    "• Скорость: локальная {0} мс · облачная {1} мс → быстрее {2}." to Tr(
        "• Speed: local {0} ms · cloud {1} ms → faster: {2}.",
        "• Velocidad: local {0} ms · nube {1} ms → más rápida: {2}.",
    ),
    "• Контекст идентичен (общий локальный retrieval) — различается только генератор ответа." to Tr(
        "• The context is identical (shared local retrieval) — only the answer generator differs.",
        "• El contexto es idéntico (recuperación local compartida): solo cambia el generador de la respuesta.",
    ),
    "• Качество/стабильность оцените глазами: оба ответа опираются на одни источники ниже; локаль пиньована на русский." to Tr(
        "• Judge quality/stability by eye: both answers rely on the same sources below; the local model is pinned to Russian.",
        "• Valore a ojo la calidad y la estabilidad: ambas respuestas se apoyan en las mismas fuentes de abajo; el modelo local está fijado al ruso.",
    ),
    " · {0} мс · {1} ток." to Tr(
        " · {0} ms · {1} tok.",
        " · {0} ms · {1} tok.",
    ),
    "недоступно" to Tr(
        "unavailable",
        "no disponible",
    ),
    "Ошибка: {0}" to Tr(
        "Error: {0}",
        "Error: {0}",
    ),
    "🚫 режим «не знаю» — контекст слабее порога" to Tr(
        "🚫 “I don't know” mode — the context is below the threshold",
        "🚫 modo «no lo sé»: el contexto está por debajo del umbral",
    ),
    "Выкл" to Tr(
        "Off",
        "Desactivado",
    ),
    "Эвристика" to Tr(
        "Heuristic",
        "Heurística",
    ),
    "Улучшенный поиск (День 23)" to Tr(
        "Improved search (Day 23)",
        "Búsqueda mejorada (Día 23)",
    ),
    "Стратегия:" to Tr(
        "Strategy:",
        "Estrategia:",
    ),
    "Реранк:" to Tr(
        "Rerank:",
        "Rerank:",
    ),
    "переписать вопрос в поисковый запрос перед эмбеддингом" to Tr(
        "rewrite the question into a search query before embedding",
        "reescribir la pregunta como consulta de búsqueda antes del embedding",
    ),
    "Порог: %.2f" to Tr(
        "Threshold: %.2f",
        "Umbral: %.2f",
    ),
    "включён — задайте вопрос и запустите поиск, чтобы увидеть результат" to Tr(
        "on — ask a question and run the search to see the result",
        "activado: haga una pregunta y lance la búsqueda para ver el resultado",
    ),
    "✏ переписал: «{0}» → «{1}»" to Tr(
        "✏ rewrote: “{0}” → “{1}”",
        "✏ reescribió: «{0}» → «{1}»",
    ),
    "✔ вернул то же (вопрос уже краткий — переписывать нечего)" to Tr(
        "✔ returned the same (the question is already short — nothing to rewrite)",
        "✔ devolvió lo mismo (la pregunta ya es breve: no hay nada que reescribir)",
    ),
    "⚠ вызов не удался (сеть/лимит) — искали по исходному вопросу" to Tr(
        "⚠ the call failed (network/limit) — searched with the original question",
        "⚠ la llamada falló (red/límite): se buscó con la pregunta original",
    ),
    "Второй этап поиска (реранк + фильтр)" to Tr(
        "Second search stage (rerank + filter)",
        "Segunda etapa de búsqueda (rerank + filtro)",
    ),
    "Query rewrite включён, но запрос не изменился (вопрос уже краткий)." to Tr(
        "Query rewrite is on, but the query did not change (the question is already short).",
        "Query rewrite está activado, pero la consulta no cambió (la pregunta ya es breve).",
    ),
    "Query rewrite не сработал (сеть/лимит) — искали по исходному вопросу." to Tr(
        "Query rewrite did not work (network/limit) — searched with the original question.",
        "Query rewrite no funcionó (red/límite): se buscó con la pregunta original.",
    ),
    "Пул: {0} → после порога: {1} (отсёк {2}) → в ответ: {3}" to Tr(
        "Pool: {0} → after threshold: {1} (cut {2}) → into the answer: {3}",
        "Conjunto: {0} → tras el umbral: {1} (descartó {2}) → a la respuesta: {3}",
    ),
    "top-K ДО (сырой cosine):" to Tr(
        "top-K BEFORE (raw cosine):",
        "top-K ANTES (coseno bruto):",
    ),
    "top-K ПОСЛЕ (реранк+фильтр):" to Tr(
        "top-K AFTER (rerank+filter):",
        "top-K DESPUÉS (rerank+filtro):",
    ),
    "  — пусто: нерелевантно → честный отказ" to Tr(
        "  — empty: not relevant → honest refusal",
        "  — vacío: no relevante → negativa honesta",
    ),
    "Итог: старый поиск → новый поиск" to Tr(
        "Result: old search → new search",
        "Resultado: búsqueda antigua → búsqueda nueva",
    ),
    "Нашли ПРАВИЛЬНЫЙ документ: было {0} из {1} → стало {2} из {1}" to Tr(
        "Found the RIGHT document: was {0} of {1} → now {2} of {1}",
        "Documento CORRECTO encontrado: antes {0} de {1} → ahora {2} de {1}",
    ),
    " (починено вопросов: {0})." to Tr(
        " (questions fixed: {0}).",
        " (preguntas corregidas: {0}).",
    ),
    "Вопрос-ловушка (ответа в базе нет): старый поиск притащил {0} лишних кусок(ов) — по ним модель могла бы выдумать; новый — {1}" to Tr(
        "Trap question (the base has no answer): the old search dragged in {0} extra chunk(s) — the model could have made something up from them; the new one — {1}",
        "Pregunta trampa (la base no tiene respuesta): la búsqueda antigua trajo {0} fragmento(s) de más, con los que el modelo podría haber inventado; la nueva, {1}",
    ),
    " (ничего → агент честно откажется)." to Tr(
        " (nothing → the agent will decline honestly).",
        " (nada → el agente se negará con honestidad).",
    ),
    "В базе ответа нет. Было: нашёл {0} лишних кусок(ов) → стало: {1}" to Tr(
        "The base has no answer. Before: found {0} extra chunk(s) → now: {1}",
        "La base no tiene respuesta. Antes: encontró {0} fragmento(s) de más → ahora: {1}",
    ),
    " (ничего → отказ)" to Tr(
        " (nothing → refusal)",
        " (nada → negativa)",
    ),
    "починено: раньше не находили → теперь находим" to Tr(
        "fixed: missed before → found now",
        "corregido: antes no se encontraba → ahora sí",
    ),
    "нашли (было и осталось верно)" to Tr(
        "found (correct before and now)",
        "encontrado (correcto antes y ahora)",
    ),
    "не нашли" to Tr(
        "not found",
        "no encontrado",
    ),
    "Нужен: {0} · было {1} → стало {2} — {3}" to Tr(
        "Needed: {0} · was {1} → now {2} — {3}",
        "Hace falta: {0} · antes {1} → ahora {2} — {3}",
    ),
    "🚫 режим «не знаю» — контекст слабее порога, ответ не выдумывается" to Tr(
        "🚫 “I don't know” mode — the context is below the threshold, no answer is made up",
        "🚫 modo «no lo sé»: el contexto está por debajo del umbral y no se inventa la respuesta",
    ),
    "{0} ток." to Tr(
        "{0} tok.",
        "{0} tok.",
    ),
    "контекст {0} симв." to Tr(
        "context {0} chars",
        "contexto {0} car.",
    ),
    "без контекста базы" to Tr(
        "no base context",
        "sin contexto de la base",
    ),
    "Источники (файл › раздел · chunk_id):" to Tr(
        "Sources (file › section · chunk_id):",
        "Fuentes (archivo › sección · chunk_id):",
    ),
    "Цитаты (дословно из источников):" to Tr(
        "Quotes (verbatim from the sources):",
        "Citas (literales de las fuentes):",
    ),
)

private val APP_3: Catalog get() = mapOf(
    "Поиск всё равно вернул ближайшие фрагменты, но ни один не отвечает на вопрос — поэтому С RAG честно сказал «нет данных». (Векторный поиск всегда отдаёт k ближайших; отсечь нерелевантное помогает порог близости и reranking — День 23.)" to Tr(
        "The search still returned the nearest fragments, but none of them answers the question — so With RAG honestly said “no data”. (Vector search always returns the k nearest; a similarity threshold and reranking help cut what is irrelevant — Day 23.)",
        "La búsqueda devolvió igualmente los fragmentos más cercanos, pero ninguno responde a la pregunta; por eso Con RAG dijo con honestidad «no hay datos». (La búsqueda vectorial siempre devuelve los k más cercanos; el umbral de similitud y el reranking ayudan a descartar lo irrelevante — Día 23.)",
    ),
    "На чём основан ответ С RAG (эти выдержки из вашей базы дописаны в запрос):" to Tr(
        "What the With RAG answer is based on (these excerpts from your base were added to the request):",
        "En qué se basa la respuesta Con RAG (estos extractos de su base se añadieron a la consulta):",
    ),
    "Итог (по {0} содержательным вопросам)" to Tr(
        "Result (over {0} substantive questions)",
        "Resultado (sobre {0} preguntas de contenido)",
    ),
    "• источники есть: {0} из {1}" to Tr(
        "• sources present: {0} of {1}",
        "• con fuentes: {0} de {1}",
    ),
    "• цитаты есть: {0} из {1}" to Tr(
        "• quotes present: {0} of {1}",
        "• con citas: {0} de {1}",
    ),
    "• смысл ответа опирается на источники (Faithfulness): {0} из {1}" to Tr(
        "• the meaning of the answer relies on the sources (Faithfulness): {0} of {1}",
        "• el sentido de la respuesta se apoya en las fuentes (Faithfulness): {0} de {1}",
    ),
    "• вопрос-ловушка (в базе нет ответа): " to Tr(
        "• trap question (no answer in the base): ",
        "• pregunta trampa (sin respuesta en la base): ",
    ),
    "ответил «не знаю» ✓" to Tr(
        "answered “I don't know” ✓",
        "respondió «no lo sé» ✓",
    ),
    "НЕ воздержался ✗" to Tr(
        "did NOT abstain ✗",
        "NO se abstuvo ✗",
    ),
    "ловушка → " to Tr(
        "trap → ",
        "trampa → ",
    ),
    "«не знаю» ✓" to Tr(
        "“I don't know” ✓",
        "«no lo sé» ✓",
    ),
    "ответил ✗ (должен был воздержаться)" to Tr(
        "answered ✗ (should have abstained)",
        "respondió ✗ (debía abstenerse)",
    ),
    "источники {0} · цитаты {1} · смысл {2}" to Tr(
        "sources {0} · quotes {1} · meaning {2}",
        "fuentes {0} · citas {1} · sentido {2}",
    ),
    " · «не знаю» (контекст слабый)" to Tr(
        " · “I don't know” (weak context)",
        " · «no lo sé» (contexto débil)",
    ),
    "Ответ:" to Tr(
        "Answer:",
        "Respuesta:",
    ),
    "Цитаты (дословно):" to Tr(
        "Quotes (verbatim):",
        "Citas (literales):",
    ),
    "Итог сравнения" to Tr(
        "Comparison result",
        "Resultado de la comparación",
    ),
    "• С RAG: {0} из {1} ответов со ссылками, из них {2} по нужному источнику." to Tr(
        "• With RAG: {0} of {1} answers with references, {2} of them from the right source.",
        "• Con RAG: {0} de {1} respuestas con referencias, {2} de ellas de la fuente correcta.",
    ),
    "  На ловушке: {0}." to Tr(
        "  On the trap: {0}.",
        "  En la trampa: {0}.",
    ),
    "честно отказался" to Tr(
        "declined honestly",
        "se negó con honestidad",
    ),
    "ответил — проверьте" to Tr(
        "answered — please check",
        "respondió: compruébelo",
    ),
    "• Без RAG: 0 ответов со ссылками." to Tr(
        "• Without RAG: 0 answers with references.",
        "• Sin RAG: 0 respuestas con referencias.",
    ),
    "отказался" to Tr(
        "declined",
        "se negó",
    ),
    "выдумал ответ" to Tr(
        "made up an answer",
        "inventó una respuesta",
    ),
    "✓ честный отказ" to Tr(
        "✓ honest refusal",
        "✓ negativa honesta",
    ),
    "⚠ ответил (данных нет)" to Tr(
        "⚠ answered (no data)",
        "⚠ respondió (sin datos)",
    ),
    "✓ по нужному источнику" to Tr(
        "✓ from the right source",
        "✓ de la fuente correcta",
    ),
    "⚠ со ссылкой, но не на нужный документ" to Tr(
        "⚠ with a reference, but not to the right document",
        "⚠ con referencia, pero no al documento correcto",
    ),
    "✗ без источника" to Tr(
        "✗ no source",
        "✗ sin fuente",
    ),
    "выдумал" to Tr(
        "made it up",
        "inventó",
    ),
    "без ссылок" to Tr(
        "no references",
        "sin referencias",
    ),
    "С RAG: {0}   ·   Без RAG: {1}" to Tr(
        "With RAG: {0}   ·   Without RAG: {1}",
        "Con RAG: {0}   ·   Sin RAG: {1}",
    ),
    "С RAG — {0}" to Tr(
        "With RAG — {0}",
        "Con RAG — {0}",
    ),
    "Без RAG — {0}" to Tr(
        "Without RAG — {0}",
        "Sin RAG — {0}",
    ),
    "чанков" to Tr(
        "chunks",
        "fragmentos",
    ),
    "ср. символов" to Tr(
        "avg. chars",
        "car. medios",
    ),
    "ср. токенов" to Tr(
        "avg. tokens",
        "tokens medios",
    ),
    "разделов" to Tr(
        "sections",
        "secciones",
    ),
    "время, мс" to Tr(
        "time, ms",
        "tiempo, ms",
    ),
    "★ contextual — боевая стратегия (День 23): границы по разделам + размер/overlap + хлебные крошки «документ › раздел» в тексте чанка (эмбеддится с темой). Она — по умолчанию для ответов; fixed/structural остались для сравнения." to Tr(
        "★ contextual — the production strategy (Day 23): boundaries by section + size/overlap + “document › section” breadcrumbs inside the chunk text (embedded together with the topic). It is the default for answers; fixed/structural are kept for comparison.",
        "★ contextual: la estrategia de producción (Día 23): límites por sección + tamaño/solapamiento + migas «documento › sección» dentro del texto del fragmento (se incrusta junto con el tema). Es la predeterminada para las respuestas; fixed/structural se conservan para comparar.",
    ),
    "установлен" to Tr(
        "installed",
        "instalado",
    ),
    "{0} · токены: {1}" to Tr(
        "{0} · tokens: {1}",
        "{0} · tokens: {1}",
    ),
    "Источники инструментов агента. MCP грузит схемы тулзов в КАЖДЫЙ запрос; Skill + CLI — локально, по требованию (дешевле по токенам)." to Tr(
        "Sources of the agent's tools. MCP loads the tool schemas into EVERY request; Skill + CLI works locally, on demand (cheaper in tokens).",
        "Orígenes de las herramientas del agente. MCP carga los esquemas de las herramientas en CADA consulta; Skill + CLI funciona en local, a demanda (más barato en tokens).",
    ),
    "удалённый сервер: актуальные требования, поиск, дайджест" to Tr(
        "remote server: current requirements, search, digest",
        "servidor remoto: requisitos vigentes, búsqueda, boletín",
    ),
    "MCP — server-everything (стороннее)" to Tr(
        "MCP — server-everything (third-party)",
        "MCP — server-everything (de terceros)",
    ),
    "локальный npx-сервер по stdio: echo, add… (второй MCP через маршрутизатор)" to Tr(
        "local npx server over stdio: echo, add… (a second MCP through the router)",
        "servidor npx local por stdio: echo, add… (un segundo MCP a través del enrutador)",
    ),
    "RAG в агенте" to Tr(
        "RAG in the agent",
        "RAG en el agente",
    ),
    "внутренняя база знаний (50 док.): выдержки + источники в ответах агента" to Tr(
        "internal knowledge base (50 docs): excerpts + sources in the agent's answers",
        "base de conocimiento interna (50 doc.): extractos + fuentes en las respuestas del agente",
    ),
    "Skill — документы" to Tr(
        "Skill — documents",
        "Skill — documentos",
    ),
    "локально: visa-cli docs (проверка приложенных файлов)" to Tr(
        "local: visa-cli docs (checks the attached files)",
        "local: visa-cli docs (revisa los archivos adjuntos)",
    ),
    "Skill — автоулучшение промтов" to Tr(
        "Skill — prompt auto-tuning",
        "Skill — mejora automática de prompts",
    ),
    "локально: анализ диалогов и точечные предложения" to Tr(
        "local: analysis of the chats and targeted suggestions",
        "local: análisis de las conversaciones y sugerencias puntuales",
    ),
    "Skill — рефакторинг архитектуры" to Tr(
        "Skill — architecture refactoring",
        "Skill — refactorización de arquitectura",
    ),
    "Claude Code · SOLID/DRY/KISS: детект платформы, Mikado-цепочки, рой агентов (.claude/skills/refactor-architecture)" to Tr(
        "Claude Code · SOLID/DRY/KISS: platform detection, Mikado chains, agent swarm (.claude/skills/refactor-architecture)",
        "Claude Code · SOLID/DRY/KISS: detección de plataforma, cadenas Mikado, enjambre de agentes (.claude/skills/refactor-architecture)",
    ),
    "Установлено скиллов: 3 — документы · автоулучшение промтов · рефакторинг архитектуры" to Tr(
        "Skills installed: 3 — documents · prompt auto-tuning · architecture refactoring",
        "Skills instalados: 3 — documentos · mejora automática de prompts · refactorización de arquitectura",
    ),
    "Сравнить на одном вопросе:" to Tr(
        "Compare on one question:",
        "Comparar con una misma pregunta:",
    ),
    "Вопрос агенту" to Tr(
        "Question for the agent",
        "Pregunta para el agente",
    ),
    "Через MCP" to Tr(
        "Via MCP",
        "Vía MCP",
    ),
    "Через Skill" to Tr(
        "Via Skill",
        "Vía Skill",
    ),
    "идёт через {0}…" to Tr(
        "running via {0}…",
        "en curso vía {0}…",
    ),
    "Δ prompt-токенов: MCP {0} vs Skill {1} — MCP дороже в {2}" to Tr(
        "Δ prompt tokens: MCP {0} vs Skill {1} — MCP costs {2} more",
        "Δ tokens de prompt: MCP {0} vs Skill {1} — MCP cuesta {2} más",
    ),
    "Автоулучшение промтов" to Tr(
        "Prompt auto-tuning",
        "Mejora automática de prompts",
    ),
    "Проанализировать" to Tr(
        "Analyze",
        "Analizar",
    ),
    "Добавить: {0}" to Tr(
        "Add: {0}",
        "Añadir: {0}",
    ),
    "Почему: {0}" to Tr(
        "Why: {0}",
        "Por qué: {0}",
    ),
    "Применить" to Tr(
        "Apply",
        "Aplicar",
    ),
    "Отклонить" to Tr(
        "Dismiss",
        "Descartar",
    ),
    "Активная персонализация ({0}):" to Tr(
        "Active personalization ({0}):",
        "Personalización activa ({0}):",
    ),
    "Сбросить персонализацию" to Tr(
        "Reset personalization",
        "Restablecer la personalización",
    ),
    "Подключаюсь к MCP-серверу…" to Tr(
        "Connecting to the MCP server…",
        "Conectando con el servidor MCP…",
    ),
)

private val APP_4: Catalog get() = mapOf(
    "Подключено MCP-серверов: {0}" to Tr(
        "MCP servers connected: {0}",
        "Servidores MCP conectados: {0}",
    ),
    "• {0} — тулзов: {1}" to Tr(
        "• {0} — tools: {1}",
        "• {0} — herramientas: {1}",
    ),
    "visa-info ({0}) не ответил — нет сети/DNS до VPS. Локальные серверы работают." to Tr(
        "visa-info ({0}) did not respond — no network/DNS to the VPS. The local servers work.",
        "visa-info ({0}) no respondió: no hay red/DNS hasta el VPS. Los servidores locales funcionan.",
    ),
    "Удалённый MCP-сервер · развёрнут, работает 24/7" to Tr(
        "Remote MCP server · deployed, running 24/7",
        "Servidor MCP remoto · desplegado, en marcha 24/7",
    ),
    "Локальный MCP-сервер (подпроцесс)" to Tr(
        "Local MCP server (subprocess)",
        "Servidor MCP local (subproceso)",
    ),
    "Инструменты ниже получены С СЕРВЕРА: {0}" to Tr(
        "The tools below were received FROM THE SERVER: {0}",
        "Las herramientas de abajo se recibieron DEL SERVIDOR: {0}",
    ),
    "Проверить связь" to Tr(
        "Check connection",
        "Comprobar conexión",
    ),
    "Тест-прогон tools (echo, get-sum)" to Tr(
        "Test run of tools (echo, get-sum)",
        "Prueba de herramientas (echo, get-sum)",
    ),
    "get_visa_requirements — умная визовая сводка (источник + дата, агент внутри MCP):" to Tr(
        "get_visa_requirements — a smart visa summary (source + date, an agent inside MCP):",
        "get_visa_requirements: resumen inteligente de visado (fuente + fecha, un agente dentro de MCP):",
    ),
    "Страна назначения" to Tr(
        "Destination country",
        "País de destino",
    ),
    "напр. Испания" to Tr(
        "e.g. Spain",
        "p. ej. España",
    ),
    "Гражданство" to Tr(
        "Citizenship",
        "Nacionalidad",
    ),
    "Узнать" to Tr(
        "Look up",
        "Consultar",
    ),
    "Собираю визовую сводку…" to Tr(
        "Building the visa summary…",
        "Preparando el resumen de visado…",
    ),
    "↓ ответ получен С СЕРВЕРА (живой запрос):" to Tr(
        "↓ the answer came FROM THE SERVER (live request):",
        "↓ la respuesta llegó DEL SERVIDOR (consulta en vivo):",
    ),
    "День 19 — пайплайн (композиция): visa_search → visa_summarize → save_report" to Tr(
        "Day 19 — pipeline (composition): visa_search → visa_summarize → save_report",
        "Día 19 — pipeline (composición): visa_search → visa_summarize → save_report",
    ),
    "Цепочка автоматически: вывод каждого тула идёт на вход следующему." to Tr(
        "An automatic chain: the output of each tool is fed to the next.",
        "Cadena automática: la salida de cada herramienta alimenta a la siguiente.",
    ),
    "Запрос для пайплайна" to Tr(
        "Pipeline query",
        "Consulta para el pipeline",
    ),
    "Запустить (по коду)" to Tr(
        "Run (by code)",
        "Ejecutar (por código)",
    ),
    "Запустить (агент)" to Tr(
        "Run (agent)",
        "Ejecutar (agente)",
    ),
    "режим: {0}" to Tr(
        "mode: {0}",
        "modo: {0}",
    ),
    "Свернуть" to Tr(
        "Collapse",
        "Contraer",
    ),
    "Развернуть весь ответ" to Tr(
        "Expand the full answer",
        "Mostrar la respuesta completa",
    ),
    "Память: {0}" to Tr(
        "Memory: {0}",
        "Memoria: {0}",
    ),
    "промпт {0} · ответ {1} · всего {2}" to Tr(
        "prompt {0} · answer {1} · total {2}",
        "prompt {0} · respuesta {1} · total {2}",
    ),
    "ПАКЕТ ДОКУМЕНТОВ" to Tr(
        "DOCUMENT SET",
        "EXPEDIENTE",
    ),
)
