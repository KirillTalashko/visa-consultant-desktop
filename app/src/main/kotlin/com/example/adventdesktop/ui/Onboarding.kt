package com.example.adventdesktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.example.adventdesktop.domain.Account
import com.example.adventdesktop.domain.UserProfile
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Онбординг / экран входа (Day 12). Без активного аккаунта, но с сохранёнными — показываем выбор
 * (вход обратно после «Выйти»); иначе — форму создания профиля.
 *
 * Карточка плоская (волосяная граница вместо тени) и по высоте равна содержимому, но не выше окна:
 * форма скроллится внутри, а кнопки действия закреплены в подвале и видны всегда.
 */
@Composable
fun Onboarding(state: ChatState) {
    // Можно выбрать существующий аккаунт, только если ни один не активен, но они есть (после выхода).
    val canChoose = state.activeAccount == null && state.accountList.isNotEmpty()
    var creating by remember(canChoose) { mutableStateOf(!canChoose) }

    BoxWithConstraints(Modifier.fillMaxSize().padding(Space.xl), contentAlignment = Alignment.Center) {
        Surface(
            shape = RoundedCornerShape(Radii.xl),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.widthIn(max = Sizes.onboardingMaxWidth).heightIn(max = maxHeight)
        ) {
            if (creating) {
                CreateProfile(
                    state,
                    onCancel = when {
                        canChoose -> ({ creating = false })             // назад к выбору аккаунта
                        state.activeAccount != null -> ({ state.cancelOnboarding() }) // назад в чат
                        else -> null                                     // первый запуск — отменять некуда
                    }
                )
            } else {
                ChooseAccount(state, onCreateNew = { creating = true })
            }
        }
    }
}

/** Надзаголовок с названием продукта — §5.9: ЕДИНСТВЕННОЕ место в интерфейсе, где оно показывается. */
@Composable
private fun ProductOverline(state: ChatState) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            tr("AdventAI · Визовый специалист"),
            Modifier.weight(1f),
            style = MaterialTheme.typography.labelMedium,
            color = AppColors.accentText
        )
        // Язык — на первом же экране: человек, не читающий по-русски, иначе не доберётся до настроек.
        LanguageSwitcher(state, compact = true)
    }
}

@Composable
private fun CreateProfile(state: ChatState, onCancel: (() -> Unit)?) {
    val form = rememberProfileFormState(UserProfile())
    Column(Modifier.padding(vertical = OnboardingPadding)) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                .padding(horizontal = OnboardingPadding),
            verticalArrangement = Arrangement.spacedBy(Space.md)
        ) {
            ProductOverline(state)
            Text(
                if (state.accountList.isEmpty()) tr("Добро пожаловать") else tr("Новый аккаунт"),
                style = MaterialTheme.typography.displaySmall,
                color = AppColors.ink
            )
            Text(
                tr("Создайте профиль — визовый специалист подстроится под ваш стиль, формат ответов и ограничения. Профиль можно изменить в любой момент."),
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                color = AppColors.muted
            )
            Spacer(Modifier.size(Space.xs))
            ProfileFields(form)
        }
        Spacer(Modifier.size(Space.lg))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Row(
            Modifier.fillMaxWidth().padding(start = OnboardingPadding, end = OnboardingPadding, top = Space.lg),
            horizontalArrangement = Arrangement.spacedBy(Space.sm, Alignment.End),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onCancel != null) GhostButton(tr("Отмена"), onCancel)
            PrimaryButton(tr("Создать профиль"), onClick = { state.completeOnboarding(form.toProfile()) })
        }
    }
}

@Composable
private fun ChooseAccount(state: ChatState, onCreateNew: () -> Unit) {
    Column(
        Modifier.verticalScroll(rememberScrollState()).padding(OnboardingPadding),
        verticalArrangement = Arrangement.spacedBy(Space.md)
    ) {
        ProductOverline(state)
        Text(tr("С возвращением"), style = MaterialTheme.typography.displaySmall, color = AppColors.ink)
        Text(
            tr("Выберите аккаунт, чтобы продолжить, или создайте новый."),
            style = MaterialTheme.typography.bodyMedium,
            color = AppColors.muted
        )
        Spacer(Modifier.size(Space.xs))
        state.accountList.forEach { acc -> AccountRow(acc) { state.switchAccount(acc.id) } }
        SecondaryButton(tr("Создать новый профиль"), onCreateNew)
    }
}

@Composable
private fun AccountRow(account: Account, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        color = hoverColor(interaction, MaterialTheme.colorScheme.surface, MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(Radii.md),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            InitialAvatar(account.name, 30.dp)
            Spacer(Modifier.width(12.dp))
            Text(
                account.name, maxLines = 1, overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium, color = AppColors.ink
            )
        }
    }
}

/** Внутреннее поле карточки онбординга. */
private val OnboardingPadding = 32.dp
