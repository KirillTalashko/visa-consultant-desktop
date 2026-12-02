package com.example.adventdesktop.domain

import com.example.adventdesktop.domain.rag.RagAnswerer

/**
 * Переводы строк, которые рождаются в ДОМЕНЕ и видны пользователю: готовые реплики оркестратора, следы
 * инструментов, названия этапов, режимов памяти и опций профиля. Ключ — русский исходник.
 *
 * Тексты ПРОМПТОВ сюда не входят: инструкции модели остаются на русском, языком ответа управляет
 * [AppLanguage.replyDirective]. UI-строки живут в каталогах слоя `:app`.
 */
val DOMAIN_STRINGS: Catalog = mapOf(
    // --- этапы задачи (TaskState) ---
    "Уточнение" to Tr("Intake", "Aclaración"),
    "Планирование" to Tr("Planning", "Planificación"),
    "Выполнение" to Tr("Execution", "Ejecución"),
    "Проверка" to Tr("Review", "Revisión"),
    "Готово" to Tr("Done", "Listo"),
    "уточняет" to Tr("clarifying", "aclarando"),
    "планирует" to Tr("planning", "planificando"),
    "исполняет" to Tr("working", "ejecutando"),
    "проверяет" to Tr("reviewing", "revisando"),
    "готово" to Tr("done", "listo"),

    // --- ожидаемое действие (TaskContext.expectedAction) ---
    "Задача завершена" to Tr("Task completed", "Tarea completada"),
    "Ответьте на уточняющие вопросы" to Tr("Answer the clarifying questions", "Responda a las preguntas aclaratorias"),
    "Выберите подход к решению" to Tr("Choose an approach", "Elija un enfoque"),
    "Приложите документ: {0}" to Tr("Attach the document: {0}", "Adjunte el documento: {0}"),
    "Собрать вводные по задаче" to Tr("Gather the task details", "Reunir los datos del caso"),
    "Предложить варианты плана" to Tr("Suggest plan options", "Proponer opciones de plan"),
    "Выполнить шаг {0} из {1}: {2}" to Tr("Complete step {0} of {1}: {2}", "Completar el paso {0} de {1}: {2}"),
    "Выполнить шаги плана" to Tr("Complete the plan steps", "Completar los pasos del plan"),
    "Проверить результат на соответствие задаче" to
        Tr("Check the result against the task", "Comprobar que el resultado responde a la tarea"),

    // --- готовые реплики оркестратора ---
    "Вы переключаетесь на «{0}»? Это новый кейс — ответьте «да», и я начну заново (текущий план сбросится), или «нет», чтобы продолжить текущий." to Tr(
        "Are you switching to “{0}”? That is a new case — reply “yes” and I will start over (the current plan will be reset), or “no” to continue with the current one.",
        "¿Quiere cambiar a «{0}»? Es un caso nuevo: responda «sí» y empezaré de cero (el plan actual se reiniciará), o «no» para continuar con el actual.",
    ),
    "Хорошо, продолжаем текущий кейс." to Tr("All right, we continue with the current case.", "De acuerdo, seguimos con el caso actual."),
    "Виза: {0}" to Tr("Visa: {0}", "Visado: {0}"),
    "Понял, начинаем новый кейс по направлению «{0}». Подскажите цель поездки и ориентир по датам — и я подберу требования." to Tr(
        "Got it, starting a new case for “{0}”. Tell me the purpose of the trip and your approximate dates, and I will pull up the requirements.",
        "Entendido, empezamos un caso nuevo para «{0}». Indíqueme el motivo del viaje y las fechas aproximadas, y buscaré los requisitos.",
    ),
    "Цель поездки и ориентир по датам?" to Tr("Purpose of the trip and approximate dates?", "¿Motivo del viaje y fechas aproximadas?"),
    "Уточните, пожалуйста: начинаем новый кейс по «{0}»? Ответьте «да» или «нет»." to Tr(
        "Please confirm: shall we start a new case for “{0}”? Reply “yes” or “no”.",
        "Confirme, por favor: ¿empezamos un caso nuevo para «{0}»? Responda «sí» o «no».",
    ),
    "План готов — {0} {1}:" to Tr("The plan is ready — {0} {1}:", "El plan está listo: {0} {1}:"),
    "шаг" to Tr("step", "paso"),
    "шага" to Tr("steps", "pasos"),
    "шагов" to Tr("steps", "pasos"),
    "Начнём по шагам — подтверждайте каждый." to Tr("Let's go step by step — confirm each one.", "Vamos paso a paso: confirme cada uno."),
    "Шаг {0}: {1}" to Tr("Step {0}: {1}", "Paso {0}: {1}"),
    "шаг не завершён результатом — повторите" to Tr("the step produced no result — please retry", "el paso no dio resultado; repítalo"),
    "Консилиум из {0} проверяющих: разногласий нет, проверка пройдена." to Tr(
        "Panel of {0} reviewers: no disagreements, the review is passed.",
        "Panel de {0} revisores: sin discrepancias, la revisión está superada.",
    ),
    "Консилиум из {0} проверяющих: {1} за доработку." to Tr(
        "Panel of {0} reviewers: {1} asked for revisions.",
        "Panel de {0} revisores: {1} piden correcciones.",
    ),
    "Хотите пройти пробное собеседование?" to Tr("Would you like to do a mock interview?", "¿Quiere hacer una entrevista de práctica?"),

    // --- следы вызванных инструментов ---
    "гражданство {0}" to Tr("citizenship {0}", "nacionalidad {0}"),
    "🔎 Сверяю актуальные визовые требования по официальным источникам…" to Tr(
        "🔎 Checking the current visa requirements against official sources…",
        "🔎 Compruebo los requisitos de visado vigentes en fuentes oficiales…",
    ),
    "🔎 Сверяю актуальные требования: {0}" to Tr("🔎 Checking the current requirements: {0}", "🔎 Compruebo los requisitos vigentes: {0}"),
    "📰 Смотрю свежий визовый дайджест…" to Tr("📰 Reading the latest visa digest…", "📰 Consulto el último boletín de visados…"),
    "📋 Проверяю страны в дайджесте…" to Tr("📋 Checking the countries in the digest…", "📋 Reviso los países del boletín…"),
    "➕ Добавляю страну в дайджест…" to Tr("➕ Adding the country to the digest…", "➕ Añado el país al boletín…"),
    "➕ Добавляю в дайджест: {0}" to Tr("➕ Adding to the digest: {0}", "➕ Añado al boletín: {0}"),
    "🔧 Обращаюсь к сервису данных…" to Tr("🔧 Querying the data service…", "🔧 Consulto el servicio de datos…"),

    // --- режимы памяти (MemoryMode: title / chip / hint) ---
    "Авто" to Tr("Auto", "Auto"),
    "авто" to Tr("auto", "auto"),
    "Только последние сообщения" to Tr("Recent messages only", "Solo los últimos mensajes"),
    "последние $WINDOW_N" to Tr("last $WINDOW_N", "últimos $WINDOW_N"),
    "Ключевые факты" to Tr("Key facts", "Hechos clave"),
    "факты" to Tr("facts", "hechos"),
    "Краткий пересказ" to Tr("Short summary", "Resumen breve"),
    "пересказ" to Tr("summary", "resumen"),
    "Вся история" to Tr("Full history", "Todo el historial"),
    "вся история" to Tr("full history", "todo el historial"),
    MemoryMode.Auto.hint to Tr(
        "As it is now: profile, task state and the latest messages. When the model's window fills up, the older " +
            "tail is folded automatically. The default mode.",
        "Como ahora: perfil, estado de la tarea y los últimos mensajes. Cuando la ventana del modelo se llena, " +
            "la parte antigua se resume automáticamente. Modo predeterminado.",
    ),
    MemoryMode.Window.hint to Tr(
        "Only the last $WINDOW_N messages go to the model; everything older is dropped (sliding window). " +
            "Cheap and fast, but early details of the conversation are lost.",
        "Al modelo solo llegan los últimos $WINDOW_N mensajes; lo anterior se descarta (ventana deslizante). " +
            "Barato y rápido, pero se pierden los detalles iniciales de la conversación.",
    ),
    MemoryMode.Facts.hint to Tr(
        "The older tail is compressed into lasting facts (goals, agreements, decisions) and sent as a separate " +
            "block. Details survive without the full history; compression occasionally costs an extra model call.",
        "La parte antigua se comprime en hechos estables (objetivos, acuerdos, decisiones) y va en un bloque " +
            "aparte. Los detalles se conservan sin el historial completo; la compresión cuesta a veces una " +
            "consulta extra al modelo.",
    ),
    MemoryMode.Summary.hint to Tr(
        "The older part of the conversation is folded into a short summary instead of the full history. " +
            "Saves tokens; compression occasionally costs an extra model call.",
        "La parte antigua de la conversación se convierte en un resumen breve en lugar del historial completo. " +
            "Ahorra tokens; la compresión cuesta a veces una consulta extra al modelo.",
    ),
    MemoryMode.Full.hint to Tr(
        "The whole conversation goes to the model. The most expensive in tokens; if the model's window " +
            "overflows, the oldest messages are still trimmed by a safeguard.",
        "Al modelo llega toda la conversación. Es lo más caro en tokens; si la ventana del modelo se desborda, " +
            "un mecanismo de seguridad recorta igualmente los mensajes más antiguos.",
    ),

    // --- опции профиля (ResponseLength / Tone / FormatPref: title) ---
    "Кратко" to Tr("Concise", "Breve"),
    "Сбалансированно" to Tr("Balanced", "Equilibrado"),
    "Подробно" to Tr("Detailed", "Detallado"),
    "Дружелюбный" to Tr("Friendly", "Cercano"),
    "Деловой" to Tr("Formal", "Formal"),
    "Чек-листы" to Tr("Checklists", "Listas de verificación"),
    "Пошагово" to Tr("Step by step", "Paso a paso"),
    "Без воды" to Tr("No fluff", "Sin rodeos"),
    "С примерами" to Tr("With examples", "Con ejemplos"),

    // --- роли для персонализации (TunableRole: displayName / about) ---
    "Интервьюер (приём)" to Tr("Interviewer (intake)", "Entrevistador (recepción)"),
    "Планировщик" to Tr("Planner", "Planificador"),
    "Исполнитель" to Tr("Executor", "Ejecutor"),
    "Валидатор" to Tr("Validator", "Validador"),
    "Ассистент" to Tr("Assistant", "Asistente"),
    "как собирает факты и что уточняет на старте" to
        Tr("how it gathers facts and what it asks at the start", "cómo reúne los datos y qué pregunta al inicio"),
    "как предлагает подходы и строит план" to
        Tr("how it suggests approaches and builds the plan", "cómo propone enfoques y elabora el plan"),
    "как выполняет шаги и что детализирует" to
        Tr("how it carries out the steps and what it details", "cómo ejecuta los pasos y qué detalla"),
    "как проверяет результат" to Tr("how it reviews the result", "cómo revisa el resultado"),
    "как отвечает на вопросы по текущей задаче" to
        Tr("how it answers questions about the current task", "cómo responde a las preguntas sobre la tarea actual"),

    // --- детерминированные ответы RAG и ассистента разработчика ---
    RagAnswerer.ABSTAIN_TEXT to Tr(
        "I don't know: the knowledge base has no sufficiently relevant information on this question. " +
            "Please clarify — name the country, the visa type or the specific step, and I will search more precisely.",
        "No lo sé: la base de conocimiento no tiene información suficientemente relevante sobre esta pregunta. " +
            "Precise, por favor, el país, el tipo de visado o el paso concreto, y buscaré con más exactitud.",
    ),
    DevAssistant.NOT_IN_DOCS to Tr(
        "I did not find this in the project documentation — I will not answer from general knowledge, to avoid making things up.\n" +
            "Try rephrasing the question, or ask about what is described in the README / `.claude/*.md` " +
            "(architecture, memory, context, MCP, RAG, invariants, conventions).",
        "No lo he encontrado en la documentación del proyecto; no responderé con conocimientos generales para no inventar.\n" +
            "Pruebe a reformular la pregunta o pregunte por lo que se describe en el README / `.claude/*.md` " +
            "(arquitectura, memoria, contexto, MCP, RAG, invariantes, convenciones).",
    ),

    // --- статусы чек-листа (канон → подпись в UI) ---
    "нужен" to Tr("needed", "necesario"),
    "загружен" to Tr("uploaded", "subido"),
    "проверен" to Tr("verified", "verificado"),

    // --- встроенные жёсткие правила (показываются в окне «Правила») ---
    "Предлагать только законные пути. Никогда не советовать поддельные документы, ложные сведения в анкете или обход закона." to Tr(
        "Suggest lawful routes only. Never advise forged documents, false statements in the application or ways around the law.",
        "Proponer solo vías legales. Nunca aconsejar documentos falsos, datos falsos en la solicitud ni formas de eludir la ley.",
    ),
    "Не давать юридических гарантий одобрения визы. Всегда отмечать риски и необходимость сверяться с официальными источниками." to Tr(
        "Give no legal guarantee that the visa will be approved. Always point out the risks and the need to check official sources.",
        "No dar garantías legales de que el visado será aprobado. Señalar siempre los riesgos y la necesidad de consultar fuentes oficiales.",
    ),
    "Оставаться в роли визового консультанта: не давать врачебных, налоговых или иных профессиональных советов вне визовой темы." to Tr(
        "Stay in the role of a visa consultant: give no medical, tax or other professional advice outside the visa topic.",
        "Mantenerse en el papel de asesor de visados: no dar consejos médicos, fiscales ni profesionales ajenos al tema de visados.",
    ),
)
