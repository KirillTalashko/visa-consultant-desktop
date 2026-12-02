package com.example.adventdesktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.adventdesktop.domain.FormatPref
import com.example.adventdesktop.domain.ResponseLength
import com.example.adventdesktop.domain.Tone
import com.example.adventdesktop.domain.UserProfile

/**
 * Состояние формы профиля (Day 12) — общее для онбординга и редактирования.
 *
 * Вынесено из композабла, чтобы кнопки действия жили СНАРУЖИ формы: поля скроллятся, а «Создать
 * профиль» / «Сохранить» закреплены в подвале карточки. Пока кнопка была последним элементом формы,
 * на обычной высоте окна она оказывалась под скроллом.
 */
@Stable
class ProfileFormState(initial: UserProfile) {
    var name by mutableStateOf(initial.name)
    var about by mutableStateOf(initial.about)
    var length by mutableStateOf(initial.length)
    var tone by mutableStateOf(initial.tone)
    var formats by mutableStateOf(initial.formats)
    var constraints by mutableStateOf(initial.constraints)

    fun toProfile(): UserProfile = UserProfile(
        name = name.trim(), about = about.trim(), length = length, tone = tone,
        formats = formats, constraints = constraints.trim()
    )
}

@Composable
fun rememberProfileFormState(initial: UserProfile): ProfileFormState = remember { ProfileFormState(initial) }

/** Поля профиля предпочтений: подпись над каждым полем, как в «Настройках» — без плавающих меток. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileFields(form: ProfileFormState) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Labeled(tr("Имя")) {
            AppField(form.name, { form.name = it })
        }
        Labeled(tr("О себе")) {
            AppField(
                form.about, { form.about = it },
                placeholder = tr("Например: гражданин РФ, еду впервые, турист"),
                singleLine = false, minLines = 2
            )
        }
        Labeled(tr("Длина ответа")) {
            SingleChips(ResponseLength.entries, form.length, { tr(it.title) }) { form.length = it }
        }
        Labeled(tr("Тон")) {
            SingleChips(Tone.entries, form.tone, { tr(it.title) }) { form.tone = it }
        }
        Labeled(tr("Формат ответа")) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormatPref.entries.forEach { pref ->
                    PrefChip(tr(pref.title), pref in form.formats) {
                        form.formats = if (pref in form.formats) form.formats - pref else form.formats + pref
                    }
                }
            }
        }
        Labeled(tr("Ограничения и предпочтения")) {
            AppField(
                form.constraints, { form.constraints = it },
                placeholder = tr("Например: только бесплатные источники, объясняй простыми словами"),
                singleLine = false, minLines = 2
            )
        }
    }
}

/** Подпись и её содержимое как одна группа: внутри 6–8, между группами — шаг формы. */
@Composable
private fun Labeled(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
        FieldLabel(label)
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> SingleChips(options: List<T>, selected: T, label: (T) -> String, onSelect: (T) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { option ->
            PrefChip(label(option), option == selected) { onSelect(option) }
        }
    }
}

/** Чип-переключатель профиля (§5.9): пилюля; выбранный — заливка акцентом и текст `onSecondary`. */
@Composable
private fun PrefChip(label: String, selected: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(Radii.pill),
        color = if (selected) AppColors.accent
        else hoverColor(interaction, MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(1.dp, if (selected) AppColors.accent else MaterialTheme.colorScheme.outline)
    ) {
        Text(
            label,
            Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onSecondary else AppColors.ink
        )
    }
}
