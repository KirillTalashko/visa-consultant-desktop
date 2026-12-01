package com.example.adventdesktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Атомы интерфейса: кнопки трёх рангов, поле ввода и выпадающее меню.
 *
 * Они здесь, а не в экранах, потому что до этого каждый экран собирал их сам: главное действие
 * было акцентным прямоугольником в настройках, чернильной пилюлей в профиле и тональной кнопкой в
 * памяти; полей ввода было три разных, меню — три разных. Ранг действия теперь читается одинаково
 * везде: чернила — главное, контур — второстепенное, текст — третьестепенное.
 */

/**
 * Главное действие: чернильная пилюля (`primary`), как кнопка отправки; на ховере — акцент.
 * [danger] — необратимое действие (удаление): заливка `error`, без акцентного ховера.
 */
@Composable
internal fun PrimaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    danger: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(Radii.pill),
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant
            danger -> MaterialTheme.colorScheme.error
            hovered -> AppColors.accent
            else -> MaterialTheme.colorScheme.primary
        },
        modifier = modifier
    ) {
        ButtonLabel(
            label, compact,
            color = when {
                !enabled -> AppColors.muted
                danger -> MaterialTheme.colorScheme.onError
                hovered -> MaterialTheme.colorScheme.onSecondary
                else -> MaterialTheme.colorScheme.onPrimary
            },
            weight = FontWeight.SemiBold
        )
    }
}

/** Второстепенное действие: контур `outline` на бумаге, на ховере — заливка. */
@Composable
internal fun SecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(Radii.pill),
        color = hoverColor(interaction, MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        ButtonLabel(label, compact, color = if (enabled) AppColors.ink else AppColors.muted, weight = FontWeight.Medium)
    }
}

/** Третьестепенное действие («Отмена», «Сброс»): только текст, на ховере — мягкая подложка. */
@Composable
internal fun GhostButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    compact: Boolean = false,
    color: Color = AppColors.muted,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = RoundedCornerShape(Radii.pill),
        color = hoverColor(interaction, Color.Transparent, MaterialTheme.colorScheme.surfaceVariant),
        modifier = modifier
    ) {
        ButtonLabel(label, compact, color = if (enabled) color else color.copy(alpha = 0.5f), weight = FontWeight.Medium)
    }
}

@Composable
private fun ButtonLabel(label: String, compact: Boolean, color: Color, weight: FontWeight) {
    Text(
        label,
        Modifier.padding(horizontal = if (compact) 14.dp else 20.dp, vertical = if (compact) 7.dp else 10.dp),
        style = MaterialTheme.typography.labelLarge.copy(fontWeight = weight),
        color = color,
        maxLines = 1
    )
}

/**
 * Поле ввода: подложка, волосяная граница `outline`, R12; в фокусе граница становится акцентной —
 * так же, как у композера. [container] задаёт подложку: на белой карточке поле кремовое, внутри
 * кремового блока — белое, иначе оно сливается с фоном.
 */
@Composable
internal fun AppField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    password: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    container: Color = MaterialTheme.colorScheme.background,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Surface(
        color = container,
        shape = RoundedCornerShape(Radii.sm),
        border = BorderStroke(1.dp, if (focused) AppColors.accent else MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth()
    ) {
        Box(Modifier.padding(horizontal = 13.dp, vertical = 11.dp)) {
            if (value.isEmpty() && placeholder.isNotEmpty()) {
                Text(
                    placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = AppColors.muted.copy(alpha = 0.85f),
                    maxLines = if (singleLine) 1 else Int.MAX_VALUE
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                minLines = if (singleLine) 1 else minLines,
                interactionSource = interaction,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = AppColors.ink),
                cursorBrush = SolidColor(AppColors.accent),
                visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Подпись над полем или группой чипов. */
@Composable
internal fun FieldLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = AppColors.ink)
}

/**
 * Подтверждение необратимого действия: что именно пропадёт — словами, «Отмена» и красная кнопка
 * действия. Одно окно на все удаления (диалог, аккаунт), чтобы вопрос всегда выглядел одинаково.
 */
@Composable
internal fun ConfirmDialog(
    title: String,
    text: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        title = { Text(title, style = MaterialTheme.typography.titleLarge, color = AppColors.ink) },
        text = { Text(text, style = MaterialTheme.typography.bodyMedium, color = AppColors.muted) },
        confirmButton = { PrimaryButton(confirmLabel, onConfirm, danger = true) },
        dismissButton = { GhostButton(tr("Отмена"), onDismiss) }
    )
}

/**
 * Аватар-инициал: первая буква имени в акцентном круге.
 *
 * Стиль буквы задан целиком, с `lineHeight` в один кегль и центровкой строки: без этого `Text`
 * наследовал высоту строки основного текста (24sp при кегле 12sp), лишнее место уходило наверх —
 * и буква стояла на три пикселя ниже центра круга.
 */
@Composable
internal fun InitialAvatar(name: String?, size: Dp) {
    val fontSize = (size.value * 0.46f).sp
    Box(Modifier.size(size).background(AppColors.accent, CircleShape), contentAlignment = Alignment.Center) {
        Text(
            (name?.trim()?.firstOrNull() ?: 'П').uppercaseChar().toString(),
            color = MaterialTheme.colorScheme.onSecondary,
            style = TextStyle(
                fontFamily = Sans,
                fontWeight = FontWeight.SemiBold,
                fontSize = fontSize,
                lineHeight = fontSize,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)
            )
        )
    }
}

/**
 * Выпадающее меню: бумажная поверхность с волосяной границей, без тени. Стоковое `DropdownMenu`
 * приходит с серой подложкой и тенью — рядом с плоскими карточками оно выглядело деталью из
 * другого приложения.
 */
@Composable
internal fun AppMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        modifier = modifier,
        shape = RoundedCornerShape(Radii.md),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        content = content
    )
}

/**
 * Пункт меню — собственная строка, а не `DropdownMenuItem`: у стокового жёсткий минимум высоты
 * 48.dp (норма для пальца, не для мыши — меню из семи моделей занимало полэкрана) и потолок ширины
 * 280.dp, из-за которого пояснения режимов памяти ломались на шесть строк и слипались.
 *
 * Выбранный пункт отмечен галочкой справа, а не «✓», дописанным в текст. С [hint] пункт двухстрочный.
 */
@Composable
internal fun AppMenuItem(
    label: String,
    onClick: () -> Unit,
    color: Color = AppColors.ink,
    selected: Boolean = false,
    hint: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        color = hoverColor(interaction, Color.Transparent, MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(Radii.xs),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Space.md)
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = color)
                if (hint != null) Text(hint, style = MaterialTheme.typography.bodySmall, color = AppColors.muted)
            }
            // Место под галочку занято всегда: текст пунктов не прыгает при смене выбранного.
            Box(Modifier.size(16.dp)) {
                if (selected) Icon(Icons.Outlined.Check, null, Modifier.size(16.dp), tint = AppColors.accent)
            }
        }
    }
}
