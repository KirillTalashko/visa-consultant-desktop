package com.example.adventdesktop.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindow
import androidx.compose.ui.window.rememberDialogState
import com.example.adventdesktop.data.ModelOption
import com.example.adventdesktop.data.Models
import com.example.adventdesktop.domain.Invariant
import com.example.adventdesktop.domain.Role
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material.icons.outlined.Close
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.HorizontalDivider

// ============================== Настройки ==============================


/**
 * Единый каркас модального окна (§5.8): скрим (клик — закрыть), карточка `surface` R22 с волосяной
 * границей, серифный заголовок + круглая кнопка-крестик, скроллируемое тело и ЗАКРЕПЛЁННЫЙ [footer].
 *
 * Кнопки действия живут в [footer], а не в теле: тело скроллится, и «Сохранить» в его конце на
 * обычной высоте окна оказывалась за нижним краем карточки — главное действие приходилось искать.
 *
 * Это ВНУТРИОКОННЫЙ модал, а не отдельное окно ОС: по прототипу диалог затемняет приложение и
 * закрывается кликом по скриму — отдельное окно так себя не ведёт.
 */
@Composable
fun ModalScaffold(
    title: String,
    onClose: () -> Unit,
    footer: (@Composable RowScope.() -> Unit)? = null,
    body: @Composable ColumnScope.() -> Unit
) {
    BoxWithConstraints(
        Modifier.fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim)
            // Клик по скриму закрывает; indication = null, чтобы фон не подсвечивался как кнопка.
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onClose),
        contentAlignment = Alignment.Center
    ) {
        val maxCardHeight = maxHeight * Layout.dialogMaxHeightFraction
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(Radii.dialog),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.padding(horizontal = Space.lg)
                .widthIn(max = Sizes.dialogMaxWidth).heightIn(max = maxCardHeight)
                // Клик по самой карточке не должен «протекать» в скрим и закрывать окно.
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
        ) {
            Column(Modifier.padding(vertical = Layout.dialogPaddingV)) {
                ModalHeader(title, onClose)
                Spacer(Modifier.height(Space.md))
                Column(
                    // weight без fill: короткое тело не растягивает карточку, длинное — скроллится.
                    // Нижнее поле — ВНУТРИ скролла: длинное тело уходит под линию подвала вплотную,
                    // а не обрывается в воздухе над ней; у короткого поле остаётся как отступ.
                    Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState())
                        .padding(start = Layout.dialogPaddingH, end = Layout.dialogPaddingH, bottom = if (footer != null) Space.lg else 0.dp),
                    verticalArrangement = Arrangement.spacedBy(Space.md),
                    content = body
                )
                if (footer != null) ModalFooter(footer)
            }
        }
    }
}

/** Шапка модального окна: серифный заголовок и круглая кнопка-крестик. */
@Composable
private fun ModalHeader(title: String, onClose: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Layout.dialogPaddingH),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, color = AppColors.ink)
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = onClose,
            interactionSource = interaction,
            shape = CircleShape,
            color = hoverColor(interaction, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.outline),
            modifier = Modifier.size(30.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.Close, tr("Закрыть"), Modifier.size(16.dp), tint = AppColors.muted)
            }
        }
    }
}

/** Закреплённый подвал модального окна: волосяная линия и ряд действий, прижатый вправо. */
@Composable
private fun ModalFooter(content: @Composable RowScope.() -> Unit) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    Row(
        Modifier.fillMaxWidth().padding(start = Layout.dialogPaddingH, end = Layout.dialogPaddingH, top = Space.md),
        horizontalArrangement = Arrangement.spacedBy(Space.sm, Alignment.End),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

/**
 * Блок внутри модального окна (§5.8): подложка `bg` на белой карточке, слабая граница, R16.
 * Заголовок и подпись разделены «·», как в прототипе.
 */
@Composable
private fun ModalBlock(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(Radii.lg),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(Space.sm)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = AppColors.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppColors.muted)
            Spacer(Modifier.height(Space.xs))
            content()
        }
    }
}

@Composable
fun SettingsDialog(state: ChatState, onClose: () -> Unit) {
    var orKey by remember { mutableStateOf(state.config.openrouterKey) }
    var dsKey by remember { mutableStateOf(state.config.deepseekKey) }
    var model by remember { mutableStateOf(state.model) }
    var devMode by remember { mutableStateOf(state.config.developerMode) }
    var darkTheme by remember { mutableStateOf(state.config.darkTheme) }
    var reducedMotion by remember { mutableStateOf(state.config.reducedMotion) }
    var proxy by remember { mutableStateOf(state.config.httpProxy) }

    ModalScaffold(
        tr("Настройки"), onClose,
        footer = {
            GhostButton(tr("Отмена"), onClose)
            PrimaryButton(tr("Сохранить"), onClick = {
                state.saveConfig(
                    state.config.copy(
                        openrouterKey = orKey.trim(), deepseekKey = dsKey.trim(), modelId = model.id,
                        developerMode = devMode, darkTheme = darkTheme, reducedMotion = reducedMotion,
                        httpProxy = proxy.trim(),
                    )
                )
                onClose()
            })
        }
    ) {
        ModalIntro(tr("Ключи хранятся локально в ~/.adventai/config.json (или берутся из переменных окружения)."))
        LabeledField(tr("Язык")) {
            LanguageSwitcher(state)
            Text(
                tr("Язык интерфейса и ответов агента. Применяется сразу."),
                style = MaterialTheme.typography.bodySmall, color = AppColors.muted
            )
        }
        LabeledField(tr("OpenRouter API-ключ")) { AppField(orKey, { orKey = it }, password = true) }
        LabeledField(tr("DeepSeek API-ключ")) { AppField(dsKey, { dsKey = it }, password = true) }
        LabeledField(tr("Модель по умолчанию")) { ModelSelector(model) { model = it } }
        LabeledField(tr("HTTP-прокси (необязательно)")) {
            AppField(proxy, { proxy = it }, placeholder = "http://127.0.0.1:10809")
            Text(
                tr("Для сетей с локальным туннелем, где прямой выход/DNS закрыты. Пусто — прямое соединение."),
                style = MaterialTheme.typography.bodySmall, color = AppColors.muted
            )
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        SettingToggle(tr("Тёмная тема"), tr("Тёмное оформление приложения."), darkTheme) { darkTheme = it }
        SettingToggle(tr("Меньше анимаций"), tr("Мгновенная прокрутка без плавных переходов."), reducedMotion) { reducedMotion = it }
        SettingToggle(tr("Режим разработчика"), tr("Показывать инженерные витрины: инструменты MCP, коннекторы, RAG."), devMode) { devMode = it }
    }
}

/** Вводный абзац модального окна: приглушённый, сразу под заголовком. */
@Composable
private fun ModalIntro(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, color = AppColors.muted)
}

/**
 * Подпись и её поле как одно целое: между ними 6, а между соседними парами — шаг тела окна (12).
 * Без группировки подпись стояла на равном расстоянии от своего поля и от чужого сверху.
 */
@Composable
private fun LabeledField(label: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        FieldLabel(label)
        content()
    }
}

/** Строка-настройка: название, пояснение и переключатель по §5.8 (трек 42×22, кнопка 18). */
@Composable
private fun SettingToggle(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.md)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = AppColors.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppColors.muted)
        }
        AppSwitch(checked, onChange)
    }
}

/**
 * Переключатель прототипа (§5.8): трек 42 × 22 меняет цвет `outline` → `accent`, белая кнопка 18
 * едет на 20. Свой, а не Material: у M3 Switch другая геометрия и её не подогнать параметрами.
 */
@Composable
internal fun AppSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    val track by animateColorAsState(if (checked) AppColors.accent else MaterialTheme.colorScheme.outline, tween(300), label = "track")
    val offset by animateDpAsState(if (checked) 20.dp else 2.dp, tween(300), label = "thumb")
    Box(
        Modifier.size(width = Sizes.switchTrackWidth, height = Sizes.switchTrackHeight)
            .background(track, RoundedCornerShape(Radii.pill))
            // toggleable, а не clickable: элемент объявляет себя переключателем и своё состояние.
            .toggleable(
                value = checked,
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = androidx.compose.ui.semantics.Role.Switch,
                onValueChange = onChange
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            Modifier.padding(start = offset).size(Sizes.switchThumb)
                .background(AppPalette.switchThumb, CircleShape)
        )
    }
}

/** Выбор модели: выглядит как [AppField] (та же подложка, граница и кегль), но открывает меню. */
@Composable
private fun ModelSelector(selected: ModelOption, onSelect: (ModelOption) -> Unit) {
    var open by remember { mutableStateOf(false) }
    fun label(option: ModelOption) = tr(option.title) + if (option.free) "  · free" else ""
    Box {
        // Кликабельность — через Surface(onClick), а не Modifier.clickable: ripple обрезается по скруглению.
        Surface(
            onClick = { open = true },
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(Radii.sm),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(label(selected), Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium, color = AppColors.ink)
                Icon(Icons.Filled.KeyboardArrowDown, null, Modifier.size(18.dp), tint = AppColors.muted)
            }
        }
        AppMenu(open, { open = false }, Modifier.widthIn(min = 260.dp)) {
            Models.all.forEach { option ->
                AppMenuItem(label(option), { onSelect(option); open = false }, selected = option == selected)
            }
        }
    }
}

// ============================== Профиль ==============================

@Composable
fun ProfileDialog(state: ChatState, onClose: () -> Unit) {
    val form = rememberProfileFormState(state.profile)
    ModalScaffold(
        tr("Профиль"), onClose,
        footer = {
            GhostButton(tr("Отмена"), onClose)
            PrimaryButton(tr("Сохранить"), onClick = { state.saveProfile(form.toProfile()); onClose() })
        }
    ) {
        ModalIntro(tr("Как ассистент должен с вами общаться — подмешивается в каждый запрос."))
        ProfileFields(form)
    }
}

// ============================== Память (отдельное окно) ==============================

@Composable
fun MemoryDialog(state: ChatState, onClose: () -> Unit) {
    var refresh by remember { mutableStateOf(0) }
    val longTerm = remember(refresh) { state.longTerm() }
    val working = remember(refresh) { state.working() }
    val profileItems = remember(longTerm) {
        longTerm.profile.lines().mapNotNull { line ->
            val t = line.trim()
            if (t.startsWith("-")) t.removePrefix("-").trim().takeIf { it.isNotEmpty() } else null
        }
    }

    ModalScaffold(
        tr("Память"), onClose,
        footer = {
            GhostButton(tr("Очистить рабочую"), { state.clearWorking(); refresh++ }, compact = true)
            GhostButton(tr("Очистить долговременную"), { state.clearLongTerm(); refresh++ }, compact = true)
            Spacer(Modifier.weight(1f))
            SecondaryButton(tr("Обновить"), { refresh++ }, compact = true)
        }
    ) {
        ModalIntro(tr("Что агент помнит о вас и текущей задаче. Память пополняется автоматически по ходу диалога; здесь можно дополнить вручную."))

        ModalBlock(tr("Долговременная память"), tr("профиль и решения · сохраняется между сессиями")) {
            SubLabel(tr("Профиль"))
            if (profileItems.isEmpty()) EmptyHint() else profileItems.forEach { Bullet(it) }
            AddRow(tr("Добавить факт о пользователе…"), tr("Добавить")) { state.addProfileFact(it); refresh++ }

            Spacer(Modifier.height(Space.xs))
            SubLabel(tr("Решения"))
            if (longTerm.decisions.isEmpty()) EmptyHint() else longTerm.decisions.forEach { Bullet(it) }
            AddRow(tr("Добавить решение / договорённость…"), tr("Добавить")) { state.addDecision(it); refresh++ }
        }

        ModalBlock(tr("Рабочая память"), tr("цель и ограничения · текущий диалог")) {
            SubLabel(tr("Цель"))
            Text(
                working.goal.ifBlank { "—" },
                style = MaterialTheme.typography.bodyMedium,
                color = if (working.goal.isBlank()) AppColors.muted else AppColors.ink
            )
            AddRow(tr("Задать / изменить цель задачи…"), tr("Задать")) { state.setGoal(it); refresh++ }

            Spacer(Modifier.height(Space.xs))
            SubLabel(tr("Ограничения"))
            if (working.constraints.isEmpty()) EmptyHint() else working.constraints.forEach { Bullet(it) }
            AddRow(tr("Добавить ограничение…"), tr("Добавить")) { state.addConstraint(it); refresh++ }
        }
    }
}

// ============================== Инварианты (отдельное окно) ==============================

@Composable
fun InvariantsDialog(state: ChatState, onClose: () -> Unit) {
    val all = state.invariants
    val builtIns = all.filter { it.builtIn }
    val userInv = all.filterNot { it.builtIn }

    ModalScaffold(tr("Правила"), onClose) {
        ModalIntro(tr("Правила, которые ассистент не имеет права нарушать. Учитываются в каждом ответе; при конфликте ассистент отказывается и объясняет причину."))

        // §5.8: у встроенных правил маркеры акцентом — они жёсткие и всегда активны.
        ModalBlock(tr("Встроенные правила"), tr("жёсткие · всегда активны")) {
            builtIns.forEach { Bullet(tr(it.text), marker = AppColors.accent) }
        }

        ModalBlock(tr("Ваши правила"), tr("бизнес-правила, ограничения, договорённости")) {
            if (userInv.isEmpty()) EmptyHint() else userInv.forEach { inv ->
                InvariantRow(inv, onToggle = { state.toggleInvariant(inv.id) }, onRemove = { state.removeInvariant(inv.id) })
            }
            AddRow(tr("Добавить правило…"), tr("Добавить")) { state.addInvariant(it) }
        }
    }
}

@Composable
private fun InvariantRow(inv: Invariant, onToggle: () -> Unit, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            inv.text,
            Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = if (inv.active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        GhostButton(if (inv.active) tr("Вкл") else tr("Выкл"), onToggle, compact = true, color = AppColors.ink)
        GhostButton(tr("Удалить"), onRemove, compact = true, color = MaterialTheme.colorScheme.error)
    }
}

// ============================== Пробное собеседование (отдельное окно) ==============================

@Composable
fun InterviewDialog(state: ChatState) {
    DialogWindow(
        onCloseRequest = { state.closeInterview() },
        state = rememberDialogState(size = DpSize(640.dp, 680.dp)),
        title = tr("Пробное собеседование")
    ) {
        AdventTheme(dark = state.config.darkTheme) {
            Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                val scroll = rememberScrollState()
                LaunchedEffect(state.interviewMessages.size, state.interviewLoading) {
                    if (state.config.reducedMotion) scroll.scrollTo(scroll.maxValue) else scroll.animateScrollTo(scroll.maxValue)
                }
                Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(tr("Пробное собеседование"), style = MaterialTheme.typography.headlineSmall, color = AppColors.ink)
                    Text(
                        tr("Тренировка с «визовым офицером». Основная задача не двигается — после окончания вернётесь на свой шаг."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        state.interviewMessages.forEach { m ->
                            val mine = m.role == Role.User
                            Text(
                                if (mine) tr("Вы") else tr("Визовый офицер"),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (mine) MaterialTheme.colorScheme.onSurfaceVariant else AppColors.accentText
                            )
                            Text(m.text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                        }
                        if (state.interviewLoading) {
                            CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        }
                    }
                    if (!state.interviewFinished) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppField(
                                state.interviewInput, { state.interviewInput = it },
                                modifier = Modifier.weight(1f),
                                placeholder = tr("Ваш ответ офицеру…"),
                                singleLine = false,
                                container = MaterialTheme.colorScheme.surface
                            )
                            PrimaryButton(
                                tr("Ответить"), { state.interviewSubmit() },
                                enabled = !state.interviewLoading && state.interviewInput.isNotBlank()
                            )
                        }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (!state.interviewFinished) {
                            GhostButton(
                                tr("Завершить и оценить"), { state.finishInterview() },
                                enabled = !state.interviewLoading && state.interviewMessages.isNotEmpty()
                            )
                        }
                        Spacer(Modifier.weight(1f))
                        SecondaryButton(tr("Вернуться к задаче"), { state.closeInterview() })
                    }
                }
            }
        }
    }
}

@Composable
private fun SubLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelMedium, color = AppColors.accentText)
}

/** Пункт списка (§5.8): маркер 5 px выровнен по ПЕРВОЙ строке текста, а не по центру абзаца. */
@Composable
private fun Bullet(text: String, marker: Color? = null) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
        Box(Modifier.padding(top = 8.dp).size(5.dp).background(marker ?: AppColors.muted, CircleShape))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = AppColors.ink)
    }
}

@Composable
private fun EmptyHint() {
    Text(tr("пока пусто"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Строка добавления внутри блока: поле на белой подложке (блок кремовый) и контурная кнопка. */
@Composable
private fun AddRow(placeholder: String, action: String, onAdd: (String) -> Unit) {
    var text by remember { mutableStateOf("") }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.sm)) {
        AppField(
            text, { text = it },
            modifier = Modifier.weight(1f),
            placeholder = placeholder,
            container = MaterialTheme.colorScheme.surface
        )
        SecondaryButton(action, { if (text.isNotBlank()) { onAdd(text.trim()); text = "" } })
    }
}
