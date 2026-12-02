package com.example.adventdesktop.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.ImageComposeScene
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Density
import com.example.adventdesktop.data.AccountStore
import com.example.adventdesktop.data.ConfigStore
import com.example.adventdesktop.data.DesktopConfig
import com.example.adventdesktop.data.FileStore
import com.example.adventdesktop.domain.AppLanguage
import com.example.adventdesktop.domain.DevToolGatewayFactory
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
import kotlin.test.AfterTest
import kotlin.test.Test

/**
 * Снимки ключевых экранов на каждом языке — глазами проверить, что перевод влезает в раскладку и что
 * шрифты несут испанские знаки (ñ, á, ¿, ¡). Инструмент просмотра, не регрессионный тест: без
 * переменной окружения `UI_SNAPSHOTS_LANG` пропускается.
 *
 *   $env:UI_SNAPSHOTS_LANG = "1"; .\gradlew.bat :app:test --tests "*LanguageSnapshotTest*" --offline
 *
 * Результат — PNG в `app/build/ui-snapshots-lang`. Свой каталог, чтобы не затирать снимки `UiSnapshotTest`.
 */
class LanguageSnapshotTest {

    @AfterTest
    fun resetLanguage() {
        I18n.language = AppLanguage.Ru
    }

    @Test
    fun `render screens in every language`() {
        assumeTrue(System.getenv("UI_SNAPSHOTS_LANG") != null, "UI_SNAPSHOTS_LANG не задана — снимки не нужны")

        preloadProjectClasses()
        val out = File("build/ui-snapshots-lang").apply { deleteRecursively(); mkdirs() }
        for (language in AppLanguage.entries) {
            withState(language, account = null) { state -> shot(out, "01-onboarding-${language.code}") { App(state) } }
            withState(language, account = "Ksenia") { state ->
                shot(out, "02-empty-${language.code}") { App(state) }
                shot(out, "03-settings-${language.code}") { Themed { SettingsDialog(state) {} } }
                shot(out, "04-profile-${language.code}") { Themed { ProfileDialog(state) {} } }
                shot(out, "05-rules-${language.code}") { Themed { InvariantsDialog(state) {} } }
            }
        }
        println("Language snapshots: ${out.absolutePath}")
    }

    /**
     * Загружает классы проекта заранее (тот же приём, что в `UiSnapshotTest`): JVM грузит их лениво, и
     * параллельная сборка, перезаписавшая `build/classes` посреди прогона, роняет тест NoClassDefFoundError.
     */
    private fun preloadProjectClasses() {
        val loader = javaClass.classLoader
        System.getProperty("java.class.path").split(File.pathSeparator).map(::File)
            .filter { it.isDirectory && File(it, "com/example/adventdesktop").isDirectory }
            .flatMap { root -> root.walkTopDown().filter { it.extension == "class" }.map { it.relativeTo(root).invariantSeparatorsPath }.toList() }
            .forEach { path -> runCatching { Class.forName(path.removeSuffix(".class").replace('/', '.'), false, loader) } }
    }

    @Composable
    private fun Themed(content: @Composable () -> Unit) {
        AdventTheme(dark = false) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(Modifier.fillMaxSize()) { content() }
            }
        }
    }

    /** Состояние на временном `user.home`: настоящий `~/.adventai` не читается и не пишется. */
    private fun withState(language: AppLanguage, account: String?, block: (ChatState) -> Unit) {
        val home = Files.createTempDirectory("advent-lang-snap").toFile()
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
                    ragInAgentEnabled = false, reducedMotion = true, language = language,
                )
            )
            if (account != null) accounts.conversations(accounts.create(account).id)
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

    private fun shot(dir: File, name: String, content: @Composable () -> Unit) {
        val scene = ImageComposeScene(
            width = (WIDTH * DENSITY).toInt(), height = (HEIGHT * DENSITY).toInt(),
            density = Density(DENSITY), content = content,
        )
        try {
            var nanos = 0L
            repeat(FRAMES) { scene.render(nanos); nanos += FRAME_NANOS }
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
        const val WIDTH = 1100
        const val HEIGHT = 740
        const val DENSITY = 1.5f
        const val FRAMES = 6
        const val FRAME_NANOS = 60_000_000L
    }
}
