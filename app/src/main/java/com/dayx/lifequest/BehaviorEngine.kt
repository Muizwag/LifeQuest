package com.dayx.lifequest

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Offline behavioural learning for Life Quest. Plain arithmetic, no ML, nothing leaves the phone.
 *
 * Three signals:
 *   timeOfDay       which part of the day the player really completes things, and what kind
 *   abandonmentRate exponentially weighted share of quests dropped, per category
 *   momentum        0..1 energy: grows with each completion, halves every 36 h of inactivity
 *
 * Proof types use the app's constants: PHOTO = 0, TIMER = 1, NOTE = 2.
 * Categories: 0 Body, 1 Mind, 2 Craft, 3 Social. Time buckets: 0 morning, 1 afternoon, 2 evening, 3 night.
 */
data class BehaviorProfile(
    val momentum: Float = 0f,                                        // value at lastEventMs
    val lastEventMs: Long = 0L,
    val abandon: List<Float> = List(4) { 0.2f },                     // EWMA 0..1 per category
    val samples: List<Int> = List(4) { 0 },                          // outcomes seen per category
    val bucketProof: List<List<Int>> = List(4) { List(3) { 0 } },    // completions [bucket][proof]
    val bucketCat: List<List<Int>> = List(4) { List(4) { 0 } },      // completions [bucket][category]
    val lastTierChangeDay: List<Long> = List(4) { 0L },              // epoch day of last tier change
    val todayDay: Long = 0L,
    val todayCount: Int = 0
)

data class Boost(val multiplier: Float, val reasons: List<String>)

object Behavior {
    // ---------- tunables ----------
    const val ALPHA = 0.15f             // abandonment smoothing: higher = reacts faster
    const val MOMENTUM_GAIN = 0.20f     // share of the remaining gap to 1.0 gained per completion
    const val HALF_LIFE_H = 36f         // momentum halves after this many idle hours
    const val UP_AT = 0.75f             // readiness above this: step difficulty up
    const val DOWN_AT = 0.35f           // readiness below this: step difficulty down
    const val COOLDOWN_DAYS = 3L        // minimum days between tier changes per category
    const val MIN_SAMPLES = 3           // do not adapt before this many outcomes in a category
    const val MAX_BOOST = 1.6f

    val BUCKET_NAMES = listOf("morning", "afternoon", "evening", "night")

    // Starting beliefs, used until the player's own data outweighs them.
    private val CAT_PRIOR = arrayOf(
        floatArrayOf(0.9f, 0.5f, 0.7f, 0.4f),   // morning: body and craft
        floatArrayOf(0.5f, 0.7f, 0.9f, 0.6f),   // afternoon: deep work
        floatArrayOf(0.5f, 0.7f, 0.5f, 0.9f),   // evening: social and mind
        floatArrayOf(0.2f, 0.8f, 0.4f, 0.4f))   // night: low-energy mind work
    private val PROOF_PRIOR = arrayOf(           // [PHOTO, TIMER, NOTE]
        floatArrayOf(0.6f, 0.9f, 0.5f),
        floatArrayOf(0.6f, 0.8f, 0.6f),
        floatArrayOf(0.7f, 0.6f, 0.8f),
        floatArrayOf(0.3f, 0.4f, 0.9f))

    // ---------- time of day ----------
    fun bucketOf(hour: Int) = when (hour) { in 5..11 -> 0; in 12..17 -> 1; in 18..22 -> 2; else -> 3 }

    /** Blend the prior with what the player actually does at this time. Confidence = n / (n + 8). */
    private fun blend(prior: FloatArray, counts: List<Int>): List<Float> {
        val n = counts.sum()
        val conf = n / (n + 8f)
        val mean = prior.average().toFloat()
        return List(prior.size) { i ->
            val learned = (counts[i] + 1f) / (n + prior.size) * prior.size    // 1.0 means an equal share
            (1f - conf) * (prior[i] / mean) + conf * learned
        }
    }

    /** Weight per proof type [PHOTO, TIMER, NOTE] for the given hour. Around 1.0 is neutral. */
    fun proofWeights(p: BehaviorProfile, hour: Int): List<Float> {
        val b = bucketOf(hour)
        return blend(PROOF_PRIOR[b], p.bucketProof[b])
    }

    fun categoryWeights(p: BehaviorProfile, hour: Int): List<Float> {
        val b = bucketOf(hour)
        return blend(CAT_PRIOR[b], p.bucketCat[b])
    }

    /** Which proof type to favour right now. */
    fun bestProof(p: BehaviorProfile, hour: Int): Int =
        proofWeights(p, hour).withIndex().maxByOrNull { it.value }!!.index

    /** Categories ordered by how well they fit this time of day. */
    fun categoryOrder(p: BehaviorProfile, hour: Int): List<Int> =
        categoryWeights(p, hour).withIndex().sortedByDescending { it.value }.map { it.index }

    /** Score for one quest template at a given hour: use it to rank candidates inside a category. */
    fun templateScore(p: BehaviorProfile, cat: Int, proof: Int, hour: Int): Float =
        proofWeights(p, hour)[proof] * categoryWeights(p, hour)[cat]

    /** The player's strongest time window, or null until there is enough data and a clear lead. */
    fun peakBucket(p: BehaviorProfile): Int? {
        val totals = p.bucketProof.map { it.sum() }
        val all = totals.sum()
        if (all < 6) return null
        val i = totals.indices.maxByOrNull { totals[it] } ?: return null
        return if (totals[i].toFloat() / all >= 0.35f) i else null
    }

    // ---------- momentum ----------
    fun momentumNow(p: BehaviorProfile, nowMs: Long): Float {
        if (p.lastEventMs <= 0L) return 0f
        val hours = max(0f, (nowMs - p.lastEventMs) / 3_600_000f)
        return (p.momentum * 0.5f.pow(hours / HALF_LIFE_H)).coerceIn(0f, 1f)
    }

    // ---------- learning from events ----------
    fun onCompleted(p: BehaviorProfile, cat: Int, tier: Int, proof: Int, hour: Int, nowMs: Long, epochDay: Long): BehaviorProfile {
        val m0 = momentumNow(p, nowMs)
        val m1 = m0 + MOMENTUM_GAIN * (1f + 0.15f * tier) * (1f - m0)    // saturating, harder quests build more
        val ab = p.abandon.toMutableList(); ab[cat] = ab[cat] * (1f - ALPHA)
        val n = p.samples.toMutableList(); n[cat] = n[cat] + 1
        val b = bucketOf(hour)
        val bp = p.bucketProof.map { it.toMutableList() }; bp[b][proof] = bp[b][proof] + 1
        val bc = p.bucketCat.map { it.toMutableList() }; bc[b][cat] = bc[b][cat] + 1
        val sameDay = p.todayDay == epochDay
        return p.copy(momentum = m1.coerceIn(0f, 1f), lastEventMs = nowMs, abandon = ab, samples = n,
            bucketProof = bp, bucketCat = bc, todayDay = epochDay, todayCount = if (sameDay) p.todayCount + 1 else 1)
    }

    /** Player started a timer or proof and then cancelled it. Counts as half an abandonment. */
    fun onCancelled(p: BehaviorProfile, cat: Int, nowMs: Long): BehaviorProfile {
        val ab = p.abandon.toMutableList()
        ab[cat] = ab[cat] * (1f - ALPHA / 2f) + ALPHA / 2f
        return p.copy(abandon = ab, momentum = momentumNow(p, nowMs) * 0.9f, lastEventMs = nowMs)
    }

    /** Call once when a day closes. issuedByCat / missedByCat are counts of quests per category. */
    fun onDayEnded(p: BehaviorProfile, issuedByCat: List<Int>, missedByCat: List<Int>, nowMs: Long): BehaviorProfile {
        val ab = p.abandon.toMutableList()
        val n = p.samples.toMutableList()
        var issuedTotal = 0
        var missedTotal = 0
        for (c in 0..3) {
            if (issuedByCat[c] == 0) continue
            val rate = missedByCat[c].toFloat() / issuedByCat[c]
            ab[c] = ab[c] * (1f - ALPHA) + ALPHA * rate          // EWMA toward today's drop rate
            n[c] = n[c] + issuedByCat[c]
            issuedTotal += issuedByCat[c]; missedTotal += missedByCat[c]
        }
        val frac = if (issuedTotal == 0) 0f else missedTotal.toFloat() / issuedTotal
        val m = momentumNow(p, nowMs) * (1f - 0.5f * frac)       // a fully missed day halves momentum
        return p.copy(abandon = ab, samples = n, momentum = m, lastEventMs = nowMs)
    }

    // ---------- difficulty ----------
    /** 0..1: how ready the player is for harder quests in a category. Neutral 0.5 until enough data. */
    fun readiness(p: BehaviorProfile, cat: Int, nowMs: Long): Float {
        if (p.samples[cat] < MIN_SAMPLES) return 0.5f
        return (0.6f * (1f - p.abandon[cat]) + 0.4f * momentumNow(p, nowMs)).coerceIn(0f, 1f)
    }

    /** Next tier for a category. Hysteresis (0.35 / 0.75) plus a cooldown stop it flip-flopping. */
    fun suggestTier(p: BehaviorProfile, cat: Int, current: Int, cap: Int, epochDay: Long, nowMs: Long): Int {
        if (epochDay - p.lastTierChangeDay[cat] < COOLDOWN_DAYS) return current
        val r = readiness(p, cat, nowMs)
        return when {
            r > UP_AT && current < cap -> current + 1
            r < DOWN_AT && current > 0 -> current - 1
            else -> current
        }
    }

    /** Adapt all four categories at once. Returns the new tiers and the profile with change days recorded. */
    fun adaptTiers(p: BehaviorProfile, tiers: List<Int>, cap: Int, epochDay: Long, nowMs: Long): Pair<List<Int>, BehaviorProfile> {
        val out = tiers.toMutableList()
        val changed = p.lastTierChangeDay.toMutableList()
        for (c in 0..3) {
            val t = suggestTier(p, c, tiers[c].coerceAtMost(cap), cap, epochDay, nowMs)
            if (t != tiers[c]) changed[c] = epochDay
            out[c] = t
        }
        return out to p.copy(lastTierChangeDay = changed)
    }

    /** Fine-grained difficulty inside a tier: 0.8x for a struggling player up to 1.25x for one in flow. */
    fun effortFactor(readiness: Float): Float = 0.8f + 0.45f * readiness.coerceIn(0f, 1f)
    fun scaleMinutes(base: Int, factor: Float): Int = max(5, ((base * factor) / 5f).roundToInt() * 5)
    fun scaleChars(base: Int, factor: Float): Int = max(10, ((base * factor) / 10f).roundToInt() * 10)

    // ---------- XP multipliers ----------
    /** Multiplier for finishing a quest right now, with human-readable reasons. Clamped to 0.7 - 1.6. */
    fun xpBoost(p: BehaviorProfile, cat: Int, hour: Int, nowMs: Long, epochDay: Long): Boost {
        val reasons = mutableListOf<String>()
        var mult = 1f

        val m = momentumNow(p, nowMs)
        if (m > 0.25f) {                                          // momentum: up to +25%
            val b = 0.25f * (m - 0.25f) / 0.75f
            mult += b; reasons.add("momentum +${(b * 100).roundToInt()}%")
        }
        val peak = peakBucket(p)
        if (peak != null && bucketOf(hour) == peak) {             // rhythm: finishing in your own peak window
            mult += 0.10f; reasons.add("peak time +10%")
        }
        if (p.abandon[cat] > 0.45f && p.samples[cat] >= 4) {      // comeback: finishing what you usually drop
            mult += 0.15f; reasons.add("comeback +15%")
        }
        val idle = if (p.lastEventMs > 0L) (nowMs - p.lastEventMs) / 3_600_000f else 0f
        if (idle > 48f && p.samples.sum() > 0) {                  // fresh start after a long break
            mult += 0.10f; reasons.add("fresh start +10%")
        }
        val doneToday = if (p.todayDay == epochDay) p.todayCount else 0
        if (doneToday >= 6) {                                     // soft cap: stops farming a single day
            val f = 1f / (1f + 0.08f * (doneToday - 5))
            mult *= f; reasons.add("long day -${((1f - f) * 100).roundToInt()}%")
        }
        return Boost(mult.coerceIn(0.7f, MAX_BOOST), reasons)
    }

    fun insights(p: BehaviorProfile, nowMs: Long): List<String> {
        val out = mutableListOf("Momentum: ${(momentumNow(p, nowMs) * 100).roundToInt()}%")
        out.add("Abandonment: ${(p.abandon.average().toFloat() * 100).roundToInt()}%")
        peakBucket(p)?.let { out.add("Peak time: ${BUCKET_NAMES[it]}") }
        return out
    }

    // ---------- storage (SharedPreferences, one JSON blob per user) ----------
    private fun key(user: String) = "b_" + user.lowercase()

    fun load(pr: SharedPreferences, user: String): BehaviorProfile {
        val raw = pr.getString(key(user), null) ?: return BehaviorProfile()
        return try {
            val o = JSONObject(raw)
            BehaviorProfile(
                momentum = o.optDouble("m", 0.0).toFloat(),
                lastEventMs = o.optLong("t", 0L),
                abandon = floats(o.optJSONArray("a"), 4, 0.2f),
                samples = ints(o.optJSONArray("n"), 4),
                bucketProof = grid(o.optJSONArray("bp"), 4, 3),
                bucketCat = grid(o.optJSONArray("bc"), 4, 4),
                lastTierChangeDay = longs(o.optJSONArray("tc"), 4),
                todayDay = o.optLong("d", 0L),
                todayCount = o.optInt("dc", 0))
        } catch (e: Exception) { BehaviorProfile() }
    }

    fun save(pr: SharedPreferences, user: String, p: BehaviorProfile) {
        val o = JSONObject()
        o.put("m", p.momentum.toDouble())
        o.put("t", p.lastEventMs)
        o.put("a", JSONArray(p.abandon.map { it.toDouble() }))
        o.put("n", JSONArray(p.samples))
        o.put("bp", JSONArray(p.bucketProof.map { JSONArray(it) }))
        o.put("bc", JSONArray(p.bucketCat.map { JSONArray(it) }))
        o.put("tc", JSONArray(p.lastTierChangeDay))
        o.put("d", p.todayDay)
        o.put("dc", p.todayCount)
        pr.edit().putString(key(user), o.toString()).apply()
    }

    fun clear(pr: SharedPreferences, user: String) { pr.edit().remove(key(user)).apply() }

    private fun floats(a: JSONArray?, n: Int, d: Float) =
        List(n) { i -> if (a != null && i < a.length()) a.optDouble(i, d.toDouble()).toFloat() else d }

    private fun ints(a: JSONArray?, n: Int) =
        List(n) { i -> if (a != null && i < a.length()) a.optInt(i, 0) else 0 }

    private fun longs(a: JSONArray?, n: Int) =
        List(n) { i -> if (a != null && i < a.length()) a.optLong(i, 0L) else 0L }

    private fun grid(a: JSONArray?, rows: Int, cols: Int) = List(rows) { r ->
        val row = a?.optJSONArray(r)
        List(cols) { c -> if (row != null && c < row.length()) row.optInt(c, 0) else 0 }
    }
}