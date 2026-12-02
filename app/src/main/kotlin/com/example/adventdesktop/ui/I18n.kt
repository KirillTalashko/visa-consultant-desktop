package com.example.adventdesktop.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.adventdesktop.data.DATA_STRINGS
import com.example.adventdesktop.domain.AppLanguage
import com.example.adventdesktop.domain.Catalog
import com.example.adventdesktop.domain.DOMAIN_STRINGS
import com.example.adventdesktop.domain.Tr
import com.example.adventdesktop.domain.plural
import com.example.adventdesktop.domain.text

/**
 * Язык интерфейса. Снапшот-состояние, а не `CompositionLocal`: строки нужны и вне композиции
 * (`ChatState`, обработчики кликов, обычные функции-форматтеры), а чтение `mutableStateOf` внутри
 * композабла и так подписывает его на перерисовку — переключение языка обновляет экран целиком.
 *
 * Источник истины — `config.json`: [ChatState] выставляет значение при старте и в `chooseLanguage`.
 */
object I18n {
    private var selected by mutableStateOf(AppLanguage.Ru)

    /** Смена языка заодно выставляет [AppLanguage.current] — язык текстов слоя данных (ошибки, демо-промпты). */
    var language: AppLanguage
        get() = selected
        set(value) {
            selected = value
            AppLanguage.current = value
        }
}

/**
 * Поле ввода с примером по умолчанию. Пока человек текст не трогал, пример следует за языком интерфейса
 * (в том числе при переключении на лету); после первой правки хранится введённое.
 *
 *     var ragQuery by exampleText("Сколько дней можно находиться в Шенгене?")
 */
class ExampleText(private val default: () -> String) {
    private var edited by mutableStateOf<String?>(null)

    operator fun getValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>): String = edited ?: default()
    operator fun setValue(thisRef: Any?, property: kotlin.reflect.KProperty<*>, value: String) {
        edited = value
    }
}

/** Пример-строка из каталога: ключ — русский литерал, как у [tr]. */
fun exampleText(ru: String): ExampleText = ExampleText { tr(ru) }

/**
 * Строка интерфейса на текущем языке. Ключ — русский исходник ОДНИМ литералом (без конкатенации и без
 * `$`-шаблонов): `tr("Удалить «{0}»?", title)`. Переводы — в каталогах `Strings*.kt`; нет перевода →
 * показываем русский текст, приложение не падает. Полноту каталогов сторожит `I18nCatalogTest`.
 *
 * Для строк, пришедших из домена (названия этапов, режимов памяти, опций профиля), ключ — само
 * значение: `tr(mode.title)`; их переводы лежат в доменном каталоге.
 */
fun tr(ru: String, vararg args: Any?): String = UI_STRINGS.text(I18n.language, ru, *args)

/** Форма слова под число без самого числа: `trn(n, "шаг", "шага", "шагов")` → «шага» / «steps» / «pasos». */
fun trn(n: Int, one: String, few: String, many: String): String = UI_STRINGS.plural(I18n.language, n, one, few, many)

/** Все переводы интерфейса: доменные строки + каталоги экранов (экранные перекрывают доменные). */
internal val UI_STRINGS: Catalog by lazy {
    DOMAIN_STRINGS + DATA_STRINGS + STRINGS_COMMON + STRINGS_EXAMPLES + STRINGS_STATE + STRINGS_DIALOGS + STRINGS_APP
}

/** Строки самого механизма языка и общих атомов. */
internal val STRINGS_COMMON: Catalog = mapOf(
    "Язык" to Tr("Language", "Idioma"),
    // Названия локальных моделей приходят из слоя данных (Models.kt) — переводим при показе.
    "Qwen2.5 7B · локально" to Tr("Qwen2.5 7B · local", "Qwen2.5 7B · local"),
    "Llama 3.2 3B · локально" to Tr("Llama 3.2 3B · local", "Llama 3.2 3B · local"),
    "Язык интерфейса и ответов агента. Применяется сразу." to Tr(
        "Language of the interface and of the agent's replies. Applied immediately.",
        "Idioma de la interfaz y de las respuestas del agente. Se aplica al instante.",
    ),
)
