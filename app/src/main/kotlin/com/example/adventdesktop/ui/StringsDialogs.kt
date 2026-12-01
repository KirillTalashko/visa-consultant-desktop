package com.example.adventdesktop.ui

import com.example.adventdesktop.domain.Catalog
import com.example.adventdesktop.domain.Tr

/**
 * Строки окон, онбординга, профиля и панели задачи (`Dialogs.kt`, `Onboarding.kt`, `ProfileForm.kt`, `TaskPanel.kt`, `Main.kt`).
 *
 * Ключ — русская строка из `tr("…")`, значения — английский и испанский. Каталог порезан на части,
 * чтобы инициализатор не упирался в лимит размера метода JVM. Полноту сторожит `I18nCatalogTest`.
 */
internal val STRINGS_DIALOGS: Catalog by lazy { DIALOGS_1 + DIALOGS_2 }

private val DIALOGS_1: Catalog get() = mapOf(
    "Визовый специалист" to Tr(
        "Visa Specialist",
        "Especialista en visados",
    ),
    "Сохранить" to Tr(
        "Save",
        "Guardar",
    ),
    "Ключи хранятся локально в ~/.adventai/config.json (или берутся из переменных окружения)." to Tr(
        "Keys are stored locally in ~/.adventai/config.json (or taken from environment variables).",
        "Las claves se guardan en local, en ~/.adventai/config.json (o se toman de las variables de entorno).",
    ),
    "OpenRouter API-ключ" to Tr(
        "OpenRouter API key",
        "Clave API de OpenRouter",
    ),
    "DeepSeek API-ключ" to Tr(
        "DeepSeek API key",
        "Clave API de DeepSeek",
    ),
    "Модель по умолчанию" to Tr(
        "Default model",
        "Modelo predeterminado",
    ),
    "HTTP-прокси (необязательно)" to Tr(
        "HTTP proxy (optional)",
        "Proxy HTTP (opcional)",
    ),
    "Для сетей с локальным туннелем, где прямой выход/DNS закрыты. Пусто — прямое соединение." to Tr(
        "For networks with a local tunnel where direct access/DNS is blocked. Empty — direct connection.",
        "Para redes con túnel local donde la salida directa/DNS está bloqueada. Vacío: conexión directa.",
    ),
    "Тёмная тема" to Tr(
        "Dark theme",
        "Tema oscuro",
    ),
    "Тёмное оформление приложения." to Tr(
        "Dark appearance for the app.",
        "Apariencia oscura de la aplicación.",
    ),
    "Меньше анимаций" to Tr(
        "Reduce motion",
        "Menos animaciones",
    ),
    "Мгновенная прокрутка без плавных переходов." to Tr(
        "Instant scrolling without smooth transitions.",
        "Desplazamiento instantáneo, sin transiciones suaves.",
    ),
    "Режим разработчика" to Tr(
        "Developer mode",
        "Modo desarrollador",
    ),
    "Показывать инженерные витрины: инструменты MCP, коннекторы, RAG." to Tr(
        "Show the engineering showcases: MCP tools, connectors, RAG.",
        "Mostrar las vistas de ingeniería: herramientas MCP, conectores, RAG.",
    ),
    "Как ассистент должен с вами общаться — подмешивается в каждый запрос." to Tr(
        "How the assistant should talk to you — added to every request.",
        "Cómo debe hablarle el asistente: se añade a cada consulta.",
    ),
    "Очистить рабочую" to Tr(
        "Clear working",
        "Vaciar la de trabajo",
    ),
    "Очистить долговременную" to Tr(
        "Clear long-term",
        "Vaciar la de largo plazo",
    ),
    "Обновить" to Tr(
        "Refresh",
        "Actualizar",
    ),
    "Что агент помнит о вас и текущей задаче. Память пополняется автоматически по ходу диалога; здесь можно дополнить вручную." to Tr(
        "What the agent remembers about you and the current task. Memory is filled in automatically as the chat goes on; you can add to it here by hand.",
        "Lo que el agente recuerda de usted y de la tarea actual. La memoria se completa sola durante la conversación; aquí puede añadir datos a mano.",
    ),
    "Долговременная память" to Tr(
        "Long-term memory",
        "Memoria a largo plazo",
    ),
    "профиль и решения · сохраняется между сессиями" to Tr(
        "profile and decisions · kept between sessions",
        "perfil y decisiones · se conserva entre sesiones",
    ),
    "Добавить факт о пользователе…" to Tr(
        "Add a fact about the user…",
        "Añadir un dato sobre el usuario…",
    ),
    "Добавить" to Tr(
        "Add",
        "Añadir",
    ),
    "Решения" to Tr(
        "Decisions",
        "Decisiones",
    ),
    "Добавить решение / договорённость…" to Tr(
        "Add a decision / agreement…",
        "Añadir una decisión o acuerdo…",
    ),
    "Рабочая память" to Tr(
        "Working memory",
        "Memoria de trabajo",
    ),
    "цель и ограничения · текущий диалог" to Tr(
        "goal and constraints · current chat",
        "objetivo y restricciones · conversación actual",
    ),
    "Цель" to Tr(
        "Goal",
        "Objetivo",
    ),
    "Задать / изменить цель задачи…" to Tr(
        "Set / change the task goal…",
        "Definir o cambiar el objetivo de la tarea…",
    ),
    "Задать" to Tr(
        "Set",
        "Definir",
    ),
    "Ограничения" to Tr(
        "Constraints",
        "Restricciones",
    ),
    "Добавить ограничение…" to Tr(
        "Add a constraint…",
        "Añadir una restricción…",
    ),
    "Правила, которые ассистент не имеет права нарушать. Учитываются в каждом ответе; при конфликте ассистент отказывается и объясняет причину." to Tr(
        "Rules the assistant is not allowed to break. They apply to every answer; on a conflict the assistant declines and explains why.",
        "Reglas que el asistente no puede incumplir. Se aplican en cada respuesta; si hay conflicto, el asistente se niega y explica el motivo.",
    ),
    "Встроенные правила" to Tr(
        "Built-in rules",
        "Reglas integradas",
    ),
    "жёсткие · всегда активны" to Tr(
        "strict · always active",
        "estrictas · siempre activas",
    ),
    "Ваши правила" to Tr(
        "Your rules",
        "Sus reglas",
    ),
    "бизнес-правила, ограничения, договорённости" to Tr(
        "business rules, constraints, agreements",
        "reglas de negocio, restricciones, acuerdos",
    ),
    "Добавить правило…" to Tr(
        "Add a rule…",
        "Añadir una regla…",
    ),
    "Вкл" to Tr(
        "On",
        "Act.",
    ),
    "Пробное собеседование" to Tr(
        "Mock interview",
        "Entrevista de práctica",
    ),
    "Тренировка с «визовым офицером». Основная задача не двигается — после окончания вернётесь на свой шаг." to Tr(
        "Practice with a “visa officer”. The main task does not move — when you finish, you return to your step.",
        "Práctica con un «oficial de visados». La tarea principal no avanza: al terminar volverá a su paso.",
    ),
    "Вы" to Tr(
        "You",
        "Usted",
    ),
    "Визовый офицер" to Tr(
        "Visa officer",
        "Oficial de visados",
    ),
    "Ваш ответ офицеру…" to Tr(
        "Your answer to the officer…",
        "Su respuesta al oficial…",
    ),
    "Ответить" to Tr(
        "Reply",
        "Responder",
    ),
    "Завершить и оценить" to Tr(
        "Finish and evaluate",
        "Terminar y evaluar",
    ),
    "Вернуться к задаче" to Tr(
        "Back to the task",
        "Volver a la tarea",
    ),
    "пока пусто" to Tr(
        "empty so far",
        "vacío por ahora",
    ),
    "AdventAI · Визовый специалист" to Tr(
        "AdventAI · Visa Specialist",
        "AdventAI · Especialista en visados",
    ),
    "Добро пожаловать" to Tr(
        "Welcome",
        "Bienvenido",
    ),
    "Создайте профиль — визовый специалист подстроится под ваш стиль, формат ответов и ограничения. Профиль можно изменить в любой момент." to Tr(
        "Create a profile — the visa specialist will adapt to your style, answer format and constraints. You can change the profile at any time.",
        "Cree un perfil: el especialista en visados se adaptará a su estilo, al formato de las respuestas y a sus restricciones. Puede cambiar el perfil en cualquier momento.",
    ),
    "Создать профиль" to Tr(
        "Create profile",
        "Crear perfil",
    ),
    "С возвращением" to Tr(
        "Welcome back",
        "Bienvenido de nuevo",
    ),
    "Выберите аккаунт, чтобы продолжить, или создайте новый." to Tr(
        "Choose an account to continue, or create a new one.",
        "Elija una cuenta para continuar o cree una nueva.",
    ),
    "Создать новый профиль" to Tr(
        "Create a new profile",
        "Crear un perfil nuevo",
    ),
    "Имя" to Tr(
        "Name",
        "Nombre",
    ),
    "О себе" to Tr(
        "About you",
        "Sobre usted",
    ),
    "Например: гражданин РФ, еду впервые, турист" to Tr(
        "For example: US citizen, first trip, tourist",
        "Por ejemplo: ciudadano de México, primer viaje, turista",
    ),
    "Длина ответа" to Tr(
        "Answer length",
        "Longitud de la respuesta",
    ),
    "Тон" to Tr(
        "Tone",
        "Tono",
    ),
    "Формат ответа" to Tr(
        "Answer format",
        "Formato de la respuesta",
    ),
    "Ограничения и предпочтения" to Tr(
        "Constraints and preferences",
        "Restricciones y preferencias",
    ),
    "Например: только бесплатные источники, объясняй простыми словами" to Tr(
        "For example: free sources only, explain in plain words",
        "Por ejemplo: solo fuentes gratuitas, explicar con palabras sencillas",
    ),
    "думает" to Tr(
        "thinking",
        "pensando",
    ),
    "ждёт ответа" to Tr(
        "waiting for your answer",
        "espera su respuesta",
    ),
    "ждёт выбор" to Tr(
        "waiting for your choice",
        "espera su elección",
    ),
    "ждёт документ" to Tr(
        "waiting for a document",
        "espera un documento",
    ),
    "· {0} ток." to Tr(
        "· {0} tok.",
        "· {0} tok.",
    ),
    "Визовый специалист изучает пакет" to Tr(
        "The visa specialist is studying your documents",
        "El especialista en visados está revisando su expediente",
    ),
    "Почти готово. Осталось приложить документы ({0}):" to Tr(
        "Almost done. Documents still to attach ({0}):",
        "Casi listo. Faltan por adjuntar documentos ({0}):",
    ),
)

private val DIALOGS_2: Catalog get() = mapOf(
    "Приложить" to Tr(
        "Attach",
        "Adjuntar",
    ),
    "Сброс" to Tr(
        "Reset",
        "Reiniciar",
    ),
    "Начать выполнение" to Tr(
        "Start execution",
        "Empezar la ejecución",
    ),
    "Выполнить шаг {0}" to Tr(
        "Complete step {0}",
        "Completar el paso {0}",
    ),
    "Продолжить" to Tr(
        "Continue",
        "Continuar",
    ),
    "Дальше — шаг {0} из {1}: {2}" to Tr(
        "Next — step {0} of {1}: {2}",
        "Siguiente: paso {0} de {1}: {2}",
    ),
    "Позже приложите кнопкой «+»: {0}" to Tr(
        "Attach later with the “+” button: {0}",
        "Adjunte más tarde con el botón «+»: {0}",
    ),
    "Пройти" to Tr(
        "Start",
        "Empezar",
    ),
    "Не сейчас" to Tr(
        "Not now",
        "Ahora no",
    ),
    "Выберите подход (или впишите свой в поле ниже):" to Tr(
        "Choose an approach (or type your own in the field below):",
        "Elija un enfoque (o escriba el suyo en el campo de abajo):",
    ),
    "Нужен документ: {0}" to Tr(
        "Document needed: {0}",
        "Hace falta un documento: {0}",
    ),
    "Приложить файл" to Tr(
        "Attach file",
        "Adjuntar archivo",
    ),
    "Приложу позже" to Tr(
        "I'll attach it later",
        "Lo adjuntaré más tarde",
    ),
    "Приложить документ" to Tr(
        "Attach document",
        "Adjuntar documento",
    ),
    "{0}с" to Tr(
        "{0}s",
        "{0} s",
    ),
    "{0}м {1}с" to Tr(
        "{0}m {1}s",
        "{0} min {1} s",
    ),
    "Выберите документ (Word/PDF)" to Tr(
        "Choose a document (Word/PDF)",
        "Elija un documento (Word/PDF)",
    ),
    "Проверяю документы…" to Tr(
        "Checking the documents…",
        "Reviso los documentos…",
    ),
    "Сверяю требования…" to Tr(
        "Checking the requirements…",
        "Compruebo los requisitos…",
    ),
    "Готовлю чек-лист…" to Tr(
        "Preparing the checklist…",
        "Preparo la lista de verificación…",
    ),
)
