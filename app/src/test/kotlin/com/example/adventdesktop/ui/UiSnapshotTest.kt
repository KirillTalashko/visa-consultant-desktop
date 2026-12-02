package com.example.adventdesktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.unit.Density
import com.example.adventdesktop.data.AccountStore
import com.example.adventdesktop.data.ConfigStore
import com.example.adventdesktop.data.DesktopConfig
import com.example.adventdesktop.data.FileStore
import com.example.adventdesktop.domain.Awaiting
import com.example.adventdesktop.domain.DevToolGatewayFactory
import com.example.adventdesktop.domain.Message
import com.example.adventdesktop.domain.Role
import com.example.adventdesktop.domain.TaskContext
import com.example.adventdesktop.domain.TaskState
import com.example.adventdesktop.domain.TokenUsage
import com.example.adventdesktop.domain.Tool
import com.example.adventdesktop.domain.ToolGateway
import com.example.adventdesktop.domain.ToolGatewayFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.jetbrains.skia.EncodedImageFormat
import org.junit.jupiter.api.Assumptions.assumeTrue
import java.io.File
import java.nio.file.Files
import kotlin.test.Test

/**
 * Снимки экранов без окна: `ImageComposeScene` рисует композицию в картинку, поэтому UI-правки можно
 * посмотреть глазами там, где окно `gradlew run` недоступно.
 *
 * НЕ регрессионный тест — эталонов и сравнения нет, это инструмент просмотра. Поэтому без переменной
 * окружения `UI_SNAPSHOTS` тест пропускается и обычную сборку не замедляет:
 *
 *   $env:UI_SNAPSHOTS = "1"; .\gradlew.bat :app:test --tests "*UiSnapshotTest*" --offline
 *
 * Результат — PNG в `app/build/ui-snapshots` (светлая и тёмная тема на каждый экран).
 * `UI_SNAPSHOTS_ONLY` — регулярка по имени снимка, если нужны не все: `"chat|settings"`, `"-light"`.
 * Данные — сид во временной папке: `user.home` подменяется, настоящий `~/.adventai` не читается и не пишется.
 */
@OptIn(ExperimentalComposeUiApi::class)
class UiSnapshotTest {

    @Test
    fun `render screens to png`() {
        assumeTrue(System.getenv("UI_SNAPSHOTS") != null, "UI_SNAPSHOTS не задана — снимки не нужны")

        preloadProjectClasses()
        val out = File("build/ui-snapshots").apply { deleteRecursively(); mkdirs() }
        for (dark in listOf(false, true)) {
            val theme = if (dark) "dark" else "light"

            withState(dark, seed = Seed.Onboarding) { state ->
                shot(out, "01-onboarding-$theme") { App(state) }
            }
            withState(dark, seed = Seed.Empty) { state ->
                shot(out, "02-empty-$theme") { App(state) }
            }
            withState(dark, seed = Seed.Chat) { state ->
                shot(out, "03-chat-$theme") { App(state) }
                // Наведение на диалог в сайдбаре и фокус композера — состояния, которых нет в покое.
                shot(out, "04-chat-hover-$theme", hover = Offset(120f, 190f)) { App(state) }
                state.input = "А если отель оплачен не полностью?"
                shot(out, "05-chat-typed-$theme", click = Offset(700f, 640f)) { App(state) }
                shot(out, "06-settings-$theme") { Themed(dark) { SettingsDialog(state) {} } }
                shot(out, "07-memory-$theme") { Themed(dark) { MemoryDialog(state) {} } }
                shot(out, "08-rules-$theme") { Themed(dark) { InvariantsDialog(state) {} } }
                shot(out, "13-profile-$theme") { Themed(dark) { ProfileDialog(state) {} } }
                // Выпадающие меню открываются только кликом — координаты в dp от левого верхнего угла окна.
                state.input = ""
                shot(out, "14-menu-model-$theme", click = Offset(437f, 672f)) { App(state) }
                shot(out, "15-menu-memory-$theme", click = Offset(574f, 672f)) { App(state) }
                shot(out, "16-menu-account-$theme", click = Offset(136f, 35f)) { App(state) }
                // Крестик второй строки сайдбара → окно подтверждения удаления.
                shot(out, "17-confirm-delete-$theme", click = Offset(240f, 196f)) { App(state) }
            }
            withState(dark, seed = Seed.Chat, developer = true) { state ->
                shot(out, "09-chat-dev-$theme") { App(state) }
            }
            withState(dark, seed = Seed.TaskChoice) { state ->
                shot(out, "10-task-choice-$theme") { App(state) }
            }
            withState(dark, seed = Seed.TaskDone) { state ->
                shot(out, "11-task-done-$theme") { App(state) }
            }
            // Узкое окно: проверка, что колонка чтения и композер не ломаются на минимальной ширине.
            withState(dark, seed = Seed.Chat) { state ->
                shot(out, "12-chat-narrow-$theme", width = 820, height = 600) { App(state) }
            }
        }
        println("UI snapshots: ${out.absolutePath}")
    }

    private enum class Seed { Onboarding, Empty, Chat, TaskChoice, TaskDone }

    private val only: Regex? = System.getenv("UI_SNAPSHOTS_ONLY")?.takeIf { it.isNotBlank() }?.toRegex()

    /**
     * Загружает классы проекта заранее. JVM грузит их лениво, а прогон идёт десятки секунд: если в это
     * время параллельная сборка перезапишет `build/classes`, тест упадёт с NoClassDefFoundError на
     * первом же ещё не загруженном классе. После предзагрузки файлы на диске уже не нужны.
     */
    private fun preloadProjectClasses() {
        val loader = javaClass.classLoader
        System.getProperty("java.class.path").split(File.pathSeparator)
            .map(::File)
            .filter { it.path.contains("AdventAiDesktop") || File(it, "com/example/adventdesktop").isDirectory }
            .flatMap { entry ->
                when {
                    entry.isDirectory -> entry.walkTopDown().filter { it.extension == "class" }
                        .map { it.relativeTo(entry).invariantSeparatorsPath }.toList()
                    entry.extension == "jar" -> java.util.zip.ZipFile(entry).use { zip ->
                        zip.entries().asSequence().map { it.name }.filter { it.endsWith(".class") }.toList()
                    }
                    else -> emptyList()
                }
            }
            .filter { it.startsWith("com/example/adventdesktop/") }
            .forEach { path ->
                runCatching { Class.forName(path.removeSuffix(".class").replace('/', '.'), false, loader) }
            }
    }

    @Composable
    private fun Themed(dark: Boolean, content: @Composable () -> Unit) {
        AdventTheme(dark = dark) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) { content() }
            }
        }
    }

    private fun withState(dark: Boolean, seed: Seed, developer: Boolean = false, block: (ChatState) -> Unit) {
        val home = Files.createTempDirectory("advent-ui-snap").toFile()
        val realHome = System.getProperty("user.home")
        System.setProperty("user.home", home.absolutePath)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
        try {
            val store = FileStore(File(home, ".adventai"))
            val accounts = AccountStore(store)
            val config = ConfigStore(store)
            config.save(
                DesktopConfig(
                    openrouterKey = "", deepseekKey = "", modelId = "",
                    developerMode = developer, darkTheme = dark,
                    // Без RAG в агенте: иначе каждый ChatState на старте сидит базу знаний (секунды на снимок).
                    ragInAgentEnabled = false,
                    // Анимации выключены: кадр детерминирован, самолёт и паспорт стоят на месте.
                    reducedMotion = true,
                )
            )
            if (seed != Seed.Onboarding) seedAccount(accounts, seed)
            // Шлюз-пустышка: rebuildAgent() создаёт шлюз уже в init, но подключаться снимкам некуда и незачем.
            val state = ChatState(
                accounts, config,
                ToolGatewayFactory { _, _, _, _, _ -> NoTools },
                DevToolGatewayFactory { NoTools },
                scope,
            )
            try { block(state) } finally { state.dispose() }
        } finally {
            scope.cancel()
            System.setProperty("user.home", realHome)
            home.deleteRecursively()
        }
    }

    private fun seedAccount(accounts: AccountStore, seed: Seed) {
        val account = accounts.create("Ксения")
        val repo = accounts.conversations(account.id)
        if (seed == Seed.Empty) {
            repo.create("Новый диалог")
            return
        }
        listOf(
            "Шенген: Италия, туризм в мае",
            "Виза в США B1/B2 — подготовка к собеседованию",
            "Продление ВНЖ Испании",
            "Великобритания, Standard Visitor",
        ).forEach { repo.save(repo.create(it)) }

        val task = when (seed) {
            Seed.TaskChoice -> TaskContext(
                task = "Шенген в Италию", state = TaskState.PLANNING, awaiting = Awaiting.CHOICE,
                options = listOf(
                    "Подать самостоятельно через визовый центр VMS",
                    "Подать через аккредитованное агентство",
                    "Сначала проверить пакет, потом решать",
                ),
            )
            Seed.TaskDone -> TaskContext(
                task = "Шенген в Италию", state = TaskState.DONE,
                plan = listOf("Собрать пакет", "Записаться на подачу"), step = 2,
                done = listOf("Собрать пакет", "Записаться на подачу"),
                pending = listOf("Справка с работы", "Выписка со счёта за 3 месяца"),
            )
            else -> null
        }
        val conversation = repo.create("Документы на шенген в Италию").copy(messages = CHAT, task = task)
        repo.save(conversation)
    }

    private fun shot(
        dir: File,
        name: String,
        width: Int = 1100,
        height: Int = 740,
        hover: Offset? = null,
        click: Offset? = null,
        content: @Composable () -> Unit,
    ) {
        if (only != null && !only.containsMatchIn(name)) return
        val scene = ImageComposeScene(
            width = (width * DENSITY).toInt(), height = (height * DENSITY).toInt(),
            density = Density(DENSITY), content = content,
        )
        try {
            var nanos = 0L
            fun frames(n: Int) = repeat(n) { scene.render(nanos); nanos += FRAME_NANOS }
            frames(3)   // первая композиция + LaunchedEffect (прокрутка ленты вниз)
            hover?.let { scene.sendPointerEvent(PointerEventType.Move, it * DENSITY) }
            click?.let {
                scene.sendPointerEvent(PointerEventType.Move, it * DENSITY)
                scene.sendPointerEvent(PointerEventType.Press, it * DENSITY)
                scene.sendPointerEvent(PointerEventType.Release, it * DENSITY)
            }
            frames(8)   // дать доиграть ховеру/фокусу (animateColorAsState): 8 × 60 мс
            val png = scene.render(nanos).encodeToData(EncodedImageFormat.PNG) ?: error("PNG не закодирован: $name")
            File(dir, "$name.png").writeBytes(png.bytes)
        } finally {
            scene.close()
        }
    }

    private object NoTools : ToolGateway {
        override suspend fun connect() = Unit
        override suspend fun listTools(): List<Tool> = emptyList()
        override suspend fun callTool(name: String, arguments: Map<String, Any?>): String = ""
        override suspend fun callToolJson(name: String, argumentsJson: String): String = ""
        override suspend fun close() = Unit
    }

    private companion object {
        const val DENSITY = 1.5f
        // Шаг крупнее реального кадра: софтверный рендер медленный, а анимации важно лишь «доиграть».
        const val FRAME_NANOS = 60_000_000L

        val CHAT = listOf(
            Message(Role.User, "Собираюсь в Италию в мае на 10 дней, туризм. Какие документы нужны на шенген и что у меня уже есть?"),
            Message(
                Role.Assistant,
                """
                ## Пакет на туристический шенген в Италию

                Подача — через визовый центр **VMS**, срок рассмотрения обычно **до 15 календарных дней**. Запись лучше брать за 4–6 недель до поездки.

                - Загранпаспорт: действует минимум **3 месяца** после выезда, две чистые страницы
                - Анкета заполняется на сайте и подписывается от руки
                - Страховка с покрытием от `30 000 EUR` на весь срок поездки
                  - без франшизы, действует во всём шенгене

                [checklist]
                - Загранпаспорт; проверен
                - Анкета; загружен
                - Медицинская страховка на весь срок поездки с покрытием от 30 000 евро; нужен
                - Справка с работы; не хватает
                - Выписка со счёта; нужен
                [/checklist]

                Официальный источник: https://vistoperitalia.esteri.it/home/en
                """.trimIndent(),
                usage = TokenUsage(prompt = 1248, completion = 512, total = 1760),
            ),
            Message(Role.User, "Справку с работы принесу в понедельник."),
            Message(
                Role.Assistant,
                "Хорошо. Когда справка будет на руках — приложите её кнопкой «+», и я сверю ФИО и должность с анкетой.",
                usage = TokenUsage(prompt = 1840, completion = 96, total = 1936),
            ),
        )
    }
}
