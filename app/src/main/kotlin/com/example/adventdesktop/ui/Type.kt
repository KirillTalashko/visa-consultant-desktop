package com.example.adventdesktop.ui

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font as PlatformFont
import androidx.compose.ui.unit.sp
import java.io.File

/**
 * Типографика редизайна: серифные заголовки (системная Georgia), санс для интерфейса и текста
 * (Inter), моноширинный для токенов и счётчиков (JetBrains Mono).
 *
 * Inter и JetBrains Mono лежат в src/main/resources/fonts/. Если файла нет, семейство молча падает
 * на системный аналог: приложение соберётся и запустится в любом случае, просто без нужного начертания.
 *
 * Правило: серифом — только заголовки и «шапки» карточек.
 * Никогда — тело сообщений и элементы управления.
 */

private fun resFont(path: String, weight: FontWeight): Font? =
    runCatching { PlatformFont(resource = path, weight = weight) }.getOrNull()

private fun family(vararg specs: Pair<String, FontWeight>, fallback: FontFamily): FontFamily {
    val fonts = specs.mapNotNull { (path, weight) -> resFont(path, weight) }
    return if (fonts.isEmpty()) fallback else FontFamily(fonts)
}

/**
 * Засечки из системных шрифтов Windows. Раньше здесь был встроенный Newsreader, но в нём НЕТ
 * кириллицы (0 глифов в блоке U+0400): русские заголовки молча рисовались запасным гротеском —
 * а засечки в заголовках и есть главный признак этого языка. Его файлы из ресурсов удалены.
 *
 * Georgia есть в любой Windows, покрывает кириллицу и стоит запасным в стеке самого claude.ai.
 * Начертаний два (400 и 700): Medium подбирается как Regular, SemiBold — как Bold.
 */
private fun systemSerif(): FontFamily? {
    val dir = File(System.getenv("WINDIR") ?: "C:\\Windows", "Fonts")
    val fonts = listOf("georgia.ttf" to FontWeight.Normal, "georgiab.ttf" to FontWeight.Bold)
        .mapNotNull { (name, weight) ->
            File(dir, name).takeIf { it.isFile }?.let { runCatching { PlatformFont(file = it, weight = weight) }.getOrNull() }
        }
    return if (fonts.isEmpty()) null else FontFamily(fonts)
}

/** Заголовки и «документные» подписи. Не Windows или шрифт удалён — системная засечка по умолчанию. */
val Serif: FontFamily = systemSerif() ?: FontFamily.Serif

/** Интерфейс и основной текст. */
val Sans: FontFamily = family(
    "fonts/Inter-Regular.ttf" to FontWeight.Normal,
    "fonts/Inter-Medium.ttf" to FontWeight.Medium,
    "fonts/Inter-SemiBold.ttf" to FontWeight.SemiBold,
    "fonts/Inter-Bold.ttf" to FontWeight.Bold,
    fallback = FontFamily.SansSerif
)

/** Токены, счётчики, стоимость. */
val Mono: FontFamily = family(
    "fonts/JetBrainsMono-Regular.ttf" to FontWeight.Normal,
    "fonts/JetBrainsMono-Medium.ttf" to FontWeight.Medium,
    fallback = FontFamily.Monospace
)

/**
 * Шкала. Существующий код уже читает MaterialTheme.typography, поэтому новая типографика
 * доезжает до всех экранов без правок App.kt и Dialogs.kt.
 *
 *   display, headline — серифные крупные заголовки (пустое состояние, онбординг)
 *   title            — серифные заголовки диалогов, панели, карточек
 *   body             — санс: 15 сообщения, 14 списки, 12 сноски
 *   label            — санс: 13 кнопки, 12 подписи, 11 микро-лейблы
 */
val AdventTypography = Typography(
    displayLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 44.sp, lineHeight = 46.sp, letterSpacing = (-0.6).sp),
    displayMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 38.sp, lineHeight = 42.sp, letterSpacing = (-0.5).sp),
    displaySmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 37.sp, letterSpacing = (-0.4).sp),

    headlineLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 34.sp, lineHeight = 37.sp, letterSpacing = (-0.4).sp),
    headlineMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 28.sp, lineHeight = 33.sp, letterSpacing = (-0.3).sp),
    headlineSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 24.sp, lineHeight = 29.sp),

    titleLarge = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 28.sp),
    titleMedium = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 24.sp),
    // Medium, не SemiBold: у Georgia всего два начертания, и SemiBold подбирается как Bold —
    // жирная засечка в шапке карточки спорит с заголовком окна. Medium берёт Regular.
    titleSmall = TextStyle(fontFamily = Serif, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 21.sp),

    bodyLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp),

    labelLarge = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = Sans, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.6.sp)
)

/** Строка токенов и стоимости — моноширинный, вне Material-шкалы. */
val TokenStyle = TextStyle(fontFamily = Mono, fontWeight = FontWeight.Normal, fontSize = 11.sp, lineHeight = 15.sp)
