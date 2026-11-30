// Brutalist 8-bit swipe toast and notification stack for Life Quest.
// The look follows BrutalistQuestCard (based on Uiverse.io by WattoRex - https://uiverse.io/WattoRex/odd-fish-37,
// MIT License, Copyright (c) WattoRex (Valentin Manier)): sharp corners, thick #0A0A0A borders, a hard offset shadow with
// no blur, diagonal stripes and stepped bevels.
//
// Only common Compose APIs are used (no Context, no R, no Android classes), so the file can move to commonMain as it is.
// Texts are given by the caller (the presets have English defaults), so the app can pass its own translated strings.
// The title and the message wrap onto more lines when they are long, so a sentence is never cut off.
//
// Use:
//   val toasts = rememberBrutalistToastState()                       // at most 3 toasts on screen, the oldest is closed for a 4th
//   BrutalistToastHost(toasts, Modifier.fillMaxSize())               // once, on top of the screen
//   toasts.showQuestComplete("Read for 15 minutes", 20)              // presets: showQuestComplete, showTimerUp, showLevelUp,
//   toasts.show(ToastKind.Info, "Saved", "Backup written")           //          showStreak, showQuestFailed, or show() for your own
//
// Swipe down (or flick down) to dismiss. Pulling up stretches like a rubber band and springs back. A burning fuse along the
// bottom counts down the time. It stops while the finger is on the toast.
package com.dayx.lifequest.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ---------- public model ----------

/** Why a toast was closed. */
enum class ToastCloseReason { Timeout, Swipe, Action, Close }

/** The look of a toast: accent colour and 8-bit icon. */
enum class ToastKind { Info, QuestComplete, TimerUp, LevelUp, Streak, QuestFailed }

@Stable
class BrutalistToastItem internal constructor(
    val id: Long, val kind: ToastKind, val title: String, val message: String, val durationMillis: Long,
    val actionLabel: String?, internal val onAction: () -> Unit, internal val onClose: (ToastCloseReason) -> Unit) {
    /** null while the toast is alive. Set once, when it starts to close. */
    var closeReason by mutableStateOf<ToastCloseReason?>(null)
        internal set
    internal var heightPx by mutableFloatStateOf(0f)
}

/** Holds the active toasts. Keep one per screen with rememberBrutalistToastState(). */
@Stable
class BrutalistToastState(val maxVisible: Int = 3) {
    val items = mutableStateListOf<BrutalistToastItem>()      // oldest first, newest last
    private var nextId = 0L

    /**
     * Shows a toast and returns its id. durationMillis <= 0 keeps it until it is swiped, closed or evicted.
     * When more than maxVisible toasts are alive, the oldest one is closed with ToastCloseReason.Close.
     */
    fun show(kind: ToastKind, title: String, message: String = "", durationMillis: Long = 4000L, actionLabel: String? = null,
             onAction: () -> Unit = {}, onClose: (ToastCloseReason) -> Unit = {}): Long {
        val item = BrutalistToastItem(nextId++, kind, title, message, durationMillis, actionLabel, onAction, onClose)
        items.add(item)
        val alive = items.filter { it.closeReason == null }
        if (alive.size > maxVisible) alive.take(alive.size - maxVisible).forEach { dismiss(it, ToastCloseReason.Close) }
        return item.id
    }

    fun dismiss(id: Long, reason: ToastCloseReason = ToastCloseReason.Close) {
        items.firstOrNull { it.id == id }?.let { dismiss(it, reason) }
    }

    fun dismissAll() { items.toList().forEach { dismiss(it, ToastCloseReason.Close) } }

    internal fun dismiss(item: BrutalistToastItem, reason: ToastCloseReason) {
        if (item.closeReason != null) return
        item.closeReason = reason
        if (reason == ToastCloseReason.Action) item.onAction()
        item.onClose(reason)
    }

    internal fun remove(item: BrutalistToastItem) { items.remove(item) }

    // ----- Life Quest presets -----
    fun showQuestComplete(questTitle: String, xp: Int, headline: String = "Quest complete", actionLabel: String? = null,
                          onAction: () -> Unit = {}, onClose: (ToastCloseReason) -> Unit = {}): Long =
        show(ToastKind.QuestComplete, headline, "$questTitle  +$xp XP", 4000L, actionLabel, onAction, onClose)

    fun showTimerUp(questTitle: String, headline: String = "Time is up", actionLabel: String? = "Claim",
                    onAction: () -> Unit = {}, onClose: (ToastCloseReason) -> Unit = {}): Long =
        show(ToastKind.TimerUp, headline, questTitle, 8000L, actionLabel, onAction, onClose)

    fun showLevelUp(level: Int, headline: String = "Level up", message: String = "You reached level $level",
                    onClose: (ToastCloseReason) -> Unit = {}): Long =
        show(ToastKind.LevelUp, headline, message, 5000L, null, {}, onClose)

    fun showStreak(days: Int, headline: String = "Streak", message: String = "$days days in a row",
                   onClose: (ToastCloseReason) -> Unit = {}): Long =
        show(ToastKind.Streak, headline, message, 4500L, null, {}, onClose)

    fun showQuestFailed(questTitle: String, headline: String = "Quest expired", actionLabel: String? = null,
                        onAction: () -> Unit = {}, onClose: (ToastCloseReason) -> Unit = {}): Long =
        show(ToastKind.QuestFailed, headline, questTitle, 5000L, actionLabel, onAction, onClose)
}

@Composable
fun rememberBrutalistToastState(maxVisible: Int = 3): BrutalistToastState = remember(maxVisible) { BrutalistToastState(maxVisible) }

/**
 * Draws the stack. Put it once on top of the screen. The newest toast is at the bottom, older ones are pushed up.
 * contentPadding keeps it clear of bars (the bottom value is the space under the stack). onTap is called when a button
 * of a toast is pressed, so the app can play its tap vibration or a sound there.
 */
@Composable
fun BrutalistToastHost(state: BrutalistToastState, modifier: Modifier = Modifier,
                       contentPadding: PaddingValues = PaddingValues(16.dp), onTap: () -> Unit = {}) {
    val gap = with(LocalDensity.current) { 6.dp.toPx() }
    val items = state.items
    Box(modifier.padding(contentPadding), contentAlignment = Alignment.BottomCenter) {
        for (k in items.indices) {
            val item = items[k]
            key(item.id) {
                // How far this toast is lifted: the height of every newer toast that is still alive. Closing ones give their room back.
                var lift = 0f
                for (m in k + 1 until items.size) {
                    val newer = items[m]
                    if (newer.closeReason == null) lift += newer.heightPx + gap
                }
                BrutalistToast(item, state, lift, onTap)
            }
        }
    }
}

// ---------- look ----------

private val TOAST_EASE = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)
private val T_INK = Color(0xFF0A0A0A)
private val T_SLATE = Color(0xFF1E242B)
private val T_SLATE_DARK = Color(0xFF14181D)
private val T_SLATE_LIGHT = Color(0xFF2A323B)
private val T_YELLOW = Color(0xFFF5E642)
private val T_GREEN = Color(0xFF00E060)
private val T_RED = Color(0xFFE8180A)
private val T_PAPER = Color(0xFFF5F5F0)
private val T_MUTED = Color(0xFFA8A49A)

private fun ToastKind.accent(): Color = when (this) {
    ToastKind.QuestComplete -> T_GREEN
    ToastKind.Streak, ToastKind.QuestFailed -> T_RED
    else -> T_YELLOW
}

// 8-bit icons, 7 x 7 pixels.
private val ICON_CHECK = listOf(".......", "......#", ".....##", "#...##.", "##.##..", ".###...", "..#....")
private val ICON_HOURGLASS = listOf("#######", ".#####.", "..###..", "...#...", "..###..", ".#####.", "#######")
private val ICON_ARROW = listOf("...#...", "..###..", ".#####.", "#######", "..###..", "..###..", "..###..")
private val ICON_FLAME = listOf("...#...", "..##...", "..###..", ".#####.", ".##.###", ".#####.", "..###..")
private val ICON_CROSS = listOf("#.....#", ".#...#.", "..#.#..", "...#...", "..#.#..", ".#...#.", "#.....#")
private val ICON_BANG = listOf("..###..", "..###..", "..###..", "..###..", ".......", "..###..", "..###..")

private fun ToastKind.icon(): List<String> = when (this) {
    ToastKind.QuestComplete -> ICON_CHECK
    ToastKind.TimerUp -> ICON_HOURGLASS
    ToastKind.LevelUp -> ICON_ARROW
    ToastKind.Streak -> ICON_FLAME
    ToastKind.QuestFailed -> ICON_CROSS
    ToastKind.Info -> ICON_BANG
}

// Diagonal 45 degree stripes, 2 dp wide and 10 dp apart.
private fun DrawScope.stripes(alpha: Float) {
    val gap = 10.dp.toPx() * 1.4142f
    val c = Color.Black.copy(alpha = alpha)
    var x = -size.height
    while (x < size.width) {
        drawLine(c, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 2.dp.toPx())
        x += gap
    }
}

// The pixel icon, with a half-pixel dark shadow under it.
private fun DrawScope.pixelIcon(grid: List<String>) {
    val n = grid.size
    val cell = min(size.width, size.height) * 0.62f / n
    val ox = (size.width - cell * n) / 2f
    val oy = (size.height - cell * n) / 2f
    val sh = cell * 0.5f
    for (pass in 0..1) {
        val color = if (pass == 0) T_INK.copy(alpha = 0.28f) else T_INK
        val dx = if (pass == 0) sh else 0f
        for (r in grid.indices) for (c in grid[r].indices) {
            if (grid[r][c] == '#') drawRect(color, Offset(ox + c * cell + dx, oy + r * cell + dx), Size(cell, cell))
        }
    }
}

// The burning fuse: pixel blocks that get shorter, with a flickering spark at the burning end.
private fun DrawScope.fuse(fraction: Float, color: Color) {
    val f = fraction.coerceIn(0f, 1f)
    val pad = 2.dp.toPx()
    val barH = size.height - 2f * pad
    val block = 8.dp.toPx()
    val gap = 2.dp.toPx()
    drawRect(T_SLATE_DARK)
    val end = pad + (size.width - 2f * pad) * f
    var x = pad
    while (x < end) {
        drawRect(color, Offset(x, pad), Size(min(block, end - x), barH))
        x += block + gap
    }
    if (f > 0.001f) {
        val s = barH
        val sx = (end - s / 2f).coerceIn(pad, size.width - pad - s)
        drawRect(if ((f * 90f).toInt() % 2 == 0) T_YELLOW else T_PAPER, Offset(sx, pad), Size(s, s))
        drawRect(T_RED, Offset(sx + s * 0.25f, pad + s * 0.25f), Size(s * 0.5f, s * 0.5f))
    }
}

// The small action key (UNDO, CLAIM...). Yellow with a hard shadow. Pressed: the colours invert and it slides into its shadow.
@Composable
private fun ToastKey(label: String, onClick: () -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sh = 3.dp
    val push by animateFloatAsState(if (pressed) 1f else 0f, tween(60), label = "toastKeyPush")
    Box(Modifier.padding(end = sh, bottom = sh)) {
        Box(Modifier.matchParentSize().offset(sh, sh).background(T_INK))
        Text(label.uppercase(), color = if (pressed) T_YELLOW else T_INK, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .graphicsLayer { translationX = push * sh.toPx(); translationY = push * sh.toPx() }
                .background(if (pressed) T_INK else T_YELLOW).border(3.dp, T_INK)
                .clickable(interactionSource = src, indication = null, role = Role.Button, onClick = onClick)
                .padding(horizontal = 10.dp, vertical = 6.dp))
    }
}

// ---------- one toast ----------

@Composable
private fun BrutalistToast(item: BrutalistToastItem, state: BrutalistToastState, lift: Float, onTap: () -> Unit) {
    val density = LocalDensity.current
    val accent = item.kind.accent()
    val holding = remember { mutableStateOf(false) }
    val dragging = remember { mutableStateOf(false) }
    val remaining = remember { mutableLongStateOf(item.durationMillis) }
    var enter by remember { mutableFloatStateOf(0f) }       // 0 = below the screen, 1 = in place
    var dragY by remember { mutableFloatStateOf(0f) }       // what is drawn (with the rubber band applied)
    var raw by remember { mutableFloatStateOf(0f) }         // what the finger really moved
    val rubber = with(density) { 36.dp.toPx() }
    val liftAnim by animateFloatAsState(lift, tween(320, easing = TOAST_EASE), label = "toastLift")

    // slide in
    LaunchedEffect(Unit) { animate(0f, 1f, animationSpec = tween(380, easing = TOAST_EASE)) { v, _ -> enter = v } }

    // the fuse: counts down, and waits while the toast is held or dragged
    LaunchedEffect(item.id) {
        if (item.durationMillis > 0L) {
            var last = withFrameNanos { it }
            while (remaining.longValue > 0L && item.closeReason == null) {
                val now = withFrameNanos { it }
                if (!holding.value && !dragging.value) remaining.longValue = max(0L, remaining.longValue - (now - last) / 1_000_000L)
                last = now
            }
            if (item.closeReason == null) state.dismiss(item, ToastCloseReason.Timeout)
        }
    }

    // slide out, then leave the list
    val reason = item.closeReason
    LaunchedEffect(reason) {
        if (reason != null) {
            if (reason == ToastCloseReason.Swipe) {
                animate(dragY, max(dragY, 0f) + item.heightPx + 80f, animationSpec = tween(200, easing = TOAST_EASE)) { v, _ -> dragY = v }
            } else {
                animate(enter, 0f, animationSpec = tween(260, easing = TOAST_EASE)) { v, _ -> enter = v }
            }
            state.remove(item)
        }
    }

    val dragState = rememberDraggableState { delta ->
        raw += delta
        // pulling down follows the finger, pulling up gets harder and harder (rubber band)
        dragY = if (raw >= 0f) raw else -rubber * (1f - exp(raw / rubber))
    }

    Box(Modifier
        .widthIn(max = 440.dp).fillMaxWidth()
        .offset { IntOffset(0, -liftAnim.roundToInt()) }
        .graphicsLayer {
            val enterDistance = item.heightPx + 48.dp.toPx()
            translationY = dragY + (1f - enter) * enterDistance
            alpha = (enter * (1f - (max(dragY, 0f) / (item.heightPx * 1.5f + 1f)).coerceIn(0f, 0.6f))).coerceIn(0f, 1f)
        }
        .onSizeChanged { item.heightPx = it.height.toFloat() }
        // a finger on the toast stops the fuse. This never consumes the touch, so the drag below still works.
        .pointerInput(Unit) {
            awaitEachGesture {
                awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                holding.value = true
                do {
                    val e = awaitPointerEvent(PointerEventPass.Initial)
                } while (e.changes.any { it.pressed })
                holding.value = false
            }
        }
        .draggable(dragState, Orientation.Vertical, enabled = item.closeReason == null,
            onDragStarted = { dragging.value = true },
            onDragStopped = { velocity ->
                dragging.value = false
                val limit = max(item.heightPx * 0.4f, 80f)
                if (raw > limit || velocity > 1100f) {
                    state.dismiss(item, ToastCloseReason.Swipe)           // dragged far enough, or flicked down
                } else {
                    animate(dragY, 0f, animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f)) { v, _ -> dragY = v }
                    raw = 0f                                              // released early: spring back
                }
            })
        .padding(end = 6.dp, bottom = 6.dp)) {
        Box(Modifier.matchParentSize().offset(6.dp, 6.dp).background(T_INK))      // the hard shadow
        Column(Modifier.fillMaxWidth().background(T_SLATE).border(4.dp, T_INK).padding(4.dp)
            .drawWithContent {
                drawContent()
                // stepped bevel just inside the border: light on the top and left, dark on the bottom and right
                val s = 2.dp.toPx()
                drawRect(Color.White.copy(alpha = 0.14f), Offset(s, 0f), Size(size.width - 2f * s, s))
                drawRect(Color.White.copy(alpha = 0.14f), Offset(0f, s), Size(s, size.height - 2f * s))
                drawRect(Color.Black.copy(alpha = 0.35f), Offset(s, size.height - s), Size(size.width - 2f * s, s))
                drawRect(Color.Black.copy(alpha = 0.35f), Offset(size.width - s, s), Size(s, size.height - 2f * s))
            }) {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).height(IntrinsicSize.Min)) {
                // icon badge: accent colour, stripes, 8-bit icon
                Box(Modifier.width(56.dp).fillMaxHeight().background(accent)) {
                    Canvas(Modifier.fillMaxSize()) { stripes(0.14f) }
                    Canvas(Modifier.fillMaxSize()) { pixelIcon(item.kind.icon()) }
                }
                Box(Modifier.width(3.dp).fillMaxHeight().background(T_INK))
                Column(Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.Center) {
                    Text(item.title.uppercase(), color = accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    if (item.message.isNotEmpty()) {
                        Spacer(Modifier.height(3.dp))
                        Text(item.message, color = T_PAPER, fontSize = 12.sp, lineHeight = 15.sp)
                    }
                }
                Column(Modifier.padding(end = 6.dp, top = 6.dp, bottom = 3.dp), horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.Center) {
                    Box(Modifier.size(26.dp).background(T_SLATE_LIGHT).border(3.dp, T_INK)
                        .clickable(role = Role.Button) { onTap(); state.dismiss(item, ToastCloseReason.Close) },
                        contentAlignment = Alignment.Center) {
                        Text("\u00D7", color = T_PAPER, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    if (item.actionLabel != null) {
                        Spacer(Modifier.height(6.dp))
                        ToastKey(item.actionLabel) { onTap(); state.dismiss(item, ToastCloseReason.Action) }
                    }
                }
            }
            if (item.durationMillis > 0L) {
                Box(Modifier.fillMaxWidth().height(2.dp).background(T_INK))
                Canvas(Modifier.fillMaxWidth().height(12.dp)) {
                    fuse(remaining.longValue.toFloat() / item.durationMillis.toFloat(), accent)
                }
            }
        }
    }
}