package com.dayx.lifequest

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.lerp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ================= the auras (punchier version) =================
// Same seven auras and the same ideas as before: Classic gold to blue, Ember, Storm, Frost, Cosmic, The Void, Master of all quests.
// What is better:
//   - Light is added on top of the picture ("additive"), so glows and sparks really glow and the colours pop.
//   - Particles have a glowing halo and a bright core, and the fast ones leave a trail.
//   - Glows pulse with a sharper beat instead of a plain sine wave.
//   - Every aura got a signature detail: coals and flame tongues (Ember), lightning forks and rain splashes (Storm),
//     ice crystals on all four edges and drifting mist (Frost), three nebulas (Cosmic), a deep vignette with gravity frames (Void),
//     a gold shimmer on top (Master), and light waves from the middle (Classic).
//   - The soft shapes are built once per screen size (drawWithCache) and reused, so each frame allocates almost nothing.
// Level still sets the strength, and the "Animated background" and "Background glows" settings still switch the layers.

private val TAU = 2f * PI.toFloat()
private val ADD = BlendMode.Plus

// A glowing dot: a soft halo, the coloured body and a white core.
private fun DrawScope.glowDot(x: Float, y: Float, r: Float, col: Color, a: Float) {
    val aa = a.coerceIn(0f, 1f)
    if (aa <= 0.01f) return
    val c = Offset(x, y)
    drawCircle(col.copy(alpha = aa * 0.30f), r * 2.4f, c, blendMode = ADD)
    drawCircle(col.copy(alpha = aa), r, c, blendMode = ADD)
    drawCircle(Color.White.copy(alpha = aa * 0.8f), r * 0.5f, c)
}

// A glowing line: a wide faint line under a thin bright one.
private fun DrawScope.auraStreak(x0: Float, y0: Float, x1: Float, y1: Float, col: Color, a: Float, wdt: Float) {
    val aa = a.coerceIn(0f, 1f)
    if (aa <= 0.01f) return
    drawLine(col.copy(alpha = aa * 0.30f), Offset(x0, y0), Offset(x1, y1), strokeWidth = wdt * 2.6f, cap = StrokeCap.Round, blendMode = ADD)
    drawLine(col.copy(alpha = aa), Offset(x0, y0), Offset(x1, y1), strokeWidth = wdt, cap = StrokeCap.Round, blendMode = ADD)
}

// A beat that is quiet for a long time and then hits: 0..1.
private fun beat(x: Float): Float { val s = 0.5f + 0.5f * sin(x); return s * s }

// Shapes that are built once per screen size.
private class AuraGfx(val edge: Brush, val b1: Brush, val b2: Brush, val b3: Brush, val top: Brush, val bottom: Brush,
                      val diamond: Path, val tint: Color)

private fun buildGfx(style: Int, level: Int, gold: Color, w: Float, h: Float): AuraGfx {
    val big = maxOf(w, h)
    val mid = Offset(w / 2f, h / 2f)
    fun edge(c: Color, reach: Float = 0.5f): Brush = Brush.radialGradient(reach to Color.Transparent, 1f to c, center = mid, radius = big * 0.72f)
    fun blob(colors: List<Color>): Brush = Brush.radialGradient(colors = colors, center = Offset.Zero, radius = 1f)
    fun blob(c1: Color, c2: Color): Brush = blob(listOf(c1, c2))
    fun blob(c1: Color, c2: Color, c3: Color): Brush = blob(listOf(c1, c2, c3))
    val none = Brush.radialGradient(listOf(Color.Transparent, Color.Transparent), center = mid, radius = big)
    val diamond = Path().apply { moveTo(0f, -1f); lineTo(0.34f, 0f); lineTo(0f, 1f); lineTo(-0.34f, 0f); close() }
    return when (style) {
        1 -> AuraGfx(edge(Color(0xFFFF6714)),
            blob(Color(0xFFFFD45A), Color(0xFFFF7A1A).copy(alpha = 0.65f), Color.Transparent), none, none, none,
            Brush.verticalGradient(listOf(Color.Transparent, Color(0xFFFF6A14)), startY = h * 0.78f, endY = h), diamond, Color(0xFFFF7614))
        2 -> AuraGfx(edge(Color(0xFF3F86FF)), none, none, none,
            Brush.verticalGradient(listOf(Color(0xFF08102A), Color.Transparent), startY = 0f, endY = h * 0.4f), none, diamond, Color(0xFF5BA5FF))
        3 -> AuraGfx(edge(Color(0xFF89E2FF)), blob(Color(0xFFDFF8FF), Color.Transparent), none, none, none, none, diamond, Color(0xFF89E2FF))
        4 -> AuraGfx(edge(Color(0xFF674CFF)), blob(Color(0xFFA34CFF), Color.Transparent), blob(Color(0xFF14D4FF), Color.Transparent),
            blob(Color(0xFFFF5BD6), Color.Transparent), none, none, diamond, Color(0xFFA886FF))
        5 -> AuraGfx(edge(Color(0xFFAF7FFF), 0.72f),
            Brush.radialGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.62f), center = mid, radius = big * 0.72f),
            none, none, none, none, diamond, Color(0xFFAF7FFF))
        6 -> AuraGfx(edge(Color(0xFFFFC914)),
            Brush.radialGradient(listOf(Color(0xFFFF2841), Color.Transparent), center = Offset(0f, h / 2f), radius = big * 0.6f),
            Brush.radialGradient(listOf(Color(0xFF3CFF4A), Color.Transparent), center = Offset(w, h / 2f), radius = big * 0.6f),
            none,
            Brush.verticalGradient(listOf(Color(0xFFFFE272), Color.Transparent), startY = 0f, endY = h * 0.14f), none, diamond, Color(0xFFFFC914))
        else -> {
            val apw = ((level - 1) / 30f).coerceIn(0f, 1f)
            val col = lerp(gold, Color(0xFF5BA5FF), apw)
            AuraGfx(edge(col), none, none, none, none, none, diamond, col)
        }
    }
}

/**
 * The full-screen part of an aura. It goes behind the Scaffold, inside GlassBackdrop, and replaces the old auraScreen canvas.
 * phaseS = the slow animation clock of the background (0..1, repeating). glows = the light layers, anim = the moving particles.
 */
@Composable
fun AuraScreenLayer(style: Int, level: Int, phaseS: androidx.compose.runtime.State<Float>, glows: Boolean, anim: Boolean,
                    redGreen: Boolean, ultra: Boolean) {
    val gold = if (ultra) UltraPal.xp else Dark.xp
    Box(Modifier.fillMaxSize().drawWithCache {
        val g = buildGfx(style, level, gold, size.width, size.height)
        val deco = buildDeco(style, size.width, size.height, density)
        onDrawBehind {
            val ph0 = phaseS.value
            // Ultra mode: the aura cycles twice as fast and surges unevenly.
            val ph = if (ultra) (ph0 * 2f) % 1f else ph0
            val apw = ((level - 1) / 30f).coerceIn(0f, 1f)
            var pw = if (style == 0) 0.4f + 0.6f * apw else auraPower(level, AURAS[style.coerceIn(0, AURAS.size - 1)].unlock)
            if (ultra) pw = (pw * (0.85f + 0.4f * ultraSurge(ph0))).coerceAtMost(1.6f)
            when (style) {
                1 -> auraEmber(g, ph, pw, glows, anim)
                2 -> auraStorm(g, ph, pw, glows, anim)
                3 -> auraFrost(g, deco, ph, pw, glows, anim)
                4 -> auraCosmic(g, ph, pw, glows, anim)
                5 -> auraVoid(g, deco, ph, pw, glows, anim)
                6 -> auraMaster(g, ph, pw, glows, anim, redGreen)
                else -> auraClassic(g, level, apw, ph, glows, anim)
            }
        }
    })
}

// ---------- Classic: gold turning to blue as you level up ----------
private fun DrawScope.auraClassic(g: AuraGfx, level: Int, apw: Float, ph: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val col = g.tint
    if (glows && level >= 2) {
        drawRect(g.edge, alpha = ((0.10f + 0.26f * apw) * (0.75f + 0.5f * beat(tt * 3f))).coerceIn(0f, 1f), blendMode = ADD)
        // from level 10, light waves leave the middle and fade out
        if (level >= 10) for (k in 0 until 2) {
            val pr = (ph * 2f + k * 0.5f) % 1f
            val s = 0.25f + 0.95f * pr
            drawRect(col.copy(alpha = (1f - pr) * 0.14f * apw), Offset((w - w * s) / 2f, (h - h * s) / 2f), Size(w * s, h * s),
                style = Stroke(2f * d), blendMode = ADD)
        }
    }
    if (anim && level >= 3) {
        val n = 6 + (apw * 34).toInt()
        for (i in 0 until n) {
            val age = (ph * (1 + i % 2) + rnd(i, 21)) % 1f
            val x = w * rnd(i, 22) + sin(age * 6.28f + i) * 12f * d
            val y = h * (1f - age)
            val r = (1.4f + 2.2f * rnd(i, 23)) * d * (0.8f + apw * 0.8f)
            val a = sin(PI.toFloat() * age) * 0.9f
            val c2 = lerp(col, Color.White, 0.25f * rnd(i, 24))
            auraStreak(x, y + r * 6f, x, y, c2, a * 0.5f, r * 0.8f)
            glowDot(x, y, r, c2, a)
        }
        if (level >= 15) {
            val slot = (ph * 8f).toInt()
            val inSlot = (ph * 8f) % 1f
            if (inSlot < 0.14f && rnd(slot, 24) > 0.35f) {
                val left = rnd(slot, 25) > 0.5f
                boltPath(if (left) 6f * d else w - 6f * d, h * (0.1f + 0.5f * rnd(slot, 26)), if (left) 0.25f else -0.25f, 1f, h * 0.25f, 9, 40f * d,
                    slot, (ph * 90f).toInt(), col, 1f - inSlot / 0.14f, d)
            }
        }
    }
}

// ---------- Ember: fire at the edges, coals and flame tongues at the bottom, rising sparks ----------
private fun DrawScope.auraEmber(g: AuraGfx, ph: Float, pw: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val hot = Color(0xFFFFC83C)
    val red = Color(0xFFFF3414)
    val flick = (0.80f + 0.20f * sin(tt * 5f) * sin(tt * 3f + 1f) + 0.05f * sin(tt * 13f)).coerceAtLeast(0.4f)
    if (glows) {
        drawRect(g.edge, alpha = ((0.16f + 0.26f * pw) * flick).coerceIn(0f, 1f), blendMode = ADD)
        drawRect(g.bottom, Offset(0f, h * 0.78f), Size(w, h * 0.22f), alpha = ((0.30f + 0.35f * pw) * flick).coerceIn(0f, 1f), blendMode = ADD)
        val n = 8
        for (i in 0 until n) {
            val fx = w * (i + 0.5f) / n + sin(tt * 2f + i * 1.7f) * 10f * d
            val fh = h * (0.05f + 0.08f * rnd(i, 1) + 0.03f * sin(tt * 7f + i * 2.1f)) * (0.7f + 0.9f * pw)
            withTransform({ translate(fx, h); scale(w / n * 0.85f, fh, Offset.Zero) }) {
                drawCircle(g.b1, 1f, Offset.Zero, alpha = (0.55f * flick).coerceIn(0f, 1f), blendMode = ADD)
            }
        }
    }
    if (anim) {
        val n = 14 + (pw * 30).toInt()
        for (i in 0 until n) {
            val age = (ph * (2 + i % 3) + rnd(i, 61)) % 1f
            val x = w * rnd(i, 62) + sin(age * 12.5f + i) * 16f * d
            val y = h * (1.02f - age * 1.08f)
            val r = (1.2f + 2.4f * rnd(i, 63)) * d * (1f - age * 0.55f) * (0.8f + 0.5f * pw)
            val col = lerp(hot, red, age)
            val a = (1f - age) * minOf(1f, age * 10f)
            auraStreak(x, y + r * 7f * (1f - age * 0.5f), x, y, col, a * 0.6f, r * 0.9f)
            glowDot(x, y, r, col, a)
        }
    }
}

// A soft round or oval light (or shadow). Built from a few flat circles, so nothing new is allocated per frame.
private fun DrawScope.soft(x: Float, y: Float, rx: Float, ry: Float, col: Color, a: Float, mode: BlendMode = BlendMode.Plus) {
    val aa = a.coerceIn(0f, 1f)
    if (aa <= 0.01f) return
    for (k in 0 until 3) {
        val s = 1f - k * 0.28f
        drawOval(col.copy(alpha = aa * 0.38f), Offset(x - rx * s, y - ry * s), Size(rx * s * 2f, ry * s * 2f), blendMode = mode)
    }
}

// Shapes with many lines (frost ferns, void cracks), built once per screen size.
private fun buildDeco(style: Int, w: Float, h: Float, d: Float): Path {
    val p = Path()
    fun branch(x: Float, y: Float, ang: Float, len: Float, depth: Int, seed: Int) {
        val x1 = x + cos(ang) * len
        val y1 = y + sin(ang) * len
        p.moveTo(x, y)
        p.lineTo(x1, y1)
        if (depth <= 0) return
        for (k in 1..3) {
            val f = k / 4f
            val side = if (k % 2 == 0) 1f else -1f
            branch(x + (x1 - x) * f, y + (y1 - y) * f, ang + side * (0.7f + 0.4f * rnd(seed + k, 201)),
                len * 0.42f * (1.1f - f * 0.5f), depth - 1, seed * 3 + k)
        }
    }
    if (style == 3) {
        // frost ferns growing out of the four corners
        val corners = listOf(Triple(0f, 0f, 0.8f), Triple(w, 0f, 2.34f), Triple(0f, h, -0.8f), Triple(w, h, -2.34f))
        corners.forEachIndexed { i, (x, y, ang) ->
            for (j in -1..1) branch(x, y, ang + j * 0.55f, (if (j == 0) 105f else 72f) * d, 2, i * 10 + j + 5)
        }
    }
    if (style == 5) {
        // jagged cracks in reality, coming in from the side edges
        for (i in 0 until 8) {
            val left = i % 2 == 0
            var x = if (left) 0f else w
            var y = h * (0.08f + 0.84f * rnd(i, 202))
            p.moveTo(x, y)
            for (k in 0 until 6) {
                x += (if (left) 1f else -1f) * (8f + 14f * rnd(i * 7 + k, 203)) * d
                y += (rnd(i * 7 + k, 204) - 0.5f) * 30f * d
                p.lineTo(x, y)
            }
        }
    }
    return p
}

// ---------- Storm: rolling clouds, wind-driven rain, branched lightning that double-flashes, sparks crawling up the edges ----------
private fun DrawScope.auraStorm(g: AuraGfx, ph: Float, pw: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val ice = Color(0xFF9CC4FF)
    val bolt = Color(0xFF5BA5FF)
    val slot = (ph * 10f).toInt()
    val inSlot = (ph * 10f) % 1f
    val strike = inSlot < 0.30f && rnd(slot, 68) > 0.55f - 0.3f * pw
    // two quick flashes, then an afterglow
    val fa = if (!strike) 0f else if (inSlot < 0.07f) 1f else if (inSlot < 0.11f) 0.15f else (1f - (inSlot - 0.11f) / 0.19f)
    val strikeX = w * (0.15f + 0.7f * rnd(slot * 7, 69))
    if (glows) {
        drawRect(g.top, alpha = (0.55f * pw).coerceIn(0f, 1f))
        drawRect(g.edge, alpha = (0.14f + 0.22f * pw + 0.35f * fa).coerceIn(0f, 1f), blendMode = ADD)
        // cloud bank: dark bodies with blue light inside them, brighter while lightning strikes
        for (i in 0 until 9) {
            val cx = w * (i / 8f) + sin(tt * (1 + i % 2) + i * 1.9f) * 26f * d
            val cy = h * 0.015f + rnd(i, 210) * 34f * d
            val r = (48f + 40f * rnd(i, 211)) * d
            soft(cx, cy, r, r * 0.55f, Color(0xFF050914), 0.75f * pw, BlendMode.SrcOver)
            soft(cx, cy + r * 0.2f, r * 0.7f, r * 0.3f, bolt, 0.10f + 0.55f * fa * rnd(i + slot, 212))
        }
        if (fa > 0f) {
            drawRect(Color(0xFFBFD8FF).copy(alpha = 0.18f * pw * fa), blendMode = ADD)
            soft(strikeX, h, w * 0.45f, h * 0.09f, bolt, fa * 0.7f)
        }
    }
    if (anim) {
        val gust = 0.22f + 0.12f * sin(tt * 2f)
        val rain = 24 + (pw * 34).toInt()
        for (i in 0 until rain) {
            val layer = i % 3
            val age = (ph * (4 + layer * 2) + rnd(i, 65)) % 1f
            val x = w * (rnd(i, 66) * 1.3f - 0.3f) + age * w * gust
            val y = h * (age * 1.1f - 0.05f)
            val len = (10f + layer * 9f) * (0.7f + 0.6f * rnd(i, 67)) * d
            drawLine(ice.copy(alpha = 0.12f + layer * 0.10f), Offset(x, y), Offset(x - len * gust, y - len),
                strokeWidth = (0.9f + layer * 0.5f) * d, cap = StrokeCap.Round)
        }
        for (i in 0 until 10) {
            val age = (ph * 8f + rnd(i, 160)) % 1f
            val sx = w * rnd(i, 161)
            val r = (3f + 11f * age) * d
            drawOval(ice.copy(alpha = (1f - age) * 0.5f), Offset(sx - r, h - 8f * d - r * 0.25f), Size(r * 2f, r * 0.5f), style = Stroke(1.2f * d))
        }
        // electricity crawling up both side edges
        val frame = (ph * 120f).toInt()
        for (s in 0 until 2) {
            val y0 = h * (1f - (ph * (3 + s) + s * 0.5f) % 1f)
            val x = if (s == 0) 5f * d else w - 5f * d
            boltPath(x, y0, 0f, -1f, h * 0.16f, 10, 14f * d, 300 + s, frame, bolt, 0.75f * pw, d)
        }
        if (strike && fa > 0.1f) {
            val bolts = 1 + (pw * 2f).toInt()
            for (b in 0 until bolts) {
                val bx = if (b == 0) strikeX else w * (0.05f + 0.9f * rnd(slot * 7 + b, 69))
                val dx = (rnd(slot * 5 + b, 70) - 0.5f) * 0.4f
                val len = h * (if (b == 0) 0.85f else 0.25f + 0.3f * rnd(slot + b, 71))
                boltPath(bx, 0f, dx, 1f, len, 14, 55f * d, slot * 5 + b, slot, bolt, fa, d)
                if (b == 0) boltPath(bx, 0f, dx, 1f, len, 14, 55f * d, slot * 5 + b, slot, Color.White, fa * 0.7f, d)
                for (f in 1..3) {
                    val at = f * 0.23f
                    boltPath(bx + dx * len * at, len * at, dx + (if (f % 2 == 0) 0.6f else -0.6f), 1f, len * 0.18f, 6, 30f * d,
                        slot * 9 + b * 3 + f, slot, bolt, fa * 0.75f, d)
                }
            }
        }
    }
}

// A six-armed snowflake.
private fun DrawScope.flake(x: Float, y: Float, r: Float, rot: Float, col: Color, a: Float, d: Float) {
    val c = col.copy(alpha = a.coerceIn(0f, 1f))
    for (k in 0 until 6) {
        val an = rot + k * TAU / 6f
        val ex = x + cos(an) * r
        val ey = y + sin(an) * r
        drawLine(c, Offset(x, y), Offset(ex, ey), strokeWidth = 1.1f * d, cap = StrokeCap.Round, blendMode = ADD)
        val mx = x + cos(an) * r * 0.58f
        val my = y + sin(an) * r * 0.58f
        for (s in -1..1 step 2) drawLine(c, Offset(mx, my), Offset(mx + cos(an + s * 0.8f) * r * 0.32f, my + sin(an + s * 0.8f) * r * 0.32f),
            strokeWidth = 0.9f * d, cap = StrokeCap.Round, blendMode = ADD)
    }
}

// One ice crystal. A tall diamond with a bright core, centred on (x, y).
private fun DrawScope.crystal(g: AuraGfx, x: Float, y: Float, rotDeg: Float, len: Float, col: Color, a: Float) {
    withTransform({ translate(x, y); rotate(rotDeg, Offset.Zero); scale(len * 0.5f, len * 0.5f, Offset.Zero) }) {
        drawPath(g.diamond, col.copy(alpha = (a * 0.40f).coerceIn(0f, 1f)), blendMode = ADD)
    }
    withTransform({ translate(x, y); rotate(rotDeg, Offset.Zero); scale(len * 0.22f, len * 0.40f, Offset.Zero) }) {
        drawPath(g.diamond, Color.White.copy(alpha = (a * 0.55f).coerceIn(0f, 1f)))
    }
}

// ---------- Frost: aurora curtains, frost ferns in the corners, a wall of ice spikes, turning snowflakes ----------
private fun DrawScope.auraFrost(g: AuraGfx, deco: Path, ph: Float, pw: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val cyan = Color(0xFF89E2FF)
    if (glows) {
        drawRect(g.edge, alpha = (0.14f + 0.24f * pw).coerceIn(0f, 1f), blendMode = ADD)
        // northern lights: three ribbons of vertical light that wave
        val cols = listOf(Color(0xFF3CFFC0), Color(0xFF45C8FF), Color(0xFF9B7BFF))
        for (band in 0 until 3) for (i in 0 until 22) {
            val x = w * (i + 0.5f) / 22f
            val wave = sin(tt * (1 + band % 2) + i * 0.45f + band * 2.1f)
            val top = h * (0.02f + band * 0.045f) + wave * 22f * d
            val len = h * (0.07f + 0.06f * (0.5f + 0.5f * sin(tt * 2f + i * 0.8f + band)))
            drawLine(cols[band].copy(alpha = (0.05f + 0.07f * pw) * (0.6f + 0.4f * wave)), Offset(x, top), Offset(x + wave * 8f * d, top + len),
                strokeWidth = w / 20f, cap = StrokeCap.Round, blendMode = ADD)
        }
        drawPath(deco, cyan.copy(alpha = 0.10f + 0.10f * pw), style = Stroke(width = 5f * d, cap = StrokeCap.Round), blendMode = ADD)
        drawPath(deco, Color(0xFFE8FBFF).copy(alpha = (0.35f + 0.30f * pw) * (0.85f + 0.15f * sin(tt * 3f))),
            style = Stroke(width = 1.2f * d, cap = StrokeCap.Round), blendMode = ADD)
        // ice spikes rising from the bottom edge
        for (i in 0 until 17) {
            val len = (22f + 52f * rnd(i, 72)) * d * (0.6f + 0.6f * pw)
            crystal(g, w * i / 16f, h - len * 0.25f, (rnd(i, 73) - 0.5f) * 30f, len, cyan, 0.65f + 0.35f * pw)
        }
        for (i in 0 until 3) {
            soft(w * (0.2f + 0.3f * i) + sin(tt + i * 2f) * w * 0.08f, h, w * 0.4f, h * 0.07f, Color(0xFFDFF8FF), 0.12f + 0.14f * pw)
        }
    }
    if (anim) {
        val n = 16 + (pw * 30).toInt()
        for (i in 0 until n) {
            val age = (ph * (1 + i % 3) + rnd(i, 75)) % 1f
            val x = w * rnd(i, 76) + sin(age * 9.4f + i) * 22f * d
            val y = h * age
            val a = sin(PI.toFloat() * age).coerceIn(0f, 1f)
            if (i % 6 == 0) flake(x, y, (7f + 7f * rnd(i, 77)) * d, tt * (1 + i % 2) + i, Color(0xFFD9F8FF), a * 0.85f, d)
            else drawCircle(Color(0xFFC9F5FF).copy(alpha = a * 0.8f), (1f + 1.6f * rnd(i, 78)) * d, Offset(x, y))
        }
        // diamond dust that flashes for a moment
        for (i in 0 until 12) {
            val s = beat(tt * (3 + i % 3) + i * 2.3f)
            sparkle(w * rnd(i, 79), h * rnd(i, 80), (3f + 6f * s) * d, Color(0xFFEFFFFF), s * s, d)
        }
    }
}

// ---------- Cosmic: a spiral galaxy, nebulas, a ringed planet, constellations and a meteor shower ----------
private fun DrawScope.auraCosmic(g: AuraGfx, ph: Float, pw: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val big = maxOf(w, h)
    val lilac = Color(0xFFBEADFF)
    val gx = w * 0.68f
    val gy = h * 0.34f
    if (glows) {
        val rad = big * 0.55f
        withTransform({ translate(w * (0.20f + 0.08f * sin(tt)), h * (0.22f + 0.06f * cos(tt))); scale(rad, rad, Offset.Zero) }) {
            drawCircle(g.b1, 1f, Offset.Zero, alpha = (0.28f * pw + 0.06f).coerceIn(0f, 1f), blendMode = ADD)
        }
        withTransform({ translate(w * (0.82f + 0.06f * cos(tt)), h * (0.72f + 0.05f * sin(tt))); scale(rad, rad, Offset.Zero) }) {
            drawCircle(g.b2, 1f, Offset.Zero, alpha = (0.22f * pw + 0.05f).coerceIn(0f, 1f), blendMode = ADD)
        }
        withTransform({ translate(w * (0.40f + 0.05f * sin(tt * 2f)), h * (0.55f + 0.05f * cos(tt * 2f))); scale(rad * 0.6f, rad * 0.6f, Offset.Zero) }) {
            drawCircle(g.b3, 1f, Offset.Zero, alpha = (0.14f * pw).coerceIn(0f, 1f), blendMode = ADD)
        }
        drawRect(g.edge, alpha = (0.10f + 0.12f * pw).coerceIn(0f, 1f), blendMode = ADD)
        soft(gx, gy, w * 0.14f, w * 0.09f, Color(0xFFFFE9C8), 0.30f * pw)
        // the ringed planet, low on the left
        val px = w * 0.14f
        val py = h * 0.80f + sin(tt) * 6f * d
        val pr = 30f * d
        soft(px, py, pr * 2f, pr * 2f, Color(0xFF7A5CFF), 0.20f * pw)
        drawCircle(Color(0xFF5B3FBF).copy(alpha = 0.75f), pr, Offset(px, py))
        drawCircle(Color(0xFF14D4FF).copy(alpha = 0.30f), pr * 0.72f, Offset(px - pr * 0.2f, py - pr * 0.2f), blendMode = ADD)
        drawCircle(Color.Black.copy(alpha = 0.35f), pr * 0.8f, Offset(px + pr * 0.18f, py + pr * 0.18f))
        withTransform({ rotate(-18f, Offset(px, py)) }) {
            for (k in 0 until 3) {
                val rx = pr * (1.5f + k * 0.22f)
                drawArc(lerp(Color(0xFFFF5BD6), Color(0xFF9FE8FF), k / 2f).copy(alpha = 0.7f - k * 0.15f), 0f, 180f, false,
                    Offset(px - rx, py - rx * 0.28f), Size(rx * 2f, rx * 0.56f), style = Stroke(2f * d), blendMode = ADD)
            }
        }
    }
    if (anim) {
        // spiral galaxy: three arms of stars turning around the core
        val perArm = 16 + (pw * 14).toInt()
        for (arm in 0 until 3) for (i in 0 until perArm) {
            val f = (i + 1f) / perArm
            val an = arm * TAU / 3f + f * 4.2f + tt + (rnd(i, arm + 220) - 0.5f) * 0.45f
            val r = f * w * 0.42f
            val x = gx + cos(an) * r
            val y = gy + sin(an) * r * 0.62f
            val col = lerp(Color(0xFFFFE9C8), if (arm == 1) Color(0xFFFF5BD6) else Color(0xFF6FB8FF), f)
            drawCircle(col.copy(alpha = (1f - f * 0.7f) * 0.8f), (2.2f - f) * d, Offset(x, y), blendMode = ADD)
        }
        for (i in 0 until 30 + (pw * 30).toInt()) {
            val tw = 0.25f + 0.75f * (0.5f + 0.5f * sin(tt * (2 + i % 4) + i))
            val o = Offset(w * rnd(i, 78), h * rnd(i, 79))
            if (i % 9 == 0) sparkle(o.x, o.y, 5f * d, Color.White, tw * 0.9f, d)
            else drawCircle((if (i % 3 == 0) lilac else Color.White).copy(alpha = tw * 0.7f), (0.7f + 1.2f * rnd(i, 80)) * d, o)
        }
        // two constellations that light up one star after another
        for (c in 0 until 2) {
            var last = Offset.Zero
            for (i in 0 until 5) {
                val o = Offset(w * (0.08f + 0.5f * c + 0.085f * i + 0.04f * rnd(i, 221 + c)), h * (0.10f + 0.48f * c + 0.09f * rnd(i, 223 + c)))
                val lit = beat(tt * 2f - i * 0.6f + c * 3f)
                if (i > 0) drawLine(lilac.copy(alpha = 0.15f + 0.35f * lit), last, o, strokeWidth = 1f * d, blendMode = ADD)
                glowDot(o.x, o.y, (1.6f + 1.4f * lit) * d, lilac, 0.4f + 0.6f * lit)
                last = o
            }
        }
        // meteor shower
        for (m in 0 until 1 + (pw * 3f).toInt()) {
            val cyc = ph * 7f + m * 0.29f
            val inSlot = cyc % 1f
            val slot = (cyc.toInt() % 7) + m * 11
            if (inSlot < 0.35f && rnd(slot, 81) > 0.2f) {
                val pr = inSlot / 0.35f
                val hx = w * (0.35f + 0.75f * rnd(slot, 82)) - w * 0.6f * pr
                val hy = h * (0.02f + 0.45f * rnd(slot, 83)) + w * 0.45f * pr
                val fa = sin(PI.toFloat() * pr)
                auraStreak(hx + 0.8f * 130f * d, hy - 0.6f * 130f * d, hx, hy, Color(0xFF9FE8FF), 0.6f * fa, 1.4f * d)
                auraStreak(hx + 0.8f * 50f * d, hy - 0.6f * 50f * d, hx, hy, Color.White, 0.9f * fa, 2.4f * d)
                glowDot(hx, hy, 3f * d, lilac, fa)
            }
        }
    }
}

// ---------- The Void: a black hole with a burning disc, cracks in the edges, tendrils, everything pulled inward ----------
private fun DrawScope.auraVoid(g: AuraGfx, deco: Path, ph: Float, pw: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val big = maxOf(w, h)
    val mid = Offset(w / 2f, h * 0.46f)
    val lav = Color(0xFFAF7FFF)
    val pink = Color(0xFFFF4FD8)
    val hole = w * (0.13f + 0.06f * pw) * (1f + 0.04f * sin(tt * 3f))
    // half of the tilted disc: front = the half that passes in front of the hole
    fun disc(front: Boolean) {
        withTransform({ rotate(-14f, mid) }) {
            for (k in 0 until 6) {
                val rx = hole * (1.35f + k * 0.24f)
                val ry = rx * 0.30f
                val col = lerp(Color(0xFFFFD9F5), Color(0xFF5B2BD6), k / 5f)
                val tl = Offset(mid.x - rx, mid.y - ry)
                val sz = Size(rx * 2f, ry * 2f)
                drawArc(col.copy(alpha = (0.30f - k * 0.03f) * (0.5f + pw * 0.5f)), if (front) 0f else 180f, 180f, false, tl, sz,
                    style = Stroke(3f * d), blendMode = ADD)
                // bright clumps of matter running around the disc
                val start = ((ph * (8 - k) * 360f) + k * 67f) % 360f
                if ((start < 180f) == front) drawArc(col.copy(alpha = 0.85f), start, 34f, false, tl, sz,
                    style = Stroke(2.4f * d, cap = StrokeCap.Round), blendMode = ADD)
            }
        }
    }
    if (glows) {
        drawRect(g.b1)
        drawRect(g.edge, alpha = ((0.20f + 0.32f * pw) * (0.75f + 0.25f * sin(tt * 2f))).coerceIn(0f, 1f), blendMode = ADD)
        val flick = 0.6f + 0.4f * rnd((ph * 60f).toInt(), 230)
        drawPath(deco, lav.copy(alpha = 0.22f * pw * flick), style = Stroke(6f * d, cap = StrokeCap.Round), blendMode = ADD)
        drawPath(deco, Color(0xFFF0D8FF).copy(alpha = 0.70f * pw * flick), style = Stroke(1.2f * d, cap = StrokeCap.Round), blendMode = ADD)
        soft(mid.x, mid.y, hole * 2.6f, hole * 2.2f, Color(0xFF5B1FBF), 0.30f * pw)
        disc(false)
        drawCircle(Color.Black.copy(alpha = 0.80f), hole, mid)
        drawCircle(pink.copy(alpha = 0.25f * pw), hole + 4f * d, mid, style = Stroke(8f * d), blendMode = ADD)
        drawCircle(Color(0xFFFFE8FF).copy(alpha = 0.75f), hole + 1f * d, mid, style = Stroke(1.6f * d), blendMode = ADD)
        disc(true)
    }
    if (anim) {
        // shadow tendrils reaching up from the bottom
        val tp = Path()
        for (i in 0 until 6) {
            val bx = w * (i + 0.5f) / 6f
            val len = h * (0.10f + 0.14f * rnd(i, 231)) * (0.6f + 0.6f * pw)
            tp.reset()
            tp.moveTo(bx, h)
            for (k in 1..10) {
                val f = k / 10f
                tp.lineTo(bx + sin(tt * (2 + i % 2) + f * 5f + i) * 26f * d * f, h - len * f)
            }
            drawPath(tp, Color.Black.copy(alpha = 0.55f), style = Stroke(11f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
            drawPath(tp, lav.copy(alpha = 0.45f), style = Stroke(2f * d, cap = StrokeCap.Round, join = StrokeJoin.Round), blendMode = ADD)
        }
        val n = 24 + (pw * 30).toInt()
        for (i in 0 until n) {
            val ang = rnd(i, 71) * TAU
            val age = (ph * (2 + i % 3) + rnd(i, 72)) % 1f
            fun pos(a0: Float): Offset {
                val dist = hole + (big * 0.62f - hole) * (1f - a0 * a0)
                val an = ang + a0 * a0 * 2.6f
                return Offset(mid.x + cos(an) * dist * 0.8f, mid.y + sin(an) * dist)
            }
            val p1 = pos(age)
            val p0 = pos((age - 0.06f).coerceAtLeast(0f))
            val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.8f
            val col = lerp(lav, pink, rnd(i, 74))
            auraStreak(p0.x, p0.y, p1.x, p1.y, col, a * 0.8f, (0.8f + 1.6f * rnd(i, 73)) * d)
        }
    }
}

// ---------- Master of all quests: golden sun rays, fireworks, red and green comets racing around the screen ----------
private fun DrawScope.auraMaster(g: AuraGfx, ph: Float, pw: Float, glows: Boolean, anim: Boolean, redGreen: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val tt = ph * TAU
    val red = Color(0xFFFF2841)
    val green = Color(0xFF3CFF4A)
    val gold = Color(0xFFFFC914)
    // a point on the screen border, t = 0..1 goes once around
    fun border(t: Float): Offset {
        val m = 7f * d
        val bw = w - 2f * m
        val bh = h - 2f * m
        var s = (t - kotlin.math.floor(t)) * 2f * (bw + bh)
        if (s < bw) return Offset(m + s, m)
        s -= bw
        if (s < bh) return Offset(w - m, m + s)
        s -= bh
        if (s < bw) return Offset(w - m - s, h - m)
        return Offset(m, h - m - (s - bw))
    }
    if (glows) {
        drawRect(g.b1, alpha = (0.30f + 0.12f * sin(tt * 3f)).coerceIn(0f, 1f), blendMode = ADD)
        drawRect(g.b2, alpha = (0.28f - 0.12f * sin(tt * 3f)).coerceIn(0f, 1f), blendMode = ADD)
        drawRect(g.edge, alpha = 0.12f + 0.10f * pw, blendMode = ADD)
        drawRect(g.top, alpha = (0.16f + 0.08f * sin(tt * 2f)) * pw, blendMode = ADD)
        // slowly turning sun rays from above the top
        val top = Offset(w / 2f, -30f * d)
        for (i in 0 until 16) {
            val an = i * TAU / 16f + tt / 4f
            if (sin(an) > 0.05f) {
                val end = Offset(top.x + cos(an) * h * 0.55f, top.y + sin(an) * h * 0.55f)
                drawLine(gold.copy(alpha = 0.035f * pw), top, end, strokeWidth = 30f * d, cap = StrokeCap.Round, blendMode = ADD)
                drawLine(gold.copy(alpha = 0.07f * pw), top, end, strokeWidth = 8f * d, cap = StrokeCap.Round, blendMode = ADD)
            }
        }
        drawRoundRect(gold.copy(alpha = 0.30f + 0.20f * beat(tt * 3f)), Offset(7f * d, 7f * d), Size(w - 14f * d, h - 14f * d),
            CornerRadius(10f * d), style = Stroke(1.4f * d), blendMode = ADD)
    }
    if (anim) {
        // two long comets, red and green, on opposite sides of the border
        for (c in 0 until 2) {
            val col = if (c == 0) red else green
            val head = ph * 2f + c * 0.5f
            var last = border(head)
            for (k in 1..22) {
                val p = border(head - k * 0.011f)
                val f = 1f - k / 23f
                auraStreak(last.x, last.y, p.x, p.y, col, f * 0.9f, (1f + 4f * f) * d)
                last = p
            }
            val hp = border(head)
            glowDot(hp.x, hp.y, 5f * d, col, 1f)
            sparkle(hp.x, hp.y, 14f * d, Color.White, 0.9f, d)
        }
        // fireworks
        for (f in 0 until 3) {
            val cyc = ph * 6f + f / 3f
            val age = cyc % 1f
            if (age < 0.6f) {
                val seed = (cyc.toInt() % 6) * 3 + f
                val pr = age / 0.6f
                val cx = w * (0.15f + 0.7f * rnd(seed, 240))
                val cy = h * (0.10f + 0.55f * rnd(seed, 241))
                val col = when (seed % 3) { 0 -> gold; 1 -> if (redGreen) red else gold; else -> if (redGreen) green else Color.White }
                val out = 1f - (1f - pr) * (1f - pr)
                val reach = (50f + 40f * rnd(seed, 242)) * d * (0.7f + 0.3f * pw)
                if (pr < 0.2f) soft(cx, cy, reach, reach, col, 0.6f * (1f - pr * 5f))
                for (i in 0 until 16) {
                    val an = i * TAU / 16f
                    val r1 = reach * out * (if (i % 2 == 0) 1f else 0.65f)
                    val fall = pr * pr * 30f * d
                    auraStreak(cx + cos(an) * r1 * 0.7f, cy + sin(an) * r1 * 0.7f + fall, cx + cos(an) * r1, cy + sin(an) * r1 + fall,
                        col, 1f - pr, 1.8f * d)
                }
            }
        }
        // golden confetti rising and flipping
        for (i in 0 until 26) {
            val age = (ph * (3 + i % 2) + rnd(i, 87)) % 1f
            val x = w * rnd(i, 88) + sin(age * 6f + i) * 14f * d
            val y = h * (1.02f - age * 1.05f)
            val sz = (2.5f + 3f * rnd(i, 89)) * d
            val flip = abs(sin(tt * (6 + i % 3) + i))
            val col = if (redGreen && i % 3 == 0) (if (i % 2 == 0) red else green) else lerp(gold, Color(0xFFFFF2B0), flip)
            drawRect(col.copy(alpha = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.9f), Offset(x, y), Size(sz * (0.2f + 0.8f * flip), sz), blendMode = ADD)
        }
    }
}

// ================= the part around the level ring =================
// It replaces auraRing, and it also draws the Classic aura around the ring (from level 2). c = middle of the ring, base = ring radius.
fun DrawScope.auraRingV2(style: Int, level: Int, c: Offset, base: Float, sp0: Float, d: Float, redGreen: Boolean = false, ultra: Boolean = false) {
    val apw = ((level - 1) / 30f).coerceIn(0f, 1f)
    var pw = if (style == 0) 0.4f + 0.6f * apw else auraPower(level, AURAS[style.coerceIn(0, AURAS.size - 1)].unlock)
    if (ultra) pw = (pw * (0.85f + 0.4f * ultraSurge(sp0))).coerceAtMost(1.6f)
    // Ultra mode: during a spike the arcs and ticks jump by a small random step, then snap back.
    val sp = if (ultra) sp0 + (rnd((sp0 * 30f).toInt(), 17) - 0.5f) * 0.03f * ultraSpike(sp0) else sp0
    val frame = (sp * 480f).toInt() / 3
    val gold = if (ultra) UltraPal.xp else Dark.xp
    val col = when (style) {
        0 -> lerp(gold, Color(0xFF5BA5FF), apw)
        1 -> Color(0xFFFF7614); 2 -> Color(0xFF5BA5FF); 3 -> Color(0xFF89E2FF)
        4 -> Color(0xFFA886FF); 5 -> Color(0xFFAF7FFF); else -> Color(0xFFFFC914)
    }
    fun arc(r: Float, start: Float, sweep: Float, color: Color, width: Float) {
        drawArc(color = color, startAngle = start, sweepAngle = sweep, useCenter = false,
            topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2f, r * 2f), style = Stroke(width = width, cap = StrokeCap.Round))
    }
    // a halo that pulses, and a thin bright rim
    val bt = beat(sp * TAU * 3f)
    val rr = base + 9f * d
    drawCircle(brush = Brush.radialGradient(0.6f to Color.Transparent, 0.82f to col.copy(alpha = (0.20f + 0.26f * pw) * (0.85f + 0.3f * bt)),
        1f to Color.Transparent, center = c, radius = rr), radius = rr, center = c, blendMode = ADD)
    drawCircle(col.copy(alpha = ((0.22f + 0.30f * bt) * (0.5f + 0.5f * pw)).coerceIn(0f, 1f)), radius = base + 1.5f * d, center = c,
        style = Stroke(width = 1.6f * d), blendMode = ADD)
    when (style) {
        0 -> { // Classic: orbiting sparks with trails, then arcs, ticks and flame ticks as the level grows
            val sparks = if (level < 3) 0 else 1 + (apw * 8).toInt()
            for (i in 0 until sparks) {
                val a = (i.toFloat() / sparks + sp * (1 + i % 2)) * TAU
                val r = base + (i % 3) * 2f * d
                val hx = c.x + cos(a) * r
                val hy = c.y + sin(a) * r
                val tx0 = c.x + cos(a - 0.5f) * r
                val ty0 = c.y + sin(a - 0.5f) * r
                auraStreak(tx0, ty0, hx, hy, col, 0.6f, 2.2f * d)
                glowDot(hx, hy, 2.6f * d, col, 0.95f)
            }
            if (level >= 10) for (i in 0 until 12) arc(base + 7f * d, i * 30f - sp * 360f, 14f, col.copy(alpha = 0.55f), 2f * d)
            if (level >= 20) for (i in 0 until 24) {
                val a = (i / 24f - sp) * TAU
                val r1 = base + 2f * d
                val r2 = r1 + (2f + 2f * sin(sp * TAU * 3f + i)) * d
                drawLine(col.copy(alpha = 0.8f), Offset(c.x + cos(a) * r1, c.y + sin(a) * r1), Offset(c.x + cos(a) * r2, c.y + sin(a) * r2),
                    strokeWidth = 1.6f * d, cap = StrokeCap.Round, blendMode = ADD)
            }
            if (level >= 30) for (i in 0 until 16) {
                val a = i / 16f * TAU
                val r1 = base + 5f * d
                val r2 = r1 + (4f + 4f * sin(sp * TAU * 4f + i * 1.9f)) * d
                auraStreak(c.x + cos(a) * r1, c.y + sin(a) * r1, c.x + cos(a) * r2, c.y + sin(a) * r2, Color(0xFFFF9A3C), 0.85f, 2.4f * d)
            }
        }
        1 -> { // Ember: flame tongues and orbiting sparks
            for (i in 0 until 20) {
                val a = i / 20f * TAU
                val r1 = base + 3f * d
                val r2 = r1 + (5f + 8f * abs(sin(sp * TAU * 3f + i * 1.7f))) * d * (0.7f + 0.5f * pw)
                auraStreak(c.x + cos(a) * r1, c.y + sin(a) * r1, c.x + cos(a) * r2, c.y + sin(a) * r2,
                    lerp(Color(0xFFFFCC14), Color(0xFFFF3B14), (i % 3) / 2f), 0.9f, 2.4f * d)
            }
            for (i in 0 until 5) {
                val a = (i / 5f + sp * (1 + i % 2)) * TAU
                glowDot(c.x + cos(a) * (base + 10f * d), c.y + sin(a) * (base + 10f * d), 2.2f * d, col, 0.95f)
            }
        }
        2 -> { // Storm: a double vortex, a live electric ring and bolts jumping outward
            for (i in 0 until 3) arc(base + 6f * d, i * 120f + sp * 1440f, 70f, col.copy(alpha = 0.55f), 3f * d)
            for (i in 0 until 4) arc(base + 11f * d, i * 90f - sp * 720f, 34f, Color.White.copy(alpha = 0.45f), 1.4f * d)
            val path = Path()
            for (k in 0..40) {
                val a = k / 40f * TAU
                val r = base + 4f * d + (rnd(k % 40, frame) - 0.5f) * 7f * d
                if (k == 0) path.moveTo(c.x + cos(a) * r, c.y + sin(a) * r) else path.lineTo(c.x + cos(a) * r, c.y + sin(a) * r)
            }
            drawPath(path, col.copy(alpha = 0.45f), style = Stroke(width = 5f * d, join = StrokeJoin.Round), blendMode = ADD)
            drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(width = 1.2f * d, join = StrokeJoin.Round))
            for (i in 0 until 4) {
                val a = rnd(i, frame / 2) * TAU
                boltPath(c.x + cos(a) * (base + 3f * d), c.y + sin(a) * (base + 3f * d), cos(a), sin(a), 16f * d, 4, 7f * d,
                    i + 40, frame, col, 0.95f, d)
            }
        }
        3 -> { // Frost: two crowns of ice shards turning against each other, a hex frame and snowflakes
            val p = Path()
            fun shard(a: Float, r1: Float, len: Float, wide: Float, color: Color) {
                val perp = a + PI.toFloat() / 2f
                val bx = c.x + cos(a) * r1
                val by = c.y + sin(a) * r1
                p.reset()
                p.moveTo(c.x + cos(a) * (r1 + len), c.y + sin(a) * (r1 + len))
                p.lineTo(bx + cos(perp) * wide, by + sin(perp) * wide)
                p.lineTo(c.x + cos(a) * (r1 - 2f * d), c.y + sin(a) * (r1 - 2f * d))
                p.lineTo(bx - cos(perp) * wide, by - sin(perp) * wide)
                p.close()
                drawPath(p, color, blendMode = ADD)
            }
            for (i in 0 until 8) shard((i / 8f + sp) * TAU, base + 4f * d, (13f + 2f * sin(sp * TAU * 4f + i)) * d, 3.6f * d, Color(0xFFA7ECFF).copy(alpha = 0.9f))
            for (i in 0 until 16) shard((i / 16f - sp) * TAU, base + 3f * d, (5f + 3f * rnd(i, 250)) * d, 2f * d, Color.White.copy(alpha = 0.55f))
            for (i in 0 until 6) {
                val a0 = (i / 6f - sp * 2f) * TAU
                val a1 = ((i + 1) / 6f - sp * 2f) * TAU
                val r = base + 9f * d
                drawLine(col.copy(alpha = 0.6f), Offset(c.x + cos(a0) * r, c.y + sin(a0) * r), Offset(c.x + cos(a1) * r, c.y + sin(a1) * r),
                    strokeWidth = 1.2f * d, blendMode = ADD)
            }
            for (i in 0 until 3) {
                val a = (i / 3f + sp * 3f) * TAU
                flake(c.x + cos(a) * (base + 14f * d), c.y + sin(a) * (base + 14f * d), 4.5f * d, sp * TAU * 6f, Color.White, 0.9f, d)
            }
        }
        4 -> { // Cosmic: three tilted orbits with planets and trails, plus a spiral of star dust
            val tilts = floatArrayOf(-28f, 32f, 90f)
            val planets = listOf(Color(0xFF14D4FF), Color(0xFFFF5BD6), Color(0xFFFFE9C8))
            for (o in 0 until 3) {
                val rx = base + 16f * d
                val ry = base * 0.55f
                withTransform({ rotate(tilts[o], c) }) {
                    drawOval(col.copy(alpha = 0.30f), Offset(c.x - rx, c.y - ry), Size(rx * 2f, ry * 2f), style = Stroke(1f * d), blendMode = ADD)
                    val head = (sp * (o + 2) + o * 0.33f) * TAU
                    for (k in 9 downTo 0) {
                        val a = head - k * 0.11f
                        val f = 1f - k / 10f
                        val x = c.x + cos(a) * rx
                        val y = c.y + sin(a) * ry
                        if (k == 0) glowDot(x, y, 3f * d, planets[o], 1f)
                        else drawCircle(planets[o].copy(alpha = f * 0.6f), 2.2f * d * f, Offset(x, y), blendMode = ADD)
                    }
                }
            }
            for (i in 0 until 30) {
                val f = i / 30f
                val a = f * TAU * 2f + sp * TAU * 2f
                val r = base + (2f + 14f * f) * d
                drawCircle(Color.White.copy(alpha = (1f - f) * 0.7f), 1.1f * d, Offset(c.x + cos(a) * r, c.y + sin(a) * r), blendMode = ADD)
            }
            sparkle(c.x + base * 0.75f, c.y - base * 0.75f, 7f * d, Color.White, beat(sp * TAU * 3f), d)
        }
        5 -> { // The Void: an event horizon, a swirling burning disc and matter falling in
            drawCircle(Color.Black.copy(alpha = 0.70f), radius = base + 5f * d, center = c, style = Stroke(width = 7f * d))
            drawCircle(Color(0xFFFFE8FF).copy(alpha = 0.8f), radius = base + 1f * d, center = c, style = Stroke(width = 1.2f * d), blendMode = ADD)
            for (k in 0 until 3) for (i in 0 until 3) {
                val r = base + (8f + k * 4f) * d
                val start = i * 120f + sp * 360f * (6 - k * 2) + k * 40f
                val tone = lerp(Color(0xFFFF4FD8), Color(0xFF6B35FF), k / 2f)
                arc(r, start, 75f, tone.copy(alpha = 0.30f), 4f * d)
                arc(r, start + 45f, 30f, tone.copy(alpha = 0.95f), 1.8f * d)
            }
            for (i in 0 until 14) {
                val age = (sp * 3f + rnd(i, 251)) % 1f
                val a = rnd(i, 252) * TAU + age * 2.4f
                val r = base + 2f * d + 17f * d * (1f - age)
                val r0 = r + 5f * d
                auraStreak(c.x + cos(a - 0.2f) * r0, c.y + sin(a - 0.2f) * r0, c.x + cos(a) * r, c.y + sin(a) * r,
                    col, sin(PI.toFloat() * age).coerceIn(0f, 1f), 1.6f * d)
            }
        }
        else -> { // Master of all quests: gold sunburst, red and green spirals, orbiting gems and a crown
            for (i in 0 until 20) {
                val a = (i / 20f + sp) * TAU
                val r2 = base + (10f + if (i % 2 == 0) 8f * beat(sp * TAU * 4f + i) else 2f) * d
                drawLine(Color(0xFFFFC914).copy(alpha = 0.55f), Offset(c.x + cos(a) * (base + 3f * d), c.y + sin(a) * (base + 3f * d)),
                    Offset(c.x + cos(a) * r2, c.y + sin(a) * r2), strokeWidth = 2f * d, cap = StrokeCap.Round, blendMode = ADD)
            }
            for (s in 0 until 2) {
                val tone = if (s == 0) Color(0xFFFF2841) else Color(0xFF3CFF4A)
                for (k in 0 until 26) {
                    val a = (sp * 3f + s * 0.5f) * TAU - k * 0.11f
                    val r = base + (7f + 4f * sin(a * 4f)) * d
                    val f = 1f - k / 26f
                    drawCircle(tone.copy(alpha = f), (0.8f + 2.4f * f) * d, Offset(c.x + cos(a) * r, c.y + sin(a) * r), blendMode = ADD)
                }
            }
            for (i in 0 until 4) {
                val a = (i / 4f - sp * 2f) * TAU
                val x = c.x + cos(a) * (base + 14f * d)
                val y = c.y + sin(a) * (base + 14f * d)
                val tone = if (redGreen) (if (i % 2 == 0) Color(0xFFFF2841) else Color(0xFF3CFF4A)) else Color(0xFFFFC914)
                glowDot(x, y, 2.4f * d, tone, 0.95f)
                sparkle(x, y, 5f * d, Color.White, beat(sp * TAU * 6f + i * 1.6f), d)
            }
            val y0 = c.y - base - 4f * d
            val crown = Path().apply {
                moveTo(c.x - 11f * d, y0)
                lineTo(c.x - 13f * d, y0 - 12f * d)
                lineTo(c.x - 5f * d, y0 - 6f * d)
                lineTo(c.x, y0 - 15f * d)
                lineTo(c.x + 5f * d, y0 - 6f * d)
                lineTo(c.x + 13f * d, y0 - 12f * d)
                lineTo(c.x + 11f * d, y0)
                close()
            }
            drawPath(crown, Color(0xFFFFC914))
            drawPath(crown, Color(0xFFFFF2B0), style = Stroke(width = 1.2f * d, join = StrokeJoin.Round))
            drawCircle(Color(0xFFFF2841), 1.8f * d, Offset(c.x, y0 - 4f * d))
            sparkle(c.x, y0 - 15f * d, 5f * d, Color.White, beat(sp * TAU * 5f), d)
        }
    }
}