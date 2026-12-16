// From Uiverse.io by cf2-exe - https://uiverse.io/cf2-exe/silly-panda-87
// MIT License, Copyright (c) 3bdel3ziz-T (3bdel3zizT), cf2-exe
//
// Brutalist 8-bit icon tab bar for Life Quest (the bottom navigation), adapted for Jetpack Compose from the radio icon bar.
// What was kept and how it was translated:
//   one row of equal icon slots, exactly one selected        six slots that share the width, one active tab (radio behaviour)
//   checked label gets a border and a shadow                 the active slot is a raised yellow block with a 3 dp #0A0A0A border and a hard shadow
//   checked / hovered icon scales to 125% and gets a colour  the icon of the active tab grows to 125% and turns dark. Pressing does the same
//                                                            (there is no hover on a phone)
//   rounded corners, soft shadow, white card                 sharp corners, a 4 dp #0A0A0A border, a 6 dp hard shadow, dark slate surface,
//                                                            stepped pixel bevels, 45 degree stripes, rivets and slot grooves
// Switching tabs: the yellow block travels from the old tab to the new one with a bouncy spring and stretches while it moves,
// a few pixel sparks trail behind it, and the icons it passes turn dark and grow.
// Labels: every tab shows its name under the icon. The name of the active tab is black on the yellow block, the others are
// muted on the dark bar, and they cross-fade as the block passes. All names share one font size: it starts at 11 sp and
// shrinks together (down to 8 sp) until the longest name fits, so the row never looks uneven.
// Each tab has its own little effect when the block lands on it (a shine on the sword, the gear turning and so on).
// Icons are 14 x 14 pixel art. The bevel (light top-left edge, dark bottom-right edge) and a one-pixel drop shadow are added
// automatically, and "a" pixels are accent details. Icons are always centred in their slot, also while they grow.
// Only common Compose APIs are used (no Context, no R), so the file can move to commonMain as it is.
package com.dayx.lifequest.ui.components

import android.annotation.SuppressLint
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay

/** The 8-bit icon of a tab. The order here is only for readability, the order in the bar is set by the list you give the bar. */
enum class BrutalistTabIcon { Quests, History, Stats, Trophies, Wellbeing, Settings }

class BrutalistTab(val icon: BrutalistTabIcon, val label: String)

private val TAB_INK = Color(0xFF0A0A0A)
private val TAB_SLATE = Color(0xFF1E242B)
private val TAB_YELLOW = Color(0xFFF5E642)
private val TAB_RED = Color(0xFFE8180A)
private val TAB_PAPER = Color(0xFFF5F5F0)
private val TAB_MUTED = Color(0xFFA8A49A)
private val TAB_ICON = Color(0xFF1C1C1C)            // icon on the yellow block
private val TAB_ICON_HI = Color(0xFF5C5724)         // its light edge
private val TAB_ICON_LO_OFF = Color(0xFF6B6860)     // dark edge of an icon on the dark bar
private val TAB_ACCENT_OFF = Color(0xFFD8D3C4)      // accent pixels on the dark bar
private val TAB_SHADE_ON = Color(0xFFA89C00).copy(alpha = 0.75f)   // one-pixel shadow on the yellow block

// 14 x 14 pixel art. "#" = body, "a" = accent detail (red on the yellow block), "." = empty.
// Quests: a sword with a red blade groove.
private val TAB_SWORD = listOf(
    "......##......",
    ".....####.....",
    ".....#aa#.....",
    ".....#aa#.....",
    ".....#aa#.....",
    ".....#aa#.....",
    ".....#aa#.....",
    ".....#aa#.....",
    "...########...",
    "...########...",
    "......##......",
    "......##......",
    ".....####.....",
    ".....####.....")
// History: a clock.
private val TAB_CLOCK = listOf(
    "....######....",
    "...########...",
    "..###....###..",
    ".##...aa...##.",
    "###...aa...###",
    "##....aa....##",
    "##....aaaaa.##",
    "##....aaaaa.##",
    "##..........##",
    "###........###",
    ".##........##.",
    "..###....###..",
    "...########...",
    "....######....")
// Stats: three rising bars, the tallest has a red top.
private val TAB_CHART = listOf(
    "#.............",
    "#.............",
    "#.........aa..",
    "#.........aa..",
    "#.........##..",
    "#.........##..",
    "#.....##..##..",
    "#.....##..##..",
    "#.....##..##..",
    "#.##..##..##..",
    "#.##..##..##..",
    "#.##..##..##..",
    "#.##..##..##..",
    "##############")
// Trophies: a cup with handles and a red gem.
private val TAB_CUP = listOf(
    "..##########..",
    "##############",
    "#.####aa####.#",
    "#..##aaaa##..#",
    "######aa######",
    "....######....",
    ".....####.....",
    "......##......",
    "......##......",
    "....######....",
    "...########...",
    "..##########..",
    "..............",
    "..............")
// Wellbeing: a heart with a small shine.
private val TAB_HEART = listOf(
    "..####..####..",
    ".#aa#########.",
    "#a############",
    "##############",
    "##############",
    ".############.",
    "..##########..",
    "...########...",
    "....######....",
    ".....####.....",
    "......##......",
    "..............",
    "..............",
    "..............")
// Settings: a gear with a red ring around the hole.
private val TAB_GEAR = listOf(
    "......##......",
    "..##..##..##..",
    "..##.####.##..",
    "...########...",
    "...###aa###...",
    "..###a..a###..",
    "####a....a####",
    "####a....a####",
    "..###a..a###..",
    "...###aa###...",
    "...########...",
    "..##.####.##..",
    "..##..##..##..",
    "......##......")

private fun BrutalistTabIcon.grid(): List<String> = when (this) {
    BrutalistTabIcon.Quests -> TAB_SWORD
    BrutalistTabIcon.History -> TAB_CLOCK
    BrutalistTabIcon.Stats -> TAB_CHART
    BrutalistTabIcon.Trophies -> TAB_CUP
    BrutalistTabIcon.Wellbeing -> TAB_HEART
    BrutalistTabIcon.Settings -> TAB_GEAR
}

// How close the yellow block is to slot i: 1 = exactly on it, 0 = a whole slot away.
private fun near(i: Int, pos: Float): Float = (1f - abs(pos - i)).coerceIn(0f, 1f)

private fun easeOut(t: Float): Float = 1f - (1f - t) * (1f - t) * (1f - t)

// Draws a pixel icon. It is centred by its real shape (not by the grid), on whole pixels so every "pixel" stays crisp.
// near = how active the icon is (colours blend from the muted dark-bar look to the dark-on-yellow look), press = finger down.
// fx = the little effect of each tab when the block lands on it, from 0 (just landed) to 1 (finished, nothing is drawn):
//   Quests   a shine runs across the sword            History  the clock hands make one turn
//   Stats    the bars grow up from the bottom         Trophies sparkles pop on the cup
//   Wellbeing  the heart beats twice                  Settings the gear turns by a quarter
private fun DrawScope.tabPixelIcon(icon: BrutalistTabIcon, near: Float, press: Float, fx: Float) {
    val grid = icon.grid()
    val n = grid.size
    var minR = n; var maxR = -1; var minC = n; var maxC = -1
    for (r in 0 until n) for (c in 0 until n) if (grid[r][c] != '.') {
        minR = min(minR, r); maxR = max(maxR, r); minC = min(minC, c); maxC = max(maxC, c)
    }
    if (maxR < 0) return
    val cell = floor(min(size.width, size.height) / n).coerceAtLeast(1f)
    // The one-pixel drop shadow sits to the lower right, so it counts as part of the shape. That keeps the icon you see in the middle.
    val ox = ((size.width - ((maxC - minC + 1) * cell + cell)) / 2f).roundToInt().toFloat() - minC * cell
    val oy = ((size.height - ((maxR - minR + 1) * cell + cell)) / 2f).roundToInt().toFloat() - minR * cell
    val bright = press * (1f - near) * 0.6f
    var main = lerp(TAB_MUTED, TAB_ICON, near)
    val hi = lerp(TAB_PAPER, TAB_ICON_HI, near)
    var lo = lerp(TAB_ICON_LO_OFF, TAB_INK, near)
    val acc = lerp(TAB_ACCENT_OFF, TAB_RED, near)
    if (bright > 0f) { main = lerp(main, TAB_PAPER, bright); lo = lerp(lo, TAB_MUTED, bright) }
    val shadow = lerp(Color.Black.copy(alpha = 0.55f), TAB_SHADE_ON, near)
    fun filled(r: Int, c: Int) = r in 0 until n && c in 0 until n && grid[r][c] != '.'

    val playing = fx < 1f
    val ez = easeOut(fx)
    val tau = 2f * PI.toFloat()
    // Stats: the top row of every bar, so the bars can grow from the bottom
    val colTop = IntArray(n) { c -> (0 until n - 1).firstOrNull { r -> grid[r][c] != '.' } ?: n }
    fun visible(r: Int, c: Int): Boolean {
        if (!playing || icon != BrutalistTabIcon.Stats || c == 0 || r == n - 1) return true
        val barH = (n - 1) - colTop[c]
        val show = (barH * (0.2f + 0.8f * ez)).toInt() + 1
        return (n - 2 - r) < show
    }
    // History: the clock hands (the accent pixels) turn once around the middle of the clock
    val spin = icon == BrutalistTabIcon.History && playing
    val mid = n / 2f
    val ang = ez * tau
    fun corner(r: Int, c: Int): Offset {
        if (spin && grid[r][c] == 'a') {
            val dx = c + 0.5f - mid
            val dy = r + 0.5f - mid
            val rx = dx * cos(ang) - dy * sin(ang)
            val ry = dx * sin(ang) + dy * cos(ang)
            return Offset(ox + (mid + rx - 0.5f) * cell, oy + (mid + ry - 0.5f) * cell)
        }
        return Offset(ox + c * cell, oy + r * cell)
    }
    // Quests: a bright band runs diagonally over the sword
    val sweep = if (icon == BrutalistTabIcon.Quests && playing) -0.25f + 1.5f * ez else -9f
    fun shineAt(r: Int, c: Int): Float {
        if (sweep < -5f) return 0f
        val u = (r + c) / (2f * (n - 1))
        return (1f - abs(u - sweep) / 0.14f).coerceIn(0f, 1f)
    }
    // Wellbeing: two heartbeats. Settings: the gear turns 90 degrees, which looks exactly like the start, so it ends without a jump.
    var sc = 1f
    if (icon == BrutalistTabIcon.Wellbeing && playing) {
        val p1 = if (fx < 0.4f) sin(PI.toFloat() * fx / 0.4f) else 0f
        val p2 = if (fx >= 0.4f && fx < 0.8f) 0.7f * sin(PI.toFloat() * (fx - 0.4f) / 0.4f) else 0f
        sc = 1f + 0.2f * (p1 + p2)
    }
    val rot = if (icon == BrutalistTabIcon.Settings && playing) ez * 90f else 0f
    val pivot = Offset(ox + (minC + maxC + 1) / 2f * cell, oy + (minR + maxR + 1) / 2f * cell)

    withTransform({
        if (sc != 1f) scale(sc, sc, pivot)
        if (rot != 0f) rotate(rot, pivot)
    }) {
        for (r in 0 until n) for (c in 0 until n) if (filled(r, c) && visible(r, c)) {
            val o = corner(r, c)
            drawRect(shadow, Offset(o.x + cell, o.y + cell), Size(cell, cell))                          // one-pixel drop shadow
        }
        for (r in 0 until n) for (c in 0 until n) if (filled(r, c) && visible(r, c)) {
            var color = when {
                grid[r][c] == 'a' -> acc
                !filled(r - 1, c) || !filled(r, c - 1) -> hi                                          // light top and left edges
                !filled(r + 1, c) || !filled(r, c + 1) -> lo                                          // dark bottom and right edges
                else -> main
            }
            val k = shineAt(r, c)
            if (k > 0f) color = lerp(color, Color.White, 0.85f * k)
            drawRect(color, corner(r, c), Size(cell, cell))
        }
    }
    // Trophies: three little sparkles pop one after the other
    if (icon == BrutalistTabIcon.Trophies && playing) {
        val spots = arrayOf(floatArrayOf(4.5f, 3.5f, 0f), floatArrayOf(2.5f, 11f, 0.22f), floatArrayOf(8.5f, 6.5f, 0.44f))
        for (sp in spots) {
            val ph = (fx * 1.5f - sp[2]) / 0.55f
            if (ph in 0f..1f) {
                val a = sin(PI.toFloat() * ph)
                val arm = cell * (0.6f + 1.6f * a)
                val x = ox + sp[1] * cell
                val y = oy + sp[0] * cell
                val col = Color.White.copy(alpha = a)
                drawRect(col, Offset(x - arm, y - cell / 2f), Size(arm * 2f, cell))
                drawRect(col, Offset(x - cell / 2f, y - arm), Size(cell, arm * 2f))
            }
        }
    }
}

// Stripes at 45 degrees, 2 dp wide and 10 dp apart.
private fun DrawScope.tabStripes(alpha: Float) {
    val gap = 10.dp.toPx() * 1.4142f
    val c = Color.Black.copy(alpha = alpha)
    var x = -size.height
    while (x < size.width) {
        drawLine(c, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 2.dp.toPx())
        x += gap
    }
}

// Stepped bevel: light on the top and left edge, dark on the bottom and right edge, with the corners left out.
private fun DrawScope.tabBevel(light: Color, dark: Color, inset: Float = 0f) {
    val s = 2.dp.toPx()
    val w = size.width - 2f * inset
    val h = size.height - 2f * inset
    if (w <= 4f * s || h <= 4f * s) return
    drawRect(light, Offset(inset + s, inset), Size(w - 2f * s, s))
    drawRect(light, Offset(inset, inset + s), Size(s, h - 2f * s))
    drawRect(dark, Offset(inset + s, inset + h - s), Size(w - 2f * s, s))
    drawRect(dark, Offset(inset + w - s, inset + s), Size(s, h - 2f * s))
}

// Four little rivets in the corners of the bar border.
private fun DrawScope.tabRivets() {
    val s = 2.dp.toPx()
    val o = 1.dp.toPx()
    val spots = listOf(Offset(o, o), Offset(size.width - o - s, o), Offset(o, size.height - o - s), Offset(size.width - o - s, size.height - o - s))
    for (p in spots) {
        drawRect(Color(0xFF6B7480), p, Size(s, s))
        drawRect(Color.White.copy(alpha = 0.55f), p, Size(s / 2f, s / 2f))
    }
}

// What is drawn on the bar, behind the slots: stripes, bevel, the grooves between the slots, and the sparks behind the moving block.
private fun DrawScope.tabBarDetails(n: Int, fancy: Boolean, selected: Int, pos: Float) {
    if (fancy) tabStripes(0.05f)
    tabBevel(Color.White.copy(alpha = 0.10f), Color.Black.copy(alpha = 0.35f))
    val slotW = size.width / n
    val gw = 2.dp.toPx()
    val gTop = 16.dp.toPx()
    for (i in 1 until n) {
        val x = i * slotW - gw / 2f
        drawRect(Color.Black.copy(alpha = 0.45f), Offset(x, gTop), Size(gw, size.height - 2f * gTop))
        drawRect(Color.White.copy(alpha = 0.07f), Offset(x + gw, gTop), Size(1.dp.toPx(), size.height - 2f * gTop))
    }
    if (fancy) {
        val d = selected - pos
        val a = abs(d)
        if (a > 0.12f) {
            val dir = if (d > 0f) 1f else -1f
            val cx = (pos + 0.5f) * slotW
            val cy = size.height / 2f
            val fade = min(1f, a)
            val sizes = floatArrayOf(5f, 4f, 3f)
            val ys = floatArrayOf(-8f, 7f, -1f)
            val alphas = floatArrayOf(0.85f, 0.55f, 0.3f)
            for (k in 0..2) {
                val s = sizes[k].dp.toPx()
                val x = cx - dir * (slotW * 0.55f + k * 9.dp.toPx()) - s / 2f
                drawRect(TAB_YELLOW.copy(alpha = alphas[k] * fade), Offset(x, cy + ys[k].dp.toPx() - s / 2f), Size(s, s))
            }
        }
    }
}

private val BURST_REACH = floatArrayOf(1f, 0.7f, 0.9f, 0.6f, 1f, 0.75f, 0.95f, 0.65f, 0.85f, 1f, 0.7f, 0.8f)

// The little effect when the block lands on a tab: a quick white flash on the block and a ring of pixel sparks that fly out and fade.
// t goes from 0 (just landed) to 1 (gone).
private fun DrawScope.tabBurst(n: Int, selected: Int, t: Float) {
    if (t >= 1f) return
    val slotW = size.width / n
    val cx = (selected + 0.5f) * slotW
    val cy = size.height * 0.5f
    val d = density
    val e = 1f - (1f - t) * (1f - t)            // fast at first, then slows down
    val fade = 1f - t
    if (t < 0.3f) drawRect(Color.White.copy(alpha = 0.45f * (1f - t / 0.3f)),
        Offset(selected * slotW + 3.dp.toPx(), 6.dp.toPx()), Size(slotW - 6.dp.toPx(), size.height - 12.dp.toPx()))
    val grid = 2.dp.toPx()
    for (i in 0 until 12) {
        val ang = i / 12f * 2f * PI.toFloat() + 0.3f
        val dist = (22f + 24f * BURST_REACH[i]) * d * e
        val px = ((cx + cos(ang) * dist * 1.25f) / grid).roundToInt() * grid
        val py = ((cy + sin(ang) * dist * 0.8f + 8f * d * t * t) / grid).roundToInt() * grid
        val s = (3f + (i % 3)) * d * (1f - 0.55f * t)
        val col = when (i % 3) { 0 -> Color.White; 1 -> TAB_YELLOW; else -> TAB_RED }
        drawRect(TAB_INK.copy(alpha = fade), Offset(px - s / 2f + 1.dp.toPx(), py - s / 2f + 1.dp.toPx()), Size(s, s))
        drawRect(col.copy(alpha = fade), Offset(px - s / 2f, py - s / 2f), Size(s, s))
    }
}

// One tab: the icon in the upper part, the name under it. The icon only grows from its own centre, it never moves.
// labelSp is shared by all tabs. onOverflow is called when the name does not fit, so the bar can make every name a bit smaller.
@Composable
private fun BrutalistTabSlot(tab: BrutalistTab, index: Int, selected: Boolean, pos: () -> Float, fxT: () -> Float, labelSp: Float,
                             onOverflow: () -> Unit, onClick: () -> Unit, modifier: Modifier) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, tween(80), label = "tabPress")
    Box(modifier
        .semantics { contentDescription = tab.label }
        .selectable(selected = selected, interactionSource = src, indication = null, role = Role.Tab, onClick = onClick)) {
        Canvas(Modifier.align(Alignment.TopCenter).padding(top = 10.dp).size(28.dp).graphicsLayer {
            val s = 1f + 0.25f * max(near(index, pos()), press * 0.8f)
            scaleX = s
            scaleY = s
        }) { tabPixelIcon(tab.icon, near(index, pos()), press, if (selected) fxT() else 1f) }
        // The name when the tab is not active: muted, with a dark pixel shadow so it stays readable on the stripes.
        // It fades out as the yellow block arrives. Only this one reports "does not fit", so the size is not lowered twice.
        Text(tab.label, color = TAB_MUTED, fontSize = labelSp.sp, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = LocalTextStyle.current.copy(shadow = Shadow(Color.Black.copy(alpha = 0.7f), Offset(1.5f, 1.5f), 0f)),
            onTextLayout = { if (it.hasVisualOverflow) onOverflow() },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp, start = 4.dp, end = 4.dp)
                .graphicsLayer { alpha = 1f - near(index, pos()) })
        // The name when the tab is active: black on the yellow block, with a crisp light pixel shadow. It fades in as the block arrives.
        Text(tab.label, color = TAB_INK, fontSize = labelSp.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = LocalTextStyle.current.copy(shadow = Shadow(Color.White.copy(alpha = 0.7f), Offset(1.5f, 1.5f), 0f)),
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp, start = 4.dp, end = 4.dp)
                .graphicsLayer { alpha = near(index, pos()) })
    }
}

/**
 * The bottom tab bar. The slots share the width equally. springy = bouncy block and icons (High and Medium graphics),
 * false = a quick snap (Low). fancy = stripes and sparks (off on Low).
 * Give it the padding and the navigation bar inset through modifier, for example
 * Modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp).
 * onSelect(index) is the place for a tap vibration or a sound.
 */
@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun BrutalistTabBar(tabs: List<BrutalistTab>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier,
                    springy: Boolean = true, fancy: Boolean = true) {
    val n = max(tabs.size, 1)
    val shadow = 6.dp
    // One font size for all the names. It starts at 11 sp and goes down one step at a time while a name does not fit.
    // It starts again when the names change (for example a new language).
    val sig = tabs.joinToString("|") { it.label }
    var labelSp by remember(sig) { mutableFloatStateOf(11f) }
    // The position of the yellow block, in slots. It animates from the old tab to the new one.
    val pos = remember { Animatable(selected.toFloat()) }
    LaunchedEffect(selected, springy) {
        pos.animateTo(selected.toFloat(), if (springy) spring(dampingRatio = 0.6f, stiffness = 420f) else tween(90, easing = LinearEasing))
    }
    // The landing effect. It starts a moment after the block starts moving, so it pops just as the block arrives. Not on the first draw.
    val burst = remember { Animatable(1f) }
    var lastSel by remember { mutableIntStateOf(selected) }
    LaunchedEffect(selected) {
        if (selected != lastSel) {
            lastSel = selected
            if (fancy) {
                delay(if (springy) 110L else 0L)
                burst.snapTo(0f)
                burst.animateTo(1f, tween(if (springy) 640 else 300, easing = LinearEasing))
            }
        }
    }
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().padding(end = shadow, bottom = shadow)) {
            Box(Modifier.matchParentSize().offset(shadow, shadow).background(TAB_INK))              // hard shadow of the bar
            BoxWithConstraints(Modifier.fillMaxWidth().height(88.dp).background(TAB_SLATE).border(4.dp, TAB_INK)
                .drawWithContent { drawContent(); tabRivets() }
                .padding(4.dp)
                .drawBehind { tabBarDetails(n, fancy, selected, pos.value) }) {
                val slotW = maxWidth / n
                val slotPx = with(LocalDensity.current) { slotW.toPx() }
                val growPx = with(LocalDensity.current) { 3.dp.toPx() }
                // the yellow block: it is 3 dp wider than the slot on each side, so the names never touch its border. It stretches while it moves
                Box(Modifier.width(slotW + 6.dp).fillMaxHeight()
                    .graphicsLayer {
                        val d = min(abs(selected - pos.value), 1f)
                        translationX = pos.value * slotPx - growPx
                        scaleX = 1f + 0.3f * d
                        scaleY = 1f - 0.05f * d
                    }
                    .padding(3.dp)) {
                    Box(Modifier.matchParentSize().offset(3.dp, 3.dp).background(TAB_INK))          // its hard shadow
                    Box(Modifier.matchParentSize().background(TAB_YELLOW)
                        .drawBehind {
                            if (fancy) tabStripes(0.12f)
                            val inset = 3.dp.toPx()
                            tabBevel(Color.White.copy(alpha = 0.55f), Color.Black.copy(alpha = 0.22f), inset = inset)
                            // two shine pixels in the top-left corner
                            val s = 2.dp.toPx()
                            drawRect(Color.White.copy(alpha = 0.95f), Offset(inset + 2f * s, inset + 2f * s), Size(2f * s, s))
                            drawRect(Color.White.copy(alpha = 0.95f), Offset(inset + 2f * s, inset + 3f * s), Size(s, s))
                        }
                        .border(3.dp, TAB_INK))
                }
                Row(Modifier.fillMaxSize()) {
                    tabs.forEachIndexed { i, tab ->
                        BrutalistTabSlot(tab, i, i == selected, { pos.value }, { burst.value }, labelSp, { if (labelSp > 8f) labelSp -= 1f },
                            { onSelect(i) }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
                if (fancy) Canvas(Modifier.fillMaxSize()) { tabBurst(n, selected, burst.value) }
            }
        }
    }
}