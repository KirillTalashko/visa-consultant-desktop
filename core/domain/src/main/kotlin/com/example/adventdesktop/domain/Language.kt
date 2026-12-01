package com.example.adventdesktop.domain

/**
 * Язык приложения — ОДНА настройка и на интерфейс, и на язык ответов агента (переключатель в онбординге
 * и «Настройках», хранится в `config.json`).
 *
 * Промпты ролей остаются на русском: это язык ИНСТРУКЦИЙ, и они провалидированы харнессом. Языком ОТВЕТА
 * управляет переменная — [replyDirective] в начале системного промпта и [replyReminder] в его конце и в
 * конце стадийной инструкции (правило «первым и последним» держит и слабые локальные модели).
 *
 * [promptName] — название языка в русской инструкции; [adverb] — форма «пиши …» для коротких ролей.
 */
enum class AppLanguage(val code: String, val nativeName: String, private val promptName: String, val adverb: String) {
    Ru("ru", "Русский", "русский", "по-русски"),
    En("en", "English", "английский (English)", "по-английски (in English)"),
    Es("es", "Español", "испанский (Español)", "по-испански (en español)");

    /**
     * Директива языка ответа для системного промпта. Язык интерфейса — язык по умолчанию; если человек
     * сам пишет на другом, отвечаем на его языке (исходное «Отвечай на языке пользователя» сохранено).
     */
    fun replyDirective(): String = buildString {
        append("Язык ответа по умолчанию — ").append(promptName).append(": на нём пиши весь текст для пользователя")
        if (this@AppLanguage != Ru) append(", даже когда инструкции, справка и база знаний ниже написаны по-русски")
        append(". Если пользователь сам пишет на другом языке или просит другой — отвечай на его языке.")
        if (this@AppLanguage != Ru) {
            // Статусы чек-листа и управляющие теги читает КОД — их перевод ломает разбор.
            append(" Управляющие теги в квадратных скобках и три статуса чек-листа — «нужен», «загружен», ")
            append("«проверен» — пиши РОВНО так, без перевода: их читает система. Названия документов, пункты ")
            append("планов и вариантов и весь остальной текст — на языке ответа.")
        }
    }

    /**
     * Напоминание о языке «в хвост» (конец system / конец стадийной инструкции). Для русского пусто:
     * инструкции и так на русском, и запрос остаётся байт-в-байт прежним.
     */
    fun replyReminder(): String =
        if (this == Ru) ""
        else "\n\nЯЗЫК: эта инструкция служебная, её язык не важен. Текст для пользователя пиши на языке по " +
            "умолчанию — $promptName (кроме случая, когда он сам пишет на другом языке). Теги и статусы " +
            "чек-листа не переводи."

    companion object {
        /**
         * Язык процесса для текстов, которые рождаются глубоко в слое данных (ошибки клиентов, демо-промпты)
         * и которым язык параметром не дотянуть. Выставляет слой показа при старте и смене настройки.
         * Всё, что можно собрать явно (агент, оркестратор), получает язык ПАРАМЕТРОМ — так его видно в тесте.
         */
        @Volatile
        var current: AppLanguage = Ru

        /** Код из конфига → язык; пусто/неизвестное → [Ru] (поведение до появления настройки). */
        fun byCode(code: String?): AppLanguage = entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: Ru
    }
}

/** Перевод одной строки: ключ каталога — русский исходник (gettext-подход), значения — [en] и [es]. */
data class Tr(val en: String, val es: String)

/** Каталог переводов: русская строка → [Tr]. Нет записи — показываем русский исходник (безопасный фолбэк). */
typealias Catalog = Map<String, Tr>

/**
 * Строка [ru] на языке [language] с подстановкой `{0}`, `{1}`… из [args]. Позиционные плейсхолдеры (а не
 * `%s`) — чтобы перевод мог менять порядок слов и чтобы `%`/`$` в тексте ничего не ломали.
 */
fun Catalog.text(language: AppLanguage, ru: String, vararg args: Any?): String {
    val raw = when (language) {
        AppLanguage.Ru -> ru
        AppLanguage.En -> this[ru]?.en ?: ru
        AppLanguage.Es -> this[ru]?.es ?: ru
    }
    if (args.isEmpty()) return raw
    return args.foldIndexed(raw) { i, acc, arg -> acc.replace("{$i}", arg.toString()) }
}

/**
 * Форма слова под число: русский — три формы (1 шаг / 2 шага / 5 шагов), английский и испанский — две
 * (перевод [one] для 1, перевод [many] для остального). Возвращает слово БЕЗ числа.
 */
fun Catalog.plural(language: AppLanguage, n: Int, one: String, few: String, many: String): String {
    if (language != AppLanguage.Ru) return text(language, if (n == 1) one else many)
    val mod100 = n % 100
    val mod10 = n % 10
    return when {
        mod100 in 11..14 -> many
        mod10 == 1 -> one
        mod10 in 2..4 -> few
        else -> many
    }
}

/** Доменная строка (готовые реплики оркестратора, названия этапов и режимов) на нужном языке. */
fun AppLanguage.t(ru: String, vararg args: Any?): String = DOMAIN_STRINGS.text(this, ru, *args)

/**
 * Статус пункта [checklist] в каноническом виде («нужен» / «загружен» / «проверен»). Модель обязана писать
 * статус по-русски ([AppLanguage.replyDirective]), но при ответе на английском/испанском иногда переводит
 * его — приводим к канону, иначе страж фантомного «загружен» и раскраска в UI молча перестают работать.
 * Незнакомый статус возвращается как есть.
 */
fun canonicalChecklistStatus(raw: String): String {
    val s = raw.trim().lowercase()
    return when {
        CHECK_UPLOADED.any { s.startsWith(it) } -> "загружен"
        CHECK_VERIFIED.any { s.startsWith(it) } -> "проверен"
        CHECK_NEEDED.any { s.startsWith(it) } -> "нужен"
        else -> raw.trim()
    }
}

private val CHECK_UPLOADED = listOf("загруж", "upload", "attach", "subid", "cargad", "adjunt")
private val CHECK_VERIFIED = listOf("провер", "verif", "check", "comprob", "revisad")
private val CHECK_NEEDED = listOf("нуж", "need", "requir", "missing", "neces", "requerid", "falta", "pendient")
