package com.example.adventdesktop.cli

import com.example.adventdesktop.data.appHomeDir
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/**
 * Песочница тестов CLI. Gradle подменяет `user.home` на `build/test-home` (см. build.gradle.kts), и здесь
 * это ПРОВЕРЯЕТСЯ перед каждым обращением к диску: запусти кто-нибудь тест в обход Gradle — он упадёт сразу,
 * а не начнёт писать в настоящий `~/.adventai`.
 */
internal object IsolatedHome {
    private val counter = AtomicInteger()

    fun appHome(): File {
        val home = File(System.getProperty("user.home")).absoluteFile
        check(home.name == "test-home" && home.parentFile.name == "build") {
            "Тест запущен НЕ в песочнице (user.home=$home). Запускайте через .\\gradlew.bat :tools:cli:test"
        }
        return appHomeDir()
    }

    /** Свежий аккаунт на каждый тест — тесты не видят файлы друг друга. */
    fun newAccount(): String = "acc-test-${counter.incrementAndGet()}".also { docsDir(it).mkdirs() }

    fun docsDir(account: String): File = File(appHome(), "accounts/$account/docs")

    /** Каталог документов дела [conv] — туда приложение кладёт файлы, приложенные в диалоге. */
    fun caseDir(account: String, conv: String): File = File(docsDir(account), conv).apply { mkdirs() }
}
