# Документация проекта — индекс

Одна тема = один файл. Новый материал клади в подходящий файл; новый файл заводи, только если темы ещё нет.
Точка входа для Claude Code — `../CLAUDE.md`, для человека — `../README.md` (секции «День NN»).

## Как устроен агент (`.claude/`)

| Файл | Тема |
|---|---|
| [ARCHITECTURE.md](ARCHITECTURE.md) | модули и слои, карта файлов, поток данных одного хода, сборка, грабли |
| [CONTEXT_WINDOW.md](CONTEXT_WINDOW.md) | контекстное окно, 5 режимов памяти, конвейер «Авто», токены |
| [MEMORY_MODEL.md](MEMORY_MODEL.md) | 3 слоя памяти, хранение, фоновый агент авто-наполнения (`MemoryExtractor`) |
| [PERSONALIZATION.md](PERSONALIZATION.md) | профиль предпочтений, локальные аккаунты, онбординг (День 12) |
| [STATE_MACHINE.md](STATE_MACHINE.md) | автомат задачи, агент на стадию, переходы в коде, инварианты и страж (Дни 13–15) |
| [PROMPTING.md](PROMPTING.md) | слои промпта, где живёт какое правило, load-bearing дубли, контракт `[checklist]` |
| [MCP.md](MCP.md) | порт `ToolGateway`, MCP-клиент и свой сервер, планировщик, деплой (Дни 16–18) |
| [ANTIPATTERNS.md](ANTIPATTERNS.md) | чего не делать |
| [AST_INDEX.md](AST_INDEX.md) | структурный поиск по коду (`ast-index`): команды, обслуживание индекса |

## Фичи с отдельным документом (корень репозитория)

| Файл | Тема |
|---|---|
| [../RAG.md](../RAG.md) | RAG целиком: индексация, поиск, реранк, цитаты, RAG в агенте, страновой скоуп (Дни 21–25) |
| [../LOCAL_LLM.md](../LOCAL_LLM.md) | локальная LLM через Ollama, интеграция в чат, локальный RAG, тюнинг (Дни 26–29) |
| [../LLM_SERVICE.md](../LLM_SERVICE.md) | приватный HTTP-сервис вокруг локальной LLM, лимиты, деплой (День 30) |
| [../DEV_ASSISTANT.md](../DEV_ASSISTANT.md) | команда `/help`: RAG по этим докам + git через dev-MCP (День 31) |
| [../SKILL_CLI_PATTERN.md](../SKILL_CLI_PATTERN.md) | паттерн «Skill + CLI» как альтернатива MCP, рецепт переноса (День 20) |
| [../DESIGN.md](../DESIGN.md) | визуальный слой и раскладка: палитра, типографика, форма, правила Compose |

## Рефакторинг и архитектурные исследования

| Файл | Тема |
|---|---|
| [MODULARIZATION.md](MODULARIZATION.md) | порядок рефакторинга и целевой граф модулей; на шаги (B1, B3 …) ссылается код сборки |
| [ARCHITECTURE_AUDIT.md](ARCHITECTURE_AUDIT.md) | диагноз god-object `ChatState` (SOLID/DRY/KISS) с метриками — снимок на `ee44bc7` |
| [REFACTOR_SKILL.md](REFACTOR_SKILL.md) | исходник скилла `refactor-architecture` (копия в `.claude/skills/` не в git) |
| [DESKTOP_ARCHITECTURE_RESEARCH.md](DESKTOP_ARCHITECTURE_RESEARCH.md) | исследование архитектур desktop-приложений с источниками + план миграции (§6) |

## Курс и внешние разборы

| Файл | Тема |
|---|---|
| [COURSE_NOTES.md](COURSE_NOTES.md) | конспект курса: инсайты ведущего + теория недель 4–7 (MCP, RAG, Local LLM, субагенты) |
| [LEARNING_PATH.md](LEARNING_PATH.md) | учебный маршрут по истории проекта: карта дней 1–31, опорные коммиты, точки входа в текущем коде |
| [PEER_BEST_PRACTICES.md](PEER_BEST_PRACTICES.md) | разбор 279 работ потока: приёмы к переносу + приложение-рецепт «таблица → выжимка практик» |

Команда `/help` индексирует `*.md` из корня и верхнего уровня `.claude/` — после правки доков нужен
`/help index`.
