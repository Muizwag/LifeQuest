// Brutalist 8-bit building blocks for Life Quest: card, stepped progress bar, buttons, chip and dialog.
// The look is copied from BrutalistQuestCard (based on Uiverse.io by WattoRex - https://uiverse.io/WattoRex/odd-fish-37,
// MIT License, Copyright (c) WattoRex (Valentin Manier)): sharp corners, thick #0A0A0A borders, hard offset shadows with no blur,
// diagonal stripes and a stepped pixel bevel (light top and left edge, dark bottom and right edge).
//
// Only common Compose APIs are used (no Context, no R, no Android classes), so the file can move to commonMain as it is.
// Settings from the app come in as plain parameters: animate (the "UI animations" switch) and onTap (the tap vibration).
package com.dayx.lifequest.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import kotlin.math.ceil
import kotlin.math.max

/** The colours of the brutalist look. Same values as BrutalistQuestCard. */
object BrutalistPalette {
    val Ink = Color(0xFF0A0A0A)
    val Yellow = Color(0xFFF5E642)
    val Green = Color(0xFF00E060)
    val Red = Color(0xFFE8180A)
    val Paper = Color(0xFFF5F5F0)
    val Slate = Color(0xFF141418)
    val SlateDark = Color(0xFF0E0E12)
    val SlateLight = Color(0xFF2A323B)
    val Muted = Color(0xFFA8A49A)
}

/** The colour of the hard shadows. Ink by default. Ultra mode turns it crimson. */
val LocalBrutalistShadow = compositionLocalOf { BrutalistPalette.Ink }

// The press easing used by every key and card.
private val KIT_EASE = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

// Diagonal 45 degree stripes, 2 dp wide and 10 dp apart.
private fun DrawScope.kitStripes(alpha: Float) {
    val gap = 10.dp.toPx() * 1.4142f
    val c = Color.Black.copy(alpha = alpha)
    var x = -size.height
    while (x < size.width) {
        drawLine(c, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = 2.dp.toPx())
        x += gap
    }
}

// Stepped bevel just inside the border: light on the top and left, dark on the bottom and right, corners left out.
private fun DrawScope.kitBevel() {
    val s = 2.dp.toPx()
    if (size.width <= 4f * s || size.height <= 4f * s) return
    drawRect(Color.White.copy(alpha = 0.14f), Offset(s, 0f), Size(size.width - 2f * s, s))
    drawRect(Color.White.copy(alpha = 0.14f), Offset(0f, s), Size(s, size.height - 2f * s))
    drawRect(Color.Black.copy(alpha = 0.35f), Offset(s, size.height - s), Size(size.width - 2f * s, s))
    drawRect(Color.Black.copy(alpha = 0.35f), Offset(size.width - s, s), Size(s, size.height - 2f * s))
}

/**
 * A brutalist card: dark slate surface, 4 dp #0A0A0A border, 6 dp hard shadow, pixel bevel.
 * accent != null adds a diagonal-striped header band in that colour. stripes = false makes it flat (Low graphics).
 * onClick != null makes the whole card a key that slides into its shadow when pressed.
 */
@Composable
fun BrutalistCard(
    modifier: Modifier = Modifier,
    accent: Color? = null,
    stripes: Boolean = true,
    animate: Boolean = true,
    shadow: Dp = 6.dp,
    borderWidth: Dp = 4.dp,
    innerPadding: Dp = 14.dp,
    accentHeight: Dp = 12.dp,
    onClick: (() -> Unit)? = null,
    onTap: () -> Unit = {},
    content: @Composable ColumnScope.() -> Unit
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val push by animateFloatAsState(if (pressed && onClick != null) 1f else 0f,
        tween(if (animate) 90 else 0, easing = KIT_EASE), label = "brutalCardPush")
    Box(modifier.padding(end = shadow, bottom = shadow), propagateMinConstraints = true) {
        Box(Modifier.matchParentSize().offset(shadow, shadow).background(LocalBrutalistShadow.current))
        Column(Modifier
            .graphicsLayer { translationX = push * shadow.toPx(); translationY = push * shadow.toPx() }
            .background(BrutalistPalette.Slate).border(borderWidth, BrutalistPalette.Ink).padding(borderWidth)
            .then(if (onClick != null) Modifier.clickable(interactionSource = src, indication = null, role = Role.Button) { onTap(); onClick() } else Modifier)
            .drawWithContent { drawContent(); kitBevel() }) {
            CompositionLocalProvider(LocalContentColor provides BrutalistPalette.Paper) {
                if (accent != null) {
                    Box(Modifier.fillMaxWidth().height(accentHeight).background(accent)) {
                        if (stripes) Canvas(Modifier.fillMaxSize()) { kitStripes(0.14f) }
                    }
                    Box(Modifier.fillMaxWidth().height(3.dp).background(BrutalistPalette.Ink))
                }
                Column(Modifier.fillMaxWidth().padding(innerPadding), content = content)
            }
        }
    }
}

/**
 * A stepped pixel progress bar: a bordered dark track filled with blocks. Any progress shows at least one block.
 * height includes the 2 dp border.
 */
@Composable
fun BrutalistBar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 12.dp, animate: Boolean = true) {
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(if (animate) 500 else 0, easing = KIT_EASE), label = "brutalBar")
    Canvas(modifier.fillMaxWidth().height(height)) {
        val bw = 2.dp.toPx()
        val w = size.width
        val h = size.height
        if (w <= 2f * bw || h <= 2f * bw) return@Canvas
        drawRect(BrutalistPalette.Ink)
        drawRect(BrutalistPalette.SlateDark, Offset(bw, bw), Size(w - 2f * bw, h - 2f * bw))
        val gap = 2.dp.toPx()
        val innerW = w - 2f * bw
        val innerH = h - 2f * bw
        val count = max(1, (innerW / 10.dp.toPx()).toInt())
        val blockW = (innerW - gap * (count + 1)) / count
        if (blockW <= 0f) return@Canvas
        val lit = if (f <= 0f) 0 else ceil(f * count - 0.001f).toInt().coerceIn(1, count)
        val top = bw + 1.dp.toPx()
        val blockH = h - 2f * top
        val hl = (blockH / 4f).coerceAtLeast(1f)
        for (i in 0 until lit) {
            val x = bw + gap + i * (blockW + gap)
            drawRect(color, Offset(x, top), Size(blockW, blockH))
            drawRect(Color.White.copy(alpha = 0.35f), Offset(x, top), Size(blockW, hl))
            drawRect(Color.Black.copy(alpha = 0.25f), Offset(x, top + blockH - hl), Size(blockW, hl))
        }
    }
}

/**
 * A key. Solid face, 3 dp border, hard shadow. Pressed: the colours invert and the key slides into its shadow.
 * animate = false makes it snap. onTap is called before onClick (the tap vibration goes there).
 * pressedContent is the text colour while pressed (it sits on the dark pressed face).
 */
@Composable
fun BrutalistButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    face: Color,
    contentColor: Color,
    pressedContent: Color = face,
    shadow: Dp = 4.dp,
    borderWidth: Dp = 3.dp,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
    animate: Boolean = true,
    onTap: () -> Unit = {},
    content: @Composable RowScope.() -> Unit
) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val down = pressed && enabled
    val push by animateFloatAsState(if (down) 1f else 0f, tween(if (animate) 90 else 0, easing = KIT_EASE), label = "brutalBtnPush")
    val bg = if (down) BrutalistPalette.Ink else face
    val fg = if (down) pressedContent else contentColor
    Box(modifier.padding(end = shadow, bottom = shadow), propagateMinConstraints = true) {
        if (enabled) Box(Modifier.matchParentSize().offset(shadow, shadow).background(LocalBrutalistShadow.current))
        Box(Modifier
            .graphicsLayer { translationX = push * shadow.toPx(); translationY = push * shadow.toPx() }
            .background(bg).border(borderWidth, BrutalistPalette.Ink)
            .clickable(interactionSource = src, indication = null, enabled = enabled, role = Role.Button) { onTap(); onClick() }
            .padding(contentPadding),
            contentAlignment = Alignment.Center) {
            CompositionLocalProvider(LocalContentColor provides fg) {
                ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                    Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, content = content)
                }
            }
        }
    }
}

/** A flat text button: no face, a square highlight while pressed. */
@Composable
fun BrutalistTextButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                        onTap: () -> Unit = {}, content: @Composable RowScope.() -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    Box(modifier
        .alpha(if (enabled) 1f else 0.4f)
        .background(if (pressed && enabled) Color.White.copy(alpha = 0.14f) else Color.Transparent)
        .clickable(interactionSource = src, indication = null, enabled = enabled, role = Role.Button) { onTap(); onClick() }
        .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center) {
        CompositionLocalProvider(LocalContentColor provides BrutalistPalette.Yellow) {
            ProvideTextStyle(MaterialTheme.typography.labelLarge) {
                Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically, content = content)
            }
        }
    }
}

/**
 * A modal dialog in the same style: striped yellow header band, slate surface, 4 dp border, 8 dp hard shadow.
 * The parameters match Material's AlertDialog, so it can replace it as it is (containerColor is accepted and ignored).
 */
@Composable
fun BrutalistDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.Unspecified,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    confirmButton: @Composable () -> Unit = {},
    dismissButton: (@Composable () -> Unit)? = null
) {
    Dialog(onDismissRequest = onDismissRequest) {
        val sh = 8.dp
        Box(modifier.fillMaxWidth().padding(end = sh, bottom = sh)) {
            Box(Modifier.matchParentSize().offset(sh, sh).background(LocalBrutalistShadow.current))
            Column(Modifier.fillMaxWidth().background(BrutalistPalette.Slate).border(4.dp, BrutalistPalette.Ink).padding(4.dp)
                .drawWithContent { drawContent(); kitBevel() }) {
                Box(Modifier.fillMaxWidth().height(14.dp).background(BrutalistPalette.Yellow)) {
                    Canvas(Modifier.fillMaxSize()) { kitStripes(0.14f) }
                }
                Box(Modifier.fillMaxWidth().height(3.dp).background(BrutalistPalette.Ink))
                CompositionLocalProvider(LocalContentColor provides BrutalistPalette.Paper) {
                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(16.dp)) {
                        title?.invoke()
                        if (title != null && text != null) Spacer(Modifier.height(12.dp))
                        text?.invoke()
                    }
                    Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                        dismissButton?.invoke()
                        confirmButton()
                    }
                }
            }
        }
    }
}