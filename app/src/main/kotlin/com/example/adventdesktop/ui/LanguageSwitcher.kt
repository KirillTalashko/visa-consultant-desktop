package com.example.adventdesktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.adventdesktop.domain.AppLanguage

/**
 * Переключатель языка: сегментированная пилюля «Русский · English · Español». Языки подписаны на самих
 * себе (а не на текущем языке интерфейса) — человек, не читающий по-русски, должен узнать свой.
 *
 * Применяется сразу, без «Сохранить»: язык — это и интерфейс, и язык ответов агента
 * ([ChatState.chooseLanguage] пересобирает агента). [compact] — коды RU / EN / ES для тесных мест.
 */
@Composable
internal fun LanguageSwitcher(state: ChatState, modifier: Modifier = Modifier, compact: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(Radii.pill),
        color = MaterialTheme.colorScheme.background,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Row(Modifier.padding(3.dp)) {
            AppLanguage.entries.forEach { language ->
                LanguageSegment(
                    label = if (compact) language.code.uppercase() else language.nativeName,
                    selected = language == state.language,
                    compact = compact,
                    onClick = { state.chooseLanguage(language) }
                )
            }
        }
    }
}

@Composable
private fun LanguageSegment(label: String, selected: Boolean, compact: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(Radii.pill),
        color = if (selected) MaterialTheme.colorScheme.primary
        else hoverColor(interaction, Color.Transparent, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            label,
            Modifier.padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 4.dp else 6.dp),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium),
            color = if (selected) MaterialTheme.colorScheme.onPrimary else AppColors.muted,
            maxLines = 1
        )
    }
}
