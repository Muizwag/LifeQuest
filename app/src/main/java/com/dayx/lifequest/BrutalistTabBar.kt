// From Uiverse.io by cf2-exe - https://uiverse.io/cf2-exe/silly-panda-87
// MIT License, Copyright (c) 3bdel3ziz-T (3bdel3zizT), cf2-exe
//
// Brutalist 8-bit icon tab bar for Life Quest (the bottom navigation), adapted for Jetpack Compose from the radio icon bar.
// What was kept and how it was translated:
//   one row of equal icon slots, exactly one selected        five slots that share the width, one active tab (radio behaviour)
//   checked label gets a border and a shadow                 the active slot is a raised yellow block with a 3 dp #0A0A0A border and a hard shadow
//   checked / hovered icon scales to 125% and gets a colour  the icon of the active tab grows to 125% and turns dark. Pressing does the same
//                                                            (there is no hover on a phone)
//   rounded corners, soft shadow, white card                 sharp corners, a 4 dp #0A0A0A border, a 6 dp hard shadow, dark slate surface,
//                                                            stepped pixel bevels, 45 degree stripes, rivets and slot grooves
// Switching tabs: the yellow block travels from the old tab to the new one with a bouncy spring and stretches while it moves,
// a few pixel sparks trail behind it, the icons it passes turn dark and grow, and the name of the new tab fades in.
// Icons are 12 x 12 pixel art. The bevel (light top-left edge, dark bottom-right edge) and a one-pixel drop shadow are added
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
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** The 8-bit icon of a tab. */
enum class BrutalistTabIcon { Quests, History, Stats, Trophies, Settings }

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

// 12 x 12 pixel art. "#" = body, "a" = accent detail, "." = empty.
private val TAB_SWORD = listOf(
    ".....##.....", "....####....", "....####....", "....####....", "....####....", "....####....",
    "....####....", "..########..", ".#aaaaaaaa#.", "..########..", "....####....", "....#aa#....")
private val TAB_LIST = listOf(
    ".##########.", "#..........#", "#.aa.#####.#", "#.aa.#####.#", "#..........#", "#.aa.#####.#",
    "#.aa.#####.#", "#..........#", "#.aa.###...#", "#.aa.###...#", "#..........#", ".##########.")
private val TAB_CHART = listOf(
    "#...........", "#.......aa..", "#.......##..", "#.......##..", "#....aa.##..", "#....##.##..",
    "#....##.##..", "#.aa.##.##..", "#.##.##.##..", "#.##.##.##..", "#.##.##.##..", "############")
private val TAB_CUP = listOf(
    ".##########.", "#.########.#", "#.##aaaa##.#", ".##########.", "..########..", "...######...",
    "....####....", ".....##.....", ".....##.....", "....####....", "..########..", ".##########.")
private val TAB_GEAR = listOf(
    ".....##.....", "..#..##..#..", ".##########.", "..##aaaa##..", "..#a#..#a#..", "###a....a###",
    "###a....a###", "..#a#..#a#..", "..##aaaa##..", ".##########.", "..#..##..#..", ".....##.....")

private fun BrutalistTabIcon.grid(): List<String> = when (this) {
    BrutalistTabIcon.Quests -> TAB_SWORD
    BrutalistTabIcon.History -> TAB_LIST
    BrutalistTabIcon.Stats -> TAB_CHART
    BrutalistTabIcon.Trophies -> TAB_CUP
    BrutalistTabIcon.Settings -> TAB_GEAR
}

// How close the yellow block is to slot i: 1 = exactly on it, 0 = a whole slot away.
private fun near(i: Int, pos: Float): Float = (1f - abs(pos - i)).coerceIn(0f, 1f)

// Draws a pixel icon. It is centred by its real shape (not by the grid), on whole pixels so every "pixel" stays crisp.
// near = how active the icon is (colours blend from the muted dark-bar look to the dark-on-yellow look), press = finger down.
private fun DrawScope.tabPixelIcon(grid: List<String>, near: Float, press: Float) {
    val n = grid.size
    var minR = n; var maxR = -1; var minC = n; var maxC = -1
    for (r in 0 until n) for (c in 0 until n) if (grid[r][c] != '.') {
        minR = min(minR, r); maxR = max(maxR, r); minC = min(minC, c); maxC = max(maxC, c)
    }
    if (maxR < 0) return
    val cell = floor(min(size.width, size.height) / n).coerceAtLeast(1f)
    val ox = ((size.width - (maxC - minC + 1) * cell) / 2f).roundToInt().toFloat() - minC * cell
    val oy = ((size.height - (maxR - minR + 1) * cell) / 2f).roundToInt().toFloat() - minR * cell
    val bright = press * (1f - near) * 0.6f
    var main = lerp(TAB_MUTED, TAB_ICON, near)
    val hi = lerp(TAB_PAPER, TAB_ICON_HI, near)
    var lo = lerp(TAB_ICON_LO_OFF, TAB_INK, near)
    val acc = lerp(TAB_ACCENT_OFF, TAB_RED, near)
    if (bright > 0f) { main = lerp(main, TAB_PAPER, bright); lo = lerp(lo, TAB_MUTED, bright) }
    val shadow = lerp(Color.Black.copy(alpha = 0.55f), TAB_SHADE_ON, near)
    fun filled(r: Int, c: Int) = r in 0 until n && c in 0 until n && grid[r][c] != '.'
    for (r in 0 until n) for (c in 0 until n) if (filled(r, c)) {
        drawRect(shadow, Offset(ox + (c + 1) * cell, oy + (r + 1) * cell), Size(cell, cell))      // one-pixel drop shadow
    }
    for (r in 0 until n) for (c in 0 until n) if (filled(r, c)) {
        val color = when {
            grid[r][c] == 'a' -> acc
            !filled(r - 1, c) || !filled(r, c - 1) -> hi                                          // light top and left edges
            !filled(r + 1, c) || !filled(r, c + 1) -> lo                                          // dark bottom and right edges
            else -> main
        }
        drawRect(color, Offset(ox + c * cell, oy + r * cell), Size(cell, cell))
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
    val gTop = 14.dp.toPx()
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

@Composable
private fun BrutalistTabSlot(tab: BrutalistTab, index: Int, selected: Boolean, pos: () -> Float, onClick: () -> Unit, modifier: Modifier) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val press by animateFloatAsState(if (pressed) 1f else 0f, tween(80), label = "tabPress")
    Box(modifier
        .semantics { contentDescription = tab.label }
        .selectable(selected = selected, interactionSource = src, indication = null, role = Role.Tab, onClick = onClick),
        contentAlignment = Alignment.Center) {
        // The icon always sits in the exact centre of the slot. It only grows (from its centre), it never moves up or down.
        Canvas(Modifier.size(24.dp).graphicsLayer {
            val s = 1f + 0.25f * max(near(index, pos()), press * 0.8f)
            scaleX = s
            scaleY = s
        }) { tabPixelIcon(tab.icon.grid(), near(index, pos()), press) }
        // The name of the tab sits at the bottom edge of the block, so it does not push the icon off-centre.
        // It is 12 sp (the size this font is drawn for), black on yellow with a crisp light pixel shadow. A long name
        // shrinks step by step until it fits (down to 8 sp) before it gets cut with "...".
        var fs by remember(tab.label) { mutableFloatStateOf(12f) }
        Text(tab.label, color = TAB_INK, fontSize = fs.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false,
            overflow = TextOverflow.Ellipsis,
            style = LocalTextStyle.current.copy(shadow = Shadow(Color.White.copy(alpha = 0.7f), Offset(1.5f, 1.5f), 0f)),
            onTextLayout = { if (it.hasVisualOverflow && fs > 8f) fs -= 1f },
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp, start = 4.dp, end = 4.dp)
                .graphicsLayer {
                    val nr = near(index, pos())
                    alpha = nr * nr
                    translationY = (1f - nr) * 4.dp.toPx()
                })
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
    // The position of the yellow block, in slots. It animates from the old tab to the new one.
    val pos = remember { Animatable(selected.toFloat()) }
    LaunchedEffect(selected, springy) {
        pos.animateTo(selected.toFloat(), if (springy) spring(dampingRatio = 0.6f, stiffness = 420f) else tween(90, easing = LinearEasing))
    }
    Box(modifier.fillMaxWidth()) {
        Box(Modifier.fillMaxWidth().padding(end = shadow, bottom = shadow)) {
            Box(Modifier.matchParentSize().offset(shadow, shadow).background(TAB_INK))              // hard shadow of the bar
            BoxWithConstraints(Modifier.fillMaxWidth().height(84.dp).background(TAB_SLATE).border(4.dp, TAB_INK)
                .drawWithContent { drawContent(); tabRivets() }
                .padding(4.dp)
                .drawBehind { tabBarDetails(n, fancy, selected, pos.value) }) {
                val slotW = maxWidth / n
                val slotPx = with(LocalDensity.current) { slotW.toPx() }
                // the yellow block: it stretches while it moves
                Box(Modifier.width(slotW).fillMaxHeight()
                    .graphicsLayer {
                        val d = min(abs(selected - pos.value), 1f)
                        translationX = pos.value * slotPx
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
                        BrutalistTabSlot(tab, i, i == selected, { pos.value }, { onSelect(i) }, Modifier.weight(1f).fillMaxHeight())
                    }
                }
            }
        }
    }
}