@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.example.adventdesktop.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Rule
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.WarningAmber
import com.example.adventdesktop.domain.TunableRole
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import java.awt.Desktop
import java.net.URI
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.adventdesktop.data.LocalRun
import com.example.adventdesktop.data.Models
import com.example.adventdesktop.domain.Awaiting
import com.example.adventdesktop.domain.ConversationMeta
import com.example.adventdesktop.domain.canonicalChecklistStatus
import com.example.adventdesktop.domain.MemoryMode
import com.example.adventdesktop.domain.Message
import com.example.adventdesktop.domain.Role
import com.example.adventdesktop.domain.TokenUsage
import com.example.adventdesktop.domain.rag.CitationCheck
import com.example.adventdesktop.domain.rag.GoldAnswer
import com.example.adventdesktop.domain.rag.GoldRetrieval
import com.example.adventdesktop.domain.rag.RagAnswer
import com.example.adventdesktop.domain.rag.RagSource
import com.example.adventdesktop.domain.rag.RerankMode
import com.example.adventdesktop.domain.rag.RetrievalTrace
import com.example.adventdesktop.domain.rag.RewriteOutcome
import com.example.adventdesktop.domain.rag.Scored
import com.example.adventdesktop.domain.rag.ragLooksLikeRefusal
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.loadSvgPainter
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.animation.core.LinearEasing
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Ховер поверхности (§4 «движение сдержанное»): плавная смена тона вместо теней и вспышек.
 * Возвращает цвет для `Surface(color = …)`; источник взаимодействия отдаётся той же `Surface`.
 */
@Composable
internal fun hoverColor(source: MutableInteractionSource, idle: Color, hover: Color): Color {
    val hovered by source.collectIsHoveredAsState()
    val color by animateColorAsState(if (hovered) hover else idle, label = "hover")
    return color
}

/**
 * Колонка чтения (§4): лента и композер живут в центрированной колонке ≤ [Sizes.chatContentMaxWidth]
 * с крупными полями — так длинный ответ агента читается как страница, а не как таблица во всю ширину.
 */
@Composable
private fun ReadingColumn(content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = Sizes.chatContentMaxWidth).fillMaxWidth()) { content() }
    }
}

@Composable
fun App(state: ChatState) {
    var showSettings by remember { mutableStateOf(false) }
    var showMemory by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showInvariants by remember { mutableStateOf(false) }

    AdventTheme(dark = state.config.darkTheme) {
        // §5.8: модальные окна — оверлей ВНУТРИ приложения (скрим затемняет его), а не окна ОС,
        // поэтому весь экран и модалы живут в одном Box.
        Box(Modifier.fillMaxSize()) {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (state.needsOnboarding) {
                Onboarding(state)
            } else {
                Row(Modifier.fillMaxSize()) {
                    Sidebar(
                        state, Modifier.width(Sizes.sidebarWidth).fillMaxHeight(),
                        onSettings = { showSettings = true },
                        onMemory = { showMemory = true },
                        onProfile = { showProfile = true },
                        onInvariants = { showInvariants = true }
                    )
                    VerticalDivider(color = MaterialTheme.colorScheme.outline)
                    ChatPane(state, Modifier.weight(1f).fillMaxHeight())
                }
            }
        }
        if (showSettings) SettingsDialog(state) { showSettings = false }
        if (showMemory) MemoryDialog(state) { showMemory = false }
        if (showProfile) ProfileDialog(state) { showProfile = false }
        if (showInvariants) InvariantsDialog(state) { showInvariants = false }
        if (state.interviewOpen) InterviewDialog(state)
        if (state.mcpDialogOpen) McpToolsDialog(state)
        if (state.connectorsOpen) ConnectorsDialog(state)
        if (state.rag.ragOpen) RagDialog(state)
        if (state.localLlm.localLlmOpen) LocalLlmDialog(state)
        }
    }
}

@Composable
private fun Sidebar(
    state: ChatState,
    modifier: Modifier,
    onSettings: () -> Unit,
    onMemory: () -> Unit,
    onProfile: () -> Unit,
    onInvariants: () -> Unit
) {
    Column(
        modifier = modifier.background(AppColors.sidebar)
            .padding(vertical = Layout.sidebarPaddingV, horizontal = Layout.sidebarPaddingH),
        verticalArrangement = Arrangement.spacedBy(Layout.sidebarBlockGap)
    ) {
        // §5.1: название продукта в интерфейсе не дублируется — сайдбар начинается со свитчера аккаунта.
        // Единственное место, где показывается имя продукта, — надзаголовок онбординга (§5.9).
        AccountSwitcher(state, onProfile)

        // «Новая сессия» — кнопка-контур: прозрачный фон, граница `outline`, на ховере заливка бумаги.
        val newInteraction = remember { MutableInteractionSource() }
        Surface(
            onClick = { state.newConversation() },
            interactionSource = newInteraction,
            color = hoverColor(newInteraction, Color.Transparent, MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(Radii.sm),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(vertical = 11.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.Add, null, Modifier.size(16.dp), tint = AppColors.ink)
                Spacer(Modifier.width(Space.sm))
                Text(tr("Новая сессия"), color = AppColors.ink, style = MaterialTheme.typography.labelLarge)
            }
        }

        Text(
            tr("ДИАЛОГИ"),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 0.4.sp,
            color = AppColors.muted,
            modifier = Modifier.padding(start = Space.sm, top = Space.xs)
        )

        // Удаление — через подтверждение: диалог стирается с диска без корзины, а крестик стоит
        // вплотную к строке, по которой кликают, чтобы её открыть.
        var deleteTarget by remember { mutableStateOf<ConversationMeta?>(null) }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Layout.sidebarItemGap)) {
            items(state.conversationList, key = { it.id }) { meta ->
                ConversationRow(
                    title = meta.title,
                    active = meta.id == state.current?.id,
                    onOpen = { state.open(meta.id) },
                    onDelete = { deleteTarget = meta }
                )
            }
        }
        deleteTarget?.let { target ->
            ConfirmDialog(
                title = tr("Удалить диалог?"),
                text = tr("Диалог «{0}» будет удалён без возможности восстановления.", target.title),
                confirmLabel = tr("Удалить"),
                onConfirm = { state.deleteConversation(target.id); deleteTarget = null },
                onDismiss = { deleteTarget = null }
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        // Три одинаковые строки, а не «одна во всю ширину + две половинки»: один ритм с диалогами выше.
        Column(verticalArrangement = Arrangement.spacedBy(Layout.sidebarItemGap)) {
            SidebarButton(tr("Правила"), Icons.AutoMirrored.Outlined.Rule, onInvariants, Modifier.fillMaxWidth())
            SidebarButton(tr("Память"), Icons.Outlined.Memory, onMemory, Modifier.fillMaxWidth())
            SidebarButton(tr("Настройки"), Icons.Outlined.Settings, onSettings, Modifier.fillMaxWidth())
        }
    }
}

/**
 * Айтем списка диалогов: активный — заливка `secondaryContainer` с короткой акцентной полоской слева
 * (не рамкой вокруг), ✕ проявляется только на ховере, чтобы список оставался спокойным.
 */
@Composable
private fun ConversationRow(title: String, active: Boolean, onOpen: () -> Unit, onDelete: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    // Цвета читаются в composable-контексте: внутри drawBehind это уже DrawScope, не composition.
    val accent = AppColors.accent
    Surface(
        onClick = onOpen,
        interactionSource = interaction,
        color = when {
            active -> MaterialTheme.colorScheme.secondaryContainer
            hovered -> MaterialTheme.colorScheme.surfaceVariant
            else -> Color.Transparent
        },
        shape = RoundedCornerShape(Radii.sm),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            // Полоска рисуется ВНУТРИ строки, поверх заливки. Позади `Surface` её закрывала сама
            // заливка — наружу торчали только уголки. Места в ряду она не занимает: текст активного
            // пункта стоит на той же вертикали, что и у остальных.
            Modifier.drawBehind {
                if (active) {
                    val width = Sizes.activeIndicator.toPx()
                    val inset = Layout.activeIndicatorInset.toPx()
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(0f, inset),
                        size = Size(width, size.height - inset * 2),
                        cornerRadius = CornerRadius(width / 2)
                    )
                }
            },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                Modifier.weight(1f).padding(start = Space.md, top = 9.dp, bottom = 9.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = if (active) MaterialTheme.colorScheme.onSecondaryContainer else AppColors.ink
            )
            DeleteButton(visible = hovered, onDelete)
            Spacer(Modifier.width(Space.sm))
        }
    }
}

/** Крестик строки диалога: место занимает всегда (ряд не «прыгает»), но виден только под курсором. */
@Composable
private fun DeleteButton(visible: Boolean, onDelete: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val alpha by animateFloatAsState(if (visible) 1f else 0f, label = "delete")
    Surface(
        onClick = onDelete,
        interactionSource = interaction,
        shape = CircleShape,
        color = hoverColor(interaction, Color.Transparent, MaterialTheme.colorScheme.outline),
        modifier = Modifier.size(24.dp).alpha(alpha)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(Icons.Outlined.Close, tr("Удалить диалог"), Modifier.size(14.dp), tint = AppColors.muted)
        }
    }
}

@Composable
private fun AccountSwitcher(state: ChatState, onProfile: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth()) {
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = { open = true },
            interactionSource = interaction,
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(Radii.sm),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(Modifier.padding(horizontal = 10.dp, vertical = Space.sm), verticalAlignment = Alignment.CenterVertically) {
                InitialAvatar(state.activeAccount?.name, Sizes.avatar)
                Spacer(Modifier.width(Space.sm))
                // §5.1: только имя пользователя, без второй строки-роли.
                Column(Modifier.weight(1f)) {
                    Text(
                        state.activeAccount?.name ?: tr("Профиль"),
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                        style = MaterialTheme.typography.labelLarge, color = AppColors.ink
                    )
                }
                Icon(Icons.Filled.KeyboardArrowDown, null, Modifier.size(16.dp), tint = AppColors.muted)
            }
        }
        AppMenu(open, { open = false }, Modifier.widthIn(min = 220.dp)) {
            state.accountList.forEach { acc ->
                AppMenuItem(
                    acc.name, { state.switchAccount(acc.id); open = false },
                    selected = acc.id == state.activeAccount?.id
                )
            }
            HorizontalDivider(Modifier.padding(vertical = Space.xs), color = MaterialTheme.colorScheme.outlineVariant)
            AppMenuItem(tr("Профиль…"), { onProfile(); open = false })
            AppMenuItem(tr("Новый аккаунт"), { state.startNewAccount(); open = false })
            HorizontalDivider(Modifier.padding(vertical = Space.xs), color = MaterialTheme.colorScheme.outlineVariant)
            AppMenuItem(tr("Выйти"), { state.logout(); open = false })
            AppMenuItem(tr("Удалить аккаунт"), { confirmDelete = true; open = false }, color = MaterialTheme.colorScheme.error)
        }
        if (confirmDelete) {
            val acc = state.activeAccount
            ConfirmDialog(
                title = tr("Удалить аккаунт?"),
                text = tr("Аккаунт «{0}» и все его данные (диалоги, память, профиль, документы) будут удалены без возможности восстановления.", acc?.name ?: "—"),
                confirmLabel = tr("Удалить"),
                onConfirm = { acc?.let { state.deleteAccount(it.id) }; confirmDelete = false },
                onDismiss = { confirmDelete = false }
            )
        }
    }
}

/** Низ сайдбара: строка с линейной иконкой и приглушённым текстом; на ховере — заливка бумаги. */
@Composable
private fun SidebarButton(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        color = hoverColor(interaction, Color.Transparent, MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(Radii.xs),
        modifier = modifier
    ) {
        Row(
            Modifier.padding(horizontal = Space.md, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(Space.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, Modifier.size(16.dp), tint = AppColors.muted)
            Text(label, style = MaterialTheme.typography.labelLarge, color = AppColors.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ChatPane(state: ChatState, modifier: Modifier) {
    Column(modifier) {
        Row(
            Modifier.fillMaxWidth()
                .padding(horizontal = Layout.paneHeaderH, vertical = Layout.paneHeaderV),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                state.current?.title ?: tr("Визовый специалист"),
                Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.titleMedium,
                color = AppColors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            // §5.7: выбрана локальная модель → отметка в шапке панели, а не в ряду композера.
            if (state.model.local) {
                Spacer(Modifier.weight(1f))
                Text(
                    tr("· локально, без облака"),
                    style = MaterialTheme.typography.labelMedium,
                    color = AppColors.accentText
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (state.messages.isEmpty() && !state.loading) {
                // Горизонт — только за пустым экраном: под лентой его линии шли бы сквозь текст ответов.
                SkylineBackdrop()
                EmptyState(state)
            } else {
                val listState = rememberLazyListState()
                val taskActive = state.task != null
                val count = state.messages.size + if (taskActive) 2 else if (state.loading) 1 else 0
                LaunchedEffect(count, state.task?.awaiting, state.loading) {
                    if (count > 0) {
                        if (state.config.reducedMotion) listState.scrollToItem(count - 1)
                        else listState.animateScrollToItem(count - 1)
                    }
                }
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = Layout.feedPaddingH, end = Layout.feedPaddingH,
                        top = Layout.feedPaddingTop, bottom = Layout.feedPaddingBottom
                    ),
                    verticalArrangement = Arrangement.spacedBy(Sizes.messageGap)
                ) {
                    items(state.messages) { ReadingColumn { MessageView(it) } }
                    when {
                        taskActive -> {
                            item { ReadingColumn { TaskStatusLine(state) } }
                            item { ReadingColumn { TaskInlineActions(state) } }
                        }
                        state.loading -> item { ReadingColumn { PassportLoader(state.config.reducedMotion) } }
                    }
                }
            }
        }

        state.error?.let { message ->
            Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                Text(message, Modifier.padding(horizontal = Layout.feedPaddingH, vertical = Space.sm), color = MaterialTheme.colorScheme.onErrorContainer, style = MaterialTheme.typography.bodySmall)
            }
        }

        Composer(state)
    }
}

/**
 * Орнамент «маршрут» над приветствием: пунктирная дуга акцентом, точки на концах и силуэт самолёта,
 * едущий по траектории 8 с зациклённо. При «Меньше анимаций» самолёт стоит в начале маршрута.
 *
 * Это элемент колонки с собственным размером, а не слой во весь экран: слоем дуга проходила сквозь
 * заголовок и чипы-подсказки, потому что её координаты считались от панели, а текст — от центра.
 */
@Composable
private fun RouteOrnament(reducedMotion: Boolean, modifier: Modifier = Modifier) {
    val accent = AppColors.accent
    val t by if (reducedMotion) remember { mutableStateOf(0f) }
    else rememberInfiniteTransition(label = "route").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(8000, easing = LinearEasing), RepeatMode.Restart),
        label = "plane"
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val dot = 3.5.dp.toPx()
        // Дуга от левого нижнего угла к правому, с подъёмом; контрольная точка выше холста,
        // чтобы вершина кривой пришлась на его верхнюю кромку.
        val start = Offset(dot, h - dot)
        val end = Offset(w - dot, h * 0.55f)
        val ctrl = Offset(w * 0.5f, -h * 0.55f)
        val path = Path().apply {
            moveTo(start.x, start.y)
            quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
        }
        drawPath(
            path = path,
            color = accent,
            style = Stroke(
                width = 1.5.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 7.dp.toPx()))
            )
        )
        drawCircle(accent, radius = dot, center = start)
        drawCircle(accent, radius = dot, center = end)

        // Точка на квадратичной кривой в момент t и касательная в ней — самолёт смотрит по ходу.
        val u = 1f - t
        val px = u * u * start.x + 2f * u * t * ctrl.x + t * t * end.x
        val py = u * u * start.y + 2f * u * t * ctrl.y + t * t * end.y
        val dx = 2f * u * (ctrl.x - start.x) + 2f * t * (end.x - ctrl.x)
        val dy = 2f * u * (ctrl.y - start.y) + 2f * t * (end.y - ctrl.y)
        val angle = Math.toDegrees(kotlin.math.atan2(dy, dx).toDouble()).toFloat()
        val wing = 6.dp.toPx()
        rotate(angle, pivot = Offset(px, py)) {
            val plane = Path().apply {
                moveTo(px + wing, py)
                lineTo(px - wing, py - wing * 0.7f)
                lineTo(px - wing * 0.45f, py)
                lineTo(px - wing, py + wing * 0.7f)
                close()
            }
            drawPath(plane, color = accent)
        }
    }
}

/**
 * Фон пустого состояния: линейный горизонт из `nyc-skyline.svg`, прижатый к нижней кромке ленты.
 * Цвет линий — акцент текущей темы (в SVG обводки заданы `currentColor`).
 * Если ресурса нет — просто ничего не рисуем: фон декоративен и не должен ронять экран.
 */
@Composable
private fun SkylineBackdrop() {
    val density = LocalDensity.current
    val painter = remember(density) {
        runCatching {
            val loader = object {}.javaClass.classLoader ?: return@runCatching null
            loader.getResourceAsStream("nyc-skyline.svg")?.use { loadSvgPainter(it, density) }
        }.getOrNull()
    }
    if (painter != null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Image(
                painter = painter,
                contentDescription = null,
                // Маска: внизу рисунок виден, к верхним 45 % растворяется. Башни высокие и без неё
                // доходили до приветствия — линии шли сквозь заголовок. Offscreen нужен, чтобы
                // DstIn вычитал прозрачность из самого рисунка, а не из фона под ним.
                modifier = Modifier.fillMaxWidth().alpha(0.16f)
                    .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.verticalGradient(0f to Color.Transparent, 0.45f to Color.Transparent, 1f to Color.Black),
                            blendMode = BlendMode.DstIn
                        )
                    },
                contentScale = ContentScale.FillWidth,
                alignment = Alignment.BottomCenter,
                colorFilter = ColorFilter.tint(AppColors.accent)
            )
        }
    }
}

/** Пустое состояние: орнамент-маршрут, крупное serif-приветствие и чипы-подсказки. */
@Composable
private fun EmptyState(state: ChatState) {
    Column(
        Modifier.fillMaxSize().padding(horizontal = Layout.feedPaddingH),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RouteOrnament(state.config.reducedMotion, Modifier.size(width = 220.dp, height = 44.dp).alpha(0.7f))
        Spacer(Modifier.size(Space.xl))
        val name = state.activeAccount?.name?.trim().orEmpty()
        Text(
            if (name.isEmpty()) tr("Рады снова вас видеть") else tr("Рады снова вас видеть, {0}", name),
            style = MaterialTheme.typography.displayMedium,
            color = AppColors.ink,
            // Длинное имя переносит заголовок на вторую строку — без центровки она встала бы влево.
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(Space.md))
        Text(
            tr("Опишите ситуацию — разберём документы, сроки и риски."),
            style = MaterialTheme.typography.bodyLarge,
            color = AppColors.muted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.size(Space.xl))
        // §5.2: клик по подсказке ПОДСТАВЛЯЕТ текст в композер, но не отправляет.
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.sm, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(Space.sm)
        ) {
            listOf(
                tr("Какие документы нужны?"), tr("Сроки оформления"),
                tr("Риски отказа"), tr("Проверить мой пакет")
            ).forEach { hint ->
                HintChip(hint) { state.input = hint }
            }
        }
    }
}

/** Чип-подсказка пустого состояния: пилюля с волосяной границей, на ховере — заливка бумаги. */
@Composable
private fun HintChip(text: String, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        // Заливка бумагой, а не прозрачность: чип стоит поверх линий горизонта и должен их перекрывать.
        color = hoverColor(interaction, MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.surface),
        shape = CircleShape,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Text(
            text,
            Modifier.padding(horizontal = Space.lg, vertical = 9.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun Composer(state: ChatState) {
    // Композер стоит в ТОЙ ЖЕ колонке, что и лента: одно поле слева/справа и один максимум ширины,
    // поэтому его рамка продолжает край текста ответа и пузыря пользователя.
    Box(Modifier.fillMaxWidth().padding(horizontal = Layout.feedPaddingH), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = Sizes.chatContentMaxWidth).fillMaxWidth()
                .padding(top = Layout.composerOuterTop, bottom = Layout.composerOuterBottom)
        ) {
            val interaction = remember { MutableInteractionSource() }
            val focused by interaction.collectIsFocusedAsState()
            Surface(
                shape = RoundedCornerShape(Radii.xl),
                color = MaterialTheme.colorScheme.surface,
                // §5.7: в фокусе рамка 1.5 акцентом. Толщина меняется вместе с цветом, поэтому
                // обводка не сдвигает содержимое — граница рисуется внутрь скруглённой формы.
                border = BorderStroke(if (focused) 1.5.dp else 1.dp, if (focused) AppColors.accent else MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    Modifier.padding(
                        vertical = Layout.composerInnerV,
                        horizontal = Layout.composerInnerH
                    )
                ) {
                    // BasicTextField, а не Material TextField: у того жёсткий минимум высоты 56.dp и
                    // свои поля 16.dp, из-за которых композер был в полтора раза выше заданного.
                    val hint = if (state.task?.awaiting == Awaiting.ANSWER) tr("Ответьте на уточняющие вопросы…") else tr("Спросите визового специалиста…")
                    BasicTextField(
                        value = state.input,
                        onValueChange = { state.input = it },
                        interactionSource = interaction,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = AppColors.ink),
                        cursorBrush = SolidColor(AppColors.accent),
                        modifier = Modifier.fillMaxWidth()
                            .heightIn(min = Layout.composerFieldMin, max = Layout.composerFieldMax)
                            .padding(horizontal = Layout.composerFieldInsetH, vertical = Layout.composerFieldInsetV)
                            .onPreviewKeyEvent { e ->
                                if (e.key == Key.Enter && e.type == KeyEventType.KeyDown && !e.isShiftPressed) { state.submitComposer(); true } else false
                            },
                        decorationBox = { field ->
                            Box {
                                if (state.input.isEmpty()) {
                                    Text(hint, style = MaterialTheme.typography.bodyLarge, color = AppColors.muted.copy(alpha = 0.85f))
                                }
                                field()
                            }
                        }
                    )
                    Row(
                        Modifier.fillMaxWidth().padding(top = Space.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.sm)
                    ) {
                        AttachButton(state)
                        // Инженерные витрины (MCP/коннекторы) — только в режиме разработчика (Настройки).
                        if (state.config.developerMode) {
                            IconActionButton(Icons.Outlined.Extension, tr("Инструменты MCP"), { state.connectMcp() }, enabled = !state.mcpConnecting, busy = state.mcpConnecting)
                            IconActionButton(Icons.Outlined.Tune, tr("Коннекторы агента"), { state.openConnectors() })
                            IconActionButton(Icons.Outlined.Storage, tr("Индексация знаний (RAG)"), { state.rag.openRag() })
                            IconActionButton(Icons.Outlined.Memory, tr("Локальная LLM"), { state.localLlm.openLocalLlm() })
                        }
                        DropdownChip(tr(state.model.title), Models.all, { tr(it.title) }, selected = { it == state.model }) { state.chooseModel(it) }
                        MemoryChip(state)
                        // Счётчик — единственный гибкий элемент ряда: в узком окне сжимается он, а не
                        // кнопка отправки (раньше её выдавливало за край композера).
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                            if (state.sessionTokens > 0) {
                                val cost = if (state.sessionCost > 0) " · $%.4f".format(state.sessionCost) else ""
                                Text(
                                    tr("{0} ток.{1}", grouped(state.sessionTokens), cost),
                                    style = TokenStyle,
                                    color = AppColors.muted,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        SendButton(state)
                    }
                }
            }
            Row(
                Modifier.padding(top = Space.sm, start = Space.md),
                horizontalArrangement = Arrangement.spacedBy(Space.xs),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (state.hasKey) tr("Enter — отправить · Shift+Enter — перенос") else tr("Нет ключа — откройте «Настройки» или задайте переменную окружения"),
                    style = TokenStyle.copy(fontFamily = Sans),
                    color = AppColors.muted
                )
                // Эффект режима памяти виден сразу при выборе, а не после следующей отправки.
                if (state.memoryDropped > 0) {
                    Text(
                        tr("· вне окна: {0} реплик", state.memoryDropped),
                        style = TokenStyle.copy(fontFamily = Sans),
                        color = StatusColors.missing
                    )
                }
            }
        }
    }
}

/** Первичное действие: круглая кнопка тёмными чернилами (`primary`), иконка — `onPrimary`. */
@Composable
private fun SendButton(state: ChatState) {
    val enabled = !state.loading && state.input.isNotBlank()
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Surface(
        onClick = { state.submitComposer() },
        enabled = enabled,
        interactionSource = interaction,
        shape = CircleShape,
        // §5.7: чернильная кнопка (`primary`), на ховере заливка становится акцентной.
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant
            hovered -> AppColors.accent
            else -> MaterialTheme.colorScheme.primary
        },
        modifier = Modifier.size(Sizes.sendButton)
    ) {
        Box(contentAlignment = Alignment.Center) {
            val tint = if (enabled) MaterialTheme.colorScheme.onPrimary else AppColors.muted
            if (state.loading) {
                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = tint)
            } else {
                Icon(Icons.Filled.ArrowUpward, tr("отправить"), Modifier.size(20.dp), tint = tint)
            }
        }
    }
}

/**
 * Атом UI-kit: круглая иконка-кнопка вторичного действия (линейная иконка · круглый ховер · 34.dp).
 * Сжимает 4 почти одинаковых кнопки композера (MCP/коннекторы/RAG/локальная LLM) в один параметризованный вызов.
 * `SendButton` НЕ входит — он первичный (тёмная заливка `primary`, 38.dp): отдельная семантика, а не булев флаг.
 */
@Composable
private fun IconActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
    busy: Boolean = false,
) {
    val interaction = remember { MutableInteractionSource() }
    Surface(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = CircleShape,
        color = hoverColor(interaction, Color.Transparent, MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (busy) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 1.5.dp, color = AppColors.accent)
            else Icon(icon, contentDescription, Modifier.size(19.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/** Окно «Локальная LLM» (День 26): запрос к локальной модели (Ollama) + прогон 3 запросов разной сложности. */
@Composable
private fun LocalLlmDialog(state: ChatState) {
    AlertDialog(
        // Единый шаблон окна (§5): бумага, xl-скругление, плоскость (tonalElevation = 0).
        shape = RoundedCornerShape(Radii.xl),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        onDismissRequest ={ state.localLlm.closeLocalLlm() },
        confirmButton = { TextButton(onClick = { state.localLlm.closeLocalLlm() }) { Text(tr("Закрыть")) } },
        title = { Text(tr("Локальная LLM (Ollama)")) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    tr("Локальная LLM отвечает прямо на вашей машине через Ollama (localhost:11434) — бесплатно и приватно, без облака. Нужны запущенная «ollama serve» и «ollama pull <модель>»."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface
                )
                state.localLlm.localLlmNote?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = AppColors.accent)
                }
                if (state.localLlm.localLlmModels.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr("Модель:"), style = MaterialTheme.typography.labelLarge)
                        DropdownChip(state.localLlm.localLlmModel, state.localLlm.localLlmModels, { it }) { state.localLlm.localLlmModel = it }
                    }
                } else {
                    OutlinedTextField(
                        value = state.localLlm.localLlmModel, onValueChange = { state.localLlm.localLlmModel = it },
                        label = { Text(tr("Модель Ollama (список пуст — впиши вручную)")) }, singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = state.localLlm.localLlmPrompt, onValueChange = { state.localLlm.localLlmPrompt = it },
                    label = { Text(tr("Ваш запрос")) }, maxLines = 4, modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.localLlm.localLlmRunSamples() },
                        enabled = !state.localLlm.localLlmRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Прогнать 3 запроса")) }
                    TextButton(
                        onClick = { state.localLlm.localLlmAsk() },
                        enabled = !state.localLlm.localLlmRunning && state.localLlm.localLlmPrompt.isNotBlank()
                    ) { Text(tr("Спросить своё")) }
                    if (state.localLlm.localLlmRunning) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                }
                state.localLlm.localLlmResults.forEach { LocalLlmResultCard(it) }

                // === День 29 — оптимизация под задачу (до vs после) ===
                HorizontalDivider()
                Text(tr("День 29 · Оптимизация под задачу (до vs после)"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                Text(
                    tr("Настройте локальную модель под конкретный кейс и сравните ДО/ПОСЛЕ. «До» — общий промпт и дефолты Ollama; «После» — задачный шаблон + ваши параметры (temperature · max tokens · context window). Метрики: задержка, токены, throughput (ток/с). Чтобы сравнить квантование — установите другой квант (напр. ollama pull qwen2.5:7b-instruct-q8_0), выберите его в «Модель» выше и прогоните снова."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(value = state.localLlm.optTask, onValueChange = { state.localLlm.optTask = it }, label = { Text(tr("Задача (запрос)")) }, maxLines = 3, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = state.localLlm.optSystem, onValueChange = { state.localLlm.optSystem = it }, label = { Text(tr("Промпт-шаблон «После» (под кейс)")) }, maxLines = 10, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Temp: %.2f".format(state.localLlm.optTemperature), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Slider(value = state.localLlm.optTemperature, onValueChange = { state.localLlm.optTemperature = it }, valueRange = 0f..1f, modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = state.localLlm.optMaxTokens, onValueChange = { state.localLlm.optMaxTokens = it.filter(Char::isDigit) }, label = { Text("Max tokens") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = state.localLlm.optNumCtx, onValueChange = { state.localLlm.optNumCtx = it.filter(Char::isDigit) }, label = { Text("Context window") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { state.localLlm.optimizeCompare() }, enabled = !state.localLlm.optRunning && state.localLlm.optTask.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)) { Text(tr("Сравнить: до vs после")) }
                    if (state.localLlm.optRunning) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                }
                state.localLlm.optBefore?.let { OptRunCard(tr("До — общий промпт + дефолты"), it, tuned = false) }
                state.localLlm.optAfter?.let { OptRunCard(tr("После — шаблон под кейс + тюнинг"), it, tuned = true) }
                val optB = state.localLlm.optBefore
                val optA = state.localLlm.optAfter
                if (optB != null && optA != null) {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(tr("Разница (до → после)"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
                            Text(tr("• Скорость: {0} → {1} мс · throughput {2} → {3} ток/с.", optB.ms, optA.ms, "%.0f".format(optB.tokPerSec), "%.0f".format(optA.tokPerSec)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(tr("• Ресурсы: выход {0} → {1} ток. (лимит max tokens + короткий шаблон обычно снижают расход и ускоряют).", optB.evalTokens, optA.evalTokens), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            Text(tr("• Качество — оцените глазами: задачный шаблон даёт строгий формат (нумерованный список без воды)."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }

                // === День 30 — обращение к приватному LLM-сервису по HTTP ===
                HorizontalDivider()
                Text(tr("День 30 · Обращение к сервису по HTTP"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                Text(
                    tr("Приложение как HTTP-клиент к приватному LLM-сервису. Подними сервис (gradlew runLocalLlmService), укажи URL и токен. URL — любой: localhost, IP в сети (подними с LLM_HOST=0.0.0.0) или домен. «Прогнать 3 вопроса» — батч по сети; «Нагрузка ×6» — лимиты (429 rate-limit / 503 занят)."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(value = state.service.serviceUrl, onValueChange = { state.service.serviceUrl = it }, label = { Text(tr("URL сервиса")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = state.service.serviceToken, onValueChange = { state.service.serviceToken = it }, label = { Text(tr("Токен (LLM_AUTH_TOKEN, если задан)")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { state.service.serviceHealth() }, enabled = !state.service.serviceRunning, colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)) { Text("GET /health") }
                    Button(onClick = { state.service.serviceChat() }, enabled = !state.service.serviceRunning, colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)) { Text("POST /chat") }
                    if (state.service.serviceRunning) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { state.service.serviceRunSamples() }, enabled = !state.service.serviceRunning, colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)) { Text(tr("Прогнать 3 вопроса")) }
                    TextButton(onClick = { state.service.serviceBurst() }, enabled = !state.service.serviceRunning) { Text(tr("Нагрузка ×6")) }
                }
                if (state.service.serviceLog.isNotEmpty()) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(Radii.md), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(tr("Ответы сервиса (свежие сверху):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                TextButton(onClick = { state.service.clearServiceLog() }) { Text(tr("очистить"), style = MaterialTheme.typography.labelSmall) }
                            }
                            state.service.serviceLog.asReversed().forEach { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface) }
                        }
                    }
                }
            }
        }
    )
}

/** Карточка одного ответа локальной LLM: сложность, промпт, ответ и метрики (задержка, токены). */
@Composable
private fun LocalLlmResultCard(r: LocalLlmPanelState.LocalLlmResult) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Radii.md),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                tr("Сложность: {0}", r.level),
                style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = AppColors.accent
            )
            Text("❓ ${r.prompt}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                (if (r.error) "⚠️ " else "💬 ") + r.answer,
                style = MaterialTheme.typography.bodyMedium,
                color = if (r.error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            if (!r.error) {
                Text(
                    tr("⏱ {0} мс · токены: вход {1}, выход {2}, всего {3}", r.ms, r.promptTokens, r.completionTokens, r.totalTokens),
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/** День 29 — карточка одного прогона (до/после): метрики (задержка, ток/с, токены) + текст ответа. */
@Composable
private fun OptRunCard(label: String, r: LocalRun, tuned: Boolean) {
    val accent = if (tuned) AppColors.accent else MaterialTheme.colorScheme.onSurfaceVariant
    ResultCard {
        Text(label, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = accent)
        Text(
            tr("⏱ {0} мс · {1} ток/с · вход {2} / выход {3} ток.", r.ms, "%.0f".format(r.tokPerSec), r.promptTokens, r.evalTokens),
            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        ExpandableText(r.text, collapsedLines = 6)
    }
}

/** Окно «Индексация знаний (RAG)» (День 21): построить индекс, сравнить 2 стратегии chunking, найти. */
@Composable
private fun RagDialog(state: ChatState) {
    AlertDialog(
        // Единый шаблон окна (§5): бумага, xl-скругление, плоскость (tonalElevation = 0).
        shape = RoundedCornerShape(Radii.xl),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        onDismissRequest ={ state.rag.closeRag() },
        confirmButton = { TextButton(onClick = { state.rag.closeRag() }) { Text(tr("Закрыть")) } },
        title = { Text(tr("Индексация знаний (RAG)")) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 600.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Вводная рамка — mental model простыми словами.
                Text(
                    tr("RAG = агент отвечает по ВАШИМ документам со ссылками, а не из общей памяти модели. Ниже 3 шага."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface
                )
                state.rag.ragNote?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = AppColors.accent)
                }

                // === Шаг 1 — индекс ===
                Text(tr("Шаг 1 · Построить индекс базы"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                Text(
                    tr("База знаний → чанки → эмбеддинги → SQLite-индекс с метаданными. Документов в корпусе: {0}.", state.rag.ragDocCount),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ConnectorToggleRow(
                    tr("Эмбеддер: Ollama (nomic-embed-text)"),
                    if (state.ragUseOllama) tr("локально, 768-мерные вектора; нужна запущенная Ollama") else tr("выключено → офлайн-фолбэк (hashing, без сети)"),
                    state.ragUseOllama
                ) { state.chooseRagEmbedder(it) }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.rag.buildIndex() },
                        enabled = !state.rag.ragBuilding,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Построить индекс")) }
                    if (state.rag.ragBuilding) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text(state.rag.ragProgress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                state.rag.ragComparison?.let { RagComparisonTable(it) }

                // === Шаг 2 — спросить, сравнить два режима ===
                HorizontalDivider()
                Text(tr("Шаг 2 · Спросить — и сравнить два режима"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                Text(
                    tr("Один вопрос — два ответа. Без RAG: из общей памяти модели (без источника, может ошибиться или выдумать). С RAG: по найденным фрагментам вашей базы, со ссылками; если данных нет — честно скажет."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                RagPipelineControls(state)
                OutlinedTextField(
                    value = state.rag.ragQuery, onValueChange = { state.rag.ragQuery = it },
                    label = { Text(tr("Вопрос")) }, singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.rag.ragCompare() },
                        enabled = state.rag.ragComparison != null && !state.rag.ragAnswering,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Спросить в обоих режимах")) }
                    if (state.rag.ragAnswering) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = { state.rag.askNegativeExample() }, enabled = state.rag.ragComparison != null && !state.rag.ragAnswering) {
                        Text(tr("Пример: вопрос не из базы"), style = MaterialTheme.typography.labelSmall)
                    }
                }
                val rag = state.rag.ragAnswerRag
                val plain = state.rag.ragAnswerPlain
                // Ловушка: С RAG отказался, а Без RAG всё равно ответил → плашка «это выдумка» прямо на карточке.
                val plainInvented = rag != null && plain != null &&
                    ragLooksLikeRefusal(rag.text) && !ragLooksLikeRefusal(plain.text)
                plain?.let {
                    RagAnswerCard(
                        it, warn = true, whatIs = tr("из общей памяти модели — без источника"),
                        note = if (plainInvented) tr("⚠ Похоже на выдумку: в вашей базе данных на этот вопрос нет, но модель всё равно ответила уверенно.") else null
                    )
                }
                rag?.let { RagAnswerCard(it, warn = false, whatIs = tr("по вашей базе — со ссылками на источники")) }
                if (rag != null && rag.sources.isNotEmpty()) RagEvidence(rag.sources, ragLooksLikeRefusal(rag.text))
                state.rag.ragTrace?.let { RagTraceView(it) }
                if (rag != null && plain != null) {
                    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(tr("В чём разница"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
                            if (plainInvented) {
                                Text(tr("• Этого нет в вашей базе. С RAG честно отказался, а Без RAG выдумал правдоподобный ответ. Ровно ради этого и нужен RAG."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            } else {
                                Text(tr("• С RAG опирается на {0} фрагмент(ов) вашей базы (выше). Без RAG — 0 источников, ответ из общей памяти модели.", rag.sources.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(tr("• Если ответа в базе нет — С RAG честно откажет, а Без RAG может выдумать. Проверьте кнопкой «Пример: вопрос не из базы»."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                // === Шаг 3 — сравнение качества на 10 контрольных вопросах ===
                HorizontalDivider()
                Text(tr("Шаг 3 · Проверить на 10 контрольных вопросах"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)

                Text(
                    tr("А. Насколько хорошо работает ПОИСК (без участия LLM). Прогоняем 10 вопросов и смотрим, находит ли поиск ПРАВИЛЬНЫЙ документ, чтобы по нему ответить. Сравниваем старый поиск (День 22) и новый (День 23: умная нарезка + реранк + порог). Чем лучше поиск — тем реже промахи и меньше мусора на вопросах, которых в базе нет."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.rag.runGoldRetrieval() },
                        enabled = state.rag.ragComparison != null && !state.rag.goldRetrievalRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Сравнить поиск (без/с фильтром)")) }
                    if (state.rag.goldRetrievalRunning) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text(state.rag.goldRetrievalProgress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (state.rag.goldRetrieval.isNotEmpty()) GoldRetrievalView(state.rag.goldRetrieval)

                Text(
                    tr("Б. Качество ОТВЕТОВ в обоих режимах (нужен LLM): с RAG — ответ со ссылкой + отказ на ловушке; без RAG — без ссылок, на ловушке выдумка."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.rag.runGoldAnswers() },
                        enabled = state.rag.ragComparison != null && !state.rag.goldRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Прогнать ответы (10 вопросов)")) }
                    if (state.rag.goldRunning) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text(state.rag.goldProgress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (state.rag.goldAnswers.isNotEmpty()) GoldAnswersView(state.rag.goldAnswers)

                // === День 24 — обязательные цитаты/источники + режим «не знаю» ===
                HorizontalDivider()
                Text(tr("День 24 · Цитаты, источники и «не знаю»"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                Text(
                    tr("Каждый ответ С RAG обязан нести источники (файл › раздел · chunk_id) и дословные цитаты из базы. Если релевантность ниже порога — ассистент отвечает «не знаю» и просит уточнить (не выдумывает). Прогон проверяет по 10 вопросам: есть ли источники, есть ли цитаты и совпадает ли смысл ответа с цитатами (отдельная модель-судья, метрика Faithfulness)."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.rag.runCitationEval() },
                        enabled = state.rag.ragComparison != null && !state.rag.citationEvalRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Проверить цитаты и источники (10 вопросов)")) }
                    if (state.rag.citationEvalRunning) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text(state.rag.citationEvalProgress, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (state.rag.citationChecks.isNotEmpty()) CitationEvalView(state.rag.citationChecks)

                // === День 28 — RAG локально vs облако ===
                HorizontalDivider()
                Text(tr("День 28 · RAG локально vs облако"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                Text(
                    tr("Один и тот же ЛОКАЛЬНЫЙ retrieval (эмбеддер nomic-embed-text) → ответ генерируют две модели: локальная (Ollama) и облачная. Локальная колонка — RAG полностью без облака. Сравните качество, скорость (задержку) и стабильность."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(tr("Локальная модель:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    val localModels = state.localLlm.localLlmModels.ifEmpty { listOf(state.rag.ragLocalModel) }
                    DropdownChip(state.rag.ragLocalModel, localModels, { it }) { state.rag.ragLocalModel = it }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { state.rag.ragCompareLocalVsCloud() },
                        enabled = state.rag.ragComparison != null && !state.rag.ragVsRunning,
                        colors = ButtonDefaults.buttonColors(containerColor = AppColors.accent)
                    ) { Text(tr("Ответить: локаль vs облако")) }
                    if (state.rag.ragVsRunning) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                }
                RagVsView(state)
            }
        }
    )
}

/** День 28 — сравнение RAG-ответа локальной и облачной модели поверх ОДНОГО локального retrieval. */
@Composable
private fun RagVsView(state: ChatState) {
    val local = state.rag.ragVsLocal
    val cloud = state.rag.ragVsCloud
    if (local == null && cloud == null) return
    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        if (local?.answer != null && cloud?.answer != null) {
            val faster = if (local.ms <= cloud.ms) tr("локальная") else tr("облачная")
            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(tr("Оценка"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
                    Text(tr("• Скорость: локальная {0} мс · облачная {1} мс → быстрее {2}.", local.ms, cloud.ms, faster), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(tr("• Контекст идентичен (общий локальный retrieval) — различается только генератор ответа."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    Text(tr("• Качество/стабильность оцените глазами: оба ответа опираются на одни источники ниже; локаль пиньована на русский."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
        local?.let { RagVsCard(it, localCol = true) }
        cloud?.let { RagVsCard(it, localCol = false) }
        val sources = local?.answer?.sources?.takeIf { it.isNotEmpty() } ?: cloud?.answer?.sources.orEmpty()
        if (sources.isNotEmpty()) RagEvidence(sources, refused = false)
    }
}

/** Одна колонка сравнения (локальная/облачная): модель · задержка · токены + текст ответа. */
@Composable
private fun RagVsCard(r: RagPanelState.RagVsResult, localCol: Boolean) {
    val accent = if (localCol) AppColors.accent else MaterialTheme.colorScheme.onSurfaceVariant
    ResultCard {
        val head = (if (localCol) "⚡ " else "☁ ") + r.label +
            (r.answer?.let { tr(" · {0} мс · {1} ток.", r.ms, it.usage?.total ?: 0) } ?: "")
        Text(head, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = accent)
        when {
            !r.available -> Text(r.error ?: tr("недоступно"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            r.error != null -> Text(tr("Ошибка: {0}", r.error), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            r.answer != null -> {
                if (r.answer.abstained) Text(tr("🚫 режим «не знаю» — контекст слабее порога"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                ExpandableText(r.answer.text, collapsedLines = 6)
            }
        }
    }
}

private fun rerankLabel(m: RerankMode): String = when (m) {
    RerankMode.OFF -> tr("Выкл"); RerankMode.HEURISTIC -> tr("Эвристика"); RerankMode.LLM -> "LLM"
}

private fun hitMark(h: Boolean?): String = when (h) { true -> "✓"; false -> "✗"; else -> "—" }

/** Настройки улучшенного поиска (День 23): стратегия, реранк, query rewrite, порог отсечения. */
@Composable
private fun RagPipelineControls(state: ChatState) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Улучшенный поиск (День 23)"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Стратегия:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                DropdownChip(state.rag.ragStrategy, listOf("contextual", "structural", "fixed"), { it }) { state.rag.ragStrategy = it }
                Text(tr("Реранк:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                DropdownChip(rerankLabel(state.rag.ragRerank), RerankMode.entries.toList(), { rerankLabel(it) }) { state.rag.ragRerank = it }
            }
            ConnectorToggleRow("Query rewrite (LLM)", tr("переписать вопрос в поисковый запрос перед эмбеддингом"), state.rag.ragRewrite) { state.rag.ragRewrite = it }
            if (state.rag.ragRewrite) RewriteStatusLine(state.rag.ragTrace)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(tr("Порог: %.2f").format(state.rag.ragFloor), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Slider(value = state.rag.ragFloor, onValueChange = { state.rag.ragFloor = it }, valueRange = 0f..1f, modifier = Modifier.weight(1f))
            }
        }
    }
}

/**
 * Индикатор под тумблером «Query rewrite»: по последнему прогону показывает, ПЕРЕПИСАЛ ли LLM запрос,
 * вернул то же или вызов упал — чтобы наглядно видеть, что тумблер реально что-то делает.
 */
@Composable
private fun RewriteStatusLine(t: RetrievalTrace?) {
    val onVar = MaterialTheme.colorScheme.onSurfaceVariant
    val (text, color) = when (t?.rewrite) {
        null, RewriteOutcome.OFF ->
            tr("включён — задайте вопрос и запустите поиск, чтобы увидеть результат") to onVar
        RewriteOutcome.REWRITTEN ->
            tr("✏ переписал: «{0}» → «{1}»", t.originalQuery, t.usedQuery) to AppColors.accent
        RewriteOutcome.UNCHANGED ->
            tr("✔ вернул то же (вопрос уже краткий — переписывать нечего)") to onVar
        RewriteOutcome.FAILED ->
            tr("⚠ вызов не удался (сеть/лимит) — искали по исходному вопросу") to MaterialTheme.colorScheme.error
    }
    Text(text, style = MaterialTheme.typography.labelSmall, color = color, modifier = Modifier.padding(start = 4.dp))
}

/** Трейс второго этапа: переписанный запрос + top-K ДО (cosine) и ПОСЛЕ (реранк+фильтр) — видно реордер/отсев. */
@Composable
private fun RagTraceView(t: RetrievalTrace) {
    @Composable
    fun hits(list: List<Scored>, color: androidx.compose.ui.graphics.Color) = list.forEach { s ->
        Text("  %.3f · %s › %s".format(s.score, s.chunk.meta.source, s.chunk.meta.section.ifBlank { "-" }), style = MaterialTheme.typography.labelSmall, color = color)
    }
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(Radii.md), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(tr("Второй этап поиска (реранк + фильтр)"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
            when (t.rewrite) {
                RewriteOutcome.REWRITTEN -> Text("Query rewrite: «${t.originalQuery}» → «${t.usedQuery}»", style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                RewriteOutcome.UNCHANGED -> Text(tr("Query rewrite включён, но запрос не изменился (вопрос уже краткий)."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                RewriteOutcome.FAILED -> Text(tr("Query rewrite не сработал (сеть/лимит) — искали по исходному вопросу."), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                RewriteOutcome.OFF -> {}
            }
            Text(tr("Пул: {0} → после порога: {1} (отсёк {2}) → в ответ: {3}", t.poolSize, t.survived, t.droppedByFilter, t.after.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(tr("top-K ДО (сырой cosine):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            hits(t.before, MaterialTheme.colorScheme.onSurface)
            Text(tr("top-K ПОСЛЕ (реранк+фильтр):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (t.after.isEmpty()) Text(tr("  — пусто: нерелевантно → честный отказ"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
            else hits(t.after, AppColors.accent)
        }
    }
}

/** Сравнение качества поиска по набору: понятная сводка + разбор «старый поиск → новый поиск». */
@Composable
private fun GoldRetrievalView(items: List<GoldRetrieval>) {
    val pos = items.filter { !it.q.isNegative }
    val baseHit = pos.count { it.baseHit == true }
    val impHit = pos.count { it.improvedHit == true }
    val fixedCount = pos.count { it.baseHit != true && it.improvedHit == true }
    val neg = items.firstOrNull { it.q.isNegative }
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(tr("Итог: старый поиск → новый поиск"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
            Text(
                tr("Нашли ПРАВИЛЬНЫЙ документ: было {0} из {1} → стало {2} из {1}", baseHit, pos.size, impHit) +
                    if (fixedCount > 0) tr(" (починено вопросов: {0}).", fixedCount) else ".",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface
            )
            neg?.let {
                Text(
                    tr("Вопрос-ловушка (ответа в базе нет): старый поиск притащил {0} лишних кусок(ов) — по ним модель могла бы выдумать; новый — {1}", it.baseSources.size, it.improvedSources.size) + if (it.improvedSources.isEmpty()) tr(" (ничего → агент честно откажется).") else ".",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface
                )
            }
            HorizontalDivider()
            items.forEach { r -> GoldRetrievalRow(r) }
        }
    }
}

/** Одна строка сравнения поиска: вопрос + какой документ нужен + вердикт «было → стало» (без шумных списков). */
@Composable
private fun GoldRetrievalRow(r: GoldRetrieval) {
    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
        Text("#${r.q.id}. ${r.q.question}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        if (r.q.isNegative) {
            Text(
                tr("В базе ответа нет. Было: нашёл {0} лишних кусок(ов) → стало: {1}", r.baseSources.size, r.improvedSources.size) +
                    if (r.improvedSources.isEmpty()) tr(" (ничего → отказ)") else "",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            val flipped = r.baseHit != true && r.improvedHit == true
            val verdict = when {
                flipped -> tr("починено: раньше не находили → теперь находим")
                r.improvedHit == true -> tr("нашли (было и осталось верно)")
                else -> tr("не нашли")
            }
            Text(
                tr("Нужен: {0} · было {1} → стало {2} — {3}", r.q.sources.joinToString(" / "), hitMark(r.baseHit), hitMark(r.improvedHit), verdict),
                style = MaterialTheme.typography.labelSmall,
                color = if (flipped) AppColors.accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Карточка ответа одного режима: ярлык, техстрока, текст, обязательные источники (+chunk_id) и цитаты (День 24). */
@Composable
private fun RagAnswerCard(a: RagAnswer, warn: Boolean, whatIs: String, note: String? = null) {
    val accent = if (warn) MaterialTheme.colorScheme.error else AppColors.accent
    ResultCard {
        Text("${a.mode} — $whatIs", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = accent)
        if (a.abstained) Text(tr("🚫 режим «не знаю» — контекст слабее порога, ответ не выдумывается"), fontWeight = FontWeight.Medium, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
        note?.let { Text(it, fontWeight = FontWeight.Medium, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error) }
        val toks = a.usage?.let { tr("{0} ток.", it.total) } ?: "—"
        val ctx = if (a.contextChars > 0) tr("контекст {0} симв.", a.contextChars) else tr("без контекста базы")
        Text("$toks · $ctx", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        ExpandableText(a.text, collapsedLines = 6)
        if (a.sources.isNotEmpty()) {
            Text(tr("Источники (файл › раздел · chunk_id):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            a.sources.forEach { s ->
                Text("[${s.n}] %.3f · %s › %s · %s".format(s.score, s.source, s.section, s.chunkId), style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
            }
        }
        if (a.citations.isNotEmpty()) {
            Text(tr("Цитаты (дословно из источников):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            a.citations.forEach { c ->
                Text("[${c.n}] «${c.quote}»", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** «На чём основан ответ С RAG»: фрагменты базы, что ушли в контекст. При отказе честно поясняем, почему. */
@Composable
private fun RagEvidence(sources: List<RagSource>, refused: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            if (refused)
                tr("Поиск всё равно вернул ближайшие фрагменты, но ни один не отвечает на вопрос — поэтому С RAG честно сказал «нет данных». (Векторный поиск всегда отдаёт k ближайших; отсечь нерелевантное помогает порог близости и reranking — День 23.)")
            else
                tr("На чём основан ответ С RAG (эти выдержки из вашей базы дописаны в запрос):"),
            style = MaterialTheme.typography.labelSmall,
            color = if (refused) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
        )
        sources.forEach { s ->
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(Radii.md), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("[${s.n}] %s › %s · %s · %.3f".format(s.source, s.section, s.chunkId, s.score), style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                    ExpandableText(s.text, collapsedLines = 3)
                }
            }
        }
    }
}

/** День 24: сводка «источники / цитаты / смысл совпал» по набору + разбор по каждому вопросу (и ловушка → «не знаю»). */
@Composable
private fun CitationEvalView(items: List<CitationCheck>) {
    val pos = items.filter { !it.q.isNegative }
    val withSources = pos.count { it.sourcesPresent }
    val withQuotes = pos.count { it.quotesPresent }
    val faithful = pos.count { it.faithful == true }
    val neg = items.firstOrNull { it.q.isNegative }
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(tr("Итог (по {0} содержательным вопросам)", pos.size), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
            Text(tr("• источники есть: {0} из {1}", withSources, pos.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(tr("• цитаты есть: {0} из {1}", withQuotes, pos.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(tr("• смысл ответа опирается на источники (Faithfulness): {0} из {1}", faithful, pos.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
            neg?.let {
                Text(
                    tr("• вопрос-ловушка (в базе нет ответа): ") + if (it.abstained) tr("ответил «не знаю» ✓") else tr("НЕ воздержался ✗"),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (it.abstained) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.error
                )
            }
            HorizontalDivider()
            items.forEach { c -> CitationEvalRow(c) }
        }
    }
}

/** Одна строка проверки Дня 24: вопрос + вердикт + сам ответ, источники (chunk_id) и цитаты (для наглядности). */
@Composable
private fun CitationEvalRow(c: CitationCheck) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(Radii.md), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("#${c.q.id}. ${c.q.question}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
            val line = if (c.expectedAbstain) {
                tr("ловушка → ") + if (c.abstained) tr("«не знаю» ✓") else tr("ответил ✗ (должен был воздержаться)")
            } else {
                tr("источники {0} · цитаты {1} · смысл {2}", hitMark(c.sourcesPresent), hitMark(c.quotesPresent), hitMark(c.faithful)) +
                    if (c.abstained) tr(" · «не знаю» (контекст слабый)") else ""
            }
            Text(line, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = if (c.pass) AppColors.accent else MaterialTheme.colorScheme.error)

            Text(tr("Ответ:"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ExpandableText(c.answer.text, collapsedLines = 3)

            if (c.answer.sources.isNotEmpty()) {
                Text(tr("Источники (файл › раздел · chunk_id):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                c.answer.sources.forEach { s ->
                    Text("[${s.n}] %.3f · %s › %s · %s".format(s.score, s.source, s.section, s.chunkId), style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
                }
            }
            if (c.answer.citations.isNotEmpty()) {
                Text(tr("Цитаты (дословно):"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                c.answer.citations.forEach { q ->
                    Text("[${q.n}] «${q.quote}»", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

/** Итог прогона набора (Вариант B): сводка-история + разбор по вопросам (вердикт С RAG / Без RAG + ответы). */
@Composable
private fun GoldAnswersView(items: List<GoldAnswer>) {
    val positives = items.filter { !it.q.isNegative }
    val withSources = positives.count { it.ragHasSources }
    val onTarget = positives.count { it.ragOnTarget == true }
    val neg = items.firstOrNull { it.q.isNegative }
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(tr("Итог сравнения"), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
            Text(
                tr("• С RAG: {0} из {1} ответов со ссылками, из них {2} по нужному источнику.", withSources, positives.size, onTarget) +
                    (neg?.let { tr("  На ловушке: {0}.", if (it.ragRefused) tr("честно отказался") else tr("ответил — проверьте")) } ?: ""),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                tr("• Без RAG: 0 ответов со ссылками.") +
                    (neg?.let { tr("  На ловушке: {0}.", if (it.plainRefused) tr("отказался") else tr("выдумал ответ")) } ?: ""),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface
            )
            HorizontalDivider()
            items.forEach { GoldAnswerRow(it) }
        }
    }
}

/** Одна строка разбора: вопрос + короткий вердикт по обоим режимам + раскрытие обоих ответов. */
@Composable
private fun GoldAnswerRow(a: GoldAnswer) {
    val ragMark = when {
        a.q.isNegative -> if (a.ragRefused) tr("✓ честный отказ") else tr("⚠ ответил (данных нет)")
        a.ragOnTarget == true -> tr("✓ по нужному источнику")
        a.ragHasSources -> tr("⚠ со ссылкой, но не на нужный документ")
        else -> tr("✗ без источника")
    }
    val plainMark = when {
        a.q.isNegative -> if (a.plainRefused) tr("отказался") else tr("выдумал")
        else -> tr("без ссылок")
    }
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("#${a.q.id}. ${a.q.question}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
        Text(tr("С RAG: {0}   ·   Без RAG: {1}", ragMark, plainMark), style = MaterialTheme.typography.labelSmall, color = AppColors.accent)
        ExpandableText(tr("С RAG — {0}", a.rag.text), collapsedLines = 2)
        ExpandableText(tr("Без RAG — {0}", a.plain.text), collapsedLines = 2)
    }
}

/** Таблица сравнения 2 стратегий chunking: метрика | fixed | structural. */
@Composable
private fun RagComparisonTable(cmp: RagComparisonView) {
    @Composable
    fun row(label: String, fixed: String, structural: String, contextual: String, header: Boolean = false) {
        val weight = if (header) FontWeight.SemiBold else FontWeight.Normal
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, Modifier.weight(1.5f), style = MaterialTheme.typography.labelSmall, fontWeight = weight, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(fixed, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, fontWeight = weight)
            Text(structural, Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, fontWeight = weight)
            Text(contextual, Modifier.weight(1.1f), style = MaterialTheme.typography.labelSmall, fontWeight = weight, color = if (header) AppColors.accent else Color.Unspecified)
        }
    }
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val f = cmp.fixed
            val s = cmp.structural
            val c = cmp.contextual
            row("", "fixed", "structural", "contextual★", header = true)
            row(tr("чанков"), "${f.chunks}", "${s.chunks}", "${c.chunks}")
            row(tr("ср. символов"), "${f.avgChars}", "${s.avgChars}", "${c.avgChars}")
            row(tr("ср. токенов"), "${f.avgTokens}", "${s.avgTokens}", "${c.avgTokens}")
            row(tr("разделов"), "${f.sections}", "${s.sections}", "${c.sections}")
            row(tr("время, мс"), "${f.buildMs}", "${s.buildMs}", "${c.buildMs}")
            Text(
                tr("★ contextual — боевая стратегия (День 23): границы по разделам + размер/overlap + хлебные крошки «документ › раздел» в тексте чанка (эмбеддится с темой). Она — по умолчанию для ответов; fixed/structural остались для сравнения."),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/** Строка-коннектор с переключателем (как в панели коннекторов: название + описание + ползунок). */
@Composable
private fun ConnectorToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    // Тот же переключатель и та же типографика, что в «Настройках», — а не стоковый Material Switch.
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.md)) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = AppColors.ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = AppColors.muted)
        }
        AppSwitch(checked, onChange)
    }
}

/**
 * Строка установленного скилла БЕЗ переключателя — информационная: название + описание + бейдж «установлен».
 * Для dev-скиллов Claude Code (напр. рефакторинг): это не рантайм-источник инструментов агента, а факт установки,
 * поэтому переключателя нет (пустой тумблер вводил бы в заблуждение).
 */
@Composable
private fun InstalledSkillRow(title: String, subtitle: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape) {
            Text(
                tr("установлен"),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

/**
 * Атом UI-kit: «бумажная карточка» (§5) — `surface` + волосяная граница + скругление md, во всю ширину.
 * Единый каркас для всех блоков результатов (Opt/Connector/RagVs/RagAnswer/сводки/цитаты/логи): цветом
 * теперь отличается только заголовок-метка внутри, а не подложка — плоскость вместо тонированных плашек.
 */
@Composable
private fun ResultCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Radii.md),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(Space.md), verticalArrangement = Arrangement.spacedBy(Space.xs), content = content)
    }
}

/** Результат одного прогона коннектора (MCP/Skill): токены, след вызовов и ответ. */
@Composable
private fun ConnectorResultView(label: String, run: ConnectorRun?) {
    if (run == null) return
    ResultCard {
        val toks = run.usage?.let { "prompt ${it.prompt} · total ${it.total}" } ?: "—"
        Text(tr("{0} · токены: {1}", label, toks), fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
        run.steps.forEach { Text(it.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        ExpandableText(run.reply, collapsedLines = 5)
    }
}

/** Окно «Коннекторы агента» (День 20): переключатели MCP/Skill + сравнение на одном вопросе (токены). */
@Composable
private fun ConnectorsDialog(state: ChatState) {
    AlertDialog(
        // Единый шаблон окна (§5): бумага, xl-скругление, плоскость (tonalElevation = 0).
        shape = RoundedCornerShape(Radii.xl),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        onDismissRequest ={ state.closeConnectors() },
        confirmButton = { TextButton(onClick = { state.closeConnectors() }) { Text(tr("Закрыть")) } },
        title = { Text(tr("Коннекторы агента")) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    tr("Источники инструментов агента. MCP грузит схемы тулзов в КАЖДЫЙ запрос; Skill + CLI — локально, по требованию (дешевле по токенам)."),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ConnectorToggleRow("MCP — visa-info", tr("удалённый сервер: актуальные требования, поиск, дайджест"), state.mcpEnabled) { state.setMcpEnabled(it) }
                ConnectorToggleRow(tr("MCP — server-everything (стороннее)"), tr("локальный npx-сервер по stdio: echo, add… (второй MCP через маршрутизатор)"), state.extraMcpEnabled) { state.setExtraMcpEnabled(it) }
                HorizontalDivider()
                ConnectorToggleRow(tr("RAG в агенте"), tr("внутренняя база знаний (50 док.): выдержки + источники в ответах агента"), state.ragInAgentEnabled) { state.setRagInAgentEnabled(it) }
                HorizontalDivider()
                ConnectorToggleRow(tr("Skill — документы"), tr("локально: visa-cli docs (проверка приложенных файлов)"), state.skillDocsEnabled) { state.setSkillDocsEnabled(it) }
                ConnectorToggleRow(tr("Skill — автоулучшение промтов"), tr("локально: анализ диалогов и точечные предложения"), state.skillPromptTuneEnabled) { state.setSkillPromptTuneEnabled(it) }
                InstalledSkillRow(
                    tr("Skill — рефакторинг архитектуры"),
                    tr("Claude Code · SOLID/DRY/KISS: детект платформы, Mikado-цепочки, рой агентов (.claude/skills/refactor-architecture)")
                )
                Text(
                    tr("Установлено скиллов: 3 — документы · автоулучшение промтов · рефакторинг архитектуры"),
                    style = MaterialTheme.typography.labelMedium, color = AppColors.accent, fontWeight = FontWeight.SemiBold
                )
                HorizontalDivider()
                Text(tr("Сравнить на одном вопросе:"), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                OutlinedTextField(
                    value = state.connectorAsk,
                    onValueChange = { state.connectorAsk = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(tr("Вопрос агенту")) },
                    maxLines = 3
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { state.askViaMcp() }, enabled = !state.connectorRunning) { Text(tr("Через MCP")) }
                    TextButton(onClick = { state.askViaSkill() }, enabled = !state.connectorRunning) { Text(tr("Через Skill")) }
                    if (state.connectorRunning) {
                        CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        state.connectorVia?.let { Text(tr("идёт через {0}…", it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    }
                }
                ConnectorResultView("MCP", state.connectorMcpRun)
                ConnectorResultView("Skill + CLI", state.connectorSkillRun)
                val m = state.connectorMcpRun?.usage?.prompt
                val s = state.connectorSkillRun?.usage?.prompt
                if (m != null && s != null) {
                    val ratio = if (s > 0) "%.1f×".format(m.toDouble() / s) else "—"
                    Text(tr("Δ prompt-токенов: MCP {0} vs Skill {1} — MCP дороже в {2}", m, s, ratio), fontWeight = FontWeight.SemiBold, color = AppColors.accent)
                }

                // --- День 20: навык автоулучшения промтов (предложения с подтверждением) ---
                if (state.skillPromptTuneEnabled) {
                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(tr("Автоулучшение промтов"), fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                        TextButton(onClick = { state.analyzePrompts() }, enabled = !state.promptTuneRunning) { Text(tr("Проанализировать")) }
                        if (state.promptTuneRunning) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                    }
                    state.promptTuneNote?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    state.promptProposals.forEach { p ->
                        val roleName = TunableRole.byId(p.role)?.displayName?.let { tr(it) } ?: p.role
                        Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(Radii.md), border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(roleName, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelMedium, color = AppColors.accent)
                                Text(tr("Добавить: {0}", p.add), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(tr("Почему: {0}", p.why), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    TextButton(onClick = { state.applyProposal(p) }) { Text(tr("Применить")) }
                                    TextButton(onClick = { state.dismissProposal(p) }) { Text(tr("Отклонить")) }
                                }
                            }
                        }
                    }
                    val pers = state.personalization
                    if (pers.isNotEmpty()) {
                        Text(tr("Активная персонализация ({0}):", pers.size), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        pers.forEach {
                            Text("• [${TunableRole.byId(it.role)?.displayName?.let { n -> tr(n) } ?: it.role}] ${it.add}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                        }
                        TextButton(onClick = { state.resetPersonalization() }) { Text(tr("Сбросить персонализацию")) }
                    }
                }
            }
        }
    )
}

/** Окно с результатом подключения к MCP: статус соединения и список доступных инструментов (День 16). */
@Composable
private fun McpToolsDialog(state: ChatState) {
    AlertDialog(
        // Единый шаблон окна (§5): бумага, xl-скругление, плоскость (tonalElevation = 0).
        shape = RoundedCornerShape(Radii.xl),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        onDismissRequest ={ state.closeMcpDialog() },
        confirmButton = { TextButton(onClick = { state.closeMcpDialog() }) { Text(tr("Закрыть")) } },
        title = { Text(tr("Инструменты MCP")) },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when {
                    state.mcpConnecting -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = AppColors.accent)
                        Text(tr("Подключаюсь к MCP-серверу…"))
                    }
                    state.mcpError != null -> Text(tr("Ошибка: {0}", state.mcpError), color = MaterialTheme.colorScheme.error)
                    else -> {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(Radii.md),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                // Реально подключённые серверы — по меткам [server] в описаниях (их ставит McpRouter).
                                val byServer = state.mcpTools.groupingBy {
                                    Regex("^\\[(.+?)]").find(it.description.orEmpty())?.groupValues?.get(1) ?: ""
                                }.eachCount().filterKeys { it.isNotEmpty() }
                                if (state.extraMcpEnabled && byServer.isNotEmpty()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.CheckCircle, null, Modifier.size(14.dp), tint = AppColors.accent)
                                        Text(tr("Подключено MCP-серверов: {0}", byServer.size), color = AppColors.accent, fontWeight = FontWeight.SemiBold)
                                    }
                                    byServer.forEach { (srv, n) ->
                                        Text(tr("• {0} — тулзов: {1}", srv, n), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (state.mcpEnabled && !byServer.containsKey("visa-info")) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Outlined.WarningAmber, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                                            Text(
                                                tr("visa-info ({0}) не ответил — нет сети/DNS до VPS. Локальные серверы работают.", state.mcpServerUrl),
                                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                } else {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Outlined.CheckCircle, null, Modifier.size(14.dp), tint = AppColors.accent)
                                        Text(
                                            if (state.mcpIsRemote) tr("Удалённый MCP-сервер · развёрнут, работает 24/7")
                                            else tr("Локальный MCP-сервер (подпроцесс)"),
                                            color = AppColors.accent, fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(state.mcpServerUrl, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        tr("Инструменты ниже получены С СЕРВЕРА: {0}", state.mcpTools.size),
                                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        state.mcpTools.forEach { tool ->
                            Column {
                                Text("• ${tool.name}", fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                                tool.description?.let {
                                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                tool.inputSchema?.let {
                                    Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        HorizontalDivider()
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TextButton(onClick = { state.checkConnection() }, enabled = !state.mcpChecking) {
                                Text(tr("Проверить связь"))
                            }
                            if (state.mcpChecking) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                            }
                            state.mcpCheckResult?.let {
                                Text(it, color = AppColors.accent, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (state.extraMcpEnabled) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                TextButton(onClick = { state.testExtraMcp() }, enabled = !state.mcpExtraTesting) {
                                    Text(tr("Тест-прогон tools (echo, get-sum)"))
                                }
                                if (state.mcpExtraTesting) {
                                    CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                                }
                            }
                            state.mcpExtraTestResult?.let {
                                Text(it, color = AppColors.accent, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider()
                        Text(
                            tr("get_visa_requirements — умная визовая сводка (источник + дата, агент внутри MCP):"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = state.mcpVisaCountry,
                            onValueChange = { state.mcpVisaCountry = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(tr("Страна назначения")) },
                            placeholder = { Text(tr("напр. Испания")) }
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = state.mcpVisaCitizenship,
                                onValueChange = { state.mcpVisaCitizenship = it },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                label = { Text(tr("Гражданство")) }
                            )
                            TextButton(onClick = { state.callVisaRequirements() }, enabled = !state.mcpVisaLoading) {
                                Text(tr("Узнать"))
                            }
                        }
                        if (state.mcpVisaLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                                Text(tr("Собираю визовую сводку…"))
                            }
                        }
                        state.mcpVisaResult?.let {
                            Text(
                                tr("↓ ответ получен С СЕРВЕРА (живой запрос):"),
                                style = MaterialTheme.typography.labelSmall, color = AppColors.accent, fontWeight = FontWeight.SemiBold
                            )
                            ExpandableText(it)
                        }

                        // --- День 19: композиция MCP-инструментов (пайплайн) ---
                        HorizontalDivider()
                        Text(
                            tr("День 19 — пайплайн (композиция): visa_search → visa_summarize → save_report"),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            tr("Цепочка автоматически: вывод каждого тула идёт на вход следующему."),
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = state.mcpPipelineQuery,
                            onValueChange = { state.mcpPipelineQuery = it },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(tr("Запрос для пайплайна")) },
                            maxLines = 3
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TextButton(onClick = { state.runPipelineDeterministic() }, enabled = !state.mcpPipelineRunning) {
                                Text(tr("Запустить (по коду)"))
                            }
                            TextButton(onClick = { state.runPipelineAgent() }, enabled = !state.mcpPipelineRunning) {
                                Text(tr("Запустить (агент)"))
                            }
                            if (state.mcpPipelineRunning) {
                                CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp, color = AppColors.accent)
                            }
                        }
                        state.mcpPipelineMode?.let {
                            Text(tr("режим: {0}", it), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        state.mcpPipelineSteps.forEach { step ->
                            val tint = if (step.ok) AppColors.accent else MaterialTheme.colorScheme.error
                            Surface(
                                color = MaterialTheme.colorScheme.surface,
                                shape = RoundedCornerShape(Radii.md),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        step.title, fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.labelMedium, color = tint
                                    )
                                    ExpandableText(step.output, collapsedLines = 5)
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}

/**
 * Длинный текст с кнопкой «Развернуть/Свернуть» (свёрнут — несколько строк) и возможностью выделить/скопировать.
 * Состояние сбрасывается при смене текста (`remember(text)`). Используется для длинных ответов MCP/пайплайна.
 */
@Composable
private fun ExpandableText(text: String, collapsedLines: Int = 6) {
    var expanded by remember(text) { mutableStateOf(false) }
    val isLong = text.length > 280 || text.count { it == '\n' } >= collapsedLines
    SelectionContainer {
        Text(
            text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedLines,
            overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis,
        )
    }
    if (isLong) {
        TextButton(
            onClick = { expanded = !expanded },
            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
        ) {
            Text(
                if (expanded) tr("Свернуть") else tr("Развернуть весь ответ"),
                style = MaterialTheme.typography.labelSmall,
                color = AppColors.accent,
            )
        }
    }
}

/**
 * Чип режима памяти (DESIGN_BRIEF.md §Раскладка/§Память). Отдельный композабл, а не [DropdownChip]:
 * у пунктов две строки — название и пояснение, что режим сделает с диалогом. Без пояснения выбор из
 * пяти режимов управления контекстом был бы вслепую.
 */
@Composable
private fun MemoryChip(state: ChatState) {
    var open by remember { mutableStateOf(false) }
    val mode = state.config.memoryMode
    Box {
        val chipInteraction = remember { MutableInteractionSource() }
        Surface(
            onClick = { open = true },
            interactionSource = chipInteraction,
            color = hoverColor(chipInteraction, AppColors.chip, MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(Radii.pill)
        ) {
            Row(
                Modifier.padding(start = Space.md, end = Space.sm, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(tr("Память: {0}", tr(mode.chip)), style = MaterialTheme.typography.labelLarge, color = AppColors.ink, maxLines = 1)
                Icon(Icons.Filled.KeyboardArrowDown, null, Modifier.size(16.dp), tint = AppColors.muted)
            }
        }
        // Потолок ширины нужен из-за пояснений: без него меню растягивается на длину самой длинной фразы.
        AppMenu(open, { open = false }, Modifier.widthIn(max = 380.dp)) {
            MemoryMode.entries.forEach { item ->
                AppMenuItem(
                    tr(item.title), { state.chooseMemoryMode(item); open = false },
                    selected = item == mode, hint = tr(item.hint)
                )
            }
        }
    }
}

@Composable
private fun <T> DropdownChip(
    label: String,
    items: List<T>,
    itemLabel: (T) -> String,
    selected: (T) -> Boolean = { false },
    onSelect: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    Box {
        val interaction = remember { MutableInteractionSource() }
        Surface(
            onClick = { open = true },
            interactionSource = interaction,
            color = hoverColor(interaction, AppColors.chip, MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(Radii.pill)
        ) {
            Row(
                Modifier.padding(start = Space.md, end = Space.sm, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = AppColors.ink, maxLines = 1)
                Icon(Icons.Filled.KeyboardArrowDown, null, Modifier.size(16.dp), tint = AppColors.muted)
            }
        }
        AppMenu(open, { open = false }, Modifier.widthIn(min = 230.dp)) {
            items.forEach { item ->
                AppMenuItem(itemLabel(item), { onSelect(item); open = false }, selected = selected(item))
            }
        }
    }
}

/**
 * Пользователь — мягкая пилюля справа на бумаге; агент — просто текст в колонке чтения, без пузыря
 * (так длинный ответ читается как страница, а не как реплика мессенджера).
 */
@Composable
private fun MessageView(message: Message) {
    if (message.role == Role.User) {
        // §5.4: пузырь `surfaceVariant`, R18, выключка вправо, НЕ ШИРЕ 78 % ленты. Именно «не шире»:
        // распорка слева съедает 22 %, а пузырь берёт из остатка столько, сколько нужно тексту, —
        // короткая реплика не растягивается на всю ширину.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Spacer(Modifier.fillMaxWidth(1f - Layout.userBubbleMaxFraction))
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(Radii.lg),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Text(
                    message.text,
                    Modifier.padding(horizontal = Layout.userBubblePaddingH, vertical = Layout.userBubblePaddingV),
                    style = MaterialTheme.typography.bodyLarge,
                    color = AppColors.ink
                )
            }
        }
    } else {
        // §5.4: ответ ассистента — без пузыря, на фоне панели; справа резерв «воздуха».
        Column(
            Modifier.fillMaxWidth().padding(end = Layout.assistantGutter),
            verticalArrangement = Arrangement.spacedBy(Layout.assistantParagraphGap)
        ) {
            AuthorLine()
            parseSegments(message.text).forEach { seg ->
                when (seg) {
                    is Segment.Plain -> MarkdownText(seg.text, AppColors.accentText)
                    is Segment.Checklist -> ChecklistView(seg.items)
                }
            }
            message.usage?.let { TokenLine(it) }
        }
    }
}

/** Строка автора ответа: эмблема-глобус + подпись акцентом (P3). */
@Composable
private fun AuthorLine() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
        GlobeEmblem(Modifier.size(Sizes.emblem))
        Text(
            tr("Визовый специалист"),
            style = MaterialTheme.typography.labelMedium,
            color = AppColors.accentText
        )
    }
}

/**
 * Эмблема ассистента (P3): круг акцентом, поверх — экватор, меридиан-эллипс и контур.
 * Глобус несёт смысл «международное, документы», а не украшает: он же стоит на обложке паспорта.
 */
@Composable
private fun GlobeEmblem(modifier: Modifier = Modifier) {
    val accent = AppColors.accent
    val onAccent = MaterialTheme.colorScheme.onSecondary
    Canvas(modifier) {
        val r = size.minDimension / 2f
        drawCircle(accent, radius = r)
        val w = 1.1.dp.toPx()
        val line = onAccent.copy(alpha = 0.92f)
        // экватор
        drawLine(line, Offset(size.width * 0.16f, r), Offset(size.width * 0.84f, r), strokeWidth = w)
        // меридиан — эллипс
        drawOval(
            color = line,
            topLeft = Offset(size.width * 0.32f, size.height * 0.14f),
            size = Size(size.width * 0.36f, size.height * 0.72f),
            style = Stroke(width = w)
        )
        // контур
        drawCircle(line.copy(alpha = 0.5f), radius = r - w / 2f, style = Stroke(width = w))
    }
}

/**
 * Строка расхода под ответом (§5.4): моноширинный чип на фоне `chip`, формат
 * «промпт 1 248 · ответ 512 · всего 1 760» — с разрядкой тысяч, чтобы числа читались.
 */
@Composable
private fun TokenLine(usage: TokenUsage) {
    Surface(shape = RoundedCornerShape(Radii.xs), color = AppColors.chip) {
        Text(
            tr("промпт {0} · ответ {1} · всего {2}", grouped(usage.prompt), grouped(usage.completion), grouped(usage.total)),
            Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
            style = TokenStyle,
            color = AppColors.muted
        )
    }
}

/** Разрядка тысяч неразрывным пробелом: 1760 → «1 760». */
internal fun grouped(n: Int): String {
    val digits = n.toString()
    val out = StringBuilder()
    for ((idx, ch) in digits.withIndex()) {
        if (idx > 0 && (digits.length - idx) % 3 == 0) out.append('\u00A0')
        out.append(ch)
    }
    return out.toString()
}

/**
 * Чек-лист документов (§5.4): бумажная карточка с микро-заголовком.
 * Ряд выровнен по ВЕРХУ, а точка и чип смещены вниз на 5 и 1 — иначе на многострочном названии
 * точка уезжает в середину абзаца вместо первой строки.
 */
@Composable
private fun ChecklistView(items: List<Pair<String, String>>) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(Radii.lg),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(horizontal = Space.lg, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            Text(tr("ПАКЕТ ДОКУМЕНТОВ"), style = MaterialTheme.typography.labelSmall, color = AppColors.muted)
            items.forEach { (name, status) ->
                val color = statusColor(status)
                Row(
                    Modifier.fillMaxWidth(),
                    // P4: ряд по ВЕРХУ, точка смещена на 5 — иначе на названии в две строки она
                    // уезжает в середину абзаца. Чип высотой ровно в строку (15 + 2×2.5 = 20),
                    // поэтому стоит на первой строке без подгонки отступом.
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        Modifier.padding(top = 5.dp).size(Sizes.statusDot).background(color, CircleShape)
                    )
                    Text(
                        name,
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.bodyMedium,
                        color = AppColors.ink
                    )
                    Surface(
                        shape = RoundedCornerShape(Radii.pill),
                        color = StatusColors.chipBg(color)
                    ) {
                        Text(
                            tr(status),   // статус каноничен («нужен»/«загружен»/«проверен») — переводим подпись
                            Modifier.padding(horizontal = 10.dp, vertical = 2.5.dp),
                            style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                            color = color
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun statusColor(status: String): Color {
    val s = status.trim().lowercase()
    return when {
        s.startsWith("провер") -> StatusColors.verified
        s.startsWith("загруж") -> StatusColors.uploaded
        s.startsWith("не хват") || s.startsWith("нет") -> StatusColors.missing
        else -> StatusColors.needed
    }
}

// --- Парсинг блока [checklist] ---

private val URL_REGEX = Regex("https?://[^\\s)\\]]+")
private val MD_HEADING = Regex("^#{1,6}\\s+(.*)$")
private val MD_BULLET = Regex("^(\\s*)[-*]\\s+(.*)$")

/** Открыть URL в системном браузере (по клику на ссылку в ответе). */
private fun openUrl(url: String) {
    runCatching { if (Desktop.isDesktopSupported()) Desktop.getDesktop().browse(URI(url)) }
}

/**
 * Лёгкий рендер Markdown из ответа LLM (без внешней зависимости — важно из-за оффлайн-Gradle). Модель шлёт
 * `**жирный**`, `##` заголовки, `- списки`, `` `код` `` и голые ссылки; без разбора они видны сырыми символами.
 * Разбираем построчно: заголовок/пункт списка/абзац; внутри строки — [inlineMd] (жирный/код/ссылки).
 */
@Composable
private fun MarkdownText(text: String, accent: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        text.split('\n').forEach { raw ->
            val line = raw.trimEnd()
            val heading = MD_HEADING.matchEntire(line.trimStart())
            val bullet = MD_BULLET.matchEntire(line)
            when {
                line.isBlank() -> Spacer(Modifier.height(3.dp))
                heading != null -> Text(
                    inlineMd(heading.groupValues[1], accent), color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium
                )
                bullet != null -> {
                    val indent = ((bullet.groupValues[1].length / 2) * 14).dp
                    Row(Modifier.padding(start = indent), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("•", color = accent)
                        Text(inlineMd(bullet.groupValues[2], accent), color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                else -> Text(inlineMd(line, accent), color = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}

/** Инлайн-разметка одной строки: `**жирный**`, `` `код` `` и кликабельные ссылки. Незакрытые маркеры — как есть. */
private fun inlineMd(text: String, accent: Color): AnnotatedString = buildAnnotatedString {
    var i = 0
    while (i < text.length) {
        when {
            text.startsWith("**", i) -> {
                val end = text.indexOf("**", i + 2)
                if (end < 0) { append("**"); i += 2 }
                else { withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(text.substring(i + 2, end)) }; i = end + 2 }
            }
            text[i] == '`' -> {
                val end = text.indexOf('`', i + 1)
                if (end < 0) { append('`'); i += 1 }
                else { withStyle(SpanStyle(fontFamily = Mono, color = accent)) { append(text.substring(i + 1, end)) }; i = end + 1 }
            }
            text.startsWith("http://", i) || text.startsWith("https://", i) -> {
                val raw = URL_REGEX.find(text, i)?.value ?: text.substring(i)
                val url = raw.trimEnd('.', ',', ';', ')', '»', '"', '!', '?')   // не цеплять хвостовую пунктуацию
                // §5.4: ссылка на официальный источник — акцентом, полужирнее текста, со стрелкой «внешняя».
                val styles = TextLinkStyles(SpanStyle(color = accent, fontWeight = FontWeight.Medium))
                withLink(LinkAnnotation.Url(url, styles) { link -> (link as? LinkAnnotation.Url)?.url?.let(::openUrl) }) {
                    // Неразрывный пробел: стрелка «внешняя ссылка» не уезжает одна на новую строку.
                    append(url); append("\u00A0↗")
                }
                if (raw.length > url.length) append(raw.substring(url.length))
                i += raw.length
            }
            else -> { append(text[i]); i += 1 }
        }
    }
}

internal sealed interface Segment {
    data class Plain(val text: String) : Segment
    data class Checklist(val items: List<Pair<String, String>>) : Segment
}

internal fun parseSegments(text: String): List<Segment> {
    val segments = mutableListOf<Segment>()
    val plain = StringBuilder()
    val items = mutableListOf<Pair<String, String>>()
    var inChecklist = false

    fun flushPlain() {
        if (plain.isNotBlank()) segments.add(Segment.Plain(plain.toString().trim()))
        plain.clear()
    }

    text.split("\n").forEach { line ->
        val trimmed = line.trim()
        when {
            trimmed.equals("[checklist]", ignoreCase = true) -> { flushPlain(); inChecklist = true; items.clear() }
            trimmed.equals("[/checklist]", ignoreCase = true) -> {
                if (items.isNotEmpty()) segments.add(Segment.Checklist(items.toList()))
                inChecklist = false; items.clear()
            }
            inChecklist -> {
                val body = trimmed.removePrefix("-").trim()
                if (body.isNotEmpty()) {
                    val parts = body.split(";")
                    val name = parts.getOrNull(0)?.trim().orEmpty()
                    // Статус храним каноническим (по-русски): по нему красим и его же переводим при показе.
                    val status = canonicalChecklistStatus(parts.getOrNull(1).orEmpty()).ifBlank { "нужен" }
                    if (name.isNotEmpty()) items.add(name to status)
                }
            }
            else -> plain.append(line).append('\n')
        }
    }
    flushPlain()
    if (inChecklist && items.isNotEmpty()) segments.add(Segment.Checklist(items.toList()))
    return segments
}
