package com.dayx.lifequest

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool

// Sound effects with a volume setting, a mute switch and a boost.
// SoundPool is made for short sounds: it loads them once and plays them with almost no delay.
// The long braam is played with MediaPlayer instead, because SoundPool cannot hold sounds that big.
//
// Every sound exists three times in app/src/main/res/raw:
//   clasp.mp3      normal (already balanced and loud)
//   clasp_b1.mp3   boost +1 (louder, a little squashed)
//   clasp_b2.mp3   boost +2 (loudest)
// The same goes for unclasp, streak, throttle, slam and braam.
object Sfx {
    const val CLASP = 0     // a switch turned on
    const val UNCLASP = 1   // a switch turned off
    const val STREAK = 2    // XP gained
    const val THROTTLE = 3  // ultra mode: the skull revs up
    const val SLAM = 4      // ultra mode: the stamp lands
    const val BRAAM = 5     // ultra mode: the big hit after the stamp

    private const val POOLED = 5   // the first five are played from the SoundPool
    private const val TIERS = 3    // normal, boost +1, boost +2

    // The settings. They are saved in the same preferences file as everything else ("lq").
    var volumePct = 100            // 0 to 100
        private set
    var muted = false
        private set
    var boost = 0                  // 0 = off, 1 = +1, 2 = +2
        private set
    private var prefsLoaded = false

    private var pool: SoundPool? = null
    private val ids = IntArray(POOLED * TIERS)
    private val ready = BooleanArray(POOLED * TIERS)
    private var pending = -1   // a sound that was asked for before it finished loading (only possible right after the app starts)

    fun ensurePrefs(ctx: Context) {
        if (prefsLoaded) return
        val pr = ctx.applicationContext.getSharedPreferences("lq", Context.MODE_PRIVATE)
        volumePct = pr.getInt("sfx_vol", 100).coerceIn(0, 100)
        muted = pr.getBoolean("sfx_mute", false)
        boost = pr.getInt("sfx_boost", 0).coerceIn(0, 2)
        prefsLoaded = true
    }

    private fun save(ctx: Context) {
        ctx.applicationContext.getSharedPreferences("lq", Context.MODE_PRIVATE).edit()
            .putInt("sfx_vol", volumePct).putBoolean("sfx_mute", muted).putInt("sfx_boost", boost).apply()
    }

    fun setVolumePct(ctx: Context, v: Int) { ensurePrefs(ctx); volumePct = v.coerceIn(0, 100); save(ctx) }
    fun setMuted(ctx: Context, m: Boolean) { ensurePrefs(ctx); muted = m; save(ctx) }
    fun setBoost(ctx: Context, b: Int) { ensurePrefs(ctx); boost = b.coerceIn(0, 2); save(ctx) }

    private fun gain(): Float = volumePct / 100f

    private fun start(ctx: Context) {
        if (pool != null) return
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val sp = SoundPool.Builder().setMaxStreams(6).setAudioAttributes(attrs).build()
        sp.setOnLoadCompleteListener { p, sampleId, status ->
            val i = ids.indexOf(sampleId)
            if (status == 0 && i >= 0) {
                ready[i] = true
                if (pending == i) { pending = -1; p.play(sampleId, gain(), gain(), 1, 0, 1f) }
            }
        }
        val app = ctx.applicationContext
        val res = intArrayOf(
            R.raw.clasp, R.raw.clasp_b1, R.raw.clasp_b2,
            R.raw.unclasp, R.raw.unclasp_b1, R.raw.unclasp_b2,
            R.raw.streak, R.raw.streak_b1, R.raw.streak_b2,
            R.raw.throttle, R.raw.throttle_b1, R.raw.throttle_b2,
            R.raw.slam, R.raw.slam_b1, R.raw.slam_b2)
        for (i in res.indices) ids[i] = sp.load(app, res[i], 1)
        pool = sp
    }

    private fun playBraam(ctx: Context) {
        val res = when (boost) { 1 -> R.raw.braam_b1; 2 -> R.raw.braam_b2; else -> R.raw.braam }
        val mp = MediaPlayer.create(ctx.applicationContext, res) ?: return
        mp.setVolume(gain(), gain())
        mp.setOnCompletionListener { it.release() }
        mp.setOnErrorListener { m, _, _ -> m.release(); true }
        mp.start()
    }

    fun play(ctx: Context, which: Int) {
        try {
            ensurePrefs(ctx)
            if (muted || volumePct <= 0) return
            if (which == BRAAM) { playBraam(ctx); return }
            start(ctx)
            val sp = pool ?: return
            if (which !in 0 until POOLED) return
            val idx = which * TIERS + boost
            if (ready[idx]) sp.play(ids[idx], gain(), gain(), 1, 0, 1f) else pending = idx
        } catch (e: Exception) { }
    }
}