// From Uiverse.io by zl306 - https://uiverse.io/zl306/shy-falcon-59
// MIT License, Copyright (c) zl306 (xianfish)
//
// Minecraft Bedrock style on/off switch for Life Quest, adapted for Jetpack Compose from the HTML/CSS switch.
// Kept from the CSS:
//   box of 60 x 26 with a thumb of 28 x 32 that sticks out 6 above the track   same sizes in dp
//   thumb translateX(32px) over 0.3 s, default "ease"                           the thumb travels 32 dp in 300 ms with the same easing
//   the track picture changes at once when checked (a background image cannot   the track sprite changes at once, only the thumb travels
//   fade), distinct off and on looks
//   image-rendering: pixelated                                                  everything is drawn as hard-edged pixels, no smoothing and no
//                                                                               bitmaps. A sprite is a small grid of colours (the track 30 x 13, the
//                                                                               thumb 14 x 16, two dp per pixel like the CSS pictures) drawn with
//                                                                               rectangles, so it stays crisp at every screen density.
// Only common Compose APIs are used (no Context, no R, no bitmaps), so the file can move to commonMain as it is.
// The sprites below are built by the small functions buildTrack() and buildThumb(). To use other pixel art, change the colours
// or the rules there, or fill BedrockSprite with a grid of your own.
package com.dayx.lifequest.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val BEDROCK_EASE = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)     // CSS "ease"

// A sprite is a grid of colours, row by row.
private class BedrockSprite(val cols: Int, val rows: Int, val px: Array<Color>)

private val BR_BORDER = Color(0xFF0A0A0A)

// The track, 30 x 13 pixels (60 x 26 dp). Off is grey, on is green. Dark top and left edge, light bottom and right edge,
// and a little speckle so the surface looks like a texture.
private fun buildTrack(on: Boolean): BedrockSprite {
    val cols = 30
    val rows = 13
    val fill = if (on) Color(0xFF3F9E2A) else Color(0xFF5A5A5E)
    val shade = if (on) Color(0xFF2D7A1E) else Color(0xFF3C3C40)
    val light = if (on) Color(0xFF6CC84A) else Color(0xFF7C7C82)
    val speck = if (on) Color(0xFF4DB336) else Color(0xFF656569)
    val dark = if (on) Color(0xFF379024) else Color(0xFF4F4F53)
    val px = Array(cols * rows) { i ->
        val r = i / cols
        val c = i % cols
        when {
            r == 0 || r == rows - 1 || c == 0 || c == cols - 1 -> BR_BORDER
            r == 1 || c == 1 -> shade
            r == rows - 2 || c == cols - 2 -> light
            (c * 31 + r * 17) % 7 == 0 -> speck
            (c * 13 + r * 29) % 11 == 3 -> dark
            else -> fill
        }
    }
    return BedrockSprite(cols, rows, px)
}

// The thumb, 14 x 16 pixels (28 x 32 dp): a stone-grey button with a light top-left bevel, a dark bottom-right bevel and two grip lines.
private fun buildThumb(): BedrockSprite {
    val cols = 14
    val rows = 16
    val face = Color(0xFFB0B0B0)
    val light = Color(0xFFEDEDED)
    val dark = Color(0xFF6E6E6E)
    val grip = Color(0xFF9A9A9A)
    val speck = Color(0xFFA6A6A6)
    val px = Array(cols * rows) { i ->
        val r = i / cols
        val c = i % cols
        when {
            r == 0 || r == rows - 1 || c == 0 || c == cols - 1 -> BR_BORDER
            r == 1 || c == 1 -> light
            r == rows - 2 || c == cols - 2 -> dark
            (c == 5 || c == 8) && r in 5..10 -> grip
            (c * 7 + r * 19) % 9 == 2 -> speck
            else -> face
        }
    }
    return BedrockSprite(cols, rows, px)
}

private val TRACK_OFF by lazy { buildTrack(false) }
private val TRACK_ON by lazy { buildTrack(true) }
private val THUMB by lazy { buildThumb() }

// Draws a sprite with hard edges (nearest neighbour). Every pixel edge is rounded to a whole device pixel, so there are no gaps and
// no blur, and runs of the same colour are drawn as one rectangle.
private fun DrawScope.drawSprite(s: BedrockSprite, x: Float, y: Float, w: Float, h: Float) {
    for (r in 0 until s.rows) {
        val y0 = y + (h * r / s.rows).roundToInt()
        val y1 = y + (h * (r + 1) / s.rows).roundToInt()
        var c = 0
        while (c < s.cols) {
            val color = s.px[r * s.cols + c]
            var e = c + 1
            while (e < s.cols && s.px[r * s.cols + e] == color) e++
            val x0 = x + (w * c / s.cols).roundToInt()
            val x1 = x + (w * e / s.cols).roundToInt()
            drawRect(color, Offset(x0, y0), Size(x1 - x0, y1 - y0))
            c = e
        }
    }
}

/**
 * The switch. animate = false makes the thumb jump instead of travelling (for the Low graphics setting).
 * onTap is called when the player toggles it, before onCheckedChange. Pass the app's tap vibration there.
 * The touch area is at least 48 dp high, the picture itself is 60 x 32 dp.
 */
@Composable
fun BedrockSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true,
                  animate: Boolean = true, onTap: () -> Unit = {}) {
    val t by animateFloatAsState(if (checked) 1f else 0f, tween(if (animate) 300 else 0, easing = BEDROCK_EASE), label = "bedrockThumb")
    Box(modifier.width(60.dp).heightIn(min = 48.dp)
        .toggleable(value = checked, enabled = enabled, role = Role.Switch, interactionSource = remember { MutableInteractionSource() },
            indication = null) { onTap(); onCheckedChange(it) },
        contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(60.dp, 32.dp).alpha(if (enabled) 1f else 0.5f)) {
            val trackTop = 6.dp.toPx()                       // the thumb is 6 dp taller than the track, and sticks out at the top
            drawSprite(if (checked) TRACK_ON else TRACK_OFF, 0f, trackTop, size.width, 26.dp.toPx())
            drawSprite(THUMB, 32.dp.toPx() * t, 0f, 28.dp.toPx(), 32.dp.toPx())
        }
    }
}