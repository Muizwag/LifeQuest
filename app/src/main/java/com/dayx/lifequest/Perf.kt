package com.dayx.lifequest

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos

// A slow animation clock for backgrounds and glows.
// A normal infinite animation updates on every screen frame (up to 144 times a second on a 144 Hz phone), and every update
// redraws a full-screen canvas. This one updates only about 30 times a second, so the same slow motion costs a lot less.
// It also pauses by itself when the app is in the background, because it follows the frame clock.
//   durationMs  one full cycle, in milliseconds
//   pingPong    true = goes from "from" up to "to" and back (like RepeatMode.Reverse), false = restarts
//   from, to    the value range
//   fps         how many updates per second
@Composable
fun rememberSlowPhase(
    durationMs: Int,
    pingPong: Boolean = false,
    from: Float = 0f,
    to: Float = 1f,
    fps: Int = 30
): androidx.compose.runtime.State<Float> {
    val s = remember { mutableFloatStateOf(from) }
    LaunchedEffect(durationMs, pingPong, from, to, fps) {
        val stepNs = 1_000_000_000L / fps
        val periodNs = (if (pingPong) durationMs * 2L else durationMs.toLong()) * 1_000_000L
        val t0 = withFrameNanos { it }
        var last = t0
        while (true) {
            val now = withFrameNanos { it }
            if (now - last >= stepNs) {
                last = now
                val p = ((now - t0) % periodNs).toFloat() / periodNs.toFloat()
                val v = if (!pingPong) p else if (p < 0.5f) p * 2f else 2f - p * 2f
                s.floatValue = from + (to - from) * v
            }
        }
    }
    return s
}
