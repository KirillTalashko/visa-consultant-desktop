# Как был создан AdventAI: дни 1–31

Учебный маршрут по истории двух репозиториев. Цель — восстановить знания Kotlin,
понять устройство агента и научиться самостоятельно объяснять и менять его код.

## Как будем учиться

Один день челленджа — одна тема, которую можно разобрать за несколько разговоров.
У каждого разбора три уровня:

1. **Смысл и архитектура:** какую проблему решали, что поступает на вход и что получается на выходе.
2. **Код и Kotlin:** небольшой настоящий фрагмент, его чтение по строкам, нужные основы языка.
3. **Практика:** предсказать поведение, объяснить решение, сделать маленькое изменение.

Проверка понимания — возможность своими словами провести запрос через систему и объяснить,
зачем нужен каждый участник. Мы ещё не считаем ни один день пройденным.

## Как связаны репозитории

- [AdventAI](https://github.com/KirillTalashko/AdventAI) — Android, дни 1–10.
  Интерфейс на Jetpack Compose, сеть через Retrofit, хранение истории через Room.
- [adventai-desktop](https://github.com/KirillTalashko/adventai-desktop) — Windows/JVM,
  дни 11–31. Доменная логика перенесена из Android; data/UI переписаны под desktop.
  Интерфейс на Compose Desktop, сеть через Ktor, диалоги и память в файлах;
  SQLite используется для RAG-индекса.

Это два отдельных приложения с общей историей идей. Современный desktop-код содержит
изменения после дня 31: Koin, разделение на Gradle-модули и другие рефакторинги.
Поэтому для каждого дня сначала смотрим исторический коммит, затем его продолжение
в текущем коде. Старые пути из README могли измениться после переноса файлов.

## Карта всех дней

Ссылки ведут на опорные коммиты реализации. В некоторых днях были дополнительные коммиты:
опорный коммит помогает найти начало работы, но не представляет все доработки дня.
Колонка Kotlin — темы для повторения при разборе, а не перечень новых возможностей языка.

### Android: дни 1–10

| День | Что создавали | Что повторяем в Kotlin | Опорный коммит |
|---|---|---|---|
| 1 | Первый запрос к LLM: текст → API → ответ на экране | Класс, конструктор, `private val`, интерфейс, `suspend`, `operator fun invoke` | [a1c09b6](https://github.com/KirillTalashko/AdventAI/commit/a1c09b6) |
| 2 | Управление форматом ответа | `data class`, параметры запроса, значения по умолчанию, `when` | [a5e8b2b](https://github.com/KirillTalashko/AdventAI/commit/a5e8b2b) |
| 3 | Сравнение способов решения задачи через разные промпты | Модели результатов, функции, интерфейсы, обработка ошибок | [916e471](https://github.com/KirillTalashko/AdventAI/commit/916e471) |
| 4 | Эксперименты с температурой генерации | Числовые типы, параметры функций, коллекции результатов | [155bd15](https://github.com/KirillTalashko/AdventAI/commit/155bd15) |
| 5 | Сравнение моделей и подключение OpenRouter | `enum class`, конфигурация, реализации общего интерфейса | [4035c87](https://github.com/KirillTalashko/AdventAI/commit/4035c87) |
| 6 | Первый агент как отдельная доменная сущность `AiAgent` | Инкапсуляция, зависимости через конструктор, композиция объектов | [5492648](https://github.com/KirillTalashko/AdventAI/commit/5492648) |
| 7 | Сохранение истории и передача её модели | `List`, модели сообщений, мапперы, корутины и наблюдение за данными | [e29ac2c](https://github.com/KirillTalashko/AdventAI/commit/e29ac2c) |
| 8 | Токены, стоимость и граница контекстного окна | Nullable-типы, арифметика, проверки ограничений | [fc848b9](https://github.com/KirillTalashko/AdventAI/commit/fc848b9) |
| 9 | Сжатие старой истории в rolling summary | Преобразования коллекций, `take`/`drop`, отдельные `suspend`-операции | [ca22a07](https://github.com/KirillTalashko/AdventAI/commit/ca22a07) |
| 10 | Sliding Window, Sticky Facts и ветвление диалогов | Выбор стратегии, `when`, `copy`, работа с состоянием | [2038487](https://github.com/KirillTalashko/AdventAI/commit/2038487) |

Материалы Android-проекта:

- [День 8: токены](https://github.com/KirillTalashko/AdventAI/blob/master/docs/DAY_08_TOKENS.md).
- [День 9: сжатие](https://github.com/KirillTalashko/AdventAI/blob/master/docs/DAY_09_CONTEXT_COMPRESSION.md).
- [День 10: стратегии](https://github.com/KirillTalashko/AdventAI/blob/master/docs/DAY_10_CONTEXT_STRATEGIES.md).

### Desktop: дни 11–20

| День | Что создавали | Что повторяем в Kotlin | Опорный коммит |
|---|---|---|---|
| 11 | Три слоя памяти: краткосрочная, рабочая, долговременная | Модели данных, интерфейсы хранилищ, сборка контекста | [b47ad9d](https://github.com/KirillTalashko/adventai-desktop/commit/b47ad9d) |
| 12 | Профиль пользователя, онбординг и локальные аккаунты | `data class`, перечисления, nullable-профиль, обновление данных | [67cff2a](https://github.com/KirillTalashko/adventai-desktop/commit/67cff2a) |
| 13 | Конечный автомат задачи и агент на каждую стадию | `enum class`, `when`, вычисляемые свойства, `copy` | [75679ae](https://github.com/KirillTalashko/adventai-desktop/commit/75679ae) |
| 14 | Инварианты и проверка ограничений | Валидация, коллекции правил, обработка нарушений | [9af2d45](https://github.com/KirillTalashko/adventai-desktop/commit/9af2d45) |
| 15 | Контролируемые переходы и проактивный помощник | Координация объектов, явное состояние, результаты операций | [f7f0f11](https://github.com/KirillTalashko/adventai-desktop/commit/f7f0f11) |
| 16 | MCP-клиент и локальный MCP-сервер | Порты и реализации, `suspend`, жизненный цикл ресурсов | [987b297](https://github.com/KirillTalashko/adventai-desktop/commit/987b297) |
| 17 | Инструмент исследования визовых требований | Функциональные типы, callback, цикл вызовов инструментов | [31df140](https://github.com/KirillTalashko/adventai-desktop/commit/31df140) |
| 18 | Фоновые задачи и периодический дайджест | `CoroutineScope`, `Job`, `delay`, отмена и хранение результата | [a82be89](https://github.com/KirillTalashko/adventai-desktop/commit/a82be89) |
| 19 | Пайплайн `visa_search → visa_summarize → save_report` | Последовательные вызовы, передача результатов, обработка ошибок | [e645c63](https://github.com/KirillTalashko/adventai-desktop/commit/e645c63) |
| 20 | Skill + CLI, маршрутизация между MCP-серверами | Интерфейсы исполнителей, команды, процессы, таймауты | [8001080](https://github.com/KirillTalashko/adventai-desktop/commit/8001080) |

### Desktop: дни 21–31

| День | Что создавали | Что повторяем в Kotlin | Опорный коммит |
|---|---|---|---|
| 21 | Индексация документов: текст → чанки → векторы → индекс | Коллекции, интерфейсы, `FloatArray`, преобразование моделей | [3304d65](https://github.com/KirillTalashko/adventai-desktop/commit/3304d65) |
| 22 | Первый RAG-ответ и сравнение с ответом без поиска | Композиция сервисов, результаты поиска, `suspend` | [c587bd4](https://github.com/KirillTalashko/adventai-desktop/commit/c587bd4) |
| 23 | Реранкинг и фильтрация найденных фрагментов | `filter`, сортировка, `take`, параметры алгоритма | [54f3ce8](https://github.com/KirillTalashko/adventai-desktop/commit/54f3ce8) |
| 24 | Цитаты, источники и проверки обоснованности ответа | Строки, метаданные, коллекции источников, проверки результата | [a672364](https://github.com/KirillTalashko/adventai-desktop/commit/a672364) |
| 25 | Объединение RAG с памятью задачи в основном агенте | Внедрение зависимостей, объединение контекста, nullable-результаты | [ca523d7](https://github.com/KirillTalashko/adventai-desktop/commit/ca523d7) |
| 26 | Первый запуск локальной LLM через Ollama | Реализация `LlmGateway`, HTTP-запрос, конфигурация | [b2ea474](https://github.com/KirillTalashko/adventai-desktop/commit/b2ea474) |
| 27 | Выбор локальной модели в основном чате | Полиморфизм, выбор реализации, состояние интерфейса | [3ca13c7](https://github.com/KirillTalashko/adventai-desktop/commit/3ca13c7) |
| 28 | Полностью локальный RAG и сравнение с облаком | Сборка конвейера из заменяемых компонентов, модели сравнения | [66711da](https://github.com/KirillTalashko/adventai-desktop/commit/66711da) |
| 29 | Оптимизация локальной LLM и A/B-сравнение | Параметры генерации, шаблоны строк, измерения | [8c1c34b](https://github.com/KirillTalashko/adventai-desktop/commit/8c1c34b) |
| 30 | Локальная LLM как приватный HTTP-сервис | Сервер и клиент, DTO, корутины, лимиты параллельности | [8880de1](https://github.com/KirillTalashko/adventai-desktop/commit/8880de1) |
| 31 | Ассистент разработчика: RAG по проекту и dev-MCP | Отдельный сценарий, порты, `async`/`awaitAll`, `Semaphore` | [d7d4d2a](https://github.com/KirillTalashko/adventai-desktop/commit/d7d4d2a) |

Для дня 30 также нужен коммит UI-клиента
[2f6624b](https://github.com/KirillTalashko/adventai-desktop/commit/2f6624b).
Подробности дней 11–31 находятся в [desktop README](../README.md).

## Где эти идеи находятся в desktop-коде сейчас

Пути ниже относятся к текущей структуре после разделения на модули.

| Что изучаем | Точка входа |
|---|---|
| Запуск окна и сборка зависимостей | [Main.kt](../app/src/main/kotlin/com/example/adventdesktop/Main.kt) и [AppModule.kt](../app/src/main/kotlin/com/example/adventdesktop/di/AppModule.kt) |
| Отправка сообщения из интерфейса | [ChatState.kt](../app/src/main/kotlin/com/example/adventdesktop/ui/ChatState.kt), метод `send` |
| Контракты LLM, инструментов и хранилищ | [Ports.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/Ports.kt) |
| Контекст и память | [Memory.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/Memory.kt) |
| Обычный диалог с агентом | [VisaAgent.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/VisaAgent.kt) |
| Работа задачи по стадиям | [TaskStateMachine.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/TaskStateMachine.kt) и [TaskOrchestrator.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/TaskOrchestrator.kt) |
| Облачная и локальная LLM | [LlmClient.kt](../core/data/src/main/kotlin/com/example/adventdesktop/data/LlmClient.kt) и [LocalLlmClient.kt](../core/data/src/main/kotlin/com/example/adventdesktop/data/LocalLlmClient.kt) |
| RAG | [Rag.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/rag/Rag.kt), [DocumentIndexer.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/rag/DocumentIndexer.kt), [RagAnswerer.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/rag/RagAnswerer.kt) |
| Ассистент разработчика | [DevAssistant.kt](../core/domain/src/main/kotlin/com/example/adventdesktop/domain/DevAssistant.kt), [ProjectDocsIndex.kt](../core/data/src/main/kotlin/com/example/adventdesktop/data/ProjectDocsIndex.kt), [DevMcpServer.kt](../tools/mcp/src/main/kotlin/com/example/adventdesktop/mcp/DevMcpServer.kt) |

## День 1: первый запрос к модели

### Какая была задача

Пользователь вводит текст, нажимает кнопку и получает ответ модели. Интерфейс должен
показывать ожидание и сообщать об ошибках. Первый рабочий вариант находится в Android-коммите
[a1c09b6](https://github.com/KirillTalashko/AdventAI/commit/a1c09b6).

При отправке сообщения выполнялась цепочка:

```text
ChatScreen
  → ChatViewModel.sendMessage()
  → SendMessageUseCase.invoke(message)
  → ChatRepositoryImpl.sendMessage(message)
  → DeepSeekApi.sendMessage(request)
  → ответ преобразуется в String
  → UiState.Success
  → экран показывает ответ
```

`ChatRepository` — интерфейс, через который use case обращается к реализации
`ChatRepositoryImpl`. Интерфейс задаёт контракт, реализация выполняет сетевую работу.

В этом первом варианте запрос содержал одно пользовательское сообщение. История
между запросами ещё не передавалась: это появилось позже. Выделенный класс `AiAgent`
появился в день 6.

### Небольшой настоящий фрагмент

Исходник: [SendMessageUseCase.kt в день 1](https://github.com/KirillTalashko/AdventAI/blob/a1c09b6/feature/chat/src/main/java/com/example/feature/chat/domain/usecase/SendMessageUseCase.kt).

```kotlin
class SendMessageUseCase(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(message: String): String =
        repository.sendMessage(message.trim())
}
```

- `class SendMessageUseCase` объявляет класс. Объект этого класса представляет
  действие приложения «отправить сообщение».
- Круглые скобки после имени класса объявляют **первичный конструктор**.
  При создании объекта ему передают `repository`.
- `private` ограничивает доступ к свойству самим классом.
- `val` создаёт свойство, ссылку в котором нельзя переназначить. Это не означает,
  что переданный объект и всё его содержимое автоматически становятся неизменяемыми.
- `ChatRepository` после двоеточия — тип свойства. Здесь это интерфейс.
  Use case знает, что можно вызвать `sendMessage`, и не выбирает HTTP-библиотеку.
- `fun` объявляет функцию. `message: String` — её параметр, `: String` после
  скобок — тип возвращаемого результата.
- `suspend` позволяет функции вызывать другие приостанавливаемые функции.
  Само это слово не запускает корутину и не переключает выполнение на фоновый поток.
- `operator fun invoke` разрешает вызывать объект как функцию:
  `sendMessageUseCase(text)` вместо `sendMessageUseCase.invoke(text)`.
- `=` вместо блока с `return` — тело функции в виде одного выражения.
- `trim()` возвращает строку без пробельных символов по краям.

Интерфейс в этом коммите выглядел так:

```kotlin
interface ChatRepository {
    suspend fun sendMessage(message: String): String
}
```

Здесь описана возможность, а её реализация находится в `ChatRepositoryImpl`.
Передача зависимости через конструктор позволяет при проверке use case подставить
простую реализацию без сети. Hilt в Android-проекте собирал такие объекты автоматически;
механизм передачи через конструктор остаётся понятен и без DI-библиотеки.

### Что происходит вокруг этого фрагмента

В `ChatViewModel` сначала выполнялись `trim()` и проверка пустой строки. Затем
`viewModelScope.launch` запускал корутину, выставлялось состояние `Loading`, вызывался
use case, после чего результат превращался в `Success` либо `Error`.

Состояния были описаны через `sealed interface UiState`: `Idle`, `Loading`,
`Success(response)` и `Error(message)`. Это отдельная тема для следующего шага дня 1:
как данные из ViewModel заставляют Compose обновлять экран.

В историческом коде есть решения, которые позже менялись. Например, обработку
ошибок корутин надо сопоставить с более поздним исправлением отмены
[ed53a04](https://github.com/KirillTalashko/adventai-desktop/commit/ed53a04).
Раннюю реализацию изучаем как этап развития проекта.

### Практика для обсуждения

1. В use case передали строку `"  Привет  "`. Какую строку получит `repository`?
2. Что здесь является типом: `repository` или `ChatRepository`?
3. Где в показанном use case запускается корутина? Найди место запуска в общей цепочке.
4. Почему use case получает репозиторий в конструкторе? Что пришлось бы менять,
   если бы он сам создавал HTTP-клиент?
5. Придумай реализацию `ChatRepository`, которая возвращает `"Получено: $message"`
   без обращения к сети. Объясни, как передать её в `SendMessageUseCase`.

Не требуется решить всё сразу. Начинаем с первых двух вопросов, затем движемся к корутинам.

### Как читать исторический код локально

Переключать рабочую ветку для чтения не нужно. В PowerShell (`$AdventAI` — путь к локальной копии
Android-репозитория):

```powershell
git -C $AdventAI show a1c09b6:feature/chat/src/main/java/com/example/feature/chat/domain/usecase/SendMessageUseCase.kt
git -C $AdventAI show a1c09b6:feature/chat/src/main/java/com/example/feature/chat/presentation/viewmodel/ChatViewModel.kt
```

Эти команды читают сохранённую версию файлов и не меняют локальные правки.
