package com.example.adventdesktop.domain

/**
 * «Писарь досье» (День 18, «оркестр») — отдельная служебная роль, которая ДЕТЕРМИНИРОВАННО извлекает факты
 * кейса из слов пользователя и обновляет [CaseFile]. Отделён от интервьюера (тот ВЕДЁТ разговор), поэтому
 * досье заполняется всегда, а не «когда модель вспомнила». Строго: факты только из реплик ПОЛЬЗОВАТЕЛЯ,
 * профиль/фон — НЕ источник. Ошибка/пусто → досье не меняется.
 */
class CaseExtractor(private val gateway: LlmGateway) {

    suspend fun update(recent: List<Message>, current: CaseFile): CaseFile {
        if (recent.none { it.role == Role.User }) return current
        val raw = runCatchingCancellable {
            gateway.complete(listOf(Message(Role.System, PROMPT), Message(Role.User, buildInput(recent, current)))).text
        }.getOrNull().orEmpty()
        return current.merge(parse(raw))
    }

    private fun buildInput(recent: List<Message>, current: CaseFile): String = buildString {
        append("ТЕКУЩЕЕ ДОСЬЕ:\n").append(current.renderBlock().ifBlank { "(пусто)" }).append("\n\n")
        append("СООБЩЕНИЯ (факты бери ТОЛЬКО из реплик «Пользователь»):\n")
        recent.takeLast(8).forEach {
            append(if (it.role == Role.User) "Пользователь" else "Агент").append(": ").append(it.text.trim()).append('\n')
        }
    }

    private fun parse(raw: String): CaseFile {
        var cf = CaseFile()
        raw.lineSequence().forEach { line ->
            val l = line.trim().removePrefix("-").removePrefix("•").trim()
            val k = l.substringBefore(':', "").trim().lowercase()
            val v = l.substringAfter(':', "").trim()
            if (k.isEmpty() || v.isEmpty()) return@forEach
            cf = when {
                k.isKey(KEY_DESTINATION) -> cf.copy(destination = v)
                k.isKey(KEY_CITIZENSHIP) -> cf.copy(citizenship = v)
                k.isKey(KEY_PURPOSE) -> cf.copy(purpose = v)
                k.isKey(KEY_TIMEFRAME) -> cf.copy(timeframe = v)
                k.isKey(KEY_TRAVELERS) -> cf.copy(travelers = v)
                k.isKey(KEY_EMPLOYMENT) -> cf.copy(employment = v)
                k.isKey(KEY_HISTORY) -> cf.copy(history = v)
                k.isKey(KEY_CITY) -> cf.copy(city = v)
                else -> cf
            }
        }
        return cf
    }

    private fun String.isKey(prefixes: List<String>): Boolean = prefixes.any { startsWith(it) }

    private companion object {
        // Ключи писарь обязан писать по-русски (см. PROMPT), но на английском/испанском диалоге модель
        // иногда переводит и их — принимаем синонимы, иначе досье молча не заполняется и приём зацикливается.
        val KEY_DESTINATION = listOf("стран", "country", "destin", "país", "pais")
        val KEY_CITIZENSHIP = listOf("граждан", "citizen", "national", "ciudadan", "nacional")
        val KEY_PURPOSE = listOf("цел", "purpose", "goal", "propósito", "proposito", "motivo", "objetivo")
        val KEY_TIMEFRAME = listOf("дат", "срок", "date", "timeframe", "when", "fecha", "plazo")
        val KEY_TRAVELERS = listOf("кто", "заявит", "путешеств", "who", "travel", "applicant", "quién", "quien", "viajer", "solicitant")
        val KEY_EMPLOYMENT = listOf("занят", "доход", "работ", "employ", "income", "job", "occupation", "empleo", "ingreso", "trabaj", "ocupaci")
        val KEY_HISTORY = listOf("отказ", "истор", "refus", "histor", "denial", "rechaz", "denegac")
        val KEY_CITY = listOf("город", "прожив", "city", "resid", "ciudad")

        val PROMPT = """
            Ты — писарь визового досье. На вход: текущее досье и последние сообщения. Извлеки факты кейса
            ТОЛЬКО из реплик «Пользователь» (реплики «Агент» — лишь контекст). НЕ выдумывай и НЕ домысливай;
            профиль, фон и прошлые диалоги — НЕ источник: бери только то, что пользователь сказал ЗДЕСЬ.
            Верни строки «ключ: значение» ТОЛЬКО для тех полей, что пользователь ЯВНО назвал. Возможные ключи:
            страна, гражданство, цель, даты, кто едет, занятость, отказы, город. Ключи пиши по-русски РОВНО так
            (даже если диалог на другом языке); значения — как их назвал пользователь, на его языке.
            «страна» — это КОНКРЕТНАЯ страна назначения (Италия, Германия…). Расплывчатое («за границу»,
            «куда-нибудь», «в Европу», регион без страны) страной НЕ считается — такое поле ПРОПУСТИ.
            Поля, которые пользователь НЕ называл, — просто НЕ выводи (не пиши «не указано», прочерк, «…» и подобное).
            Если новых фактов из слов пользователя нет — ответь одним словом: НЕТ.
        """.trimIndent()
    }
}
