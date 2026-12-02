import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    id("advent.kotlin-jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

dependencies {
    // Домен приезжает транзитивно через api в :core:data.
    implementation(project(":core:data"))

    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
    implementation(compose.materialIconsExtended)
    implementation(libs.coroutines.swing)

    // DI — см. коммент о версии в :core:data (тот же капкан с метаданными Kotlin).
    // Только koin-core: koin-compose тянет compose-runtime/foundation 1.8.2 против 1.7.3 здесь.
    implementation(libs.koin.core)

    // РАНТАЙМ-связь, невидимая компилятору. McpClient поднимает MCP-сервер подпроцессом:
    //   java -cp <System.getProperty("java.class.path")> com.example.adventdesktop.mcp.*ServerKt
    // Компиляционной зависимости на :tools:mcp нет и быть не должно (граница слоёв цела), но без
    // этой строки локальный MCP и команда `/help` падали бы с ClassNotFoundException уже в рантайме.
    runtimeOnly(project(":tools:mcp"))

    testImplementation(kotlin("test"))
    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.koin.test)
    testRuntimeOnly(libs.junit.platform.launcher)
}

// Тесты на JUnit Platform (JUnit 5); kotlin("test") сам подставляет вариант kotlin-test-junit5.
//   Запуск: .\gradlew.bat test
tasks.test {
    useJUnitPlatform()
    // Снимки экранов (UiSnapshotTest) включаются переменной окружения, а Gradle её входом задачи не
    // считает: без этой строки повторный запуск при тех же исходниках был бы UP-TO-DATE и ничего не рисовал.
    outputs.upToDateWhen { System.getenv("UI_SNAPSHOTS") == null }
}

compose.desktop {
    application {
        mainClass = "com.example.adventdesktop.MainKt"
        nativeDistributions {
            // .exe/.msi требуют WiX; для запуска без установщика используем app-image (createDistributable).
            targetFormats(TargetFormat.Exe, TargetFormat.Msi)
            packageName = "AdventAI"
            // Релизный workflow передаёт версию из тега: -PappVersion=1.2.3 (MSI принимает только числа).
            packageVersion = (findProperty("appVersion") as String?)?.takeIf { it.isNotBlank() } ?: "1.0.0"
            // Только ASCII: таблицы MSI собираются в кодовой странице 1252, кириллица здесь роняет
            // WiX (light.exe, LGHT0311) и установщик не собирается вовсе.
            description = "AdventAI - visa specialist (desktop)"
            vendor = "AdventAI"
            windows {
                iconFile.set(project.file("icon.ico"))
            }
        }
    }
}
