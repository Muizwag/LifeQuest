package com.dayx.lifequest

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.FloatState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin

// Set this to true if you want the intro to play two of the game sounds: a thud when the logo lands and a whoosh at the fly-through.
// They follow the volume and mute settings of the Sound card. It is off by default so the app does not start with a loud sound.
private const val INTRO_SOUNDS = false

// Smooth start and end (0..1 to 0..1), and a fast start that slows down (also 0..1 to 0..1).
private fun introSmooth(x: Float): Float { val c = x.coerceIn(0f, 1f); return c * c * (3f - 2f * c) }
private fun introOut(x: Float): Float { val c = 1f - x.coerceIn(0f, 1f); return 1f - c * c * c }

// How bright a flickering neon letter is at this moment: mostly full, now and then a dip, like a tube that is about to die.
private fun flicker(i: Int, t: Float, on: Boolean): Float {
    if (!on) return 1f
    val f = (t * 18f).toInt()
    return if (rnd(i, f) > 0.9f) 0.3f else if (rnd(i + 50, f) > 0.8f) 0.7f else 1f
}

// A faint retro floor: lines that meet at the horizon and rows that glide toward you. It gives the scene depth.
private fun DrawScope.introGrid(t: Float, red: Color, green: Color) {
    val d = density
    val w = size.width
    val h = size.height
    val a0 = 0.20f * seg(t, 0.3f, 1.1f)
    if (a0 <= 0f) return
    val horizon = h * 0.72f
    val cx = w / 2f
    for (i in -8..8) {
        val xb = cx + i * (w / 6f)
        val col = lerp(red, green, (xb / w).coerceIn(0f, 1f))
        drawLine(col.copy(alpha = a0 * (1f - abs(i) / 12f)), Offset(cx, horizon), Offset(xb, h), strokeWidth = 1.2f * d)
    }
    val rows = 8
    for (k in 0 until rows) {
        val z = ((k + t * 0.8f) % rows) / rows
        val y = horizon + (h - horizon) * z * z
        drawLine(Color.White.copy(alpha = a0 * 0.8f * z), Offset(0f, y), Offset(w, y), strokeWidth = (0.8f + 2.2f * z) * d)
    }
}

// The logo. ghost = 0 is the real logo. -1 and 1 are a red and a green copy behind it that start far apart and slide together
// as the logo lands (a colour split, like a glitching screen). They come back for a moment during the power surge.
@Composable
private fun BoxScope.IntroLogo(tS: FloatState, ghost: Int, flick: Boolean) {
    val tint = when (ghost) { -1 -> Color(0xFFFF2A3A); 1 -> Color(0xFF4DFF3A); else -> null }
    Image(painterResource(R.drawable.lq_logo), contentDescription = if (ghost == 0) "Life Quest logo" else null,
        colorFilter = if (tint != null) ColorFilter.tint(tint, BlendMode.SrcIn) else null,
        modifier = Modifier.align(Alignment.Center).offset(y = (-70).dp).size(190.dp)
            .graphicsLayer {
                val t = tS.floatValue
                val land = seg(t, 0.25f, 1.0f)
                val a = seg(t, 0.25f, 0.6f)
                val sc = 0.25f + 0.75f * backOut(land)
                scaleX = sc; scaleY = sc
                if (ghost == 0) alpha = a
                else {
                    val blink = flick && t in 2.45f..2.75f && rnd(31, (t * 25f).toInt()) > 0.5f
                    val split = (1f - land) * 16f + (if (blink) 5f else 0f)
                    translationX = ghost * split * density
                    alpha = a * (if (land < 1f || blink) 0.55f else 0f)
                }
            }
            .clip(RoundedCornerShape(44.dp))
            .drawWithContent {
                drawContent()
                if (ghost == 0) {
                    // light sweep across the logo
                    val sp = seg(tS.floatValue, 1.2f, 1.9f)
                    if (sp > 0f && sp < 1f) {
                        val x = -size.width * 0.5f + sp * size.width * 2f
                        drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.6f), Color.Transparent),
                            start = Offset(x, 0f), end = Offset(x + size.width * 0.5f, size.height * 0.5f)))
                    }
                }
            })
}

// The opening animation (it replaces Splash in Root). Timeline in seconds:
//   0.00 to 0.55   the screen switches on like an old monitor: a bright line grows, then opens up
//   0.25 to 1.00   the logo zooms in with an overshoot while a red and a green copy slide together behind it
//   0.30 onward    a retro floor and drifting pixel dust give depth; light streaks cross the screen
//   0.95           the logo lands: a pixel burst, two shockwaves, a flash and a small tap vibration
//   0.60 onward    a ring of red and green dashes closes in around the logo and keeps turning
//   1.20 to 1.90   light sweep across the logo
//   1.55 to 2.40   "Life Quest" flickers on letter by letter, then keeps flickering like a neon sign
//   2.25 to 2.75   a light bar draws itself under the title
//   2.45 to 2.75   a short power surge: every letter blinks together and the colour split comes back
//   2.75 to 3.25   "made by DayX" flickers in
//   3.60 to 4.80   fly-through: the whole intro zooms toward you with a slight roll, warp lines and a flash,
//                  and the app flies in from behind (see Root)
// A slow camera push runs the whole time, and a soft vignette and fine scan lines sit on top.
// Tap anywhere to skip straight to the fly-through. "UI animations" off makes the flicker stop and the fly-through short.
// onLeave is called once, when the fly-through starts, so the app can start flying in at the same time.
@Composable
fun IntroSplash(p: Pal, onLeave: () -> Unit = {}, onDone: () -> Unit) {
    val cfg = LocalCfg.current
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val quality = if (cfg.bgAnim) 1f else 0.5f
    val flick = cfg.anim
    val leaveLen = if (cfg.anim) 1.2f else 0.2f
    // The clock lives in states that are only read while drawing, so the screen is not rebuilt on every frame.
    val tS = remember { mutableFloatStateOf(0f) }
    val leaveS = remember { mutableFloatStateOf(3.6f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        var left = false
        var landed = false
        while (true) {
            val nowN = withFrameNanos { it }
            val t = (nowN - start) / 1_000_000_000f
            tS.floatValue = t
            if (!landed && flick && t >= 0.95f) {
                landed = true
                doBuzz(ctx, haptic, cfg.haptics, 0)
                if (INTRO_SOUNDS) Sfx.play(ctx, Sfx.SLAM)
            }
            if (!left && t >= leaveS.floatValue) {
                left = true
                onLeave()
                doBuzz(ctx, haptic, cfg.haptics, 1)
                if (INTRO_SOUNDS) Sfx.play(ctx, Sfx.THROTTLE)
            }
            if (t >= leaveS.floatValue + leaveLen) { onDone(); break }
        }
    }
    fun lvNow(): Float = seg(tS.floatValue, leaveS.floatValue, leaveS.floatValue + leaveLen)
    val red = Color(0xFFFF2A3A)
    val green = Color(0xFF4DFF3A)
    val gold = Color(0xFFFFD34D)
    val title = "Life Quest"
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().graphicsLayer { alpha = 1f - seg(lvNow(), 0.6f, 1f) }) {
            GlassBackdrop(p) {
                Box(Modifier.fillMaxSize()
                    .graphicsLayer {
                        val t = tS.floatValue
                        val lv = lvNow()
                        // a slow camera push for the whole intro, then the fly-through
                        val zoom = (1f + 0.05f * seg(t, 0f, 3.6f)) * (1f + 8f * lv * lv * lv)
                        scaleX = zoom; scaleY = zoom
                        rotationZ = if (flick) 3f * lv * lv else 0f
                        // the whole screen shakes harder as the fly-through speeds up
                        val shake = if (flick) lv * (1f - lv) * 4f else 0f
                        translationX = (rnd(3, (t * 60f).toInt()) - 0.5f) * 2f * 14f * density * shake
                        translationY = (rnd(4, (t * 60f).toInt()) - 0.5f) * 2f * 14f * density * shake
                    }
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                        leaveS.floatValue = minOf(leaveS.floatValue, tS.floatValue)
                    }) {
                    Canvas(Modifier.fillMaxSize()) {
                        val t = tS.floatValue
                        val d = density
                        val w = size.width
                        val h = size.height
                        val c = Offset(w / 2f, h / 2f - 70.dp.toPx())
                        val cell = 4f * d
                        fun snapTo(v: Float) = (v / cell).roundToInt() * cell

                        // the retro floor
                        if (quality > 0.9f) introGrid(t, red, green)

                        // red and green glow behind the logo
                        val g = seg(t, 0.2f, 1.0f)
                        val pulse = 0.8f + 0.2f * sin(t * 4f)
                        drawCircle(brush = Brush.radialGradient(listOf(red.copy(alpha = 0.50f * g * pulse), Color.Transparent),
                            center = c + Offset(-70f * d, 0f), radius = 190f * d), radius = 190f * d, center = c + Offset(-70f * d, 0f))
                        drawCircle(brush = Brush.radialGradient(listOf(green.copy(alpha = 0.42f * g * pulse), Color.Transparent),
                            center = c + Offset(70f * d, 0f), radius = 190f * d), radius = 190f * d, center = c + Offset(70f * d, 0f))

                        // three long light streaks cross the screen
                        val ls = seg(t, 0.45f, 1.5f)
                        if (ls > 0f && ls < 1f) for (k in 0 until 3) {
                            val u = introSmooth(seg(ls, k * 0.14f, 0.72f + k * 0.14f))
                            if (u <= 0f || u >= 1f) continue
                            val x = -0.35f * w + u * 1.7f * w
                            val y = h * (0.28f + 0.2f * k)
                            val len = w * 0.4f
                            drawLine(Brush.linearGradient(listOf(Color.Transparent, (if (k % 2 == 0) red else green).copy(alpha = 0.55f), Color.Transparent),
                                start = Offset(x, y), end = Offset(x + len, y - len * 0.27f)),
                                Offset(x, y), Offset(x + len, y - len * 0.27f), strokeWidth = (2f + 1.5f * k) * d)
                        }

                        // pixel dust in three depths: far ones are small and slow, near ones are bigger and faster
                        val embers = (30 * quality).toInt()
                        for (i in 0 until embers) {
                            val depth = 0.55f + 0.45f * (i % 3) / 2f
                            val life = (2.2f + 1.6f * rnd(i, 41)) / depth
                            val age = ((t + rnd(i, 42) * life) / life) % 1f
                            val x = w * rnd(i, 44) + sin(t * 1.5f + i) * 10f * d * depth
                            val y = h * 1.02f - age * h * (0.55f + 0.4f * rnd(i, 45))
                            val sz = (2f + 2f * rnd(i, 46) * depth).roundToInt() * d
                            val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.8f * depth * seg(t, 0.2f, 0.8f)
                            drawRect((if (i % 2 == 0) red else green).copy(alpha = a), Offset(snapTo(x), snapTo(y)), Size(sz, sz))
                        }

                        // pixel hearts
                        pixelHearts(t)

                        // the ring of dashes that closes in around the logo and keeps turning
                        val rs = seg(t, 0.6f, 1.1f)
                        if (rs > 0f) {
                            val r = 118f * d * (1.25f - 0.25f * introOut(rs))
                            val rot = t * 45f
                            for (i in 0 until 24) {
                                drawArc((if (i % 2 == 0) red else green).copy(alpha = 0.55f * rs), startAngle = i * 15f + rot, sweepAngle = 8f,
                                    useCenter = false, topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2f, r * 2f), style = Stroke(width = 2f * d))
                            }
                            drawCircle(Color.White.copy(alpha = 0.10f * rs), radius = r + 8f * d, center = c, style = Stroke(width = 1f * d))
                        }

                        // the logo lands: a flash, a pixel burst and two shockwaves
                        if (t > 0.95f) {
                            val bt = t - 0.95f
                            if (bt < 0.2f) drawRect(Color.White.copy(alpha = 0.3f * (1f - bt / 0.2f)))
                            val n = (40 * quality).toInt()
                            for (i in 0 until n) {
                                val ang = i.toFloat() / n * 2f * PI.toFloat() + rnd(i, 51) * 0.4f
                                val speed = (140f + 260f * rnd(i, 52)) * d
                                val dist = speed * (1f - exp(-3.2f * bt)) / 3.2f
                                val a = (1f - bt / 1.1f).coerceIn(0f, 1f)
                                val sz = (3f + 3f * rnd(i, 53)) * d
                                val col = when (i % 4) { 0 -> red; 1 -> green; 2 -> gold; else -> Color.White }
                                drawRect(col.copy(alpha = a), Offset(snapTo(c.x + cos(ang) * dist - sz / 2f), snapTo(c.y + sin(ang) * dist - sz / 2f)), Size(sz, sz))
                            }
                            for (k in 0 until 2) {
                                val ring = seg(bt, 0.12f * k, 0.6f + 0.2f * k)
                                if (ring in 0.001f..0.999f) drawCircle(Color.White.copy(alpha = (1f - ring) * (0.7f - 0.3f * k)),
                                    radius = introOut(ring) * (320f + 80f * k) * d, center = c, style = Stroke(width = (1f - ring) * 6f * d + 1f * d))
                            }
                        }
                    }

                    // the real logo is drawn last, the colour copies sit behind it
                    IntroLogo(tS, -1, flick)
                    IntroLogo(tS, 1, flick)
                    IntroLogo(tS, 0, flick)

                    // The title: every letter flickers on like a neon tube, then keeps flickering now and then.
                    Row(Modifier.align(Alignment.Center).offset(y = 95.dp), horizontalArrangement = Arrangement.Center) {
                        title.forEachIndexed { i, ch ->
                            val glow = if (i % 2 == 0) red else green
                            Text(ch.toString(), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                                style = TextStyle(fontFamily = PixelFont, shadow = Shadow(color = glow.copy(alpha = 0.85f), blurRadius = 22f)),
                                modifier = Modifier.graphicsLayer {
                                    val t = tS.floatValue
                                    val surge = if (flick && t in 2.45f..2.75f && rnd(99, (t * 25f).toInt()) > 0.5f) 0.2f else 1f
                                    val a = seg(t, 1.55f + i * 0.07f, 1.55f + i * 0.07f + 0.22f)
                                    // while the letter is switching on it stutters between dark and bright
                                    val stutter = if (flick && a < 1f) (if (rnd(i, (t * 30f).toInt()) > 0.4f) 1f else 0.15f) else 1f
                                    alpha = (a * stutter * (if (a >= 1f) flicker(i, t, flick) else 1f) * surge).coerceIn(0f, 1f)
                                    translationY = (1f - a) * 18f * density
                                    val sc = 0.6f + 0.4f * backOut(a)
                                    scaleX = sc; scaleY = sc
                                })
                        }
                    }
                    // a light bar draws itself under the title, from the middle outwards
                    Box(Modifier.align(Alignment.Center).offset(y = 124.dp).size(width = 230.dp, height = 3.dp)
                        .graphicsLayer {
                            val t = tS.floatValue
                            val a = introOut(seg(t, 2.25f, 2.75f))
                            val surge = if (flick && t in 2.45f..2.75f && rnd(98, (t * 25f).toInt()) > 0.5f) 0.2f else 1f
                            scaleX = a
                            alpha = a * surge
                        }
                        .background(Brush.horizontalGradient(listOf(red, Color.White, green))))
                    Text(tx("made by DayX"), fontSize = 15.sp, color = p.muted, letterSpacing = 2.sp,
                        modifier = Modifier.align(Alignment.Center).offset(y = 148.dp).graphicsLayer {
                            val t = tS.floatValue
                            val a = seg(t, 2.75f, 3.25f)
                            val stutter = if (flick && a < 1f) (if (rnd(77, (t * 30f).toInt()) > 0.45f) 1f else 0.1f) else 1f
                            alpha = (a * stutter * (if (a >= 1f) flicker(77, t, flick) else 1f)).coerceIn(0f, 1f)
                        })
                }
                // a soft dark edge and very fine scan lines on top of the scene (they do not zoom, and they do not block taps)
                Box(Modifier.fillMaxSize().drawWithCache {
                    val vignette = Brush.radialGradient(0.55f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.55f),
                        center = Offset(size.width / 2f, size.height / 2f), radius = maxOf(size.width, size.height) * 0.75f)
                    val lines = Path().apply {
                        var y = 0f
                        val step = 4.dp.toPx()
                        while (y < size.height) { moveTo(0f, y); lineTo(size.width, y); y += step }
                    }
                    val scan = quality > 0.9f
                    val lineW = 1.dp.toPx()
                    onDrawBehind {
                        drawRect(vignette)
                        if (scan) drawPath(lines, Color.Black.copy(alpha = 0.07f), style = Stroke(width = lineW))
                    }
                })
            }
        }
        // On top of everything: the monitor switch-on at the start, and the warp lines with a bright flash at the end.
        Canvas(Modifier.fillMaxSize()) {
            val t = tS.floatValue
            val lv = lvNow()
            val d = density
            val w = size.width
            val h = size.height
            // switch-on: a bright line grows from the middle, then it opens up and shows the scene
            if (flick && t < 0.6f) {
                val cy = h / 2f
                val lineW = w * introOut(seg(t, 0f, 0.12f))
                val open = introSmooth(seg(t, 0.12f, 0.55f))
                val halfH = 1.5f * d + open * (h / 2f)
                val top = cy - halfH
                val bot = cy + halfH
                drawRect(Color.Black, Offset(0f, 0f), Size(w, top.coerceAtLeast(0f)))
                drawRect(Color.Black, Offset(0f, bot.coerceAtMost(h)), Size(w, (h - bot).coerceAtLeast(0f)))
                var x0 = 0f
                var x1 = w
                if (open <= 0f) {
                    x0 = (w - lineW) / 2f
                    x1 = x0 + lineW
                    drawRect(Color.Black, Offset(0f, top), Size(x0, bot - top))
                    drawRect(Color.Black, Offset(x1, top), Size(w - x1, bot - top))
                }
                val bandA = 1f - seg(open, 0f, 0.55f)
                drawRect(Color.White.copy(alpha = 0.95f * bandA), Offset(x0, top), Size(x1 - x0, bot - top))
                val edge = (1f - open).coerceIn(0f, 1f)
                if (edge > 0f && open > 0f) {
                    drawRect(Color.White.copy(alpha = 0.9f * edge), Offset(0f, top - 1f * d), Size(w, 2f * d))
                    drawRect(Color.White.copy(alpha = 0.9f * edge), Offset(0f, bot - 1f * d), Size(w, 2f * d))
                }
            }
            // warp lines streak out from the middle as you fly through, with a bright flash at the peak
            if (lv > 0f && flick) {
                val c = Offset(w / 2f, h / 2f - 70.dp.toPx())
                val big = maxOf(w, h)
                val e = lv * lv
                val a = sin(PI.toFloat() * lv).coerceIn(0f, 1f)
                for (i in 0 until 72) {
                    val ang = i / 72f * 2f * PI.toFloat() + rnd(i, 401) * 0.1f
                    val r0 = (0.05f + 0.9f * e) * big * (0.15f + 0.5f * rnd(i, 402))
                    val r1 = r0 + big * (0.12f + 0.55f * rnd(i, 403)) * (0.3f + lv)
                    val col = when (i % 3) { 0 -> red; 1 -> green; else -> Color.White }
                    drawLine(col.copy(alpha = 0.85f * a), Offset(c.x + cos(ang) * r0, c.y + sin(ang) * r0),
                        Offset(c.x + cos(ang) * r1, c.y + sin(ang) * r1), strokeWidth = (1.5f + 3f * rnd(i, 404)) * d)
                }
                val flash = introSmooth(seg(lv, 0.45f, 0.72f)) * (1f - introSmooth(seg(lv, 0.72f, 1f)))
                if (flash > 0f) drawRect(Color.White.copy(alpha = 0.7f * flash))
            }
        }
    }
}