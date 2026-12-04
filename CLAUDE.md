# CLAUDE.md — AdventAI Desktop (Визовый специалист)

Точка входа для Claude Code по этому **desktop-проекту**. Здесь короткий обзор; детали — в `.claude/*.md`.

## Что это

Настольное приложение для Windows на **Compose for Desktop** — AI-агент **«Визовый специалист»**:
чат с агентом, сохранение диалогов между сессиями, явная модель памяти и переключаемые стратегии
управления контекстом, счётчик токенов, выбор модели снизу (стиль Claude Code).

Это **отдельный проект**, не путать с Android-приложением AdventAI (`C:\Users\Huawei\AndroidStudioProjects\AdventAI`).
Доменный слой портирован оттуда (pure Kotlin), но data/UI переписаны под JVM + Compose Desktop.

## Стек

Kotlin/JVM (target 21) · **Compose Multiplatform Desktop 1.7.3** · Ktor client (CIO) ·
kotlinx-serialization · Okio нет (java.io) · jpackage (упаковка в `.exe`/`.msi`). LLM: DeepSeek / OpenRouter (облако) + локальная **Ollama** (`qwen2.5:7b`, `localhost:11434`).

## Архитектура (Clean Architecture · DRY · KISS)

Проект разбит на **Gradle-модули** (День 32, шаг 2). Стрелки зависимостей идут строго вверх —
нарушение теперь не проходит код-ревью, а не компилируется:

```
:core:domain    Model · Memory (ContextAssembler + режимы) · Ports · VisaAgent · rag/
                зависимости: ТОЛЬКО kotlinx-coroutines-core
:core:data      LlmClient (Ktor) · FileConversationRepository · FileMemoryStore · ConfigStore ·
                Models · Dto · Files · KnowledgeIndex · McpClient  + resources/{knowledge,skills,rag_eval}
                -> :core:domain
:app            Theme · ChatState (state-holder) · App · Dialogs · di/AppModule · Main.kt
                -> :core:data   (Compose + Koin; composition root)
:tools:cli      консольные харнессы (runAgentProbe, runTaskFlowCheck, …) + fat-jar visa-cli
:tools:mcp      MCP-серверы (визовый + dev) + fat-jar для VPS
:tools:service  приватный HTTP LLM-сервис + fat-jar
```
Правило границ: **UI знает только про `ChatState`; домен не знает про HTTP/файлы/Compose.**

Одна связь не видна компилятору: `McpClient` поднимает MCP-сервер подпроцессом
(`java -cp <java.class.path> …mcp.VisaMcpServerKt`), поэтому `:app` и `:tools:cli` держат
`runtimeOnly(project(":tools:mcp"))` — на компиляционном classpath его нет и быть не должно.

DI — **Koin 4.1.1**, граф в `app/…/di/AppModule.kt` (`dataModule` / `gatewayModule` / `stateModule`).
Версия не последняя намеренно: 4.2.x собран на Kotlin 2.3.20, компилятор проекта 2.1.21 таких
метаданных не читает. `koin-compose` не подключён (тянет Compose 1.8.2 против 1.7.3).
Полнота графа проверяется тестом `app/src/test/…/AppModuleTest.kt` на каждой сборке.

Подробности — `.claude/ARCHITECTURE.md`.

## Память и контекст

Три слоя памяти (краткосрочная / рабочая / долговременная) + 5 режимов контекста, переключаемых
чипом «Память» в композере (`domain/Memory.kt → MemoryMode`): авто · только последние · ключевые факты ·
краткий пересказ · вся история. Режим меняет объём истории и блоки памяти диалога, но НЕ трогает
инварианты и профиль. Подробности — `.claude/MEMORY_MODEL.md` и `.claude/CONTEXT_WINDOW.md`.

## Данные на диске (`~/.adventai/`)

`config.json` (ключи, модель, режим памяти, язык) и `accounts.json` — общие. Данные изолированы по аккаунтам,
`accounts/<id>/`: `conversations/<id>.json` + `index.json` (диалоги и состояние задачи) · `working/<id>.json`
(рабочая память) · `memory/profile.md` + `memory/decisions.md` (долговременная) · `profile.json` (предпочтения) ·
`invariants.json` · `docs/`. Отдельно: `rag/` (база знаний и индекс), `devdocs/` (индекс `/help`).

## Сборка / запуск

```powershell
.\gradlew.bat run                          # запустить (откроется окно)
.\gradlew.bat createDistributable          # app-image: build\compose\binaries\main\app\AdventAI\AdventAI.exe
.\gradlew.bat packageMsi                   # установщик .msi (WiX скачивается плагином)
.\gradlew.bat check --continue            # компиляция + тесты + detekt — то же, что гоняет CI
```

## Навигация по коду (ast-index)

Для поиска по проекту **сначала `ast-index`** (структурный, по токенам дешевле чтения файлов/grep),
потом `Read` по найденному `file:line`. Примеры: `ast-index symbol ChatState`,
`ast-index usages connectMcp`, `ast-index outline <file>`, `ast-index map`. Индекс держится свежим
автоматически (хуки `PostToolUse`/`SessionStart` → `ast-index update`). Шпаргалка — `.claude/AST_INDEX.md`.

## Правила

- Не тащить HTTP/Ktor/файлы в `ui` — только через доменные порты (`LlmGateway`, репозитории).
- Кликабельные элементы — `Surface(onClick=…)` (ripple обрезается по скруглению), не `Modifier.clickable` на Surface.
- Дизайн: «бумага + синий» — тёплый кремовый холст `#FAF9F5`, один акцент синий `#2F6BED`
  (в тёмной `#6FA0F5`), тёмный primary, засечки в заголовках, границы вместо теней (см. `DESIGN.md`).
  Цвета — только через `MaterialTheme.colorScheme` / `AppColors` / `StatusColors`; hex в композаблах не хардкодить.
  Акцент буквами — `AppColors.accentText` (чистый `accent` для мелкого текста не проходит по контрасту).
- UI-атомы — `ui/Controls.kt`: `PrimaryButton` / `SecondaryButton` / `GhostButton`, `AppField`, `AppMenu` + `AppMenuItem`.
  Стоковые `Button` / `OutlinedTextField` / `DropdownMenu` в экранах не брать: у них свои радиусы, тени и 48dp-минимум.
  Действия модального окна — в `footer` у `ModalScaffold`, а не в скролле (иначе «Сохранить» уезжает под край).
  Заголовки — `Serif` = системная Georgia: в Newsreader, который был встроен раньше, нет кириллицы.
- UI-правку смотреть глазами: `$env:UI_SNAPSHOTS="1"; .\gradlew.bat :app:test --tests "*UiSnapshotTest*"` →
  `app/build/ui-snapshots/*.png` (обе темы, сид-данные во временной папке). Только компиляции для UI мало.
- Язык (ru / en / es) — одна настройка `config.language` на интерфейс и на ответы агента. Любая строка,
  которую видит человек, идёт через `tr("Русский текст {0}", arg)` (`ui/I18n.kt`): ключ — русский литерал
  без `$`-шаблонов, переводы — в `ui/Strings*.kt` (доменные — `domain/DomainStrings.kt`, через `language.t(…)`).
  Забытый перевод роняет `I18nCatalogTest`. Промпты ролей остаются на русском; язык ОТВЕТА задаёт
  `AppLanguage.replyDirective()` — не вшивать «отвечай по-русски» в тексты промптов.
- Ключи и секреты — в `~/.adventai/config.json` или переменных окружения, **не** в репозитории.
  Страхует хук `.claude/hooks/guard-secrets.sh` (PreToolUse на Bash): блокирует `git commit`, если в индексе
  `.env`, ключ, сертификат, `credentials.json` или корневой `config.json`. Маски — синхронно с `.gitignore`.
- JVM-target Kotlin = Java (21); публичный класс не должен светить `internal`-тип в конструкторе.

## Справочные документы

Полный индекс — `.claude/INDEX.md`. Одна тема = один файл; новый файл заводить, только если темы ещё нет.

- `.claude/ARCHITECTURE.md` — модули, карта файлов, поток данных, сборка, грабли.
- `.claude/CONTEXT_WINDOW.md` — контекстное окно, режимы памяти, токены.
- `.claude/MEMORY_MODEL.md` — 3 слоя памяти, хранение, агент авто-наполнения.
- `.claude/STATE_MACHINE.md` — автомат задачи, оркестратор, инварианты и страж.
- `.claude/PROMPTING.md` — слои промпта, load-bearing дубли, формат `[checklist]`.
- `.claude/MCP.md` — инструменты по MCP: клиент, свой сервер, планировщик.
- `.claude/ANTIPATTERNS.md` — чего не делать.
- `.claude/MODULARIZATION.md` — порядок рефакторинга (на его шаги ссылается код сборки).
- В корне: `RAG.md` (RAG целиком), `LOCAL_LLM.md`, `LLM_SERVICE.md`, `DEV_ASSISTANT.md` (`/help`),
  `SKILL_CLI_PATTERN.md`, `DESIGN.md` (визуальный слой и раскладка — единственный действующий документ).
