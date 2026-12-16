package com.dayx.lifequest

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.style.TextOverflow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.app.NotificationCompat
import java.time.format.DateTimeFormatter
import java.util.Calendar
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.roundToInt
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import com.dayx.lifequest.ui.components.BedrockSwitch
import com.dayx.lifequest.ui.components.BrutalistBar
import com.dayx.lifequest.ui.components.BrutalistButton
import com.dayx.lifequest.ui.components.BrutalistCard
import com.dayx.lifequest.ui.components.BrutalistDialog
import com.dayx.lifequest.ui.components.BrutalistPalette
import com.dayx.lifequest.ui.components.BrutalistTextButton
import com.dayx.lifequest.ui.components.ToastKind
import com.dayx.lifequest.ui.components.LocalBrutalistShadow
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.scaleIn
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.geometry.Offset as ScrollOffset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.graphics.RectangleShape
import com.dayx.lifequest.ui.components.BrutalistTab
import com.dayx.lifequest.ui.components.BrutalistTabBar
import com.dayx.lifequest.ui.components.BrutalistTabIcon
import com.dayx.lifequest.ui.components.BrutalistToastHost
import com.dayx.lifequest.ui.components.rememberBrutalistToastState
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale

// ================= font =================
// The pixel font from res/font. Used for every piece of text in the app unless a Text sets its own font.
// The original pixel font from res/font: pixel.ttf for normal text, pixel_bold.ttf for bold and extra bold.
// Other fonts you can switch to later: R.font.mona12_text_hk, or R.font.seven_fifteen_mono_rounded_regular.
val PixelFont = FontFamily(
    Font(R.font.pixel, FontWeight.Normal),
    Font(R.font.pixel_bold, FontWeight.Bold),
    Font(R.font.pixel_bold, FontWeight.ExtraBold))

// Material's own text styles (buttons, menus, dialogs, text fields, tabs) use this, so the pixel font reaches them too.
// Built once and reused, so the theme does not rebuild 15 text styles every time the screen redraws.
private val pixelTypographyCache: Typography by lazy {
    val t = Typography()
    Typography(
        displayLarge = t.displayLarge.copy(fontFamily = PixelFont), displayMedium = t.displayMedium.copy(fontFamily = PixelFont),
        displaySmall = t.displaySmall.copy(fontFamily = PixelFont), headlineLarge = t.headlineLarge.copy(fontFamily = PixelFont),
        headlineMedium = t.headlineMedium.copy(fontFamily = PixelFont), headlineSmall = t.headlineSmall.copy(fontFamily = PixelFont),
        titleLarge = t.titleLarge.copy(fontFamily = PixelFont), titleMedium = t.titleMedium.copy(fontFamily = PixelFont),
        titleSmall = t.titleSmall.copy(fontFamily = PixelFont), bodyLarge = t.bodyLarge.copy(fontFamily = PixelFont),
        bodyMedium = t.bodyMedium.copy(fontFamily = PixelFont), bodySmall = t.bodySmall.copy(fontFamily = PixelFont),
        labelLarge = t.labelLarge.copy(fontFamily = PixelFont), labelMedium = t.labelMedium.copy(fontFamily = PixelFont),
        labelSmall = t.labelSmall.copy(fontFamily = PixelFont))
}
val PixelTypography: Typography get() = pixelTypographyCache

// ================= data =================
const val PHOTO = 0
const val TIMER = 1
const val NOTE = 2

const val MAX_LEVEL = 75

data class Tpl(val cat: Int, val tier: Int, val title: String, val proof: Int, val param: Int)

data class Quest(val id: String, val title: String, val cat: Int, val tier: Int, val proof: Int, val param: Int,
                 val xp: Int, val issued: Long, val timerStart: Long = 0L, val done: Boolean = false,
                 val doneAt: Long = 0L, val note: String = "", val photo: String = "", val custom: Boolean = false)

data class Entry(val day: String, val cat: Int, val tier: Int, val proof: Int, val done: Boolean, val mins: Int, val hour: Int,
                 val title: String = "", val xp: Int = 0, val custom: Boolean = false)

data class State(val xp: Int, val total: Int, val custom: Int, val stat: List<Int>, val ach: Set<String>,
                 val quests: List<Quest>, val name: String = "Adventurer", val day: String = "",
                 val tiers: List<Int> = listOf(0, 0, 0, 0), val log: List<Entry> = emptyList(),
                 val streak: Int = 0, val bestStreak: Int = 0, val lastActive: String = "",
                 val since: List<String> = listOf("", "", "", ""),
    // streak recovery: the streak that just broke, how many days were missed, when it was noticed,
    // recoveries used this month, an unlocked extra recovery, and the month it was unlocked in
                 val lost: Int = 0, val lostGap: Int = 0, val lostAt: String = "",
                 val recMonth: String = "", val recUsed: Int = 0, val bonus: Int = 0, val bonusMonth: String = "",
                 val ultra: Boolean = false)

val CATS: List<String> get() = listOf(tx("Body"), tx("Mind"), tx("Craft"), tx("Social"))
val TIERS: List<String> get() = listOf(tx("Easy"), tx("Medium"), tx("Hard"), tx("Elite"))
val XPT = listOf(20, 40, 70, 120)
private val CATS_EN = listOf("Body", "Mind", "Craft", "Social")
private val TIERS_EN = listOf("Easy", "Medium", "Hard", "Elite", "Elite+")
// One name at a time, instead of building the whole translated list every time a row is drawn.
fun catName(i: Int) = tx(CATS_EN[i.coerceIn(0, 3)])
fun tierName(i: Int) = tx(TIERS_EN[i.coerceIn(0, 4)])
fun catIcon(i: Int) = when (i) { 0 -> "\uD83D\uDCAA"; 1 -> "\uD83E\uDDE0"; 2 -> "\uD83D\uDEE0\uFE0F"; else -> "\uD83D\uDCAC" }
val TITLES: List<String> get() = listOf(tx("Newcomer"), tx("Apprentice"), tx("Adventurer"), tx("Trailblazer"), tx("Veteran"), tx("Champion"), tx("Master"), tx("Legend"))

val TPL_BASE = listOf(
    // Body
    Tpl(0, 0, "Take a 15-minute walk outside", TIMER, 15),
    Tpl(0, 0, "Stretch or do mobility work for 10 minutes", TIMER, 10),
    Tpl(0, 0, "Cook a meal with at least one vegetable in it", PHOTO, 0),
    Tpl(0, 1, "Work out for 25 minutes", TIMER, 25),
    Tpl(0, 1, "Walk or jog 2 km. Photo of your tracker", PHOTO, 0),
    Tpl(0, 1, "Prepare tomorrow's healthy meal", PHOTO, 0),
    Tpl(0, 2, "Hard workout for 40 minutes", TIMER, 40),
    Tpl(0, 2, "Run 5 km. Photo of your tracker", PHOTO, 0),
    Tpl(0, 2, "No screens for 45 minutes before bed", TIMER, 45),
    Tpl(0, 3, "Intense training for 60 minutes", TIMER, 60),
    Tpl(0, 3, "Run 8 km or ride 20 km. Photo of your tracker", PHOTO, 0),
    Tpl(0, 3, "Meal-prep three healthy meals", PHOTO, 0),
    // Mind
    Tpl(1, 0, "Read for 15 minutes", TIMER, 15),
    Tpl(1, 0, "Write 3 things you learned today", NOTE, 60),
    Tpl(1, 0, "Learn a new word and use it in a sentence", NOTE, 40),
    Tpl(1, 1, "Read for 30 minutes", TIMER, 30),
    Tpl(1, 1, "Summarize what you read today in your own words", NOTE, 120),
    Tpl(1, 1, "Watch a lecture or tutorial and write 3 takeaways", NOTE, 120),
    Tpl(1, 2, "Deep study session for 45 minutes", TIMER, 45),
    Tpl(1, 2, "Explain a concept you are learning, simply", NOTE, 250),
    Tpl(1, 2, "Solve a hard puzzle or problem. Photo of your work", PHOTO, 0),
    Tpl(1, 3, "Focused study for 90 minutes", TIMER, 90),
    Tpl(1, 3, "Write a one-page essay on something you are learning", NOTE, 600),
    Tpl(1, 3, "Read 40 pages. Photo of the page you reached", PHOTO, 0),
    // Craft
    Tpl(2, 0, "Work on your project for 20 minutes", TIMER, 20),
    Tpl(2, 0, "Tidy a room until it is actually clean", PHOTO, 0),
    Tpl(2, 0, "Plan tomorrow: write your top 3 priorities", NOTE, 60),
    Tpl(2, 1, "Deep work on a project for 30 minutes", TIMER, 30),
    Tpl(2, 1, "Finish a small task you have been avoiding", PHOTO, 0),
    Tpl(2, 1, "Declutter a drawer or shelf", PHOTO, 0),
    Tpl(2, 2, "Deep work block for 50 minutes", TIMER, 50),
    Tpl(2, 2, "Finish a piece of work and photograph it", PHOTO, 0),
    Tpl(2, 2, "Write a plan for a big goal with 5 concrete steps", NOTE, 300),
    Tpl(2, 3, "Deep work block for 90 minutes", TIMER, 90),
    Tpl(2, 3, "Complete a real milestone on your project", PHOTO, 0),
    Tpl(2, 3, "Write a reflective review of this week's output", NOTE, 500),
    // Social
    Tpl(3, 0, "Message a friend you have not spoken to in a while. Who and what?", NOTE, 40),
    Tpl(3, 0, "Give someone a genuine compliment. What did you say?", NOTE, 40),
    Tpl(3, 0, "Share a meal with someone, phones away", PHOTO, 0),
    Tpl(3, 1, "Call someone for 10 minutes", TIMER, 10),
    Tpl(3, 1, "Write a thoughtful message to someone who matters", NOTE, 150),
    Tpl(3, 1, "Do something kind for someone. What did you do?", NOTE, 100),
    Tpl(3, 2, "Spend 30 minutes of quality time with someone, phone away", TIMER, 30),
    Tpl(3, 2, "Reach out to someone new. What did you say?", NOTE, 150),
    Tpl(3, 2, "Plan a meet-up and write down the details", NOTE, 120),
    Tpl(3, 3, "Join or host a group hangout", PHOTO, 0),
    Tpl(3, 3, "Have a phone-free conversation for 60 minutes", TIMER, 60),
    Tpl(3, 3, "Thank 3 people in writing. Who and why?", NOTE, 300),
    // extra variety
    Tpl(0, 0, "Finish a full 1 L bottle of water before midday", PHOTO, 0),
    Tpl(0, 1, "Take the stairs and walk 20 minutes after a meal", TIMER, 20),
    Tpl(0, 2, "Interval training: 10 rounds of 40 s hard, 20 s rest", TIMER, 15),
    Tpl(0, 3, "A 90-minute active session: hike, sport or a long run", TIMER, 90),
    Tpl(1, 0, "Listen to an educational podcast for 15 minutes", TIMER, 15),
    Tpl(1, 1, "Learn 10 new words or facts and write them down", NOTE, 150),
    Tpl(1, 2, "Practice a skill in a focused 30-minute session", TIMER, 30),
    Tpl(1, 3, "Write a 30-day plan to master a skill", NOTE, 500),
    Tpl(2, 0, "Clear your desktop and downloads folder", PHOTO, 0),
    Tpl(2, 1, "Start your most important task and work on it for 25 minutes", TIMER, 25),
    Tpl(2, 2, "Fix or finish something that has been pending", PHOTO, 0),
    Tpl(2, 3, "A two-hour deep work block", TIMER, 120),
    Tpl(3, 0, "Reply to a message you have been avoiding. What did you say?", NOTE, 60),
    Tpl(3, 1, "Invite someone to do something this week. What did you propose?", NOTE, 80),
    Tpl(3, 2, "Write a long, heartfelt message to someone you appreciate", NOTE, 300),
    Tpl(3, 3, "Organize an outing with friends. Write the plan", NOTE, 400)
)

fun seed() = State(0, 0, 0, List(4) { 0 }, emptySet(), emptyList())

fun lvlOf(x: Int, k: Int): Int { var l = 1; while (l < MAX_LEVEL && x >= k * (l + 1) * l) l++; return l }
fun need(l: Int, k: Int) = k * l * (l - 1)

fun proofName(p: Int) = when (p) { TIMER -> tx("Timer"); NOTE -> tx("Note"); else -> tx("Photo") }

fun proofLabel(q: Quest) = when (q.proof) {
    TIMER -> "\u23F1 " + tx("{0} min timer", q.param)
    NOTE -> "\u270D " + tx("Write {0}+ characters", q.param)
    else -> "\uD83D\uDCF7 " + tx("Photo proof")
}

// ================= achievements =================
class Ach(val id: String, val title: String, val desc: String, val test: (State) -> Boolean)

val ACH = listOf(
    Ach("first", "First proof", "Complete your first quest.") { it.total >= 1 },
    Ach("ten", "Getting the hang of it", "Complete 10 quests.") { it.total >= 10 },
    Ach("fifty", "Habit forged", "Complete 50 quests.") { it.total >= 50 },
    Ach("s3", "Three in a row", "Reach a 3-day streak.") { it.bestStreak >= 3 },
    Ach("s7", "A full week", "Reach a 7-day streak.") { it.bestStreak >= 7 },
    Ach("l3", "Level 3", "Reach level 3.") { lvlOf(it.xp, 50) >= 3 },
    Ach("l5", "Level 5", "Reach level 5.") { lvlOf(it.xp, 50) >= 5 },
    Ach("round", "Well-rounded", "Earn XP in all four categories.") { s -> s.stat.all { it > 0 } },
    Ach("hard", "Going hard", "Complete a Hard quest.") { s -> s.log.any { it.done && it.tier >= 2 } },
    Ach("elite", "Elite", "Complete an Elite quest.") { s -> s.log.any { it.done && it.tier >= 3 } },
    Ach("photo", "Show your work", "Complete a quest with photo proof.") { s -> s.log.any { it.done && it.proof == PHOTO } },
    Ach("early", "Early bird", "Finish a quest between 5 and noon.") { s -> s.log.any { it.done && it.hour in 5..11 } },
    Ach("sweep", "Clean sweep", "Finish all of today's quests.") { s ->
        val q = s.quests.filter { !it.custom }; q.isNotEmpty() && q.all { it.done } },
    Ach("x500", "Five hundred club", "Earn 500 XP in total.") { it.xp >= 500 },
    Ach("t25", "Quarter century", "Complete 25 quests.") { it.total >= 25 },
    Ach("t100", "Centurion", "Complete 100 quests.") { it.total >= 100 },
    Ach("t250", "Unstoppable habit", "Complete 250 quests.") { it.total >= 250 },
    Ach("s14", "Two weeks strong", "Reach a 14-day streak.") { it.bestStreak >= 14 },
    Ach("s30", "A whole month", "Reach a 30-day streak.") { it.bestStreak >= 30 },
    Ach("l10", "Level 10", "Reach level 10.") { lvlOf(it.xp, 50) >= 10 },
    Ach("l25", "Level 25", "Reach level 25.") { lvlOf(it.xp, 50) >= 25 },
    Ach("l50", "Level 50", "Reach level 50.") { lvlOf(it.xp, 50) >= 50 },
    Ach("x2000", "Two thousand club", "Earn 2000 XP in total.") { it.xp >= 2000 },
    Ach("x10000", "Ten thousand club", "Earn 10000 XP in total.") { it.xp >= 10000 },
    Ach("night", "Night owl", "Finish a quest between 10 pm and 5 am.") { s -> s.log.any { it.done && (it.hour >= 22 || it.hour < 5) } },
    Ach("timer", "Time keeper", "Complete a quest with a timer.") { s -> s.log.any { it.done && it.proof == TIMER } },
    Ach("note", "Wordsmith", "Complete a quest with a written note.") { s -> s.log.any { it.done && it.proof == NOTE } },
    Ach("personal", "Make it personal", "Add a personal quest.") { it.custom >= 1 },
    Ach("elite5", "Elite squad", "Complete 5 Elite quests.") { s -> s.log.count { it.done && it.tier >= 3 && !it.custom } >= 5 },
    Ach("pillars", "Four pillars", "Reach level 3 in all four categories.") { s -> s.stat.all { lvlOf(it, 25) >= 3 } },
    Ach("perfect3", "Perfect days", "Finish every quest on 3 different days.") { s ->
        val today = LocalDate.now().toString()
        s.log.filter { !it.custom && it.day != today }.groupBy { it.day }.count { (_, l) -> l.all { it.done } } >= 3 }
)

private val ACH_ROWS by lazy { ACH.chunked(2) }

// ================= game logic =================
// ================= streak recovery =================
const val REC_PER_MONTH = 4        // recoveries every calendar month
const val REC_WINDOW_DAYS = 2      // a broken streak can be brought back until 2 days after the break was noticed (3 days in all)
const val REASON_MIN_CHARS = 50    // the reason that unlocks the extra recovery

fun monthKey() = LocalDate.now().toString().take(7)

fun daysSince(date: String): Long =
    if (date.isEmpty()) 999L else try { java.time.temporal.ChronoUnit.DAYS.between(LocalDate.parse(date), LocalDate.now()) } catch (e: Exception) { 999L }

fun recLeft(s: State): Int = if (s.recMonth == monthKey()) (REC_PER_MONTH - s.recUsed).coerceAtLeast(0) else REC_PER_MONTH

// A streak can be brought back while it is recent and not too many days were missed.
fun recoverable(s: State): Boolean = s.lost > 0 && s.lostGap in 1..(REC_PER_MONTH + 1) && daysSince(s.lostAt) <= REC_WINDOW_DAYS

// Every missed day costs one recovery. The unlocked extra recovery counts too.
fun canRecover(s: State): Boolean = recoverable(s) && s.lostGap <= recLeft(s) + s.bonus

// One extra recovery can be unlocked per month, and only one can be waiting at a time.
fun canUnlockExtra(s: State): Boolean = s.bonus == 0 && s.bonusMonth != monthKey()

// A good reason is a real sentence: long enough and not the same few letters repeated.
fun goodReason(r: String): Boolean {
    val t = r.trim()
    return t.length >= REASON_MIN_CHARS && t.filter { it.isLetterOrDigit() }.toSet().size >= 12
}

fun recover(s: State): State {
    if (!canRecover(s)) return s
    val cost = s.lostGap
    val fromNormal = minOf(cost, recLeft(s))
    val fromBonus = cost - fromNormal
    val ym = monthKey()
    val yday = LocalDate.now().minusDays(1).toString()
    // If you already started again after the break, the days since then are added on top.
    val restarted = s.streak > 0
    val newStreak = s.lost + (if (restarted) s.streak else 0)
    return s.copy(streak = newStreak, bestStreak = maxOf(s.bestStreak, newStreak),
        lastActive = if (restarted) s.lastActive else yday,
        lost = 0, lostGap = 0, lostAt = "",
        recMonth = ym, recUsed = (if (s.recMonth == ym) s.recUsed else 0) + fromNormal, bonus = s.bonus - fromBonus)
}

// Writing quests ask for fewer characters at low levels. The full amount is asked from level 40.
fun scaleParam(t: Tpl, lvl: Int): Int {
    if (t.proof != NOTE) return t.param
    val f = (0.25f + 0.75f * (lvl - 1) / 39f).coerceIn(0.25f, 1f)
    return ((t.param * f / 10f).roundToInt() * 10).coerceAtLeast(20)
}

fun unlock(s: State, msgs: MutableList<String>): Pair<State, List<String>> {
    var n = s
    for (a in ACH) if (a.id !in n.ach && a.test(n)) { n = n.copy(ach = n.ach + a.id); msgs.add(tx("Achievement: {0}", tx(a.title))) }
    return n to msgs
}

// ================= ultra mode =================
// A one-day challenge from level 20: every quest is one tier harder (Elite+ is the top), +40% XP, and a streak quota of half the
// day's quests. Once switched on it stays on until midnight.
const val ULTRA_LEVEL = 20
const val ULTRA_PLUS_XP = 170
val UltraRed = Color(0xFFFF2A3A)
val UltraGreen = Color(0xFF22C55E)

fun ultraNeed(s: State): Int = kotlin.math.ceil(s.quests.count { !it.custom } / 2.0).toInt()
fun ultraDone(s: State): Int = s.quests.count { !it.custom && it.done }
fun ultraMet(s: State): Boolean = ultraDone(s) >= ultraNeed(s)

// Replace {0}, {1}... in a text (used for the new ultra texts).
fun fmtT(t: String, vararg a: Any): String = a.foldIndexed(t) { i, acc, v -> acc.replace("{" + i + "}", v.toString()) }

fun ultraStakes(): List<String> = listOf(
    tx("Every quest is one tier harder. Elite+ is the top."),
    tx("+40% XP on every quest."),
    tx("STREAK QUOTA: finish at least half of today's quests, or the streak breaks."),
    tx("Locked on until midnight. You cannot turn it off."))

// Switches ultra mode on: today's open quests become one tier harder. Done quests, running timers and personal quests stay as they are.
fun ultraBoost(s: State): State {
    val used = s.quests.map { it.title }.toMutableSet()
    val lvl = lvlOf(s.xp, 50)
    val out = s.quests.map { q ->
        if (q.custom || q.done || q.timerStart > 0L || q.tier >= 4) q
        else if (q.tier >= 3) {
            val pm = when (q.proof) {
                TIMER -> ((q.param * 1.25f / 5f).roundToInt() * 5).coerceAtLeast(q.param)
                NOTE -> ((q.param * 1.5f / 10f).roundToInt() * 10).coerceAtLeast(q.param)
                else -> q.param
            }
            q.copy(tier = 4, param = pm, xp = ULTRA_PLUS_XP)
        } else {
            val nt = q.tier + 1
            val pool = TPL.filter { it.cat == q.cat && it.tier == nt && it.title !in used }
            val same = pool.filter { it.proof == q.proof }.ifEmpty { pool }
            if (same.isEmpty()) q
            else {
                val t = same[(q.id.hashCode() and 0x7fffffff) % same.size]
                used.add(t.title)
                q.copy(title = t.title, tier = nt, proof = t.proof, param = scaleParam(t, lvl), xp = XPT[nt])
            }
        }
    }
    return s.copy(quests = out, ultra = true)
}

// The old 130 XP test quest is off now. The hidden debug menu (Settings, tap your username 7 times, then the PIN) replaces it.
const val TEST_ON = false

// PIN for the hidden debug menu. Change these 4 digits to whatever you like.
const val DEBUG_PIN = "2009"

fun testQuest() = Quest("test" + LocalDate.now().toEpochDay(), "TEST: level-up booster. Type any letter to claim 130 XP", 2, 0, NOTE, 1,
    130, System.currentTimeMillis(), custom = true)

// Picks the daily quests. The learning engine ranks the templates for this player and this time of day.
fun makeQuests(tiers: List<Int>, log: List<Entry>, beh: BehaviorProfile, hour: Int, perCat: Int, lvl: Int = 1): List<Quest> {
    val now = System.currentTimeMillis()
    val d = LocalDate.now().toEpochDay()
    val out = mutableListOf<Quest>()
    for (c in 0..3) {
        val tp = TPL.filter { it.cat == c && it.tier == tiers[c] }
        val recent = log.filter { it.cat == c && !it.custom }.takeLast(perCat * 2).map { it.title }
        // Learn which kind of proof this player actually finishes in this category.
        fun rate(proof: Int): Float {
            val e = log.filter { it.cat == c && it.proof == proof && !it.custom }.takeLast(8)
            return if (e.size < 2) 0.6f else e.count { it.done }.toFloat() / e.size
        }
        val picks = mutableListOf<Tpl>()
        for (k in 0 until perCat) {
            val fresh = tp.filter { x -> x.title !in recent && picks.none { it.title == x.title } }
            val pool = fresh.ifEmpty { tp.filter { x -> picks.none { it.title == x.title } } }.ifEmpty { tp }
            val t = if ((d + c + k) % 5L == 0L) pool[(((d + c + k) / 5) % pool.size).toInt()]
            else pool.maxByOrNull { x ->
                Behavior.templateScore(beh, c, x.proof, hour) * 6f + rate(x.proof) * 4f + ((d + TPL.indexOf(x)) % 5L).toFloat() * 0.1f
            }!!
            picks.add(t)
            out.add(Quest("d${d}c${c}k$k", t.title, c, t.tier, t.proof, scaleParam(t, lvl), XPT[t.tier], now))
        }
    }
    return out
}

// New day: log the day, learn from it (missed quests, momentum), adapt difficulty, issue fresh quests.
fun rollover(s: State, beh: BehaviorProfile, nowMs: Long): Pair<State, BehaviorProfile> {
    val today = LocalDate.now().toString()
    if (s.day == today && s.quests.isNotEmpty()) {
        val same = if (TEST_ON && s.quests.none { it.id.startsWith("test") }) s.copy(quests = s.quests + testQuest()) else s
        return same to beh
    }
    val epochDay = LocalDate.now().toEpochDay()
    val log = s.log.toMutableList()
    var b = beh
    // A timer that is still running at midnight (or ended less than 2 hours ago) is not thrown away. It moves into the new day.
    val carry = s.quests.filter { it.proof == TIMER && it.timerStart > 0L && !it.done && nowMs - it.timerStart < it.param * 60_000L + 2 * 3_600_000L }
    if (s.day.isNotEmpty()) {
        s.quests.filter { !it.done && carry.none { c -> c.id == it.id } }.forEach {
            log.add(Entry(s.day, it.cat, it.tier, it.proof, false, -1, 0, it.title, 0, it.custom))
        }
        // The previous day is over: let the engine learn from what was missed.
        val daily = s.quests.filter { !it.custom && carry.none { c -> c.id == it.id } }
        if (daily.isNotEmpty()) {
            val issued = List(4) { c -> daily.count { it.cat == c } }
            val missed = List(4) { c -> daily.count { it.cat == c && !it.done } }
            b = Behavior.onDayEnded(b, issued, missed, nowMs)
        }
    }
    val yday = LocalDate.now().minusDays(1).toString()
    // Ultra mode: the day that just ended needed at least half of its quests done. If not, the streak breaks as if the day was missed.
    val ultraFailed = s.ultra && s.day.isNotEmpty() && s.day != today && !ultraMet(s)
    val lastAct = if (ultraFailed && (s.lastActive == today || s.lastActive == yday)) LocalDate.now().minusDays(2).toString() else s.lastActive
    val alive = lastAct == today || lastAct == yday
    val streak = if (alive) s.streak else 0
    // A streak that just broke is remembered, so it can be brought back with a recovery.
    var lost = s.lost
    var lostGap = s.lostGap
    var lostAt = s.lostAt
    if (!alive && s.streak > 0 && lastAct.isNotEmpty()) {
        lost = s.streak
        lostGap = (daysSince(lastAct) - 1).toInt().coerceAtLeast(0)
        lostAt = today
    }
    if (lost > 0 && (lostGap < 1 || lostGap > REC_PER_MONTH + 1 || daysSince(lostAt) > REC_WINDOW_DAYS)) { lost = 0; lostGap = 0; lostAt = "" }
    val ym = monthKey()
    val lvl = lvlOf(s.xp, 50)
    // Harder quests unlock slowly: Medium from level 3, Hard from level 8, Elite from level 15.
    val cap = when { lvl >= 15 -> 3; lvl >= 8 -> 2; lvl >= 3 -> 1; else -> 0 }
    val adapted = Behavior.adaptTiers(b, s.tiers, cap, epochDay, nowMs)
    val tiers = adapted.first
    b = adapted.second
    val hour = LocalTime.now().hour
    val quests = carry + makeQuests(tiers, log, b, hour, if (lvl >= 8) 3 else 2, lvl) + (if (TEST_ON) listOf(testQuest()) else emptyList())
    return s.copy(day = today, quests = quests, tiers = tiers, log = log.takeLast(400), streak = streak, lastActive = lastAct, ultra = false,
        lost = lost, lostGap = lostGap, lostAt = lostAt, recMonth = ym, recUsed = if (s.recMonth == ym) s.recUsed else 0) to b
}

fun complete(s: State, id: String, note: String, photo: String, boost: Float = 1f): Pair<State, List<String>> {
    val q = s.quests.firstOrNull { it.id == id } ?: return s to emptyList()
    if (q.done) return s to emptyList()
    val now = System.currentTimeMillis()
    val today = LocalDate.now().toString()
    val yday = LocalDate.now().minusDays(1).toString()
    val hour = LocalTime.now().hour
    val streak = when (s.lastActive) { today -> s.streak; yday -> s.streak + 1; else -> 1 }
    val early = hour in 5..11
    val gain = (((if (q.custom) q.xp else q.xp + q.xp * minOf(streak, 7) * 3 / 100 + (if (early) q.xp * 15 / 100 else 0)).toFloat()) * boost * (if (s.ultra && !q.custom) 1.4f else 1f)).roundToInt()
    val stat = s.stat.toMutableList(); stat[q.cat] = stat[q.cat] + gain
    val entry = Entry(today, q.cat, q.tier, q.proof, true, ((now - q.issued) / 60000).toInt().coerceAtLeast(0), hour, q.title, gain, q.custom)
    val n = s.copy(xp = s.xp + gain, total = s.total + 1, stat = stat, streak = streak,
        bestStreak = maxOf(s.bestStreak, streak), lastActive = today,
        log = (s.log + entry).takeLast(400),
        quests = s.quests.map { if (it.id == id) it.copy(done = true, doneAt = now, note = note, photo = photo, timerStart = 0L) else it })
    val tag = (if (early && !q.custom) tx(" (early bird)") else "") + (if (s.ultra && !q.custom) tx(" (ultra +40%)") else "")
    return unlock(n, mutableListOf(tx("+{0} XP{1}", gain, tag)))
}

// ================= photo checking (on the phone, with ML Kit) =================
private val L_FOOD = listOf("food", "dish", "cuisine", "meal", "vegetable", "fruit", "salad", "cooking", "ingredient",
    "tableware", "plate", "bowl", "recipe", "produce", "baked", "dessert", "snack", "lunch", "dinner", "breakfast")
private val L_DRINK = listOf("bottle", "drink", "beverage", "liquid", "water", "drinkware")
private val L_BOOK = listOf("book", "text", "paper", "publication", "font", "page", "document", "novel", "reading", "handwriting")
private val L_ROOM = listOf("room", "floor", "furniture", "interior", "bedroom", "table", "desk", "couch", "bed", "shelf",
    "wall", "property", "building", "house", "home", "ceiling", "kitchen", "chair", "cabinet", "shelving", "living")
private val L_STORAGE = listOf("shelf", "shelving", "drawer", "cabinet", "furniture", "closet", "wardrobe", "room", "wood", "interior")
private val L_SCREEN = listOf("computer", "laptop", "screen", "display", "monitor", "electronic", "gadget", "technology",
    "keyboard", "netbook", "multimedia", "software", "desk", "mobile")
private val L_PEOPLE = listOf("person", "people", "smile", "social", "event", "fun", "party", "friendship", "crowd",
    "community", "team", "gesture", "human", "face", "interaction", "conversation", "youth", "happy")

// Which labels a photo should contain for this quest. null = nothing to check (trackers, personal quests, open-ended work).
fun photoExpect(q: Quest): List<String>? {
    if (q.custom || q.proof != PHOTO) return null
    val t = q.title.lowercase()
    return when {
        "tracker" in t -> null
        "meal with someone" in t -> L_FOOD + L_PEOPLE
        "meal" in t || "cook" in t -> L_FOOD
        "bottle" in t -> L_DRINK
        "pages" in t -> L_BOOK
        "tidy a room" in t -> L_ROOM
        "drawer" in t -> L_STORAGE
        "desktop" in t -> L_SCREEN
        "group hangout" in t -> L_PEOPLE
        else -> null
    }
}

fun labelMatches(label: String, expect: List<String>): Boolean {
    val words = label.lowercase().split(" ", "-", "/")
    return expect.any { kw -> words.any { w -> w.startsWith(kw) } }
}

// Runs the on-device labeler. If anything goes wrong or no label is found, the photo is accepted (the check is only a filter).
fun checkPhoto(bmp: Bitmap, expect: List<String>, onResult: (Boolean, String) -> Unit) {
    try {
        val labeler = ImageLabeling.getClient(ImageLabelerOptions.Builder().setConfidenceThreshold(0.4f).build())
        labeler.process(InputImage.fromBitmap(bmp, 0))
            .addOnSuccessListener { labels ->
                val names = labels.map { it.text }
                val ok = names.isEmpty() || names.any { n -> labelMatches(n, expect) }
                if (ok) onResult(true, "")
                else onResult(false, tx("I mostly see: {0}. That does not look like what this quest asks for. Try another photo.", names.take(3).joinToString(", ")))
                labeler.close()
            }
            .addOnFailureListener { onResult(true, ""); labeler.close() }
    } catch (e: Exception) { onResult(true, "") }
}

// Gallery photos: decode at a sensible size and respect the rotation stored in the file.
fun loadPhoto(ctx: Context, uri: Uri): Bitmap? {
    try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        var sample = 1
        while (opts.outWidth / sample > 1600 || opts.outHeight / sample > 1600) sample *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o2) } ?: return null
        var rot = 0
        if (Build.VERSION.SDK_INT >= 24) {
            try {
                ctx.contentResolver.openInputStream(uri)?.use { st ->
                    val o = ExifInterface(st).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
                    rot = when (o) {
                        ExifInterface.ORIENTATION_ROTATE_90 -> 90
                        ExifInterface.ORIENTATION_ROTATE_180 -> 180
                        ExifInterface.ORIENTATION_ROTATE_270 -> 270
                        else -> 0
                    }
                }
            } catch (e: Exception) { }
        }
        if (rot == 0) return bmp
        val m = Matrix().apply { postRotate(rot.toFloat()) }
        return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true)
    } catch (e: Exception) { return null }
}

// True only when the file says it was taken more than about a day ago. Photos with no date are accepted.
fun photoTooOld(ctx: Context, uri: Uri): Boolean {
    if (Build.VERSION.SDK_INT < 24) return false
    var old = false
    try {
        ctx.contentResolver.openInputStream(uri)?.use { st ->
            val ex = ExifInterface(st)
            val d = ex.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) ?: ex.getAttribute(ExifInterface.TAG_DATETIME)
            if (d != null) {
                val ts = SimpleDateFormat("yyyy:MM:dd HH:mm:ss", Locale.US).parse(d)?.time
                if (ts != null && System.currentTimeMillis() - ts > 30L * 3600_000L) old = true
            }
        }
    } catch (e: Exception) { }
    return old
}

// ================= storage =================
fun State.toJson(): String {
    val o = JSONObject()
    o.put("xp", xp); o.put("total", total); o.put("custom", custom); o.put("name", name)
    o.put("day", day); o.put("streak", streak); o.put("bestStreak", bestStreak); o.put("lastActive", lastActive)
    o.put("stat", JSONArray(stat)); o.put("ach", JSONArray(ach.toList())); o.put("tiers", JSONArray(tiers)); o.put("since", JSONArray(since))
    o.put("lost", lost); o.put("lostGap", lostGap); o.put("lostAt", lostAt)
    o.put("recMonth", recMonth); o.put("recUsed", recUsed); o.put("bonus", bonus); o.put("bonusMonth", bonusMonth); o.put("ultra", ultra)
    val qa = JSONArray()
    for (q in quests) qa.put(JSONObject().put("id", q.id).put("title", q.title).put("cat", q.cat).put("tier", q.tier)
        .put("proof", q.proof).put("param", q.param).put("xp", q.xp).put("issued", q.issued)
        .put("timerStart", q.timerStart).put("done", q.done).put("doneAt", q.doneAt)
        .put("note", q.note).put("photo", q.photo).put("custom", q.custom))
    o.put("quests", qa)
    val la = JSONArray()
    for (e in log) la.put(JSONObject().put("day", e.day).put("cat", e.cat).put("tier", e.tier).put("proof", e.proof)
        .put("done", e.done).put("mins", e.mins).put("hour", e.hour)
        .put("title", e.title).put("xp", e.xp).put("custom", e.custom))
    o.put("log", la)
    return o.toString()
}

fun parse(js: String): State {
    val o = JSONObject(js)
    val st = o.getJSONArray("stat"); val a = o.getJSONArray("ach")
    val qa = o.optJSONArray("quests") ?: JSONArray()
    val la = o.optJSONArray("log") ?: JSONArray()
    val ta = o.optJSONArray("tiers")
    val sa = o.optJSONArray("since")
    val sinceList = if (sa == null || sa.length() < 4) listOf("", "", "", "") else (0 until 4).map { sa.getString(it) }
    val quests = (0 until qa.length()).mapNotNull {
        val j = qa.getJSONObject(it)
        if (!j.has("title")) null else Quest(j.getString("id"), j.getString("title"), j.getInt("cat"), j.getInt("tier"),
            j.getInt("proof"), j.getInt("param"), j.getInt("xp"), j.getLong("issued"), j.getLong("timerStart"),
            j.getBoolean("done"), j.getLong("doneAt"), j.getString("note"), j.getString("photo"), j.getBoolean("custom"))
    }
    val log = (0 until la.length()).map {
        val j = la.getJSONObject(it)
        Entry(j.getString("day"), j.getInt("cat"), j.getInt("tier"), j.getInt("proof"), j.getBoolean("done"), j.getInt("mins"), j.getInt("hour"),
            j.optString("title", ""), j.optInt("xp", 0), j.optBoolean("custom", false))
    }
    return State(o.getInt("xp"), o.getInt("total"), o.optInt("custom", 0),
        (0 until st.length()).map { st.getInt(it) }, (0 until a.length()).map { a.getString(it) }.toSet(), quests,
        o.optString("name", "Adventurer"), o.optString("day", ""),
        if (ta == null) listOf(0, 0, 0, 0) else (0 until ta.length()).map { ta.getInt(it) }, log,
        o.optInt("streak", 0), o.optInt("bestStreak", 0), o.optString("lastActive", ""), sinceList,
        o.optInt("lost", 0), o.optInt("lostGap", 0), o.optString("lostAt", ""),
        o.optString("recMonth", ""), o.optInt("recUsed", 0), o.optInt("bonus", 0), o.optString("bonusMonth", ""), o.optBoolean("ultra", false))
}

// ================= local accounts (stored only on this phone) =================
fun validName(s: String) = Regex("^[A-Za-z0-9_]{3,16}$").matches(s)

fun hashPw(pw: String, salt: ByteArray): String {
    val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(PBEKeySpec(pw.toCharArray(), salt, 40000, 256)).encoded
    return Base64.encodeToString(key, Base64.NO_WRAP)
}

fun accountExists(pr: SharedPreferences, name: String) = pr.contains("u_" + name.lowercase())

fun createAccount(pr: SharedPreferences, name: String, pw: String) {
    val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
    val ed = pr.edit()
    ed.putString("u_" + name.lowercase(), Base64.encodeToString(salt, Base64.NO_WRAP) + ":" + hashPw(pw, salt))
    ed.putString("n_" + name.lowercase(), name)
    // progress from before accounts existed is attached to the first account created
    val legacy = pr.getString("s", null)
    if (legacy != null && pr.all.keys.none { it.startsWith("s_") }) { ed.putString("s_" + name.lowercase(), legacy); ed.remove("s") }
    ed.apply()
}

fun checkLogin(pr: SharedPreferences, name: String, pw: String): Boolean {
    val rec = pr.getString("u_" + name.lowercase(), null) ?: return false
    val parts = rec.split(":")
    if (parts.size != 2) return false
    val salt = Base64.decode(parts[0], Base64.NO_WRAP)
    return MessageDigest.isEqual(hashPw(pw, salt).toByteArray(), parts[1].toByteArray())
}

// Saving builds a big JSON text. It runs on its own thread, one save after the other, so tapping never waits for it.
private val saveExec = java.util.concurrent.Executors.newSingleThreadExecutor()

fun saveState(pr: SharedPreferences, key: String, st: State) {
    saveExec.execute { try { pr.edit().putString(key, st.toJson()).apply() } catch (e: Exception) { } }
}

fun stateKey(pr: SharedPreferences) = "s_" + (pr.getString("session", "") ?: "").lowercase()

fun avatarFile(ctx: Context, user: String) = File(ctx.filesDir, "avatar_" + user.lowercase() + ".jpg")

fun saveAvatar(ctx: Context, uri: Uri, out: File): Bitmap? {
    try {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        var sample = 1
        while (opts.outWidth / sample > 1024 || opts.outHeight / sample > 1024) sample *= 2
        val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, o2) } ?: return null
        val side = minOf(bmp.width, bmp.height)
        val sq = Bitmap.createBitmap(bmp, (bmp.width - side) / 2, (bmp.height - side) / 2, side, side)
        val fin = Bitmap.createScaledBitmap(sq, 256, 256, true)
        FileOutputStream(out).use { fin.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        return fin
    } catch (e: Exception) { return null }
}

// ================= backup =================
// Days since the last export, or -1 if there never was one.
fun backupAgeDays(pr: SharedPreferences, user: String): Long {
    val t = pr.getLong("bk_" + user.lowercase(), 0L)
    if (t <= 0L) return -1L
    return java.time.temporal.ChronoUnit.DAYS.between(
        java.time.Instant.ofEpochMilli(t).atZone(java.time.ZoneId.systemDefault()).toLocalDate(), LocalDate.now())
}

// The backup file holds the progress, the profile photo, and the other settings saved for this player
// (aura choice, learning data). Those are stored by their name without the username part, so a backup can be
// restored into an account with a different username.
fun buildBackup(ctx: Context, pr: SharedPreferences, user: String, st: State): JSONObject {
    val o = JSONObject().put("app", "lifequest").put("version", 2).put("user", user)
        .put("exportedAt", System.currentTimeMillis()).put("state", JSONObject(st.toJson()))
    val f = avatarFile(ctx, user)
    if (f.exists()) o.put("avatar", Base64.encodeToString(f.readBytes(), Base64.NO_WRAP))
    val k = "_" + user.lowercase()
    // longer usernames that happen to end the same way, so their settings are not taken by mistake
    val others = pr.all.keys.filter { it.startsWith("u_") }.map { "_" + it.removePrefix("u_") }.filter { it != k && it.length > k.length && it.endsWith(k) }
    val extra = JSONObject()
    for ((key, v) in pr.all) {
        if (!key.endsWith(k) || key.length <= k.length) continue
        if (key.startsWith("u_") || key.startsWith("n_") || key.startsWith("s_") || key.startsWith("bk_") || key.startsWith("mh_")) continue
        if (others.any { key.endsWith(it) }) continue
        val prefix = key.removeSuffix(k)
        when (v) {
            is String -> extra.put(prefix, JSONObject().put("t", "s").put("v", v))
            is Int -> extra.put(prefix, JSONObject().put("t", "i").put("v", v))
            is Long -> extra.put(prefix, JSONObject().put("t", "l").put("v", v))
            is Boolean -> extra.put(prefix, JSONObject().put("t", "b").put("v", v))
            is Float -> extra.put(prefix, JSONObject().put("t", "f").put("v", v.toDouble()))
            is Set<*> -> extra.put(prefix, JSONObject().put("t", "set").put("v", JSONArray(v.map { it.toString() })))
        }
    }
    o.put("prefs", extra)
    return o
}

fun applyBackupPrefs(pr: SharedPreferences, user: String, o: JSONObject) {
    val ex = o.optJSONObject("prefs") ?: return
    val k = "_" + user.lowercase()
    val ed = pr.edit()
    for (prefix in ex.keys()) {
        // never touch the password, the name, the saved progress or the backup dates from a file
        if (prefix in setOf("u", "n", "s", "bk", "session", "lang") || !Regex("^[A-Za-z0-9_]{1,24}$").matches(prefix)) continue
        val e = ex.optJSONObject(prefix) ?: continue
        val key = prefix + k
        try {
            when (e.optString("t")) {
                "s" -> ed.putString(key, e.getString("v"))
                "i" -> ed.putInt(key, e.getInt("v"))
                "l" -> ed.putLong(key, e.getLong("v"))
                "b" -> ed.putBoolean(key, e.getBoolean("v"))
                "f" -> ed.putFloat(key, e.getDouble("v").toFloat())
                "set" -> { val a = e.getJSONArray("v"); ed.putStringSet(key, (0 until a.length()).map { a.getString(it) }.toSet()) }
            }
        } catch (x: Exception) { }
    }
    ed.apply()
}

// A weekly nudge on the evening reminder when there is progress worth saving and no recent backup.
fun backupNudge(ctx: Context, pr: SharedPreferences, s: State) {
    val user = (pr.getString("session", "") ?: "").lowercase()
    if (user.isEmpty() || s.total < 3) return
    val age = backupAgeDays(pr, user)
    if (age >= 0 && age < 7) return
    val last = pr.getLong("bk_nudge_" + user, 0L)
    if (System.currentTimeMillis() - last < 7L * 86_400_000L) return
    pr.edit().putLong("bk_nudge_" + user, System.currentTimeMillis()).apply()
    postReminder(ctx, 3, tx("Back up your progress"), tx("Export a backup file so your XP and streak are safe."))
}

// ================= graphics + vibration settings =================
// haptics: vibration strength 0 (off) to 100. tapVib: also vibrate lightly on every tap.
data class Cfg(val bgAnim: Boolean = true, val streaks: Boolean = true, val glows: Boolean = true,
               val anim: Boolean = true, val haptics: Int = 60, val tapVib: Boolean = true, val intro: Boolean = true)

val CFG_HIGH = Cfg()
val CFG_MED = Cfg(bgAnim = false)
val CFG_LOW = Cfg(bgAnim = false, streaks = false, glows = false, anim = false, haptics = 0, tapVib = false, intro = false)
val LocalCfg = compositionLocalOf { Cfg() }
val LocalLevel = compositionLocalOf { 1 }

// Graphics presets only compare the visual settings, never the vibration ones.
fun sameLook(a: Cfg, b: Cfg) = a.bgAnim == b.bgAnim && a.streaks == b.streaks && a.glows == b.glows && a.anim == b.anim && a.intro == b.intro

fun loadCfg(pr: SharedPreferences, d: Cfg): Cfg = try {
    Cfg(bgAnim = pr.getBoolean("c_bg", d.bgAnim), streaks = pr.getBoolean("c_st", d.streaks), glows = pr.getBoolean("c_gl", d.glows),
        anim = pr.getBoolean("c_an", d.anim), haptics = pr.getInt("c_hs", d.haptics), tapVib = pr.getBoolean("c_tv", d.tapVib),
        intro = pr.getBoolean("c_in", d.intro))
} catch (e: Exception) { d }

fun saveCfg(pr: SharedPreferences, c: Cfg) {
    pr.edit().putBoolean("c_bg", c.bgAnim).putBoolean("c_st", c.streaks).putBoolean("c_gl", c.glows)
        .putBoolean("c_an", c.anim).putInt("c_hs", c.haptics).putBoolean("c_tv", c.tapVib).putBoolean("c_in", c.intro).apply()
}

fun vibLabel(v: Int) = when {
    v <= 0 -> tx("Off")
    v <= 20 -> tx("Very light")
    v <= 40 -> tx("Light")
    v <= 60 -> tx("Medium")
    v <= 80 -> tx("Strong")
    else -> tx("Max")
}

@Suppress("DEPRECATION")
fun vibratorOf(ctx: Context): Vibrator? {
    return try {
        if (Build.VERSION.SDK_INT >= 31) (ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        else ctx.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    } catch (e: Exception) { null }
}

// kind 0 = small tap, 1 = confirm (quest done, slider step), 2 = big (level-up).
// Uses the phone's vibration motor directly so the strength really changes. If that is not allowed
// (VIBRATE permission missing) it falls back to the system's own haptic feedback.
fun doBuzz(ctx: Context, fallback: HapticFeedback, strength: Int, kind: Int) {
    if (strength <= 0) return
    val s = (strength / 100f).coerceIn(0f, 1f)
    try {
        val v = vibratorOf(ctx)
        if (v != null && v.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 30 && v.areAllPrimitivesSupported(
                    VibrationEffect.Composition.PRIMITIVE_CLICK, VibrationEffect.Composition.PRIMITIVE_TICK, VibrationEffect.Composition.PRIMITIVE_THUD)) {
                val c = VibrationEffect.startComposition()
                when (kind) {
                    0 -> c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_TICK, 0.5f + 0.5f * s)
                    1 -> c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.55f + 0.45f * s)
                    else -> {
                        c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_CLICK, 0.65f + 0.35f * s)
                        c.addPrimitive(VibrationEffect.Composition.PRIMITIVE_THUD, 0.55f + 0.45f * s, 40)
                    }
                }
                v.vibrate(c.compose())
                return
            }
            if (Build.VERSION.SDK_INT >= 26) {
                val ms = when (kind) { 0 -> 20L; 1 -> 55L; else -> 90L }
                val amp = if (v.hasAmplitudeControl()) (60 + 195 * s).roundToInt().coerceIn(1, 255) else VibrationEffect.DEFAULT_AMPLITUDE
                v.vibrate(VibrationEffect.createOneShot(ms, amp))
                return
            }
        }
    } catch (e: Exception) { }
    try {
        fallback.performHapticFeedback(if (kind == 0 || strength < 50) HapticFeedbackType.TextHandleMove else HapticFeedbackType.LongPress)
    } catch (e: Exception) { }
}

// A small tap vibration for buttons, tabs, chips and switches. Follows the strength slider and the "taps" switch.
@Composable
fun rememberTap(): () -> Unit {
    val ctx = LocalContext.current
    val cfg = LocalCfg.current
    val hf = LocalHapticFeedback.current
    return remember(cfg.haptics, cfg.tapVib) { { if (cfg.tapVib) doBuzz(ctx, hf, cfg.haptics, 0) } }
}

// ================= reminders =================
const val ACT_REMIND = "com.dayx.lifequest.REMIND"

fun nextAt(hour: Int): Long {
    val c = Calendar.getInstance()
    c.set(Calendar.HOUR_OF_DAY, hour); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
    if (c.timeInMillis <= System.currentTimeMillis()) c.add(Calendar.DAY_OF_YEAR, 1)
    return c.timeInMillis
}

// How long until the next local midnight.
fun msUntilMidnight(): Long {
    val c = Calendar.getInstance()
    c.add(Calendar.DAY_OF_YEAR, 1)
    c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0)
    return (c.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1000L)
}

fun remindIntent(ctx: Context, kind: Int): PendingIntent =
    PendingIntent.getBroadcast(ctx, kind, Intent(ctx, ReminderReceiver::class.java).setAction(ACT_REMIND).putExtra("kind", kind),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

fun scheduleOne(ctx: Context, kind: Int, hour: Int) {
    val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextAt(hour), remindIntent(ctx, kind))
}

fun scheduleAll(ctx: Context, pr: SharedPreferences) {
    if (pr.getBoolean("r_on", false)) { scheduleOne(ctx, 1, pr.getInt("r_m", 9)); scheduleOne(ctx, 2, pr.getInt("r_e", 19)) }
}

fun cancelAll(ctx: Context) {
    val am = ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    for (k in 1..2) am.cancel(remindIntent(ctx, k))
}

fun reminderText(s: State, kind: Int): Pair<String, String>? {
    val today = LocalDate.now().toString()
    val y = LocalDate.now().minusDays(1).toString()
    val doneToday = s.lastActive == today
    val streak = if (s.lastActive == today || s.lastActive == y) s.streak else 0
    val left = if (s.day != today) 8 else s.quests.count { !it.custom && !it.done }
    return if (kind == 1) {
        if (doneToday) null
        else if (streak > 0) Pair(tx("Keep your {0}-day streak alive", streak), tx("Today's quests are ready. One proof is enough to keep it going."))
        else Pair(tx("New quests are ready"), tx("Fresh quests are waiting, tuned to how you have been doing."))
    } else {
        if (s.ultra && s.day == today && !ultraMet(s)) Pair(fmtT(tx("Ultra quota: {0} more to go"), ultraNeed(s) - ultraDone(s)), tx("Finish them before midnight or your streak breaks."))
        else if (s.ultra && s.day == today) null
        else if (left == 0) null
        else if (!doneToday && streak > 0) Pair(tx("Your {0}-day streak ends tonight", streak), tx("Finish one quest before midnight to keep it."))
        else if (!doneToday) Pair(tx("You have not started today"), tx("{0} quests left. Even one counts.", left))
        else Pair(tx("{0} quests left today", left), tx("You are on a roll. Finish the rest for a clean sweep."))
    }
}

fun postReminder(ctx: Context, id: Int, title: String, text: String) {
    try {
        val nm = ctx.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(
            NotificationChannel("quests", tx("Quest reminders"), NotificationManager.IMPORTANCE_DEFAULT))
        val open = PendingIntent.getActivity(ctx, 0,
            Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, "quests").setSmallIcon(android.R.drawable.star_big_on)
            .setContentTitle(title).setContentText(text).setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open).setAutoCancel(true).build()
        nm.notify(id, n)
    } catch (e: Exception) { }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(ctx: Context, intent: Intent) {
        val pr = ctx.getSharedPreferences("lq", Context.MODE_PRIVATE)
        appLang = pr.getString("lang", null) ?: "en"
        if (!pr.getBoolean("r_on", false)) return
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) { scheduleAll(ctx, pr); return }
        val kind = intent.getIntExtra("kind", 1)
        scheduleOne(ctx, kind, pr.getInt(if (kind == 1) "r_m" else "r_e", if (kind == 1) 9 else 19))
        val s = try { parse(pr.getString(stateKey(pr), "")!!) } catch (e: Exception) { return }
        val msg = reminderText(s, kind)
        if (msg != null) postReminder(ctx, kind, msg.first, msg.second)
        if (kind == 2) backupNudge(ctx, pr, s)
    }
}

// ================= theme =================
class Pal(val bg: Color, val surface: Color, val ink: Color, val muted: Color, val line: Color,
          val xp: Color, val cat: List<Color>, val onCat: Color,
          val g1: Color, val g2: Color, val e1: Color, val e2: Color, val bar: Color, val bgTop: Color)

val Dark = Pal(Color(0xFF0B0B10), Color(0xFF17171F), Color(0xFFF4F4FA), Color(0xFFB4B4C6), Color(0xFF3A3A48),
    Color(0xFFF7CC62), listOf(Color(0xFFFF8FA5), Color(0xFF8FB4FF), Color(0xFF6BF0C8), Color(0xFFCDA9FF)), Color(0xFF0B0B10),
    Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.45f),
    Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.08f), Color(0xFF050507))
val Light = Pal(Color(0xFFD7EEFF), Color.White, Color(0xFF1B1E3A), Color(0xFF5A5E85), Color(0xFFC9C4E6),
    Color(0xFFC98600), listOf(Color(0xFFD63A5E), Color(0xFF2F6FE0), Color(0xFF14906E), Color(0xFF8A4CD8)), Color.White,
    Color.White.copy(alpha = 0.78f), Color.White.copy(alpha = 0.42f), Color.White,
    Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.55f), Color(0xFFEDE8FF))

// Ultra mode: deep space black with heavy crimson.
val UltraPal = Pal(Color(0xFF030305), Color(0xFF0A0A0E), Color(0xFFF4F4FA), Color(0xFFB4A8AC), Color(0xFF4A1219),
    Color(0xFFFF2A3A), listOf(Color(0xFFFF2A3A), Color(0xFF8FB4FF), Color(0xFF22C55E), Color(0xFFFF8A5B)), Color(0xFF030305),
    Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.04f), Color.White.copy(alpha = 0.45f),
    Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.08f), Color(0xFF000000))

// The colour scheme is built once, not on every redraw.
val LqScheme = darkColorScheme(primary = Dark.xp, onPrimary = Dark.bg, background = Dark.bg, surface = Dark.surface,
    onSurface = Dark.ink, onBackground = Dark.ink, outline = Dark.line, surfaceVariant = Dark.surface, onSurfaceVariant = Dark.muted,
    secondaryContainer = Dark.line, onSecondaryContainer = Dark.ink)

val UltraScheme = darkColorScheme(primary = UltraPal.xp, onPrimary = Color.White, background = UltraPal.bg, surface = UltraPal.surface,
    onSurface = UltraPal.ink, onBackground = UltraPal.ink, outline = UltraPal.line, surfaceVariant = UltraPal.surface,
    onSurfaceVariant = UltraPal.muted, secondaryContainer = UltraPal.line, onSecondaryContainer = UltraPal.ink)

// Every Material shape is square, so text fields and sliders match the brutalist look.
val LqShapes = Shapes(extraSmall = RoundedCornerShape(0.dp), small = RoundedCornerShape(0.dp), medium = RoundedCornerShape(0.dp),
    large = RoundedCornerShape(0.dp), extraLarge = RoundedCornerShape(0.dp))

// ================= UI pieces =================
class MainActivity : ComponentActivity() {
    private val resumes = mutableIntStateOf(0)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
        val lp = getSharedPreferences("lq", MODE_PRIVATE)
        appLang = lp.getString("lang", null) ?: detectLang().also { lp.edit().putString("lang", it).apply() }
        setContent { Root(resumes.intValue) }
    }
    override fun onResume() { super.onResume(); resumes.intValue = resumes.intValue + 1 }
}

fun Modifier.glass(p: Pal, shape: Shape, accent: Color? = null): Modifier = this.clip(shape)
    .background(Brush.linearGradient(listOf(p.g1, p.g2)))
    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.07f), Color.Transparent)))
    .border(if (accent != null) 2.dp else 1.dp,
        if (accent != null) SolidColor(accent) else Brush.linearGradient(listOf(p.e1, p.e2)), shape)

// ================= aura styles =================
// Styles unlock by level. The player can pick any unlocked one in Settings. Level still sets how strong it is.
class AuraDef(val id: Int, val name: String, val unlock: Int, val blurb: String)

val AURAS = listOf(
    AuraDef(0, "Classic", 1, "Your original glow. Gold turning to blue as you climb."),
    AuraDef(1, "Ember", 10, "Rising sparks and a flickering fire at the edges."),
    AuraDef(2, "Storm", 20, "Electric blue lightning and falling rain."),
    AuraDef(3, "Frost", 30, "Drifting snow and ice crystals on the edges."),
    AuraDef(4, "Cosmic", 40, "Stars, a colourful nebula and shooting stars."),
    AuraDef(5, "The Void", 50, "Space black and lavender, slowly pulled inward."),
    AuraDef(6, "Master of all quests", 75, "The red and green of the logo. Max level only."))

val LocalAura = compositionLocalOf { 0 }
val LocalUltra = compositionLocalOf { false }

// true = the stars of the Master of all quests aura are red and green, false = yellow and white.
val LocalMasterStars = compositionLocalOf { false }

// Profile customization: accent colour (null = match the aura), picture shape and a short tagline.
data class ProfileLook(val accent: Color? = null, val square: Boolean = false, val tagline: String = "")
val LocalLook = compositionLocalOf { ProfileLook() }
val PROFILE_COLORS = listOf("Gold" to Color(0xFFF5C842), "Red" to Color(0xFFE8283A), "Green" to Color(0xFF00E060),
    "Blue" to Color(0xFF3F86FF), "Violet" to Color(0xFFA34CFF), "Pink" to Color(0xFFFF5BD6), "Cyan" to Color(0xFF14D4FF))

// 0.4 right when a style unlocks, up to 1.0 at max level.
fun auraPower(level: Int, unlock: Int): Float =
    if (unlock >= MAX_LEVEL) 1f else (0.4f + 0.6f * (level - unlock).toFloat() / (MAX_LEVEL - unlock)).coerceIn(0.4f, 1f)

fun DrawScope.sparkle(x: Float, y: Float, r: Float, col: Color, a: Float, d: Float) {
    drawLine(col.copy(alpha = a.coerceIn(0f, 1f)), Offset(x - r, y), Offset(x + r, y), strokeWidth = 1.4f * d, cap = StrokeCap.Round)
    drawLine(col.copy(alpha = a.coerceIn(0f, 1f)), Offset(x, y - r), Offset(x, y + r), strokeWidth = 1.4f * d, cap = StrokeCap.Round)
    drawCircle(Color.White.copy(alpha = a.coerceIn(0f, 1f)), r * 0.28f, Offset(x, y))
}

// A jagged lightning bolt. frame changes the shape so it crackles.
fun DrawScope.boltPath(x0: Float, y0: Float, dx: Float, dy: Float, len: Float, segs: Int, jit: Float, seed: Int, frame: Int,
                       col: Color, a: Float, d: Float) {
    val path = Path()
    for (k in 0..segs) {
        val f = k / segs.toFloat()
        val j = if (k == 0) 0f else (rnd(seed * 31 + k, frame) - 0.5f) * jit * sin(PI.toFloat() * f).coerceAtLeast(0.15f)
        val px = x0 + dx * len * f - dy * j
        val py = y0 + dy * len * f + dx * j
        if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    drawPath(path, col.copy(alpha = 0.22f * a), style = Stroke(width = 8f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
    drawPath(path, Color.White.copy(alpha = 0.75f * a), style = Stroke(width = 1.8f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

// Full-screen part of every new aura. glows = soft light layer, anim = moving particles.
fun DrawScope.auraScreen(style: Int, level: Int, ph0: Float, glows: Boolean, anim: Boolean, redGreen: Boolean = false, ultra: Boolean = false) {
    val w = size.width
    val h = size.height
    val d = density
    // Ultra mode: the aura cycles twice as fast, and its power surges unevenly with short spikes.
    val ph = if (ultra) (ph0 * 2f) % 1f else ph0
    val pw = auraPower(level, AURAS[style.coerceIn(0, AURAS.size - 1)].unlock).let { if (ultra) (it * (0.85f + 0.4f * ultraSurge(ph0))).coerceAtMost(1.6f) else it }
    val tt = ph * 2f * PI.toFloat()
    val big = maxOf(w, h)
    val mid = Offset(w / 2f, h / 2f)
    fun edge(col: Color, a: Float, reach: Float = 0.55f) {
        drawRect(brush = Brush.radialGradient(reach to Color.Transparent, 1f to col.copy(alpha = a.coerceIn(0f, 1f)),
            center = mid, radius = big * 0.72f))
    }
    when (style) {
        1 -> { // Ember
            if (glows) {
                val flick = 0.82f + 0.18f * sin(tt * 5f) * sin(tt * 3f + 1f)
                edge(Color(0xFFFF6714), (0.10f + 0.18f * pw) * flick)
                val bc = Offset(w / 2f, h)
                drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFFF7614).copy(alpha = 0.22f * pw * flick), Color.Transparent),
                    center = bc, radius = h * 0.55f), radius = h * 0.55f, center = bc)
            }
            if (anim) {
                val n = 14 + (pw * 26).toInt()
                for (i in 0 until n) {
                    val age = (ph * (3 + i % 3) + rnd(i, 61)) % 1f
                    val x = w * rnd(i, 62) + sin(age * 12.5f + i) * 14f * d
                    val y = h * (1.02f - age * 1.05f)
                    val r = (1.6f + 3f * rnd(i, 63)) * d * (1f - age * 0.6f) * (0.8f + 0.6f * pw)
                    val col = lerp(Color(0xFFFFCC14), Color(0xFFFF3414), age)
                    val a = (1f - age) * minOf(1f, age * 8f) * 0.85f
                    drawCircle(col.copy(alpha = a * 0.3f), r * 2.2f, Offset(x, y))
                    drawCircle(col.copy(alpha = a), r, Offset(x, y))
                }
            }
        }
        2 -> { // Storm
            if (glows) {
                val pulse = 0.75f + 0.25f * sin(tt * 3f)
                edge(Color(0xFF3F86FF), (0.10f + 0.20f * pw) * pulse)
                val slotF = (ph * 12f).toInt()
                val inF = (ph * 12f) % 1f
                if (inF < 0.2f && rnd(slotF, 64) > 0.78f) drawRect(Color.White.copy(alpha = (1f - inF / 0.2f) * 0.10f * pw))
            }
            if (anim) {
                val rain = 18 + (pw * 20).toInt()
                for (i in 0 until rain) {
                    val age = (ph * (4 + i % 3) + rnd(i, 65)) % 1f
                    val x = w * rnd(i, 66) + age * w * 0.08f
                    val y = h * (age * 1.1f - 0.05f)
                    val len = (14f + 18f * rnd(i, 67)) * d
                    drawLine(Color(0xFF7BAFFF).copy(alpha = 0.16f), Offset(x, y), Offset(x - len * 0.25f, y + len),
                        strokeWidth = 1.2f * d, cap = StrokeCap.Round)
                }
                val slot = (ph * 10f).toInt()
                val inSlot = (ph * 10f) % 1f
                if (inSlot < 0.16f && rnd(slot, 68) > 0.55f - 0.3f * pw) {
                    val bolts = 1 + (pw * 2f).toInt()
                    val fa = 1f - inSlot / 0.16f
                    for (b in 0 until bolts) {
                        val bx = w * (0.1f + 0.8f * rnd(slot * 7 + b, 69))
                        boltPath(bx, 0f, (rnd(slot * 5 + b, 70) - 0.5f) * 0.5f, 1f, h * (0.25f + 0.35f * rnd(slot + b, 71)),
                            9, 60f * d, slot * 5 + b, (ph * 120f).toInt(), Color(0xFF5BA5FF), fa, d)
                    }
                }
            }
        }
        3 -> { // Frost
            if (glows) {
                edge(Color(0xFF89E2FF), (0.10f + 0.16f * pw) * (0.9f + 0.1f * sin(tt * 2f)))
                for (i in 0 until 8) {
                    val len = (14f + 12f * rnd(i, 72)) * d
                    val sh = (0.10f + 0.10f * (0.5f + 0.5f * sin(tt * 3f + i))) * (0.5f + 0.5f * pw)
                    val col = Color(0xFFA7ECFF).copy(alpha = sh)
                    val yl = h * (i + 0.5f) / 8f
                    val yr = h * (i + 0.8f) / 8f
                    val pl = Path()
                    pl.moveTo(0f, yl - 7f * d); pl.lineTo(len, yl); pl.lineTo(0f, yl + 7f * d); pl.close()
                    drawPath(pl, col)
                    val pr = Path()
                    pr.moveTo(w, yr - 7f * d); pr.lineTo(w - len, yr); pr.lineTo(w, yr + 7f * d); pr.close()
                    drawPath(pr, col)
                }
            }
            if (anim) {
                val n = 16 + (pw * 24).toInt()
                for (i in 0 until n) {
                    val age = (ph * (1 + i % 3) + rnd(i, 75)) % 1f
                    val x = w * rnd(i, 76) + sin(age * 9.4f + i) * 24f * d
                    val y = h * age
                    val r = (1.5f + 2.5f * rnd(i, 77)) * d * (0.8f + 0.4f * pw)
                    val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.7f
                    if (i % 5 == 0) sparkle(x, y, r * 2.2f, Color(0xFFAFEFFF), a, d)
                    else drawCircle(Color(0xFFC9F5FF).copy(alpha = a), r, Offset(x, y))
                }
            }
        }
        4 -> { // Cosmic
            if (glows) {
                val c1 = Offset(w * (0.25f + 0.08f * sin(tt)), h * (0.30f + 0.06f * cos(tt)))
                val c2 = Offset(w * (0.78f + 0.06f * cos(tt)), h * (0.70f + 0.05f * sin(tt)))
                val rad = big * 0.55f
                drawCircle(brush = Brush.radialGradient(listOf(Color(0xFFA34CFF).copy(alpha = 0.18f * pw), Color.Transparent), center = c1, radius = rad),
                    radius = rad, center = c1)
                drawCircle(brush = Brush.radialGradient(listOf(Color(0xFF14D4FF).copy(alpha = 0.14f * pw), Color.Transparent), center = c2, radius = rad),
                    radius = rad, center = c2)
                edge(Color(0xFF674CFF), 0.10f + 0.10f * pw)
            }
            if (anim) {
                val n = 30 + (pw * 40).toInt()
                for (i in 0 until n) {
                    val x = w * rnd(i, 78)
                    val y = h * rnd(i, 79)
                    val tw = 0.25f + 0.75f * (0.5f + 0.5f * sin(tt * (2 + i % 4) + i))
                    val r = (0.8f + 1.6f * rnd(i, 80)) * d
                    if (i % 7 == 0) sparkle(x, y, r * 3f, Color(0xFFBEADFF), tw * 0.8f, d)
                    else drawCircle(Color.White.copy(alpha = tw * 0.7f), r, Offset(x, y))
                }
                val slot = (ph * 6f).toInt()
                val inSlot = (ph * 6f) % 1f
                if (inSlot < 0.22f && rnd(slot, 81) > 0.3f) {
                    val pr = inSlot / 0.22f
                    val sx = w * (0.3f + 0.6f * rnd(slot, 82))
                    val sy = h * (0.05f + 0.3f * rnd(slot, 83))
                    val head = Offset(sx - 0.8f * w * 0.5f * pr, sy + 0.6f * w * 0.5f * pr)
                    val tail = Offset(head.x + 0.8f * 90f * d, head.y - 0.6f * 90f * d)
                    val fa = sin(PI.toFloat() * pr)
                    drawLine(Color.White.copy(alpha = 0.7f * fa), tail, head, strokeWidth = 2f * d, cap = StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = fa), 2.5f * d, head)
                }
            }
        }
        5 -> { // The Void
            if (glows) {
                drawRect(brush = Brush.radialGradient(0.45f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.62f),
                    center = mid, radius = big * 0.72f))
                edge(Color(0xFFAF7FFF), (0.16f + 0.26f * pw) * (0.8f + 0.2f * sin(tt * 2f)), 0.72f)
                for (k in 0 until 2) {
                    val pr = (ph * 3f + k * 0.5f) % 1f
                    val inset = pr * 0.22f * minOf(w, h)
                    drawRoundRect(Color(0xFFAF7FFF).copy(alpha = (1f - pr) * 0.12f * pw), topLeft = Offset(inset, inset * 1.6f),
                        size = Size(w - 2f * inset, h - 3.2f * inset), cornerRadius = CornerRadius(60f * d), style = Stroke(width = 2f * d))
                }
            }
            if (anim) {
                val n = 14 + (pw * 22).toInt()
                for (i in 0 until n) {
                    val ang = rnd(i, 71) * 2f * PI.toFloat()
                    val age = (ph * (2 + i % 2) + rnd(i, 72)) % 1f
                    fun pos(a0: Float): Offset {
                        val dist = big * 0.62f * (1f - a0)
                        val an = ang + a0 * 1.6f
                        return Offset(mid.x + cos(an) * dist * 0.8f, mid.y + sin(an) * dist)
                    }
                    val p1 = pos(age)
                    val p0 = pos((age - 0.04f).coerceAtLeast(0f))
                    val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.6f
                    val r = (1.4f + 2f * rnd(i, 73)) * d * (1f - age * 0.5f)
                    drawLine(Color(0xFFC598FF).copy(alpha = a * 0.5f), p0, p1, strokeWidth = r, cap = StrokeCap.Round)
                    drawCircle(Color(0xFFD7AFFF).copy(alpha = a), r, p1)
                }
            }
        }
        else -> { // Master of all quests: the logo's red and green
            val red = Color(0xFFFF2841)
            val green = Color(0xFF3CFF4A)
            val gold = Color(0xFFFFC914)
            if (glows) {
                val cl = Offset(0f, h * 0.5f)
                val cr = Offset(w, h * 0.5f)
                val rr = big * 0.6f
                val pulse = 0.85f + 0.15f * sin(tt * 3f)
                drawCircle(brush = Brush.radialGradient(listOf(red.copy(alpha = 0.26f * pulse), Color.Transparent), center = cl, radius = rr),
                    radius = rr, center = cl)
                drawCircle(brush = Brush.radialGradient(listOf(green.copy(alpha = 0.24f * pulse), Color.Transparent), center = cr, radius = rr),
                    radius = rr, center = cr)
                edge(gold, 0.08f)
            }
            if (anim) {
                for (i in 0 until 16) {
                    val left = i % 2 == 0
                    val len = w * (0.25f + 0.2f * rnd(i, 84))
                    val age = (ph * (3 + i % 2) + rnd(i, 85)) % 1f
                    val y = h * (0.06f + 0.88f * rnd(i, 86))
                    val travel = w * 0.55f
                    val x0 = if (left) -len + age * (travel + len) else w - age * (travel + len)
                    val x1 = if (left) x0 + len else x0 - len
                    val y1 = y - (x1 - x0) * 0.27f
                    val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.5f
                    drawLine((if (left) red else green).copy(alpha = a), Offset(x0, y), Offset(x1, y1),
                        strokeWidth = (1.5f + i % 4) * d, cap = StrokeCap.Round)
                }
                for (i in 0 until 12) {
                    val age = (ph * (3 + i % 2) + rnd(i, 87)) % 1f
                    val x = w * rnd(i, 88) + sin(age * 6f + i) * 10f * d
                    val y = h * (1.02f - age)
                    val sz = (2f + 2f * rnd(i, 89)) * d
                    val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.8f
                    drawRect((if (redGreen) (if (i % 2 == 0) red else green) else gold).copy(alpha = a), Offset(x, y), Size(sz, sz))
                }
                for (i in 0 until 6) {
                    val tw = 0.5f + 0.5f * sin(tt * 3f + i * 2f)
                    sparkle(w * rnd(i, 90), h * rnd(i, 91), 7f * d, if (redGreen) (if (i % 2 == 0) red else green) else if (i % 2 == 0) gold else Color.White, tw * 0.8f, d)
                }
            }
        }
    }
}

// The part of each new aura that sits around the level ring.
fun DrawScope.auraRing(style: Int, level: Int, c: Offset, base: Float, sp0: Float, d: Float, redGreen: Boolean = false, ultra: Boolean = false) {
    val pw = auraPower(level, AURAS[style.coerceIn(0, AURAS.size - 1)].unlock).let { if (ultra) (it * (0.85f + 0.4f * ultraSurge(sp0))).coerceAtMost(1.6f) else it }
    // Ultra mode: during a spike the arcs and ticks jump by a small random step, then snap back.
    val sp = if (ultra) sp0 + (rnd((sp0 * 30f).toInt(), 17) - 0.5f) * 0.03f * ultraSpike(sp0) else sp0
    val tau = 2f * PI.toFloat()
    val frame = (sp * 480f).toInt() / 3
    val col = when (style) {
        1 -> Color(0xFFFF7614); 2 -> Color(0xFF5BA5FF); 3 -> Color(0xFF89E2FF)
        4 -> Color(0xFFA886FF); 5 -> Color(0xFFAF7FFF); else -> Color(0xFFFFC914)
    }
    fun arc(r: Float, start: Float, sweep: Float, color: Color, width: Float) {
        drawArc(color = color, startAngle = start, sweepAngle = sweep, useCenter = false,
            topLeft = Offset(c.x - r, c.y - r), size = Size(r * 2f, r * 2f), style = Stroke(width = width, cap = StrokeCap.Round))
    }
    val rr = base + 8f * d
    drawCircle(brush = Brush.radialGradient(0.6f to Color.Transparent, 0.82f to col.copy(alpha = 0.18f + 0.22f * pw), 1f to Color.Transparent,
        center = c, radius = rr), radius = rr, center = c)
    when (style) {
        1 -> { // Ember: flame tongues and orbiting sparks
            for (i in 0 until 20) {
                val a = i / 20f * tau
                val r1 = base + 3f * d
                val r2 = r1 + (5f + 8f * abs(sin(sp * tau * 3f + i * 1.7f))) * d * (0.7f + 0.5f * pw)
                drawLine(lerp(Color(0xFFFFCC14), Color(0xFFFF3B14), (i % 3) / 2f).copy(alpha = 0.85f),
                    Offset(c.x + cos(a) * r1, c.y + sin(a) * r1), Offset(c.x + cos(a) * r2, c.y + sin(a) * r2),
                    strokeWidth = 2.6f * d, cap = StrokeCap.Round)
            }
            for (i in 0 until 5) {
                val a = (i / 5f + sp * (1 + i % 2)) * tau
                val r = base + 10f * d
                drawCircle(col.copy(alpha = 0.9f), 2.2f * d, Offset(c.x + cos(a) * r, c.y + sin(a) * r))
            }
        }
        2 -> { // Storm: crackling arcs and a spinning dashed ring
            for (i in 0 until 4) {
                val a0 = rnd(i, frame) * tau
                val path = Path()
                for (k in 0..7) {
                    val a = a0 + k * 0.09f
                    val r = base + 3f * d + (rnd(i * 9 + k, frame) - 0.5f) * 12f * d
                    val px = c.x + cos(a) * r
                    val py = c.y + sin(a) * r
                    if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                drawPath(path, col.copy(alpha = 0.35f), style = Stroke(width = 5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(width = 1.5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            for (i in 0 until 12) arc(base + 7f * d, i * 30f - sp * 360f, 10f, col.copy(alpha = 0.45f), 2f * d)
        }
        3 -> { // Frost: ice crystals
            for (i in 0 until 12) {
                val a = (i + sp) / 12f * tau
                val len = (if (i % 2 == 0) 14f else 8f) * d * (0.8f + 0.4f * pw)
                val r1 = base + 3f * d
                val perp = a + PI.toFloat() / 2f
                val bx = c.x + cos(a) * r1
                val by = c.y + sin(a) * r1
                val path = Path()
                path.moveTo(c.x + cos(a) * (r1 + len), c.y + sin(a) * (r1 + len))
                path.lineTo(bx + cos(perp) * 3f * d, by + sin(perp) * 3f * d)
                path.lineTo(bx - cos(perp) * 3f * d, by - sin(perp) * 3f * d)
                path.close()
                drawPath(path, Color(0xFFA7ECFF).copy(alpha = 0.85f))
            }
            for (i in 0 until 6) arc(base + 5f * d, i * 60f + sp * 60f - 10f, 20f, Color.White.copy(alpha = 0.6f), 1.5f * d)
        }
        4 -> { // Cosmic: orbiting stars
            val orbits = floatArrayOf(4f, 10f, 16f)
            for (o in 0 until 3) {
                val dir = if (o % 2 == 0) 1f else -1f
                val cnt = 2 + o
                for (i in 0 until cnt) {
                    val a = (i.toFloat() / cnt + dir * sp * (o + 1)) * tau
                    val r = base + orbits[o] * d
                    val x = c.x + cos(a) * r
                    val y = c.y + sin(a) * r
                    val al = 0.5f + 0.5f * sin(sp * tau * 2f + i + o)
                    if (i == 0) sparkle(x, y, 5f * d, col, al, d)
                    else drawCircle(Color.White.copy(alpha = al.coerceIn(0f, 1f)), 1.8f * d, Offset(x, y))
                }
            }
        }
        5 -> { // The Void: lavender rim, counter-rotating arcs, motes falling in
            drawCircle(Color(0xFFAF7FFF).copy(alpha = 0.6f), radius = base + 1f * d, center = c, style = Stroke(width = 2f * d))
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = base + 5f * d, center = c, style = Stroke(width = 5f * d))
            for (i in 0 until 8) arc(base + 8f * d, i * 45f - sp * 360f, 18f, col.copy(alpha = 0.5f), 2f * d)
            for (i in 0 until 6) arc(base + 13f * d, i * 60f + sp * 720f, 12f, col.copy(alpha = 0.35f), 1.6f * d)
            for (i in 0 until 8) {
                val age = (sp * 2f + i / 8f) % 1f
                val a = (i / 8f + age * 0.5f) * tau
                val r = base + 20f * d * (1f - age)
                drawCircle(col.copy(alpha = (sin(PI.toFloat() * age) * 0.9f).coerceIn(0f, 1f)), 2f * d, Offset(c.x + cos(a) * r, c.y + sin(a) * r))
            }
        }
        else -> { // Master of all quests: red and green halves, gold ticks and sparkles
            arc(base + 4f * d, 90f + sp * 360f, 170f, Color(0xFFFF2841).copy(alpha = 0.9f), 3.2f * d)
            arc(base + 4f * d, 270f + sp * 360f, 170f, Color(0xFF3CFF4A).copy(alpha = 0.9f), 3.2f * d)
            for (i in 0 until 24) {
                val a = (i / 24f - sp) * tau
                val r1 = base + 9f * d
                val r2 = r1 + (2f + 2f * sin(sp * tau * 3f + i)) * d
                drawLine(Color(0xFFFFC914).copy(alpha = 0.75f), Offset(c.x + cos(a) * r1, c.y + sin(a) * r1),
                    Offset(c.x + cos(a) * r2, c.y + sin(a) * r2), strokeWidth = 1.6f * d, cap = StrokeCap.Round)
            }
            for (i in 0 until 4) {
                val a = (i / 4f + sp) * tau
                val r = base + 16f * d
                sparkle(c.x + cos(a) * r, c.y + sin(a) * r, 5f * d,
                    if (redGreen) (if (i % 2 == 0) Color(0xFFFF2841) else Color(0xFF3CFF4A)) else if (i % 2 == 0) Color(0xFFFFC914) else Color.White,
                    0.5f + 0.5f * sin(sp * tau * 2f + i), d)
            }
        }
    }
}

// Ultra mode is unstable on purpose. The beat has uneven intervals, and now and then a short spike hits.
// ultraSpike is 0 most of the time and jumps to 1 for a moment. ultraSurge is the overall power, between 0.15 and 1.5.
// Both depend only on the animation phase (they repeat every cycle) and only drive the background and the aura.
fun ultraSpike(ph: Float): Float {
    val slot = (ph * 9f).toInt()
    val inSlot = (ph * 9f) % 1f
    return if (rnd(slot, 300) > 0.62f) (1f - inSlot / 0.3f).coerceAtLeast(0f) else 0f
}

fun ultraSurge(ph: Float): Float {
    val tt = ph * 2f * PI.toFloat()
    return (0.5f + 0.3f * sin(tt * 3f) * sin(tt * 5f + 1.3f) + 0.2f * sin(tt * 8f + 0.4f) + 0.55f * ultraSpike(ph)).coerceIn(0.15f, 1.5f)
}

// Ultra mode, full screen: a sharp crimson edge frame that surges unevenly, jagged arcs that crackle on the edges, and pixel embers.
fun DrawScope.ultraScreen(ph: Float, glows: Boolean, anim: Boolean) {
    val w = size.width
    val h = size.height
    val d = density
    val crimson = Color(0xFFFF1E38)
    val big = maxOf(w, h)
    val surge = ultraSurge(ph)
    val spike = ultraSpike(ph)
    if (glows) {
        val flick = (0.35f + 0.45f * surge).coerceIn(0f, 1f)
        drawRect(brush = Brush.radialGradient(0.46f to Color.Transparent, 1f to crimson.copy(alpha = (0.42f * flick + 0.12f * spike).coerceIn(0f, 1f)),
            center = Offset(w / 2f, h / 2f), radius = big * 0.72f))
        val st = 3.dp.toPx()
        for (k in 0 until 3) {
            drawRect(crimson.copy(alpha = ((0.55f - 0.15f * k) * flick).coerceIn(0f, 1f)), Offset(k * st, k * st),
                Size(w - 2f * k * st, h - 2f * k * st), style = Stroke(width = st))
        }
        if (spike > 0.55f) drawRect(crimson.copy(alpha = 0.10f * spike))
    }
    if (anim) {
        val slot = (ph * 14f).toInt()
        val inSlot = (ph * 14f) % 1f
        if (inSlot < 0.3f) for (side in 0..1) {
            if (rnd(slot, 200 + side) > 0.55f - 0.3f * spike) {
                val ex = if (side == 0) 5f * d else w - 5f * d
                boltPath(ex, h * (0.05f + 0.6f * rnd(slot, 203 + side)), 0.25f * (if (side == 0) 1f else -1f), 1f,
                    h * (0.18f + 0.2f * rnd(slot, 206 + side)), 9, 46f * d, slot * 3 + side, (ph * 90f).toInt(), crimson, 1f - inSlot / 0.3f, d)
            }
        }
        val n = 24 + (spike * 18f).toInt()
        for (i in 0 until n) {
            val age = (ph * (5 + i % 4) + rnd(i, 210)) % 1f
            val x = w * rnd(i, 211) + sin(age * 14f + i) * 10f * d
            val y = h * (1.02f - age * 1.1f)
            val sz = (2f + 3f * rnd(i, 212)) * d * (0.8f + 0.6f * surge)
            val a = (1f - age) * minOf(1f, age * 8f) * (0.55f + 0.45f * surge)
            drawRect(crimson.copy(alpha = a.coerceIn(0f, 1f)), Offset(x, y), Size(sz, sz))
        }
    }
}

// Ultra mode, around the level ring: sharp ticks that surge and snap back, and crackling jagged arcs.
fun DrawScope.ultraRing(c: Offset, base: Float, sp: Float, d: Float, glows: Boolean) {
    val crimson = Color(0xFFFF1E38)
    val tau = 2f * PI.toFloat()
    val spike = ultraSpike(sp)
    val surge = ultraSurge(sp)
    val fr = (sp * 120f).toInt()
    // During a spike the ring jumps by a small random angle on every step, then snaps back when the spike is over.
    val jit = (rnd((sp * 30f).toInt(), 17) - 0.5f) * 0.05f * spike
    if (glows) drawCircle(crimson.copy(alpha = (0.14f + 0.2f * surge).coerceAtMost(0.55f)), radius = base + 1f * d, center = c,
        style = Stroke(width = (2.5f + 2f * spike) * d))
    for (i in 0 until 28) {
        val a = (i / 28f + sp + jit) * tau
        val r1 = base + 2f * d
        val r2 = r1 + (3f + 9f * rnd(i, fr)) * (0.7f + 0.7f * surge) * d
        drawLine(crimson.copy(alpha = 0.9f), Offset(c.x + cos(a) * r1, c.y + sin(a) * r1), Offset(c.x + cos(a) * r2, c.y + sin(a) * r2),
            strokeWidth = 2f * d, cap = StrokeCap.Butt)
    }
    for (k in 0 until 3 + (spike * 3f).toInt()) {
        val a0 = rnd(k, fr) * tau
        val path = Path()
        for (j in 0..8) {
            val a = a0 + j * 0.085f
            val r = base + 5f * d + (rnd(k * 9 + j, fr) - 0.5f) * 14f * d
            val px = c.x + cos(a) * r
            val py = c.y + sin(a) * r
            if (j == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, crimson.copy(alpha = 0.4f), style = Stroke(width = 5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(width = 1.4f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun GlassBackdrop(p: Pal, content: @Composable () -> Unit) {
    val cfg = LocalCfg.current
    val ultra = LocalUltra.current
    val inf = rememberInfiniteTransition(label = "bg")
    val phaseS = if (cfg.bgAnim) rememberSlowPhase(if (ultra) 7000 else 16000)
    else remember { mutableStateOf(0.3f) }
    val driftS = if (cfg.bgAnim) rememberSlowPhase(if (ultra) 4500 else 9000, pingPong = true)
    else remember { mutableStateOf(0.5f) }
    val red = if (ultra) Color(0xFFFF1E38) else Color(0xFFFF1F2E)
    val green = if (ultra) Color(0xFF8A0F20) else Color(0xFF4DFF3A)
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(p.bgTop, p.bg)))) {
        if (cfg.glows) {
            Box(Modifier.size(460.dp).align(Alignment.CenterStart)
                .graphicsLayer { translationX = -170.dp.toPx() + 40.dp.toPx() * driftS.value; translationY = 30.dp.toPx() * driftS.value }
                .background(Brush.radialGradient(listOf(red.copy(alpha = 0.42f), Color.Transparent))))
            Box(Modifier.size(460.dp).align(Alignment.CenterEnd)
                .graphicsLayer { translationX = 170.dp.toPx() - 40.dp.toPx() * driftS.value; translationY = -30.dp.toPx() * driftS.value }
                .background(Brush.radialGradient(listOf(green.copy(alpha = 0.36f), Color.Transparent))))
        }
        if (cfg.streaks) Canvas(Modifier.fillMaxSize().graphicsLayer {}) {
            val phase = phaseS.value
            val w = size.width
            val h = size.height
            for (i in 0 until (if (ultra) 26 else 16)) {
                val y = h * ((i * 0.618f) % 1f)
                val len = w * (0.22f + 0.30f * ((i * 7) % 10) / 10f)
                val x0 = (((i * 0.137f) + phase * (1 + i % 2)) % 1f) * (w + len) - len +
                        (if (ultra) (rnd(i, (phase * 40f).toInt()) - 0.5f) * 30f * ultraSpike(phase) else 0f)
                val mid = ((x0 + len / 2) / w).coerceIn(0f, 1f)
                drawLine(color = lerp(red, green, mid).copy(alpha = if (ultra) (0.26f + 0.24f * ultraSurge(phase)).coerceAtMost(0.62f) else 0.26f),
                    start = Offset(x0, y), end = Offset(x0 + len, y - len * 0.27f),
                    strokeWidth = (1.5f + (i % 4)).dp.toPx(), cap = StrokeCap.Round)
            }
        }
        if (ultra) Canvas(Modifier.fillMaxSize().graphicsLayer {}) { ultraScreen(phaseS.value, cfg.glows, cfg.bgAnim) }
        val level = LocalLevel.current
        val apower = ((level - 1) / 30f).coerceIn(0f, 1f)
        val auraCol = lerp(p.xp, Color(0xFF5BA5FF), apower)
        val auraStyle = LocalAura.current
        val rgStars = LocalMasterStars.current
        if (auraStyle != 0 || level >= 2) AuraScreenLayer(auraStyle, level, phaseS, cfg.glows, cfg.bgAnim, rgStars, ultra)
        if (false && auraStyle == 0 && level >= 2 && cfg.glows) Canvas(Modifier.fillMaxSize().graphicsLayer {}) {
            val pulse = 0.85f + 0.15f * sin(phaseS.value * 2f * PI.toFloat() * 3f)
            drawRect(brush = Brush.radialGradient(0.55f to Color.Transparent, 1f to auraCol.copy(alpha = (0.07f + 0.20f * apower) * pulse),
                center = center, radius = maxOf(size.width, size.height) * 0.72f))
        }
        if (false && auraStyle == 0 && level >= 3 && cfg.bgAnim) Canvas(Modifier.fillMaxSize().graphicsLayer {}) {
            val w = size.width
            val h = size.height
            val d = density
            val ph = phaseS.value
            val n = 6 + (apower * 30).toInt()
            for (i in 0 until n) {
                val age = (ph * (1 + i % 2) + rnd(i, 21)) % 1f
                val x = w * rnd(i, 22) + sin(age * 6.28f + i) * 12f * d
                drawCircle(auraCol.copy(alpha = 0.35f * sin(PI.toFloat() * age)), (1.5f + 2.5f * rnd(i, 23)) * d * (1f + apower), Offset(x, h * (1f - age)))
            }
            if (level >= 15) {
                val slot = (ph * 8f).toInt()
                val inSlot = (ph * 8f) % 1f
                if (inSlot < 0.14f && rnd(slot, 24) > 0.35f) {
                    val left = rnd(slot, 25) > 0.5f
                    val ex = if (left) 6f * d else w - 6f * d
                    val y0 = h * (0.1f + 0.5f * rnd(slot, 26))
                    val path = Path()
                    for (k in 0..8) {
                        val xx = ex + (rnd(slot * 9 + k, (ph * 90f).toInt()) - 0.5f) * 30f * d
                        val yy = y0 + k * h * 0.045f
                        if (k == 0) path.moveTo(xx, yy) else path.lineTo(xx, yy)
                    }
                    val fa = 1f - inSlot / 0.14f
                    drawPath(path, Color(0xFF9CC4FF).copy(alpha = 0.18f * fa), style = Stroke(width = 8f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(path, Color.White.copy(alpha = 0.55f * fa), style = Stroke(width = 1.8f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
        content()
    }
}

@Composable
fun Modifier.popIn(delayMs: Int): Modifier {
    val cfg = LocalCfg.current
    // Remembered while the list scrolls, so a card that scrolls out and back in does not play its entrance again.
    var played by rememberSaveable { mutableStateOf(false) }
    var on by remember { mutableStateOf(played) }
    LaunchedEffect(Unit) {
        if (!played) {
            if (cfg.anim) delay(delayMs.coerceAtMost(420).toLong())
            on = true
            played = true
        }
    }
    val a by animateFloatAsState(if (on) 1f else 0f, if (cfg.anim) spring(0.72f, 260f) else tween(0), label = "pop")
    return this.graphicsLayer {
        alpha = a.coerceIn(0f, 1f)
        translationY = (1f - a) * 40f
        scaleX = 0.96f + 0.04f * a
        scaleY = 0.96f + 0.04f * a
    }
}

// ================= buttons (brutalist keys) =================
// All of them are built on BrutalistButton (ui/components/BrutalistKit.kt): a hard shadow, a 3 dp black border, and the key slides
// into its shadow when pressed. "UI animations" off makes it snap. feel = the small tap vibration.
@Composable
fun DepthButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, face: Color, contentColor: Color,
                glass: Boolean = false, feel: Boolean = true, content: @Composable RowScope.() -> Unit) {
    val tap = rememberTap()
    BrutalistButton(onClick = onClick, modifier = modifier, enabled = enabled,
        face = if (glass) BrutalistPalette.SlateLight else face, contentColor = contentColor,
        pressedContent = if (glass) BrutalistPalette.Yellow else face,
        animate = LocalCfg.current.anim, onTap = { if (feel) tap() }, content = content)
}

// Solid coloured key. Used for the main actions.
@Composable
fun LqButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color, onColor: Color,
             disabledColor: Color = Color(0xFF3A3A48), disabledOn: Color = Color(0xFFF4F4FA), feel: Boolean = true,
             content: @Composable RowScope.() -> Unit) {
    DepthButton(onClick = onClick, modifier = modifier, enabled = enabled,
        face = if (enabled) color else disabledColor, contentColor = if (enabled) onColor else disabledOn,
        glass = false, feel = feel, content = content)
}

// Dark key. Used for the secondary actions.
@Composable
fun LqOutlinedButton(onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, feel: Boolean = true,
                     content: @Composable RowScope.() -> Unit) {
    DepthButton(onClick = onClick, modifier = modifier, enabled = enabled, face = Color.White,
        contentColor = Color(0xFFF4F4FA), glass = true, feel = feel, content = content)
}

// Flat text button that also gives the small tap vibration.
@Composable
fun LqTextButton(onClick: () -> Unit, enabled: Boolean = true, feel: Boolean = true, content: @Composable RowScope.() -> Unit) {
    val tap = rememberTap()
    BrutalistTextButton(onClick = onClick, enabled = enabled, onTap = { if (feel) tap() }, content = content)
}

// Chip: a small key. Selected = yellow face. It also gives the small tap vibration.
@Composable
fun LqChip(selected: Boolean, onClick: () -> Unit, label: @Composable () -> Unit) {
    val tap = rememberTap()
    BrutalistButton(onClick = onClick,
        face = if (selected) BrutalistPalette.Yellow else BrutalistPalette.SlateLight,
        contentColor = if (selected) BrutalistPalette.Ink else BrutalistPalette.Paper,
        pressedContent = BrutalistPalette.Yellow, shadow = 3.dp, borderWidth = 2.dp,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        animate = LocalCfg.current.anim, onTap = tap) {
        ProvideTextStyle(TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold)) { label() }
    }
}

// ================= pixel tier selector =================
// From Uiverse.io by chase2k25 - https://uiverse.io/chase2k25/slimy-chipmunk-97
// MIT License, Copyright (c) chase2k25 (chandu.exe)
//
// A 3-way sliding selector for the Graphics quality (Low / Medium / High), adapted for Jetpack Compose.
// Kept from the CSS: three equal segments, one glider that slides between them, and the bouncy overshoot
// (cubic-bezier(0.37, 1.95, 0.66, 0.56) became a bouncy spring).
// Replaced: the glassmorphism (blur, translucent pill, soft glows) is now a crisp pixel-game look. Solid dark track with
// stepped corners, a 2 dp border, a hard drop shadow with no blur, and a glider with a 2 dp border, a light top-left bevel
// and a dark bottom-right bevel.
// Motion follows the graphics setting: High and Medium use the spring, Low (UI animations off) snaps in a blink.
// selected: 0 = Low, 1 = Medium, 2 = High, -1 = none (the player turned single effects on or off, so no preset matches).
// onOptionSelected(index) is called after the tap vibration, so it is the place to hook in sound effects later.
private val TIER_TRACK = Color(0xFF121216)
private val TIER_TRACK_BORDER = Color(0xFF4A4A5C)
private val TIER_SHADOW = Color(0xFF000000)
private val TIER_TEXT_DARK = Color(0xFF121216)
private val TIER_TEXT_LIGHT = Color(0xFFE5E5E5)
private val TIER_DARK = listOf(Color(0xFF9E9E9E), Color(0xFFF59E0B), Color(0xFF22C55E))    // Low gray, Medium gold, High emerald
private val TIER_LIGHT = listOf(Color(0xFFBDBDBD), Color(0xFFFBBF24), Color(0xFF4ADE80))

// The glider colour while it travels: it blends from one tier colour into the next.
private fun mixTier(pos: Float, cols: List<Color>): Color {
    val p = pos.coerceIn(0f, 2f)
    val i = minOf(p.toInt(), 1)
    return lerp(cols[i], cols[i + 1], p - i)
}

// A rectangle with stair-stepped corners. Each corner loses `steps` steps of `step` pixels, so the edges stay sharp.
private fun DrawScope.pixelBox(color: Color, x: Float, y: Float, w: Float, h: Float, step: Float, steps: Int) {
    for (i in 0..steps) {
        val hi = (steps - i) * step
        val vi = i * step
        if (w - 2f * hi > 0f && h - 2f * vi > 0f) drawRect(color, Offset(x + hi, y + vi), Size(w - 2f * hi, h - 2f * vi))
    }
}

@Composable
fun PixelTierSelector(selected: Int, onOptionSelected: (Int) -> Unit, modifier: Modifier = Modifier, feel: Boolean = true) {
    val cfg = LocalCfg.current
    val tap = rememberTap()
    val labels = listOf(tx("Low"), tx("Medium"), tx("High"))
    // When no preset matches, the glider fades out but stays where it was, so it does not jump around.
    val lastIdx = remember { mutableIntStateOf(if (selected >= 0) selected else 1) }
    LaunchedEffect(selected) { if (selected >= 0) lastIdx.intValue = selected }
    val pos by animateFloatAsState(lastIdx.intValue.toFloat(),
        if (cfg.anim) spring(dampingRatio = 0.5f, stiffness = 380f) else tween(80, easing = LinearEasing), label = "tierPos")
    val gAlpha by animateFloatAsState(if (selected >= 0) 1f else 0f, tween(if (cfg.anim) 160 else 0), label = "tierAlpha")
    val trackH = 44.dp
    val shadow = 4.dp
    Box(modifier.fillMaxWidth().height(trackH + shadow)) {
        Box(Modifier.padding(end = shadow).fillMaxWidth().height(trackH).drawBehind {
            val s = 2.dp.toPx()          // one "pixel"
            val bw = 2.dp.toPx()         // border width
            val off = shadow.toPx()      // drop shadow offset
            val w = size.width
            val h = size.height
            pixelBox(TIER_SHADOW, off, off, w, h, s, 2)
            pixelBox(TIER_TRACK_BORDER, 0f, 0f, w, h, s, 2)
            pixelBox(TIER_TRACK, bw, bw, w - 2f * bw, h - 2f * bw, s, 2)
            val a = gAlpha
            if (a > 0.01f) {
                val seg = (w - 2f * bw) / 3f
                val gm = 2.dp.toPx()                       // gap between the track border and the glider
                val gx = bw + pos * seg + gm
                val gy = bw + gm
                val gw = seg - 2f * gm
                val gh = h - 2f * bw - 2f * gm
                val dark = mixTier(pos, TIER_DARK)
                val light = mixTier(pos, TIER_LIGHT)
                val border = lerp(dark, Color.Black, 0.7f).copy(alpha = a)
                val shade = lerp(dark, Color.Black, 0.3f).copy(alpha = a)
                val hi = lerp(light, Color.White, 0.6f).copy(alpha = a)
                val face = light.copy(alpha = a)
                val gb = 2.dp.toPx()                       // glider border width
                val ix = gx + gb
                val iy = gy + gb
                val iw = gw - 2f * gb
                val ih = gh - 2f * gb
                // The spring can push the glider past the ends, so it is clipped to the inside of the track.
                clipRect(left = bw, top = bw, right = w - bw, bottom = h - bw) {
                    pixelBox(border, gx, gy, gw, gh, s, 1)
                    pixelBox(face, ix, iy, iw, ih, s, 1)
                    drawRect(hi, Offset(ix + s, iy), Size(iw - 2f * s, s))                      // top highlight
                    drawRect(hi, Offset(ix, iy + s), Size(s, ih - 2f * s))                      // left highlight
                    drawRect(shade, Offset(ix + s, iy + ih - s), Size(iw - 2f * s, s))          // bottom shadow
                    drawRect(shade, Offset(ix + iw - s, iy + s), Size(s, ih - 2f * s))          // right shadow
                    drawRect(Color.White.copy(alpha = a), Offset(ix + s, iy + s), Size(s, s))   // shine pixel
                    drawRect(shade, Offset(ix + iw - 2f * s, iy + ih - 2f * s), Size(s, s))     // shade pixel
                }
            }
        }) {
            Row(Modifier.fillMaxSize().padding(2.dp)) {
                labels.forEachIndexed { i, text ->
                    val tc by animateColorAsState(if (selected == i) TIER_TEXT_DARK else TIER_TEXT_LIGHT,
                        tween(if (cfg.anim) 200 else 0), label = "tierText")
                    Box(Modifier.weight(1f).fillMaxHeight()
                        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, role = Role.Button) {
                            if (feel) tap()
                            onOptionSelected(i)
                        }, contentAlignment = Alignment.Center) {
                        Text(text, color = tc, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

// A colour square for the profile accent. The picked one gets a white border.
@Composable
fun ColorSwatch(color: Color, selected: Boolean, onClick: () -> Unit) {
    val tap = rememberTap()
    Box(Modifier.padding(bottom = 3.dp, end = 3.dp).size(34.dp).background(color)
        .border(if (selected) 4.dp else 3.dp, if (selected) BrutalistPalette.Paper else BrutalistPalette.Ink)
        .clickable(role = Role.Button) { tap(); onClick() })
}

@Composable
fun Bullet(p: Pal, t: String) { Text("\u2022 $t", color = p.ink, fontSize = 13.sp) }

@Composable
fun ToggleRow(p: Pal, label: String, hint: String, on: Boolean, onChange: (Boolean) -> Unit) {
    val tap = rememberTap()
    Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, color = p.ink, fontWeight = FontWeight.SemiBold)
            Text(hint, color = p.muted, fontSize = 12.sp)
        }
        val sfxCtx = LocalContext.current
        BedrockSwitch(checked = on, onCheckedChange = { v -> Sfx.play(sfxCtx, if (v) Sfx.CLASP else Sfx.UNCLASP); onChange(v) }, animate = LocalCfg.current.anim, onTap = tap)
    }
}

@Composable
fun HourRow(p: Pal, label: String, hour: Int, onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = p.ink, modifier = Modifier.weight(1f))
        LqTextButton(onClick = { onChange((hour + 23) % 24) }) { Text("\u2212", color = p.xp, fontSize = 20.sp) }
        Text("%02d:00".format(hour), color = p.ink, fontWeight = FontWeight.Bold)
        LqTextButton(onClick = { onChange((hour + 1) % 24) }) { Text("+", color = p.xp, fontSize = 20.sp) }
    }
}

@Composable
fun HistoryRow(p: Pal, title: String, cat: Int, tier: String, proof: String, done: Boolean, xp: Int, pending: Boolean = false) {
    val cfg = LocalCfg.current
    BrutalistCard(Modifier.fillMaxWidth(), stripes = cfg.glows, animate = cfg.anim, shadow = 4.dp, borderWidth = 3.dp, innerPadding = 10.dp) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(if (done) "\u2713" else if (pending) "\u2022" else "\u2717",
                color = if (done) p.cat[2] else if (pending) p.muted else p.cat[0], fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("${catName(cat)} \u00B7 $tier \u00B7 $proof", color = p.cat[cat], fontSize = 12.sp)
            }
            Text(if (done) "+$xp XP" else if (pending) "open" else "missed",
                color = if (done) p.xp else p.muted, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

// ================= streak recovery card =================
// Shown on the Quests tab while a broken streak can still be brought back.
@Composable
fun RecoveryCard(p: Pal, s: State, onRecover: () -> Unit, onUnlock: () -> Unit) {
    val can = canRecover(s)
    val needExtra = !can && canUnlockExtra(s) && s.lostGap <= recLeft(s) + 1
    Card2(p, Modifier.fillMaxWidth(), border = p.cat[0]) {
        Text("\uD83D\uDD25 " + tx("Streak recovery"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Spacer(Modifier.height(4.dp))
        Text(tx("Your {0}-day streak broke. Days missed: {1}.", s.lost, s.lostGap), color = p.ink, fontSize = 14.sp)
        Text(tx("Recoveries left this month: {0} of {1}", recLeft(s), REC_PER_MONTH), color = p.xp, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        if (s.bonus > 0) Text(tx("Extra recovery ready: {0}", s.bonus), color = p.cat[2], fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Text(tx("Each missed day costs one recovery. A broken streak can be brought back for 3 days."), color = p.muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        if (can) LqButton(onClick = onRecover, color = p.xp, onColor = p.bg) { Text(tx("Recover my streak"), fontWeight = FontWeight.ExtraBold) }
        else if (needExtra) {
            Text(tx("You are one short. Unlock an extra recovery with one good reason."), color = p.ink, fontSize = 13.sp)
            Spacer(Modifier.height(6.dp))
            LqOutlinedButton(onClick = onUnlock) { Text(tx("Unlock an extra recovery"), color = p.ink) }
        } else Text(tx("Not enough recoveries left to bring this streak back."), color = p.muted, fontSize = 13.sp)
    }
}

// ================= quest card =================
// Dark RPG card style, adapted for Jetpack Compose from:
// From Uiverse.io by MuhammadHasann - https://uiverse.io/MuhammadHasann/fast-badger-70
// MIT License, Copyright (c) MuhammadHasann (Muhammad Hasan)
//
// How the CSS was translated:
//   .card background          six radial gradients on hsl(240, 15%, 9%): three dark ones on top, purple, lavender and magenta underneath
//   box-shadow inset          a white glow at the bottom edge (and a faint one on the sides)
//   .card__border             a 1 dp ring, grey at the top and light grey at the bottom
//   .card__border::before     the purple beam that turns around the card (8 s per turn). It only shows on the ring and is clipped
//                             to the card, so nothing bleeds over the screen (the CSS used position: fixed, which does that)
//   .check                    the finished quest badge (purple circle with a dark tick)
// Graphics settings: High draws everything and the beam turns. Medium draws the same, but the beam stands still
// ("Animated background" off). Low draws only the dark surface and a plain thin border.
private val CARD_BASE = Color(0xFF14141A)        // hsl(240, 15%, 9%)  --black
private val CARD_WHITE = Color(0xFFFFFFFF)       // --white
private val CARD_PARAGRAPH = Color(0xFFD4D4D4)   // hsl(0, 0%, 83%)    --paragraph
private val CARD_PRIMARY = Color(0xFF8731F6)     // hsl(266, 92%, 58%) --primary
private val CARD_PURPLE = Color(0xFF7626F7)      // hsla(263, 93%, 56%)
private val CARD_LAVENDER = Color(0xFFE9ADFF)    // hsla(284, 100%, 84%)
private val CARD_MAGENTA = Color(0xFFFF24E9)     // hsla(306, 100%, 57%)
private val CARD_BEAM = Color(0xFFB038FA)        // hsl(277, 95%, 60%)
private val CARD_RING_TOP = Color(0xFF666666)    // hsl(0, 0%, 40%)
private val CARD_RING_BOTTOM = Color(0xFFCCCCCC) // the white-to-grey border gradient at the bottom edge

// 1.0 is exactly the CSS. Lower it (for example 0.7) if the coloured corners ever make text harder to read.
private const val CARD_GLOW_ALPHA = 1f

// One radial gradient of the card background. CSS draws "at X% Y%" as an ellipse that reaches the farthest corner,
// with the colour fading to transparent at 85%. Compose has circular gradients only, so the circle is squashed into
// the same ellipse with a transform when it is drawn.
private class CardLayer(val brush: Brush, val cx: Float, val cy: Float, val r: Float, val squash: Float)

private fun cardLayer(color: Color, fx: Float, fy: Float, w: Float, h: Float): CardLayer? {
    val cx = w * fx
    val cy = h * fy
    val r = maxOf(cx, w - cx) * 1.2021f        // farthest corner (x 1.4142) at 85%
    val ry = maxOf(cy, h - cy) * 1.2021f
    if (r < 1f || ry < 1f) return null         // a gradient with radius 0 crashes Android
    return CardLayer(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), center = Offset.Zero, radius = r), cx, cy, r, ry / r)
}

// The surface, glow and border of a quest card, drawn behind the content. Built once per size, so scrolling stays smooth.
private fun Modifier.questCardFx(glows: Boolean, lit: Boolean, beamOn: Boolean, beamColor: Color, beam: () -> Float): Modifier =
    drawWithCache {
        val w = size.width
        val h = size.height
        val corner = 16.dp.toPx()
        val ringW = 1.dp.toPx()
        val ringBrush: Brush = if (glows) Brush.verticalGradient(listOf(CARD_RING_TOP, CARD_RING_BOTTOM)) else SolidColor(Color(0xFF8C8C8C))
        if (w <= 2f * ringW || h <= 2f * ringW) {
            onDrawBehind { }
        } else {
            val fancy = glows && lit
            val a = CARD_GLOW_ALPHA
            // Bottom layer first, exactly the reverse of the order in the CSS.
            val layers = if (fancy) listOfNotNull(
                cardLayer(CARD_MAGENTA.copy(alpha = a), 1.00f, 0.99f, w, h),
                cardLayer(CARD_LAVENDER.copy(alpha = a), 0.41f, 0.94f, w, h),
                cardLayer(CARD_PURPLE.copy(alpha = a), 0.00f, 0.64f, w, h),
                cardLayer(CARD_BASE, 0.14f, 0.26f, w, h),
                cardLayer(CARD_BASE, 0.49f, 0.30f, w, h),
                cardLayer(CARD_BASE, 0.88f, 0.40f, w, h)) else emptyList()
            // box-shadow: 0 -16px 24px rgba(255, 255, 255, 0.25) inset, as a glow rising from the bottom edge
            val glowH = minOf(40.dp.toPx(), h)
            val bottomGlow = Brush.verticalGradient(0f to Color.White.copy(alpha = 0f), 0.3f to Color.White.copy(alpha = 0.04f),
                0.6f to Color.White.copy(alpha = 0.125f), 0.8f to Color.White.copy(alpha = 0.19f), 1f to Color.White.copy(alpha = 0.23f),
                startY = h - glowH, endY = h)
            val sideW = 24.dp.toPx()
            val leftGlow = Brush.horizontalGradient(0f to Color.White.copy(alpha = 0.12f), 1f to Color.White.copy(alpha = 0f), startX = 0f, endX = sideW)
            val rightGlow = Brush.horizontalGradient(0f to Color.White.copy(alpha = 0f), 1f to Color.White.copy(alpha = 0.12f), startX = w - sideW, endX = w)
            val thick = 160.dp.toPx()                // height: 10rem
            val beamBrush = Brush.verticalGradient(0f to beamColor.copy(alpha = 0f), 0.4f to beamColor, 0.6f to beamColor,
                1f to beamColor.copy(alpha = 0f), startY = 0f, endY = thick)
            // The ring: the outer rounded rectangle minus the one 1 dp smaller. The beam is clipped to it.
            val ringPath = Path().apply {
                fillType = PathFillType.EvenOdd
                addRoundRect(RoundRect(0f, 0f, w, h, CornerRadius(corner)))
                addRoundRect(RoundRect(ringW, ringW, w - ringW, h - ringW, CornerRadius(corner - ringW)))
            }
            onDrawBehind {
                for (l in layers) withTransform({ translate(l.cx, l.cy); scale(1f, l.squash, Offset.Zero) }) {
                    drawCircle(l.brush, radius = l.r, center = Offset.Zero)
                }
                if (fancy) {
                    drawRect(bottomGlow, topLeft = Offset(0f, h - glowH), size = Size(w, glowH))
                    drawRect(leftGlow, size = Size(sideW, h))
                    drawRect(rightGlow, topLeft = Offset(w - sideW, 0f), size = Size(sideW, h))
                }
                drawRoundRect(ringBrush, topLeft = Offset(ringW / 2f, ringW / 2f), size = Size(w - ringW, h - ringW),
                    cornerRadius = CornerRadius(corner - ringW / 2f), style = Stroke(width = ringW))
                if (beamOn && lit) clipPath(ringPath) {
                    rotate(beam(), Offset(w / 2f, h / 2f)) {
                        translate(w / 2f, h / 2f - thick / 2f) { drawRect(beamBrush, size = Size(w, thick)) }
                    }
                }
            }
        }
    }

// One angle for the beam of every quest card, 360 degrees in 8 seconds like the CSS. It only moves when
// "Animated background" is on. The value is only read while drawing, so the screen is not recomposed for it.
@Composable
fun rememberBeamAngle(enabled: Boolean): androidx.compose.runtime.State<Float> {
    if (!enabled) return remember { mutableStateOf(0f) }
    val inf = rememberInfiniteTransition(label = "beam")
    return inf.animateFloat(0f, 360f, infiniteRepeatable(tween(8000, easing = LinearEasing)), label = "beamAngle")
}

@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    val sh = RoundedCornerShape(50)
    Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
        modifier = modifier.clip(sh).background(color.copy(alpha = 0.14f)).border(1.dp, color.copy(alpha = 0.38f), sh)
            .padding(horizontal = 8.dp, vertical = 2.dp))
}

// One quest, with the card style above. The layout inside is the same as before: badge, title, pills, proof line, button.
// While a timer runs the beam turns gold. A finished quest has no glow and no beam, and its badge becomes the purple check circle.
// flash() is the gold pulse on completion.
@Composable
fun QuestCard(p: Pal, q: Quest, idx: Int, running: Boolean, label: String, flash: () -> Float, glows: Boolean,
              beamOn: Boolean, beam: () -> Float, onProve: () -> Unit, onRemove: () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    val lit = !q.done
    val accent = p.cat[q.cat]
    val tierTxt = if (q.id.startsWith("test")) "TEST" else if (q.custom) tx("Personal") else tierName(q.tier)
    Box(Modifier.popIn(idx * 45)
        .fillMaxWidth()
        .then(if (q.done) Modifier.alpha(0.62f) else Modifier)
        .graphicsLayer { val f = flash(); scaleX = 1f + 0.03f * f; scaleY = 1f + 0.03f * f }
        .clip(shape)
        .background(CARD_BASE)
        .questCardFx(glows, lit, beamOn, if (running) p.xp else CARD_BEAM, beam)
        .drawBehind {
            val f = flash()
            if (f > 0f) drawRect(Color(0xFFFFD34D).copy(alpha = 0.35f * f))
        }) {
        Row(Modifier.padding(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(42.dp).clip(CircleShape)
                .background(if (q.done) SolidColor(CARD_PRIMARY)
                else Brush.radialGradient(listOf(accent.copy(alpha = 0.42f), accent.copy(alpha = 0.05f))))
                .border(1.dp, if (q.done) CARD_PRIMARY else accent.copy(alpha = 0.6f), CircleShape), contentAlignment = Alignment.Center) {
                if (q.done) Text("\u2713", color = CARD_BASE, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                else Text(catIcon(q.cat), fontSize = 18.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(qt(q.title, q.custom), color = CARD_WHITE, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Pill(catName(q.cat) + " \u00B7 " + tierTxt, accent, Modifier.weight(1f, fill = false))
                    Pill("${q.xp} XP", p.xp)
                }
                Spacer(Modifier.height(4.dp))
                Text(proofLabel(q), color = CARD_PARAGRAPH, fontSize = 12.sp)
            }
            Spacer(Modifier.width(8.dp))
            LqButton(onClick = onProve, enabled = !q.done, color = accent, onColor = p.onCat, disabledColor = p.line, disabledOn = p.ink) {
                Text(label, fontWeight = FontWeight.ExtraBold)
            }
            if (q.custom) LqTextButton(onClick = onRemove) { Text("\u00D7", color = CARD_PARAGRAPH, fontSize = 20.sp) }
        }
    }
}

private val HEART = listOf(
    ".##.##.",
    "#######",
    "#######",
    ".#####.",
    "..###..",
    "...#...")

fun DrawScope.pixelHearts(t: Float) {
    val d = density
    val w = size.width
    val h = size.height
    val red = Color(0xFFFF3B4E)
    val green = Color(0xFF4DFF3A)
    for (i in 0 until 12) {
        val start = 0.4f + i * 0.1f
        val age = (t - start) / 2.2f
        if (age <= 0f || age >= 1f) continue
        val cell = (3f + (i % 3)) * d
        val x0 = w * (0.1f + 0.8f * rnd(i, 31)) + sin(age * 6f + i) * 14f * d
        val y0 = h * 0.85f - age * h * 0.55f
        val col = if (i % 2 == 0) red else green
        val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.9f
        val sx = (x0 / (4f * d)).roundToInt() * 4f * d
        val sy = (y0 / (4f * d)).roundToInt() * 4f * d
        for (r in HEART.indices) for (c in 0 until 7) {
            if (HEART[r][c] == '#') drawRect(col.copy(alpha = a), Offset(sx + c * cell, sy + r * cell), Size(cell, cell))
        }
        drawRect(Color.White.copy(alpha = a * 0.6f), Offset(sx + cell, sy + cell), Size(cell, cell))
    }
}

// The intro: logo zoom, pixel burst, light sweep, rising pixel embers, pixel hearts, letter-by-letter title.
// Tap anywhere to skip. With tx("UI animations") off it shows the short, simple version instead.
// Overshoots past 1 and settles back: used for the logo zoom and the letter pops.
fun backOut(x: Float): Float {
    val c1 = 1.70158f
    val c3 = c1 + 1f
    val y = x - 1f
    return 1f + c3 * y * y * y + c1 * y * y
}

// The opening animation. Timeline in seconds:
//   0.1 to 0.9   logo zooms in with an overshoot
//   0.85         pixel burst and shockwave
//   0.4 onward   pixel hearts and embers drift up
//   1.1 to 1.8   light sweep across the logo
//   1.5 to 2.4   "Life Quest" appears letter by letter
//   2.7 to 3.2   "made by DayX" fades in
// Tap anywhere to skip. It can be turned off in Settings.
@Composable
fun Splash(p: Pal, onDone: () -> Unit) {
    val cfg = LocalCfg.current
    val quality = if (cfg.bgAnim) 1f else 0.5f
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            val nowN = withFrameNanos { it }
            t = (nowN - start) / 1_000_000_000f
            if (t > 3.9f) { onDone(); break }
        }
    }
    val red = Color(0xFFFF2A3A)
    val green = Color(0xFF4DFF3A)
    val gold = Color(0xFFFFD34D)
    val title = "Life Quest"
    GlassBackdrop(p) {
        Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { onDone() }) {
            Canvas(Modifier.fillMaxSize()) {
                val d = density
                val w = size.width
                val h = size.height
                val c = Offset(w / 2f, h / 2f - 70.dp.toPx())
                val cell = 4f * d
                fun snap(v: Float) = (v / cell).roundToInt() * cell

                // red and green glow behind the logo
                val g = seg(t, 0.1f, 0.9f)
                val pulse = 0.8f + 0.2f * sin(t * 4f)
                drawCircle(brush = Brush.radialGradient(listOf(red.copy(alpha = 0.50f * g * pulse), Color.Transparent),
                    center = c + Offset(-70f * d, 0f), radius = 190f * d), radius = 190f * d, center = c + Offset(-70f * d, 0f))
                drawCircle(brush = Brush.radialGradient(listOf(green.copy(alpha = 0.42f * g * pulse), Color.Transparent),
                    center = c + Offset(70f * d, 0f), radius = 190f * d), radius = 190f * d, center = c + Offset(70f * d, 0f))

                // pixel embers rising from the bottom
                val embers = (26 * quality).toInt()
                for (i in 0 until embers) {
                    val life = 2.2f + 1.6f * rnd(i, 41)
                    val age = ((t + rnd(i, 42) * life) / life) % 1f
                    val x = w * rnd(i, 44) + sin(t * 1.5f + i) * 10f * d
                    val y = h * 1.02f - age * h * (0.55f + 0.4f * rnd(i, 45))
                    val sz = (2f + 2f * rnd(i, 46)).roundToInt() * d
                    val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.8f * seg(t, 0.2f, 0.8f)
                    drawRect((if (i % 2 == 0) red else green).copy(alpha = a), Offset(snap(x), snap(y)), Size(sz, sz))
                }

                // pixel hearts
                pixelHearts(t)

                // pixel burst and shockwave when the logo lands
                if (t > 0.85f) {
                    val bt = t - 0.85f
                    val n = (40 * quality).toInt()
                    for (i in 0 until n) {
                        val ang = i.toFloat() / n * 2f * PI.toFloat() + rnd(i, 51) * 0.4f
                        val speed = (140f + 260f * rnd(i, 52)) * d
                        val dist = speed * (1f - exp(-3.2f * bt)) / 3.2f
                        val a = (1f - bt / 1.1f).coerceIn(0f, 1f)
                        val sz = (3f + 3f * rnd(i, 53)) * d
                        val col = when (i % 4) { 0 -> red; 1 -> green; 2 -> gold; else -> Color.White }
                        drawRect(col.copy(alpha = a), Offset(snap(c.x + cos(ang) * dist - sz / 2f), snap(c.y + sin(ang) * dist - sz / 2f)), Size(sz, sz))
                    }
                    val ring = seg(bt, 0f, 0.6f)
                    if (ring in 0.001f..0.999f) drawCircle(Color.White.copy(alpha = (1f - ring) * 0.7f), radius = ring * 320f * d, center = c,
                        style = Stroke(width = (1f - ring) * 6f * d + 1f * d))
                }
            }

            Image(painterResource(R.drawable.lq_logo), contentDescription = "Life Quest logo",
                modifier = Modifier.align(Alignment.Center).offset(y = (-70).dp).size(190.dp)
                    .graphicsLayer {
                        alpha = seg(t, 0.1f, 0.5f)
                        val sc = 0.25f + 0.75f * backOut(seg(t, 0.1f, 0.9f))
                        scaleX = sc; scaleY = sc
                    }
                    .clip(RoundedCornerShape(44.dp))
                    .drawWithContent {
                        drawContent()
                        // light sweep across the logo
                        val sp = seg(t, 1.1f, 1.8f)
                        if (sp > 0f && sp < 1f) {
                            val x = -size.width * 0.5f + sp * size.width * 2f
                            drawRect(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(alpha = 0.6f), Color.Transparent),
                                start = Offset(x, 0f), end = Offset(x + size.width * 0.5f, size.height * 0.5f)))
                        }
                    })

            Row(Modifier.align(Alignment.Center).offset(y = 95.dp), horizontalArrangement = Arrangement.Center) {
                title.forEachIndexed { i, ch ->
                    Text(ch.toString(), fontSize = 36.sp, fontWeight = FontWeight.ExtraBold, color = Color.White,
                        modifier = Modifier.graphicsLayer {
                            val a = seg(t, 1.5f + i * 0.07f, 1.5f + i * 0.07f + 0.22f)
                            alpha = a
                            translationY = (1f - a) * 18f * density
                            val sc = 0.6f + 0.4f * backOut(a)
                            scaleX = sc; scaleY = sc
                        })
                }
            }
            Text(tx("made by DayX"), fontSize = 15.sp, color = p.muted,
                modifier = Modifier.align(Alignment.Center).offset(y = 140.dp).graphicsLayer { alpha = seg(t, 2.7f, 3.2f) })
        }
    }
}

// Every card in the app. A colored border becomes a striped accent band at the top. "Background glows" off (Low) makes it flat.
@Composable
fun Card2(p: Pal, modifier: Modifier = Modifier, border: Color = p.line, content: @Composable ColumnScope.() -> Unit) {
    val cfg = LocalCfg.current
    BrutalistCard(modifier, accent = if (border != p.line) border else null, stripes = cfg.glows, animate = cfg.anim, content = content)
}

// Stepped pixel progress bar (XP, categories, consistency, timing, proof rates). track is kept for the old calls and not used.
@Composable
fun Bar(frac: Float, c: Color, track: Color, h: Int) {
    BrutalistBar(frac, c, height = h.dp.coerceAtLeast(10.dp), animate = LocalCfg.current.anim)
}

// Colours of the XP ring for every aura style, from the start of the ring to its tip.
fun ringPalette(style: Int, p: Pal, power: Float): List<Color> = when (style) {
    1 -> listOf(Color(0xFFB3140F), Color(0xFFFF4A14), Color(0xFFFF9B14), Color(0xFFFFE066))   // Ember: embers to flame
    2 -> listOf(Color(0xFF304CFF), Color(0xFF3F86FF), Color(0xFF7BC4FF), Color(0xFFFFFFFF))   // Storm: electric blue to white
    3 -> listOf(Color(0xFF3DA8FF), Color(0xFF89E2FF), Color(0xFFC9F5FF), Color(0xFFFFFFFF))   // Frost: ice
    4 -> listOf(Color(0xFF673DFF), Color(0xFFA34CFF), Color(0xFFFF5BD6), Color(0xFF14D4FF))   // Cosmic: nebula
    5 -> listOf(Color(0xFF531FB8), Color(0xFF935BFF), Color(0xFFAF7FFF), Color(0xFFE6D0FF))   // The Void: deep violet to lavender
    6 -> listOf(Color(0xFFFF2841), Color(0xFFFF9314), Color(0xFFFFC914), Color(0xFF3CFF4A))   // Master: the logo's red and green
    else -> listOf(Color(0xFFE0A100), p.xp, lerp(p.xp, Color(0xFF5BA5FF), power))              // Classic: gold turning to blue
}

fun palAt(c: List<Color>, t: Float): Color {
    val x = t.coerceIn(0f, 1f) * (c.size - 1)
    val i = minOf(x.toInt(), c.size - 2)
    return lerp(c[i], c[i + 1], x - i)
}

// The colours the player picked for their profile replace the aura colours on the ring, the XP bar and the badge.
fun activePalette(style: Int, p: Pal, power: Float, look: ProfileLook, ultra: Boolean = false): List<Color> =
    look.accent?.let { listOf(lerp(it, Color.Black, 0.35f), it, lerp(it, Color.White, 0.4f)) }
        ?: if (ultra) listOf(Color(0xFF7A0F1C), Color(0xFFFF1E38), Color(0xFFFF6A5A)) else ringPalette(style, p, power)

// The level badge: a framed ring of 36 pixel blocks that fills with the colours of the active aura, a dark inner disc with the level
// number, and the aura around it. The aura has its own slot (24 dp on every side), is drawn 10% bigger than before and is clipped
// to that slot, so it never touches the card edge or the text.
@Composable
fun LevelRing(p: Pal, lvl: Int, frac: Float, dia: Dp, slot: Dp = 24.dp, showAura: Boolean = true) {
    val cfg = LocalCfg.current
    val ultra = LocalUltra.current
    val a by animateFloatAsState(frac.coerceIn(0f, 1f), tween(if (cfg.anim) 700 else 0), label = "ring")
    val inf = rememberInfiniteTransition(label = "glow")
    val gaS = if (cfg.anim) rememberSlowPhase(1600, pingPong = true, from = 0.15f, to = 0.42f)
    else remember { mutableStateOf(0.28f) }
    val auraScale = 1.1f
    Box(Modifier.size(dia + slot * 2), contentAlignment = Alignment.Center) {
        val auraLvl = LocalLevel.current
        val apw = ((auraLvl - 1) / 30f).coerceIn(0f, 1f)
        val spin = if (cfg.anim) rememberSlowPhase(if (ultra) 4200 else 8000)
        else remember { mutableStateOf(0f) }
        val auraStyle = LocalAura.current
        val rgStars = LocalMasterStars.current
        val look = LocalLook.current
        val pal = activePalette(auraStyle, p, apw, look, ultra)
        if (!showAura) { } else if (auraStyle != 0 || auraLvl >= 2) Canvas(Modifier.requiredSize(dia + slot * 2).clipToBounds()) {
            auraRingV2(auraStyle, auraLvl, center, dia.toPx() / 2f + 2f * density, spin.value, density * auraScale, rgStars, ultra)
        } else if (auraLvl >= 2) Canvas(Modifier.requiredSize(dia + slot * 2).clipToBounds()) {
            val c = center
            val d = density * auraScale
            val base = dia.toPx() / 2f + 2f * density
            val col = lerp(p.xp, Color(0xFF5BA5FF), apw)
            val sp = spin.value
            val rr = base + 8f * d
            drawCircle(brush = Brush.radialGradient(0.6f to Color.Transparent, 0.82f to col.copy(alpha = 0.22f + 0.25f * apw), 1f to Color.Transparent,
                center = c, radius = rr), radius = rr, center = c)
            val sparks = if (auraLvl < 3) 0 else 1 + (apw * 8).toInt()
            for (i in 0 until sparks) {
                val a = (i.toFloat() / sparks + sp * (1 + i % 2)) * 2f * PI.toFloat()
                val r = base + (i % 3) * 2f * d
                for (k in 0..3) {
                    val aa = a - k * 0.12f
                    drawCircle(col.copy(alpha = (1f - k / 4f) * 0.9f), (3.0f - k * 0.55f) * d, Offset(c.x + cos(aa) * r, c.y + sin(aa) * r))
                }
            }
            if (auraLvl >= 10) for (i in 0 until 12) {
                val rd = base + 7f * d
                drawArc(color = col.copy(alpha = 0.5f), startAngle = i * 30f - sp * 360f, sweepAngle = 14f, useCenter = false,
                    topLeft = Offset(c.x - rd, c.y - rd), size = Size(rd * 2f, rd * 2f), style = Stroke(width = 2f * d, cap = StrokeCap.Round))
            }
            if (auraLvl >= 20) for (i in 0 until 24) {
                val a = (i / 24f - sp) * 2f * PI.toFloat()
                val r1 = base + 2f * d
                val r2 = r1 + (2f + 2f * sin(sp * 2f * PI.toFloat() * 3f + i)) * d
                drawLine(col.copy(alpha = 0.7f), Offset(c.x + cos(a) * r1, c.y + sin(a) * r1), Offset(c.x + cos(a) * r2, c.y + sin(a) * r2),
                    strokeWidth = 1.6f * d, cap = StrokeCap.Round)
            }
            if (auraLvl >= 30) for (i in 0 until 16) {
                val a = i / 16f * 2f * PI.toFloat()
                val r1 = base + 5f * d
                val r2 = r1 + (4f + 4f * sin(sp * 2f * PI.toFloat() * 4f + i * 1.9f)) * d
                drawLine(Color(0xFFFF9A3C).copy(alpha = 0.8f), Offset(c.x + cos(a) * r1, c.y + sin(a) * r1), Offset(c.x + cos(a) * r2, c.y + sin(a) * r2),
                    strokeWidth = 2.4f * d, cap = StrokeCap.Round)
            }
        }
        if (showAura && ultra) Canvas(Modifier.requiredSize(dia + slot * 2).clipToBounds()) {
            ultraRing(center, dia.toPx() / 2f + 2f * density, spin.value, density * auraScale, cfg.glows)
        }
        // The framed ring of pixel blocks. The blocks light up in the colours of the aura.
        Canvas(Modifier.size(dia)) {
            val frame = minOf(12.dp.toPx(), size.minDimension * 0.16f)
            val band = frame / 2f
            val rc = size.minDimension / 2f - frame / 2f
            val c = center
            val tl = Offset(c.x - rc, c.y - rc)
            val sz = Size(rc * 2f, rc * 2f)
            val n = 36
            val step = 360f / n
            val gapDeg = 2.5f
            val litF = a * n
            val lit = if (a <= 0.001f) 0 else kotlin.math.ceil(litF).toInt().coerceIn(1, n)
            val sp = spin.value
            // soft halo behind the lit part
            if (lit > 0) drawArc(palAt(pal, 0.6f).copy(alpha = gaS.value), startAngle = -90f, sweepAngle = 360f * a, useCenter = false,
                topLeft = tl, size = sz, style = Stroke(width = frame + 6.dp.toPx()))
            drawCircle(BrutalistPalette.Ink, radius = rc, center = c, style = Stroke(width = frame))
            drawCircle(BrutalistPalette.SlateDark, radius = rc - frame / 2f, center = c)
            for (i in 0 until n) {
                val start = -90f + i * step + gapDeg / 2f
                if (i < lit) {
                    var col = palAt(pal, (i + 0.5f) / n)
                    if (cfg.anim) {
                        if (auraStyle == 1) col = lerp(col, Color(0xFFFFE066), 0.28f * (0.5f + 0.5f * sin((sp * 8f + i * 0.9f) * 2f * PI.toFloat())))   // flickering fire
                        else if (auraStyle == 2 && rnd(i, (sp * 40f).toInt()) > 0.94f) col = Color.White                                                   // lightning flash
                        else {
                            val dist = (((i - sp * n * 2f) % n) + n) % n                                                                                   // a shine that runs round
                            if (dist < 1.5f) col = lerp(col, Color.White, 0.5f * (1f - dist / 1.5f))
                        }
                    }
                    val part = if (i == lit - 1 && a < 1f) (litF - (lit - 1)).coerceIn(0f, 1f) else 1f
                    drawArc(col.copy(alpha = 0.35f + 0.65f * part), startAngle = start, sweepAngle = step - gapDeg, useCenter = false,
                        topLeft = tl, size = sz, style = Stroke(width = band))
                } else {
                    drawArc(Color(0xFF2A323B), startAngle = start, sweepAngle = step - gapDeg, useCenter = false,
                        topLeft = tl, size = sz, style = Stroke(width = band))
                }
            }
            // a bright pixel at the tip of the progress
            if (lit > 0 && a < 1f) {
                val ang = (-90f + 360f * a) * PI.toFloat() / 180f
                val s = 4.dp.toPx()
                drawRect(Color.White.copy(alpha = 0.55f + 0.45f * gaS.value), Offset(c.x + cos(ang) * rc - s / 2f, c.y + sin(ang) * rc - s / 2f), Size(s, s))
            }
        }
        // The number sits inside the inner disc (ring size minus the 12 dp frame on both sides).
        val innerDp = dia.value - 2f * minOf(12f, dia.value * 0.16f)
        val numSp = (innerDp * 0.5f).sp
        val lvSp = (innerDp * 0.2f).sp
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (innerDp >= 44f) Text("LV", fontSize = lvSp, lineHeight = lvSp, color = p.muted, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            Text("$lvl", fontSize = numSp, lineHeight = numSp, fontWeight = FontWeight.ExtraBold, color = palAt(pal, 0.7f), maxLines = 1, softWrap = false)
        }
    }
}

@Composable
fun Avatar(p: Pal, bmp: Bitmap?, name: String, level: Int, size: Dp, onClick: () -> Unit) {
    val power = ((level - 1) / 30f).coerceIn(0f, 1f)
    val look = LocalLook.current
    val ring = look.accent ?: lerp(p.xp, Color(0xFF5BA5FF), power)
    val shape: Shape = if (look.square) RectangleShape else CircleShape
    val tap = rememberTap()
    Box(Modifier.size(size).clip(shape).border(2.dp, ring, shape)
        .background(Brush.linearGradient(listOf(p.cat[0], p.cat[1]))).clickable(onClick = { tap(); onClick() }), contentAlignment = Alignment.Center) {
        if (bmp != null) Image(bmp.asImageBitmap(), contentDescription = "Profile photo", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else Text(name.take(1).uppercase(), color = p.bg, fontWeight = FontWeight.ExtraBold, fontSize = (size.value * 0.45f).sp)
    }
}

// The box at the top. Wide = the big badge with the aura. Compact = a slim bar with the level, XP and streak.
// The wide box shrinks into the compact bar with a bounce when you scroll down, and grows back when you scroll up.
@Composable
fun Hud(p: Pal, s: State, lvl: Int, lo: Int, hi: Int, streak: Int, avatar: Bitmap?, compact: Boolean, onExpand: (() -> Unit)?,
        onAvatar: () -> Unit) {
    val cfg = LocalCfg.current
    val tap = rememberTap()
    val h = LocalTime.now().hour
    val maxed = lvl >= MAX_LEVEL
    val shownXp by animateIntAsState(s.xp - lo, tween(if (cfg.anim) 700 else 0), label = "xp")
    val greet = when { h < 5 -> tx("Up late"); h < 12 -> tx("Good morning"); h < 18 -> tx("Good afternoon"); else -> tx("Good evening") }
    val frac = if (maxed) 1f else (s.xp - lo).toFloat() / (hi - lo)
    val pal = activePalette(LocalAura.current, p, ((LocalLevel.current - 1) / 30f).coerceIn(0f, 1f), LocalLook.current, LocalUltra.current)
    val spec: AnimationSpec<Dp> = if (cfg.anim) spring(dampingRatio = 0.55f, stiffness = 380f) else snap()
    val bandH by animateDpAsState(if (compact) 6.dp else 12.dp, spec, label = "hudBand")
    val padH by animateDpAsState(if (compact) 8.dp else 10.dp, spec, label = "hudPad")
    // The header band and the XP bar take the colours of the active aura.
    BrutalistCard(Modifier.fillMaxWidth(), accent = palAt(pal, 0.6f), stripes = cfg.glows && !compact, animate = cfg.anim,
        accentHeight = bandH.coerceAtLeast(0.dp), innerPadding = padH.coerceAtLeast(0.dp), onClick = onExpand, onTap = tap) {
        AnimatedContent(targetState = compact, label = "hudMode", transitionSpec = {
            if (!cfg.anim) (EnterTransition.None togetherWith ExitTransition.None) using SizeTransform(clip = false) { _, _ -> snap() }
            else (fadeIn(tween(220, delayMillis = 70)) + scaleIn(initialScale = 0.9f) togetherWith fadeOut(tween(90))) using
                    SizeTransform(clip = false) { _, _ -> spring(dampingRatio = 0.5f, stiffness = 320f) }
        }) { isCompact ->
            if (isCompact) HudCompact(p, s, lvl, hi - lo, shownXp, frac, maxed, pal, streak)
            else HudWide(p, s, lvl, hi - lo, shownXp, frac, maxed, greet, pal, streak, avatar, onAvatar)
        }
    }
}

@Composable
private fun HudWide(p: Pal, s: State, lvl: Int, span: Int, shownXp: Int, frac: Float, maxed: Boolean, greet: String, pal: List<Color>,
                    streak: Int, avatar: Bitmap?, onAvatar: () -> Unit) {
    val cfg = LocalCfg.current
    val look = LocalLook.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LevelRing(p, lvl, frac, 72.dp)
        Column(Modifier.weight(1f).padding(start = 2.dp)) {
            Text(greet.uppercase(), color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Avatar(p, avatar, s.name, lvl, 30.dp, onAvatar)
                Spacer(Modifier.width(8.dp))
                Text(s.name, color = p.ink, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
            }
            if (look.tagline.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(look.tagline, color = p.muted, fontSize = 11.sp, fontStyle = FontStyle.Italic)
            }
            Spacer(Modifier.height(8.dp))
            Text(TITLES[minOf(lvl - 1, TITLES.size - 1)].uppercase(), color = BrutalistPalette.Ink, fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                modifier = Modifier.background(palAt(pal, 0.6f)).border(2.dp, BrutalistPalette.Ink).padding(horizontal = 6.dp, vertical = 2.dp))
            if (LocalUltra.current) {
                Spacer(Modifier.height(6.dp))
                Text(tx("ULTRA ACTIVE"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp,
                    modifier = Modifier.background(UltraRed).border(2.dp, BrutalistPalette.Ink).padding(horizontal = 5.dp, vertical = 1.dp))
            }
            Spacer(Modifier.height(10.dp))
            Text(if (maxed) tx("MAX LEVEL \u00B7 {0} XP", s.xp) else "$shownXp / $span XP",
                color = p.xp, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            BrutalistBar(frac, palAt(pal, 0.65f), height = 14.dp, animate = cfg.anim)
            if (streak > 0) {
                Spacer(Modifier.height(6.dp))
                Text("\uD83D\uDD25 " + tx("{0}-day streak", streak), color = p.muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun HudCompact(p: Pal, s: State, lvl: Int, span: Int, shownXp: Int, frac: Float, maxed: Boolean, pal: List<Color>, streak: Int) {
    val cfg = LocalCfg.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        LevelRing(p, lvl, frac, 48.dp, slot = 0.dp, showAura = false)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(s.name, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f, fill = false))
                Spacer(Modifier.width(6.dp))
                Text(TITLES[minOf(lvl - 1, TITLES.size - 1)].uppercase(), color = BrutalistPalette.Ink, fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                    modifier = Modifier.background(palAt(pal, 0.6f)).border(2.dp, BrutalistPalette.Ink).padding(horizontal = 4.dp, vertical = 1.dp))
                if (LocalUltra.current) {
                    Spacer(Modifier.width(4.dp))
                    Text(tx("ULTRA"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                        modifier = Modifier.background(UltraRed).border(2.dp, BrutalistPalette.Ink).padding(horizontal = 4.dp, vertical = 1.dp))
                }
            }
            Spacer(Modifier.height(5.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { BrutalistBar(frac, palAt(pal, 0.65f), height = 12.dp, animate = cfg.anim) }
                Spacer(Modifier.width(8.dp))
                Text(if (maxed) tx("MAX LEVEL") else "$shownXp/$span", color = p.xp, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        if (streak > 0) {
            Spacer(Modifier.width(8.dp))
            Text("\uD83D\uDD25 $streak", color = p.xp, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
fun AuthScreen(p: Pal, prefs: SharedPreferences, onLogin: (String) -> Unit) {
    var signup by remember { mutableStateOf(prefs.all.keys.none { it.startsWith("u_") }) }
    var name by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var show by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf("") }
    val ctx = LocalContext.current
    var photoBmp by remember { mutableStateOf<Bitmap?>(null) }
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoBmp = saveAvatar(ctx, uri, File(ctx.cacheDir, "pick.jpg"))
    }
    GlassBackdrop(p) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding().imePadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(16.dp))
            Image(painterResource(R.drawable.lq_logo), contentDescription = "Life Quest logo",
                modifier = Modifier.size(96.dp).clip(RoundedCornerShape(24.dp)))
            Spacer(Modifier.height(12.dp))
            Text("Life Quest", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(if (signup) tx("Create your account") else tx("Welcome back"), color = p.muted)
            Spacer(Modifier.height(16.dp))
            Card2(p, Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LqChip(selected = !signup, onClick = { signup = false; err = "" }, label = { Text(tx("Log in")) })
                    LqChip(selected = signup, onClick = { signup = true; err = "" }, label = { Text(tx("Sign up")) })
                }
                Spacer(Modifier.height(10.dp))
                if (signup) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Avatar(p, photoBmp, name.ifEmpty { "?" }, 1, 76.dp) {
                            pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                        Text(tx("Tap to add a profile photo (optional)"), color = p.muted, fontSize = 12.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                }
                OutlinedTextField(value = name, onValueChange = { if (it.length <= 16) name = it }, label = { Text(tx("Username")) },
                    singleLine = true, modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = pw, onValueChange = { pw = it }, label = { Text(tx("Password")) }, singleLine = true,
                    visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = { LqTextButton(onClick = { show = !show }) { Text(if (show) tx("Hide") else tx("Show"), color = p.xp) } },
                    modifier = Modifier.fillMaxWidth())
                if (signup) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = pw2, onValueChange = { pw2 = it }, label = { Text(tx("Repeat password")) }, singleLine = true,
                        visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth())
                }
                if (err.isNotEmpty()) { Spacer(Modifier.height(8.dp)); Text(err, color = p.cat[0], fontSize = 13.sp) }
                Spacer(Modifier.height(12.dp))
                LqButton(onClick = {
                    val n = name.trim()
                    if (!validName(n)) err = tx("Username must be 3 to 16 letters, numbers or underscores.")
                    else if (signup) {
                        if (pw.length < 6) err = tx("Password needs at least 6 characters.")
                        else if (pw != pw2) err = tx("The passwords do not match.")
                        else if (accountExists(prefs, n)) err = tx("That username is already taken on this phone.")
                        else {
                            createAccount(prefs, n, pw)
                            if (photoBmp != null) try { File(ctx.cacheDir, "pick.jpg").copyTo(avatarFile(ctx, n), overwrite = true) } catch (e: Exception) { }
                            onLogin(n)
                        }
                    } else {
                        if (!accountExists(prefs, n)) err = tx("No account with that username on this phone.")
                        else if (!checkLogin(prefs, n, pw)) err = tx("Wrong password.")
                        else onLogin(prefs.getString("n_" + n.lowercase(), n) ?: n)
                    }
                }, modifier = Modifier.fillMaxWidth(), color = p.xp, onColor = p.bg) {
                    Text(if (signup) tx("Create account") else tx("Log in"), fontWeight = FontWeight.ExtraBold)
                }
            }
            Spacer(Modifier.height(14.dp))
            Card2(p, Modifier.fillMaxWidth()) {
                Text(tx("Private by design"), color = p.ink, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(tx("Your account and progress are stored only on this phone. Nothing is sent to any server and there is no online account. ") +
                        tx("Passwords are scrambled before saving, so nobody can read them, and they cannot be reset. ") +
                        tx("If you uninstall the app or lose the phone, the data is gone, so use Export backup in Settings to keep your own copy."),
                    color = p.muted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun AddForm(p: Pal, onAdd: (String, Int, Int) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cat by remember { mutableIntStateOf(0) }
    var proof by remember { mutableIntStateOf(NOTE) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(value = name, onValueChange = { if (it.length <= 60) name = it },
            label = { Text(tx("Quest name")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            CATS.forEachIndexed { i, c -> LqChip(selected = cat == i, onClick = { cat = i }, label = { Text(c) }) }
        }
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(tx("Timer 20 min") to TIMER, tx("Note") to NOTE, tx("Photo") to PHOTO).forEach { (l, v) ->
                LqChip(selected = proof == v, onClick = { proof = v }, label = { Text(l) })
            }
        }
        LqButton(onClick = { if (name.isNotBlank()) onAdd(name.trim(), cat, proof) }, color = p.xp, onColor = p.bg) { Text(tx("Add personal quest")) }
    }
}

@Composable
fun ProofDialog(p: Pal, q: Quest, nowProvider: () -> Long, onTimer: (Boolean) -> Unit, onSubmit: (String, String) -> Unit, onDismiss: () -> Unit,
                draft: String = "", onDraft: (String) -> Unit = {}) {
    val now = nowProvider()
    val ctx = LocalContext.current
    // Written quests keep a draft: it is saved a moment after you stop typing, and when you close the window, so nothing is lost.
    var note by remember { mutableStateOf(draft) }
    var savedNote by remember { mutableStateOf(draft) }
    LaunchedEffect(note) { if (q.proof == NOTE && note != savedNote) { delay(600); onDraft(note); savedNote = note } }
    fun closeNow() { if (q.proof == NOTE && note != savedNote) onDraft(note); onDismiss() }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    // photo check: 0 = no photo yet, 1 = checking, 2 = accepted, 3 = rejected
    var verdict by remember { mutableIntStateOf(0) }
    var detail by remember { mutableStateOf("") }
    var fails by remember { mutableIntStateOf(0) }
    val expect = remember(q.id) { photoExpect(q) }
    fun runCheck(b: Bitmap) {
        if (expect == null) { verdict = 2; detail = ""; return }
        verdict = 1
        checkPhoto(b, expect) { ok, msg ->
            if (ok) { verdict = 2; detail = "" } else { verdict = 3; detail = msg; fails += 1 }
        }
    }
    val cam = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { b ->
        if (b != null) { bmp = b; runCheck(b) }
    }
    val gal = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            if (photoTooOld(ctx, uri)) {
                bmp = null; verdict = 3; fails += 1
                detail = tx("That photo is more than a day old. Take a new one or choose one from today.")
            } else {
                val b = loadPhoto(ctx, uri)
                if (b != null) { bmp = b; runCheck(b) }
                else Toast.makeText(ctx, tx("Could not use that photo"), Toast.LENGTH_SHORT).show()
            }
        }
    }
    val total = q.param * 60L
    val started = q.timerStart > 0
    val left = if (started) total - (now - q.timerStart) / 1000 else total
    BrutalistDialog(onDismissRequest = { closeNow() }, containerColor = p.surface,
        title = { Text(qt(q.title, q.custom), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tx("{0} quest \u00B7 {1} XP", tierName(q.tier), q.xp), color = p.cat[q.cat], fontWeight = FontWeight.SemiBold)
                when (q.proof) {
                    TIMER -> Text(
                        if (!started) tx("Commit {0} focused minutes. Start the timer, do it, then come back to claim your XP.", q.param)
                        else if (left > 0) tx("{0} left. You can leave the app, the timer keeps counting.", "%d:%02d".format(left / 60, left % 60))
                        else tx("Time is up. Claim your XP."), color = p.ink)
                    NOTE -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        OutlinedTextField(value = note, onValueChange = { note = it }, minLines = 3,
                            label = { Text(tx("Write at least {0} characters", q.param)) },
                            supportingText = { Text("${note.trim().length} / ${q.param}") }, modifier = Modifier.fillMaxWidth())
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(if (note.isBlank()) tx("Your text is kept as a draft while you type.")
                            else if (note == savedNote) "\u2713 " + tx("Draft saved") else tx("Saving draft..."),
                                color = if (note.isNotBlank() && note == savedNote) p.cat[2] else p.muted, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            if (note.isNotBlank()) LqTextButton(onClick = { note = "" }) { Text(tx("Clear draft"), color = p.cat[0], fontSize = 12.sp) }
                        }
                    }
                    else -> {
                        Text(if (expect != null) tx("Take a photo or choose one from your gallery. The app checks that it matches the quest.")
                        else tx("Take a photo or choose one from your gallery as proof."), color = p.ink)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LqButton(onClick = { cam.launch(null) }, color = p.ink, onColor = p.bg) {
                                Text(if (bmp == null) tx("Camera") else tx("Retake"))
                            }
                            LqOutlinedButton(onClick = { gal.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                                Text(tx("Gallery"), color = p.ink)
                            }
                        }
                        bmp?.let {
                            Image(it.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().height(180.dp).border(3.dp, BrutalistPalette.Ink))
                        }
                        when (verdict) {
                            1 -> { Text(tx("Checking your photo..."), color = p.muted, fontSize = 13.sp) }
                            2 -> { if (expect != null) Text("\u2713 " + tx("Looks right"), color = p.cat[2], fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
                            3 -> {
                                Text(detail + (if (fails >= 2 && bmp != null) tx(" If you are sure it is right, you can submit anyway.") else ""),
                                    color = p.cat[0], fontSize = 13.sp)
                            }
                            else -> { }
                        }
                    }
                }
            }
        },
        confirmButton = {
            when (q.proof) {
                TIMER -> {
                    if (!started) LqButton(onClick = { onTimer(true) }, color = p.xp, onColor = p.bg) { Text(tx("Start timer"), fontWeight = FontWeight.Bold) }
                    else if (left > 0) LqTextButton(onClick = { onTimer(false) }) { Text(tx("Cancel timer"), color = p.muted) }
                    else LqButton(onClick = { onSubmit("", "") }, feel = false, color = p.xp, onColor = p.bg) { Text(tx("Claim XP"), fontWeight = FontWeight.Bold) }
                }
                NOTE -> LqButton(onClick = { onSubmit(note.trim(), "") }, enabled = note.trim().length >= q.param, feel = false,
                    color = p.xp, onColor = p.bg) {
                    Text(tx("Submit"), fontWeight = FontWeight.Bold)
                }
                else -> LqButton(enabled = bmp != null && (verdict == 2 || (verdict == 3 && fails >= 2)), feel = false,
                    color = p.xp, onColor = p.bg, onClick = {
                        bmp?.let { b ->
                            val dir = File(ctx.filesDir, "proofs"); dir.mkdirs()
                            val f = File(dir, "${q.id}.jpg")
                            FileOutputStream(f).use { out -> b.compress(Bitmap.CompressFormat.JPEG, 85, out) }
                            onSubmit("", f.absolutePath)
                        }
                    }) { Text(if (verdict == 3 && fails >= 2) tx("Submit anyway") else tx("Submit"), fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = { LqTextButton(onClick = { closeNow() }) { Text(tx("Close"), color = p.muted) } })
}

// ================= level-up celebration =================
fun rnd(a: Int, b: Int): Float { val x = sin(a * 12.9898f + b * 78.233f) * 43758.5453f; return x - floor(x) }
fun seg(t: Float, a: Float, b: Float): Float = ((t - a) / (b - a)).coerceIn(0f, 1f)

fun levelHeading(l: Int) = when {
    l >= MAX_LEVEL -> tx("MAX LEVEL")
    l >= 30 -> tx("ASCENDED")
    l >= 20 -> tx("LEGENDARY")
    l >= 10 -> tx("UNSTOPPABLE")
    l >= 5 -> tx("NEW HEIGHTS")
    else -> tx("LEVEL UP")
}

fun levelQuote(l: Int): String {
    when (l) {
        5 -> return tx("Level 5. The hardest part, starting, is far behind you.")
        10 -> return tx("Level 10. Ten levels of choosing the hard thing over the easy one.")
        25 -> return tx("Level 25. A quarter of the way to legend, and you are only getting started.")
        50 -> return tx("Level 50. Very few ever get here. You did not get lucky. You got relentless.")
        75 -> return tx("Level 75. The summit. There is nothing higher to reach, and you reached it.")
    }
    val bank = when {
        l >= 30 -> listOf(
            tx("Legends are not born in a flash. They are forged one ordinary day at a time, and you are living proof."),
            tx("Look how far you have come. Now imagine how far you can go."),
            tx("You have stopped chasing your potential. You are standing on it."))
        l >= 20 -> listOf(
            tx("Mastery is not one moment. It is thousands of quiet ones, and you built them."),
            tx("You have earned the right to call yourself relentless."),
            tx("The lightning was never outside you. You are the storm."))
        l >= 10 -> listOf(
            tx("You are no longer trying. You are someone who shows up."),
            tx("Most people stop before this point. You walked straight through it."),
            tx("Your habits are no longer a plan. They are your identity."),
            tx("Fire does not ask permission to spread. Neither should your growth."))
        l >= 5 -> listOf(
            tx("Discipline is a promise to your future self. You keep yours."),
            tx("Motivation fades. What you are building here does not."),
            tx("The version of you from a month ago would be proud of this."),
            tx("Progress rarely feels dramatic while it is happening. Then it does, like now."))
        else -> listOf(
            tx("Every great story begins with one small decision. You just made another."),
            tx("Consistency is quiet. Today it got loud."),
            tx("You are becoming the person who simply does the thing."))
    }
    return bank[l % bank.size]
}

// Colours and behaviour of the level-up celebration for each aura style.
// dual = red and green blend across the screen (Master). inward = rings collapse inward instead of expanding (The Void).
class LvlTheme(val main: Color, val hot: Color, val mid: Color, val deep: Color, val ray: Color, val ray2: Color?, val number: Color,
               val flash: Color, val flashA: Float, val dim: Float, val dual: Boolean, val inward: Boolean)

fun lvlTheme(style: Int, power: Float): LvlTheme = when (style) {
    1 -> LvlTheme(Color(0xFFFF7614), Color(0xFFFFD414), Color(0xFFFF6714), Color(0xFFFF2C14), Color(0xFFFF9314), null,
        Color(0xFFFFB614), Color.White, 0.80f, 0.82f, false, false)
    2 -> LvlTheme(Color(0xFF5BA5FF), Color(0xFFC4E2FF), Color(0xFF3F86FF), Color(0xFF304CFF), Color(0xFF7BB6FF), null,
        Color(0xFF89C5FF), Color.White, 0.90f, 0.84f, false, false)
    3 -> LvlTheme(Color(0xFF89E2FF), Color(0xFFEAFBFF), Color(0xFF89E2FF), Color(0xFF3DA8FF), Color(0xFFAFEFFF), null,
        Color(0xFFA7ECFF), Color(0xFFEAFBFF), 0.80f, 0.82f, false, false)
    4 -> LvlTheme(Color(0xFFAF63FF), Color(0xFFF1C9FF), Color(0xFFAF63FF), Color(0xFF673DFF), Color(0xFF14D4FF), Color(0xFFFF5BD6),
        Color(0xFFD495FF), Color(0xFFE8CCFF), 0.70f, 0.86f, false, false)
    5 -> LvlTheme(Color(0xFFAF7FFF), Color(0xFFE6D0FF), Color(0xFFAF7FFF), Color(0xFF531FB8), Color(0xFF935BFF), null,
        Color(0xFFCBA4FF), Color(0xFFAF7FFF), 0.60f, 0.94f, false, true)
    6 -> LvlTheme(Color(0xFFFFC914), Color(0xFFFFE272), Color(0xFFFFC914), Color(0xFFFF9314), Color(0xFFFF2841), Color(0xFF3CFF4A),
        Color(0xFFFFC914), Color.White, 0.80f, 0.82f, true, false)
    else -> LvlTheme(lerp(Color(0xFFFFD014), Color(0xFF5BA5FF), power), Color(0xFFFFDB5B), Color(0xFFFF7614), Color(0xFFFF3014),
        Color(0xFFFFC914), null, Color(0xFFFFC914), Color.White, 0.80f, 0.80f, false, false)
}

// Level-up effects that belong to each aura. Classic keeps fire and lightning. The others have their own:
// Ember orbiting embers, Storm rain and clouds, Frost ice shards and snow, Cosmic galaxy and orbits,
// The Void a black hole with an accretion disc, Master of all quests the logo's red and green streaks and pixels.
fun DrawScope.lvlFx(style: Int, th: LvlTheme, t: Float, power: Float, quality: Int, level: Int, c: Offset, redGreen: Boolean = false) {
    val w = size.width
    val h = size.height
    val d = density
    val q = if (quality == 1) 0.5f else 1f
    val tau = 2f * PI.toFloat()
    when (style) {
        1 -> { // Ember: embers orbit the number, sparks rain down
            val n = (26 * q).toInt()
            for (i in 0 until n) {
                val rr = h * (0.10f + 0.10f * rnd(i, 101))
                val a = i * tau / n + t * (0.8f + 0.5f * rnd(i, 102)) * (if (i % 2 == 0) 1f else -1f)
                val x = c.x + cos(a) * rr
                val y = c.y + sin(a) * rr * 0.7f
                val s0 = seg(t, 0.2f, 0.8f)
                val col = lerp(th.hot, th.mid, rnd(i, 103))
                drawCircle(col.copy(alpha = 0.25f * s0), (6f + 6f * rnd(i, 104)) * d, Offset(x, y))
                drawCircle(col.copy(alpha = 0.95f * s0), (2f + 2.5f * rnd(i, 104)) * d, Offset(x, y))
            }
            val m = (40 * q).toInt()
            for (i in 0 until m) {
                val age = (t * (0.5f + 0.5f * rnd(i, 105)) + rnd(i, 106)) % 1f
                val x = w * rnd(i, 107) + sin(age * 8f + i) * 12f * d
                val y = h * 0.05f + age * h * 0.6f
                drawCircle(th.hot.copy(alpha = (1f - age) * 0.7f * seg(t, 0.3f, 1f)), (1.5f + 1.5f * rnd(i, 108)) * d, Offset(x, y))
            }
        }
        2 -> { // Storm: dark clouds and driving rain
            val cloud = seg(t, 0f, 0.5f)
            drawRect(Brush.verticalGradient(listOf(Color(0xFF08102A).copy(alpha = 0.7f * cloud), Color.Transparent), startY = 0f, endY = h * 0.45f))
            val n = (70 * q).toInt()
            for (i in 0 until n) {
                val age = (t * (1.4f + rnd(i, 111)) + rnd(i, 112)) % 1f
                val x = w * rnd(i, 113) + age * w * 0.10f
                val y = h * (age * 1.1f - 0.05f)
                val len = (18f + 26f * rnd(i, 114)) * d
                drawLine(th.main.copy(alpha = 0.30f * cloud), Offset(x, y), Offset(x - len * 0.25f, y + len), strokeWidth = 1.6f * d, cap = StrokeCap.Round)
            }
        }
        3 -> { // Frost: ice shards burst out, a hexagon of frost expands, snow falls
            val frame = seg(t, 0f, 0.7f)
            drawRect(Brush.radialGradient(0.45f to Color.Transparent, 1f to th.main.copy(alpha = 0.40f * frame),
                center = Offset(w / 2f, h / 2f), radius = maxOf(w, h) * 0.72f))
            val bt = t - 0.15f
            if (bt > 0f) {
                val n = (44 * q).toInt()
                for (i in 0 until n) {
                    val ang = i * tau / n + rnd(i, 121) * 0.5f
                    val speed = (180f + 380f * rnd(i, 122)) * d
                    val dist = speed * (1f - exp(-2.6f * bt)) / 2.6f
                    val a = (1f - bt / 1.6f).coerceIn(0f, 1f)
                    val len = (10f + 22f * rnd(i, 123)) * d
                    val px = c.x + cos(ang) * dist
                    val py = c.y + sin(ang) * dist
                    val perp = ang + PI.toFloat() / 2f
                    val path = Path()
                    path.moveTo(px + cos(ang) * len, py + sin(ang) * len)
                    path.lineTo(px + cos(perp) * 3.5f * d, py + sin(perp) * 3.5f * d)
                    path.lineTo(px - cos(ang) * len * 0.4f, py - sin(ang) * len * 0.4f)
                    path.lineTo(px - cos(perp) * 3.5f * d, py - sin(perp) * 3.5f * d)
                    path.close()
                    drawPath(path, (if (i % 3 == 0) th.hot else th.main).copy(alpha = a))
                }
                val hp = seg(bt, 0f, 1.1f)
                if (hp in 0.001f..0.999f) {
                    val hex = Path()
                    for (k in 0..6) {
                        val aa = k * tau / 6f + 0.2f
                        val rr = hp * h * 0.5f
                        if (k == 0) hex.moveTo(c.x + cos(aa) * rr, c.y + sin(aa) * rr) else hex.lineTo(c.x + cos(aa) * rr, c.y + sin(aa) * rr)
                    }
                    drawPath(hex, th.hot.copy(alpha = (1f - hp) * 0.9f), style = Stroke(width = (1f - hp) * 6f * d + 1.5f * d, join = StrokeJoin.Round))
                }
            }
            val sn = (60 * q).toInt()
            for (i in 0 until sn) {
                val age = (t * (0.35f + 0.4f * rnd(i, 124)) + rnd(i, 125)) % 1f
                val x = w * rnd(i, 126) + sin(age * 9f + i) * 22f * d
                val y = h * age
                val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.85f * seg(t, 0.2f, 0.9f)
                val r = (1.8f + 2.8f * rnd(i, 127)) * d
                if (i % 5 == 0) sparkle(x, y, r * 2.4f, th.hot, a, d) else drawCircle(th.hot.copy(alpha = a), r, Offset(x, y))
            }
        }
        4 -> { // Cosmic: nebula, starfield, spiral galaxy, orbits with planets, shooting stars
            val neb = seg(t, 0f, 0.8f)
            val rad = maxOf(w, h) * 0.6f
            val n1 = Offset(w * (0.25f + 0.05f * sin(t)), h * 0.30f)
            val n2 = Offset(w * (0.78f + 0.05f * cos(t)), h * 0.62f)
            drawCircle(brush = Brush.radialGradient(listOf(th.main.copy(alpha = 0.34f * neb), Color.Transparent), center = n1, radius = rad),
                radius = rad, center = n1)
            drawCircle(brush = Brush.radialGradient(listOf(th.ray.copy(alpha = 0.26f * neb), Color.Transparent), center = n2, radius = rad),
                radius = rad, center = n2)
            val stars = (80 * q).toInt()
            for (i in 0 until stars) {
                val tw = 0.3f + 0.7f * (0.5f + 0.5f * sin(t * (2f + i % 4) + i))
                val x = w * rnd(i, 131)
                val y = h * rnd(i, 132)
                val r = (0.8f + 1.8f * rnd(i, 133)) * d
                val a = tw * seg(t, 0.1f, 0.8f)
                if (i % 8 == 0) sparkle(x, y, r * 3.2f, if (i % 16 == 0) th.ray else Color.White, a, d)
                else drawCircle(Color.White.copy(alpha = (a * 0.85f).coerceIn(0f, 1f)), r, Offset(x, y))
            }
            val gal = seg(t, 0.15f, 1.3f)
            val arms = 3
            val gp = (110 * q).toInt()
            for (i in 0 until gp) {
                val arm = i % arms
                val u = rnd(i, 134)
                val rr = (0.04f + 0.42f * u) * h * gal
                val ang = arm * tau / arms + u * 7f + t * 0.8f
                val x = c.x + cos(ang) * rr
                val y = c.y + sin(ang) * rr * 0.55f
                val col = when (i % 3) { 0 -> th.main; 1 -> th.ray; else -> th.ray2 ?: th.hot }
                val a = (1f - u) * 0.8f * gal
                drawCircle(col.copy(alpha = a * 0.35f), (3f + 3f * rnd(i, 135)) * d, Offset(x, y))
                drawCircle(Color.White.copy(alpha = a), (0.9f + 1.1f * rnd(i, 135)) * d, Offset(x, y))
            }
            for (o in 0 until 3) {
                val ra = h * (0.13f + 0.06f * o)
                val rb = ra * 0.38f
                val tilt = (o * 0.9f + t * 0.15f) * (if (o % 2 == 0) 1f else -1f)
                val path = Path()
                for (k in 0..48) {
                    val u = k * tau / 48f
                    val x = ra * cos(u)
                    val y = rb * sin(u)
                    val px = c.x + x * cos(tilt) - y * sin(tilt)
                    val py = c.y + x * sin(tilt) + y * cos(tilt)
                    if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                }
                val oa = seg(t, 0.3f + 0.15f * o, 0.9f + 0.15f * o)
                drawPath(path, th.hot.copy(alpha = 0.28f * oa), style = Stroke(width = 1.5f * d))
                val pu = t * (1.2f + 0.5f * o) + o * 2f
                val px = c.x + ra * cos(pu) * cos(tilt) - rb * sin(pu) * sin(tilt)
                val py = c.y + ra * cos(pu) * sin(tilt) + rb * sin(pu) * cos(tilt)
                drawCircle((if (o == 1) th.ray else th.main).copy(alpha = 0.95f * oa), 4.5f * d, Offset(px, py))
            }
            for (i in 0 until 4) {
                val per = 1.1f
                val u = ((t - 0.4f - i * 0.37f) % per) / per
                if (t > 0.4f + i * 0.37f && u in 0f..0.5f) {
                    val pr = u / 0.5f
                    val sx = w * (0.3f + 0.65f * rnd(i, 136))
                    val sy = h * (0.04f + 0.4f * rnd(i, 137))
                    val head = Offset(sx - 0.8f * w * 0.55f * pr, sy + 0.6f * w * 0.55f * pr)
                    val tail = Offset(head.x + 0.8f * 140f * d, head.y - 0.6f * 140f * d)
                    val fa = sin(PI.toFloat() * pr)
                    drawLine(Color.White.copy(alpha = 0.8f * fa), tail, head, strokeWidth = 2.4f * d, cap = StrokeCap.Round)
                    drawCircle(Color.White.copy(alpha = fa), 3f * d, head)
                }
            }
        }
        5 -> { // The Void: a black hole with an accretion disc, matter spiralling in, a glowing gravity ring
            val grow = seg(t, 0f, 0.6f)
            val hole = h * 0.075f * grow
            drawCircle(Color.Black, hole * 1.9f, c)
            // A gradient with radius 0 crashes Android, and grow starts at 0, so only draw it once it has a real size.
            val fadeR = h * 0.2f * grow
            if (fadeR > 2f) drawCircle(brush = Brush.radialGradient(listOf(Color.Black, Color.Black.copy(alpha = 0f)), center = c, radius = fadeR),
                radius = fadeR, center = c)
            for (o in 0 until 3) {
                val ra = h * (0.14f + 0.05f * o) * grow
                val rb = ra * 0.34f
                val tilt = -0.35f + o * 0.12f
                val segs = 40
                for (k in 0 until segs) {
                    val u0 = k * tau / segs
                    val u1 = (k + 1) * tau / segs
                    val sweep = 0.5f + 0.5f * sin(u0 * 2f - t * (3f + o))
                    val x0 = ra * cos(u0)
                    val y0 = rb * sin(u0)
                    val x1 = ra * cos(u1)
                    val y1 = rb * sin(u1)
                    val p0 = Offset(c.x + x0 * cos(tilt) - y0 * sin(tilt), c.y + x0 * sin(tilt) + y0 * cos(tilt))
                    val p1 = Offset(c.x + x1 * cos(tilt) - y1 * sin(tilt), c.y + x1 * sin(tilt) + y1 * cos(tilt))
                    val col = lerp(th.main, th.hot, sweep)
                    drawLine(col.copy(alpha = ((0.15f + 0.85f * sweep) * 0.85f * grow).coerceIn(0f, 1f)), p0, p1,
                        strokeWidth = (2f + 3f * sweep) * d, cap = StrokeCap.Round)
                }
            }
            val pulse = 0.75f + 0.25f * sin(t * 3f)
            drawCircle(th.hot.copy(alpha = 0.55f * pulse * grow), radius = hole * 1.9f, center = c, style = Stroke(width = 2.4f * d))
            drawCircle(th.main.copy(alpha = 0.22f * pulse * grow), radius = hole * 2.1f, center = c, style = Stroke(width = 9f * d))
            val n = (90 * q).toInt()
            for (i in 0 until n) {
                val age = (t * (0.35f + 0.4f * rnd(i, 141)) + rnd(i, 142)) % 1f
                val ang = rnd(i, 143) * tau + age * 5f
                val rr = h * 0.62f * (1f - age) + hole * 1.9f
                val x = c.x + cos(ang) * rr
                val y = c.y + sin(ang) * rr * 0.75f
                val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.85f * seg(t, 0.1f, 0.7f)
                val ang2 = ang - 0.12f
                val rr2 = h * 0.62f * (1f - (age - 0.03f).coerceAtLeast(0f)) + hole * 1.9f
                val p2 = Offset(c.x + cos(ang2) * rr2, c.y + sin(ang2) * rr2 * 0.75f)
                val col = lerp(th.main, th.hot, rnd(i, 144))
                drawLine(col.copy(alpha = a * 0.5f), p2, Offset(x, y), strokeWidth = (1.5f + 1.5f * rnd(i, 145)) * d, cap = StrokeCap.Round)
                drawCircle(col.copy(alpha = a), (1.5f + 1.8f * rnd(i, 145)) * d, Offset(x, y))
            }
        }
        6 -> { // Master of all quests: the logo. Red and green streaks meet in the middle, a pixel burst, sparkles
            val sw = seg(t, 0f, 0.4f)
            for (i in 0 until (18 * q).toInt()) {
                val left = i % 2 == 0
                val len = w * (0.28f + 0.22f * rnd(i, 151))
                val age = (t * (0.9f + 0.5f * rnd(i, 152)) + rnd(i, 153)) % 1f
                val y = h * (0.05f + 0.9f * rnd(i, 154))
                val reach = w * 0.52f
                val x0 = if (left) -len + age * (reach + len) else w - age * (reach + len)
                val x1 = if (left) x0 + len else x0 - len
                val y1 = y - (x1 - x0) * 0.27f
                val a = sin(PI.toFloat() * age).coerceIn(0f, 1f) * 0.75f * sw
                val col = if (left) th.ray else (th.ray2 ?: th.ray)
                drawLine(col.copy(alpha = a * 0.35f), Offset(x0, y), Offset(x1, y1), strokeWidth = (5f + 4f * rnd(i, 155)) * d, cap = StrokeCap.Round)
                drawLine(col.copy(alpha = a), Offset(x0, y), Offset(x1, y1), strokeWidth = (1.5f + 2.5f * rnd(i, 155)) * d, cap = StrokeCap.Round)
            }
            val cell2 = 5f * d
            val bt = t - 0.15f
            if (bt > 0f) {
                val n = (60 * q).toInt()
                for (i in 0 until n) {
                    val ang = i * tau / n + rnd(i, 156) * 0.4f
                    val speed = (200f + 420f * rnd(i, 157)) * d
                    val dist = speed * (1f - exp(-2.8f * bt)) / 2.8f
                    val a = (1f - bt / 1.5f).coerceIn(0f, 1f)
                    val sz = (4f + 4f * rnd(i, 158)) * d
                    val col = when (i % 4) { 0 -> th.ray; 1 -> (th.ray2 ?: th.ray); 2 -> if (redGreen) th.ray else th.main; else -> if (redGreen) (th.ray2 ?: th.ray) else Color.White }
                    val x = ((c.x + cos(ang) * dist) / cell2).roundToInt() * cell2
                    val y = ((c.y + sin(ang) * dist) / cell2).roundToInt() * cell2
                    drawRect(col.copy(alpha = a), Offset(x, y), Size(sz, sz))
                }
            }
            for (i in 0 until (10 * q).toInt()) {
                val tw = 0.5f + 0.5f * sin(t * 3.5f + i * 2f)
                sparkle(w * rnd(i, 159), h * rnd(i, 160), 8f * d, if (redGreen) (if (i % 2 == 0) th.ray else (th.ray2 ?: th.ray)) else if (i % 2 == 0) th.main else Color.White, tw * 0.9f * seg(t, 0.3f, 0.9f), d)
            }
        }
    }
}

@Composable
fun LevelUpOverlay(p: Pal, level: Int, style: Int, onDone: () -> Unit) {
    val cfg = LocalCfg.current
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val power = ((level - 1) / 30f).coerceIn(0f, 1f)          // 0 = level 1, 1 = level 31+
    val quality = if (!cfg.anim) 0 else if (!cfg.bgAnim) 1 else 2
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(level) {
        val start = withFrameNanos { it }
        var stage = 0
        while (true) {
            val nowN = withFrameNanos { it }
            t = (nowN - start) / 1_000_000_000f
            val due = if (t > 1.0f && power > 0.3f) 3 else if (t > 0.55f && power > 0.3f) 2 else if (t > 0.12f) 1 else 0
            if (due > stage) { stage = due; doBuzz(ctx, haptic, cfg.haptics, if (due >= 2) 2 else 1) }
        }
    }
    val th = lvlTheme(style, power)
    val rgStars = LocalMasterStars.current
    val fireHot = th.hot
    val fireMid = th.mid
    val fireRed = th.deep
    val gold = th.ray
    val boltColor = th.main

    Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
        if (t > 2.0f) onDone()
    }) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val d = density
            val cx = w / 2f
            val cy = h * 0.31f
            val c = Offset(cx, cy)
            drawRect(Color.Black.copy(alpha = th.dim * seg(t, 0f, 0.25f)))

            // glow behind the number
            val pulse = 0.5f + 0.5f * sin(t * 5f)
            val gr = h * (0.28f + 0.10f * power)
            drawCircle(brush = Brush.radialGradient(
                listOf(boltColor.copy(alpha = (0.30f + 0.15f * pulse) * seg(t, 0f, 0.3f)), Color.Transparent), center = c, radius = gr),
                radius = gr, center = c)

            if (quality >= 1) {
                // rotating light rays: unlock from level 10, the "beyond fire and lightning" layer
                if (level >= 10 && (style == 0 || style == 1 || style == 4 || style == 6)) {
                    val n = 8 + (power * 16).toInt()
                    val rayA = seg(t, 0.3f, 1.2f)
                    for (i in 0 until n) {
                        val a = i * 2f * PI.toFloat() / n + t * 0.25f
                        val len = h * (0.55f + 0.2f * rnd(i, 7))
                        drawLine(color = (if (th.ray2 != null && i % 2 == 1) th.ray2 else gold).copy(alpha = (0.14f + 0.07f * sin(t * 3f + i)) * rayA), start = c,
                            end = Offset(cx + cos(a) * len, cy + sin(a) * len),
                            strokeWidth = (10f + 18f * rnd(i, 3)) * d, cap = StrokeCap.Round)
                    }
                }
                // shockwave rings
                val rings = 1 + (power * 3).toInt()
                for (r in 0 until rings) {
                    val pr = seg(t - r * 0.2f, 0f, 1.0f)
                    if (pr > 0f && pr < 1f) drawCircle(color = (if (th.ray2 != null && r % 2 == 1) th.ray2 else boltColor).copy(alpha = (1f - pr) * 0.8f),
                        radius = (if (th.inward) 1f - pr else pr) * h * 0.7f, center = c, style = Stroke(width = ((1f - pr) * 16f + 2f) * d))
                }
                // fire bed and rising embers (fade out at high levels so the lightning and rays take over)
                val fireA = (if (power >= 0.5f) 1f - 0.8f * seg(t, 3.0f, 5.0f) else 1f) * seg(t, 0.05f, 0.6f)
                if (fireA > 0.01f && (style == 0 || style == 1)) {
                    val tongues = 8 + (power * 6).toInt()
                    for (i in 0 until tongues) {
                        val fx = w * (i + 0.5f) / tongues + sin(t * 3f + i) * 10f * d
                        val fh = h * (0.12f + 0.14f * rnd(i, 1) + 0.05f * sin(t * 9f + i * 1.7f)) * (0.8f + 0.9f * power)
                        val fw = w / tongues * 1.5f
                        val tongueMid = if (th.dual) lerp(Color(0xFFFF2841), Color(0xFF3CFF4A), i / tongues.toFloat()) else fireMid
                        val tongueDeep = if (th.dual) tongueMid else fireRed
                        drawOval(brush = Brush.radialGradient(
                            listOf(fireHot.copy(alpha = 0.95f * fireA), tongueMid.copy(alpha = 0.7f * fireA), tongueDeep.copy(alpha = 0f)),
                            center = Offset(fx, h), radius = fh),
                            topLeft = Offset(fx - fw / 2f, h - fh), size = Size(fw, fh * 1.25f))
                    }
                    val n = ((40 + (power * 100).toInt()) * (if (quality == 1) 0.5f else 1f)).toInt()
                    val warm0 = lerp(fireMid, gold, power)
                    for (i in 0 until n) {
                        val life = 1.5f + 1.5f * rnd(i, 2)
                        val age = ((t * (0.7f + 0.6f * rnd(i, 4)) + rnd(i, 5) * life) % life) / life
                        val px = w * rnd(i, 6) + sin(t * 2f + i) * 18f * d
                        val py = h + 10f * d - age * h * (0.5f + 0.5f * rnd(i, 8))
                        val rad = (3f + 9f * rnd(i, 9)) * (1f - age) * d * (0.8f + power)
                        val warm = if (th.dual) lerp(Color(0xFFFF2841), Color(0xFF3CFF4A), px / w) else warm0
                        val col = if (age < 0.4f) lerp(fireHot, warm, age / 0.4f) else lerp(warm, fireRed, (age - 0.4f) / 0.6f)
                        drawCircle(col.copy(alpha = 0.28f * (1f - age) * fireA), rad * 2.2f, Offset(px, py))
                        drawCircle(col.copy(alpha = 0.9f * (1f - age) * fireA), rad, Offset(px, py))
                    }
                }
                // lightning bolts converging on the number, re-shaped many times a second so they crackle
                val bolts = if (style == 0 || style == 2) ((2 + (power * 7).toInt() + (if (style == 2) 3 else 0)) * (if (quality == 1) 0.6f else 1f)).toInt().coerceAtLeast(1) else 0
                val strikes = 1 + (power * 3).toInt()
                for (b in 0 until bolts) {
                    val tb = 0.02f + b * 0.06f
                    var a = 0f
                    for (k in 0 until strikes) {
                        val tk = tb + k * 1.5f
                        if (t >= tk && t < tk + 0.8f) a = (1f - (t - tk) / 0.8f).pow(1.5f)
                    }
                    if (a <= 0.02f) continue
                    val flick = if (rnd(b, (t * 18f).toInt()) > 0.25f) 1f else 0.45f
                    val ang = (-PI / 2).toFloat() + (rnd(b, 11) - 0.5f) * (1.4f + 4.6f * power)
                    val dx = cos(ang)
                    val dy = sin(ang)
                    val fromX = cx + dx * h * 0.8f
                    val fromY = cy + dy * h * 0.8f
                    val toX = cx + dx * h * 0.06f
                    val toY = cy + dy * h * 0.06f
                    val path = Path()
                    val segs = 10
                    for (k in 0..segs) {
                        val f = k / segs.toFloat()
                        val jit = if (k == 0 || k == segs) 0f
                        else (rnd(b * 31 + k, (t * 16f).toInt()) - 0.5f) * 70f * d * (0.4f + 0.6f * sin(PI.toFloat() * f))
                        val px = fromX + (toX - fromX) * f - dy * jit
                        val py = fromY + (toY - fromY) * f + dx * jit
                        if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
                    }
                    val al = a * flick
                    val bc = if (th.ray2 != null && b % 2 == 1) th.ray2 else boltColor
                    drawPath(path, bc.copy(alpha = 0.25f * al), style = Stroke(width = 22f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(path, bc.copy(alpha = 0.60f * al), style = Stroke(width = 9f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    drawPath(path, Color.White.copy(alpha = al), style = Stroke(width = 3.5f * d, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }

            if (quality >= 1) lvlFx(style, th, t, power, quality, level, c, rgStars)

            // impact flashes: more of them at higher levels
            var fl = 0f
            for (k in 0 until 1 + (power * 3).toInt()) { val tk = k * 0.5f; if (t >= tk) fl = maxOf(fl, 1f - (t - tk) / 0.25f) }
            if (fl > 0f) drawRect(th.flash.copy(alpha = fl.coerceIn(0f, 1f) * th.flashA))
        }

        Column(Modifier.fillMaxSize().padding(horizontal = 28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.fillMaxHeight(0.19f))
            Text(levelHeading(level), color = boltColor, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 6.sp,
                modifier = Modifier.graphicsLayer { alpha = seg(t, 0.25f, 0.6f) })
            Text("$level",
                style = TextStyle(brush = Brush.verticalGradient(listOf(Color.White, th.number)), fontSize = 124.sp,
                    fontWeight = FontWeight.ExtraBold, shadow = Shadow(color = boltColor, blurRadius = 48f)),
                modifier = Modifier.graphicsLayer {
                    val sc = 1f + 2.2f * exp(-7f * t) * cos(16f * t)
                    scaleX = sc; scaleY = sc
                    alpha = seg(t, 0f, 0.1f)
                    translationX = sin(t * 90f) * exp(-8f * t) * (14f + 30f * power) * density
                })
            Text(TITLES[minOf(level - 1, TITLES.size - 1)], color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.graphicsLayer { alpha = seg(t, 0.7f, 1.1f); translationY = (1f - seg(t, 0.7f, 1.1f)) * 30f })
            if (style != 0 && level == AURAS[style].unlock)
                Text(tx("New aura unlocked: {0}", tx(AURAS[style].name)), color = boltColor, fontSize = 15.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 6.dp).graphicsLayer { alpha = seg(t, 0.9f, 1.3f) })
            Spacer(Modifier.height(20.dp))
            Text(levelQuote(level), color = Color.White.copy(alpha = 0.92f), fontSize = (16f + 4f * power).sp,
                lineHeight = (24f + 6f * power).sp, textAlign = TextAlign.Center, fontStyle = FontStyle.Italic,
                modifier = Modifier.graphicsLayer { alpha = seg(t, 1.2f, 1.9f); translationY = (1f - seg(t, 1.2f, 1.9f)) * 24f })
            Spacer(Modifier.weight(1f))
            LqButton(onClick = { if (t > 2.2f) onDone() }, color = if (style == 0) p.xp else th.main, onColor = p.bg,
                modifier = Modifier.graphicsLayer { alpha = seg(t, 2.2f, 2.7f) }) { Text(tx("Keep going"), fontWeight = FontWeight.ExtraBold) }
            Spacer(Modifier.height(48.dp))
        }
    }
}

// ================= live insights =================
// Everything on the tx("What the app has learned") card is worked out from the real quest log, today's quests and the
// learning engine, every time the card is drawn, so it changes as you play.
class Insights(
    val sample: Int,
    val rate7: Int?, val ratePrev: Int?, val done7: Int, val issued7: Int, val todayDone: Int, val todayAll: Int,
    val medNow: Int?, val medPrev: Int?, val medAll: Int?,
    val bucketPct: List<Int>, val peakHour: Int?,
    val proofRate: List<Int?>, val proofN: List<Int>,
    val catRate: List<Int?>, val catN: List<Int>)

fun buildInsights(s: State): Insights {
    val today = LocalDate.now()
    val t = today.toString()
    val d6 = today.minusDays(6).toString()
    val d7 = today.minusDays(7).toString()
    val d13 = today.minusDays(13).toString()
    // finished days come from the log; today comes from today's quests so it updates as you go
    val past = s.log.filter { !it.custom && it.day != t }
    val daily = s.quests.filter { !it.custom }
    val last7 = past.filter { it.day >= d6 }
    val prev7 = past.filter { it.day >= d13 && it.day <= d7 }
    val todayDone = daily.count { it.done }
    val todayAll = daily.size
    val done7 = last7.count { it.done } + todayDone
    val issued7 = last7.size + todayAll
    val rate7 = if (issued7 > 0) done7 * 100 / issued7 else null
    val ratePrev = if (prev7.isNotEmpty()) prev7.count { it.done } * 100 / prev7.size else null

    val done14 = s.log.filter { !it.custom && it.done && it.day >= d13 }
    fun med(l: List<Int>): Int? = if (l.isEmpty()) null else l.sorted()[l.size / 2]
    fun mins(l: List<Entry>) = l.map { it.mins }.filter { it >= 0 }
    val medNow = med(mins(done14.filter { it.day >= d6 }))
    val medPrev = med(mins(done14.filter { it.day < d6 }))
    val medAll = med(mins(done14))

    val buckets = IntArray(4)
    done14.forEach { buckets[Behavior.bucketOf(it.hour)]++ }
    val tot = buckets.sum()
    val pct = List(4) { if (tot == 0) 0 else buckets[it] * 100 / tot }
    val peak = if (tot >= 4) done14.groupingBy { it.hour }.eachCount().maxByOrNull { it.value }?.key else null

    // finished days (done and missed) plus what is already done today
    val base = past.filter { it.day >= d13 } + s.log.filter { !it.custom && it.done && it.day == t }
    val proofRate = List(3) { pr -> val l = base.filter { it.proof == pr }; if (l.size < 2) null else l.count { it.done } * 100 / l.size }
    val proofN = List(3) { pr -> base.count { it.proof == pr } }
    val catRate = List(4) { c -> val l = base.filter { it.cat == c }; if (l.size < 2) null else l.count { it.done } * 100 / l.size }
    val catN = List(4) { c -> base.count { it.cat == c } }
    return Insights(base.size, rate7, ratePrev, done7, issued7, todayDone, todayAll, medNow, medPrev, medAll, pct, peak, proofRate, proofN, catRate, catN)
}

fun fmtMins(m: Int): String = if (m < 60) "$m min" else if (m % 60 == 0) "${m / 60} h" else "${m / 60} h ${m % 60} min"

@Composable
fun LearnedCard(p: Pal, s: State, beh: BehaviorProfile, now: Long) {
    val ins = remember(s) { buildInsights(s) }
    val hr = LocalTime.now().hour
    val epoch = LocalDate.now().toEpochDay()
    val mom = (Behavior.momentumNow(beh, now) * 100).roundToInt()
    val boost = (0..3).map { Behavior.xpBoost(beh, it, hr, now, epoch) }.maxByOrNull { it.multiplier }!!
    val bonus = ((boost.multiplier - 1f) * 100).roundToInt()
    Card2(p, Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tx("What the app has learned"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
            Text("\u25CF " + tx("live"), color = p.cat[2], fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Text(tx("From {0} finished quests in the last 14 days. Test and personal quests are not counted.", ins.sample), color = p.muted, fontSize = 12.sp)
        if (ins.sample < 3) {
            Spacer(Modifier.height(6.dp))
            Text(tx("Finish a few more quests and the numbers below become more accurate."), color = p.muted, fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))
        Row { Text(tx("Momentum"), color = p.ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f)); Text("$mom%", color = p.xp, fontWeight = FontWeight.Bold) }
        Bar(mom / 100f, p.xp, p.line, 8)
        Text(if (bonus > 0) tx("XP bonus right now: +{0}% ({1})", bonus, boost.reasons.joinToString(", ") { trReason(it) })
        else if (bonus < 0) tx("XP right now: {0}% ({1})", bonus, boost.reasons.joinToString(", ") { trReason(it) })
        else tx("No XP bonus right now. Finish quests to build momentum. It fades after about a day and a half of nothing."),
            color = p.muted, fontSize = 12.sp)

        Spacer(Modifier.height(12.dp))
        Row { Text(tx("Consistency"), color = p.ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (ins.rate7 == null) "\u2013" else "${ins.rate7}%", color = p.cat[2], fontWeight = FontWeight.Bold) }
        Bar((ins.rate7 ?: 0) / 100f, p.cat[2], p.line, 8)
        Text(tx("{0} of {1} quests in the last 7 days. Today: {2} of {3}.", ins.done7, ins.issued7, ins.todayDone, ins.todayAll), color = p.muted, fontSize = 12.sp)
        if (ins.rate7 != null && ins.ratePrev != null) {
            val diff = ins.rate7 - ins.ratePrev
            Text(if (diff > 0) "\u25B2 " + tx("{0} points better than the week before", diff) else if (diff < 0) "\u25BC " + tx("{0} points lower than the week before", -diff) else tx("Same as the week before"),
                color = if (diff >= 0) p.cat[2] else p.cat[0], fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))
        val speed = ins.medNow ?: ins.medAll
        Row { Text(tx("Speed"), color = p.ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (speed == null) "\u2013" else fmtMins(speed), color = p.cat[1], fontWeight = FontWeight.Bold) }
        Text(tx("Typical time from a quest appearing to you finishing it."), color = p.muted, fontSize = 12.sp)
        if (ins.medNow != null && ins.medPrev != null) {
            val ch = (ins.medNow - ins.medPrev) * 100 / maxOf(ins.medPrev, 1)
            Text(if (ch <= -10) "\u25B2 " + tx("{0}% faster than the week before", -ch) else if (ch >= 10) "\u25BC " + tx("{0}% slower than the week before", ch) else tx("About the same as the week before"),
                color = if (ch >= 10) p.cat[0] else p.cat[2], fontSize = 12.sp)
        }

        Spacer(Modifier.height(12.dp))
        Text(tx("Timing"), color = p.ink, fontWeight = FontWeight.SemiBold)
        val topB = ins.bucketPct.indices.maxByOrNull { ins.bucketPct[it] } ?: 0
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(tx("Morning"), tx("Afternoon"), tx("Evening"), tx("Night")).forEachIndexed { i, n ->
                Column(Modifier.weight(1f)) {
                    Text(n, color = if (i == topB && ins.bucketPct[i] > 0) p.xp else p.muted, fontSize = 11.sp)
                    Text("${ins.bucketPct[i]}%", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Bar(ins.bucketPct[i] / 100f, if (i == topB && ins.bucketPct[i] > 0) p.xp else p.cat[3], p.line, 5)
                }
            }
        }
        Text(if (ins.peakHour != null) tx("Most quests are finished around {0}.", "%02d:00".format(ins.peakHour)) else tx("Needs a few more finished quests."),
            color = p.muted, fontSize = 12.sp)

        Spacer(Modifier.height(12.dp))
        Text(tx("Which proof works for you"), color = p.ink, fontWeight = FontWeight.SemiBold)
        listOf(TIMER, NOTE, PHOTO).forEach { pr ->
            val r = ins.proofRate[pr]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(proofName(pr), color = p.muted, fontSize = 12.sp, modifier = Modifier.width(52.dp))
                Box(Modifier.weight(1f)) { Bar((r ?: 0) / 100f, p.cat[1], p.line, 6) }
                Text(if (r == null) "  \u2013" else "  " + tx("{0}% of {1}", r, ins.proofN[pr]), color = p.ink, fontSize = 12.sp)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(tx("By category"), color = p.ink, fontWeight = FontWeight.SemiBold)
        for (i in 0..3) {
            val r = ins.catRate[i]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(catName(i), color = p.cat[i], fontSize = 12.sp, modifier = Modifier.width(52.dp))
                Box(Modifier.weight(1f)) { Bar((r ?: 0) / 100f, p.cat[i], p.line, 6) }
                Text(if (r == null) "  \u2013" else "  $r%", color = p.ink, fontSize = 12.sp)
                Text("  ${tierName(s.tiers[i])}", color = p.muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(tx("Tomorrow's quests and difficulty adapt to these numbers. They refresh when you finish a quest and every half minute while this tab is open."),
            color = p.muted, fontSize = 12.sp)
    }
}

// ================= ultra mode activation =================
// A human skull seen from the front, 15 x 17 pixels: a wide cranium, brow ridge, square eye sockets, a nasal cavity, cheekbones that
// narrow into the upper jaw, two rows of teeth and a pointed chin.
// # = bone, e = eye sockets, n = nose, t = teeth gaps, c = a crack that glows crimson when the skull overloads.
private val SKULL = listOf(
    "....#####c#....",
    "..###c####c##..",
    ".###c######c##.",
    "###c###c####c##",
    "##c####c#####c#",
    "#c#####c#######",
    "###c###c#######",
    "##eeee###eeee##",
    "#eeeeee#eeeeee#",
    "#eeeeee#eeeeee#",
    "#ceeee#n#eeeec#",
    ".#c###nnn###c#.",
    "..#c#######c#..",
    "...ct#t#t#tc...",
    "....c#####c....",
    ".....c###c.....",
    "......#c#......",
    ".......c.......")

// Draws the skull at the middle (cx, cy): hard shadow, black border, bone with bevel. overload 0..1 turns the eyes and the details
// crimson, tints the bone and lights the cracks. ox shifts it sideways (used for the glitch slices).
private fun DrawScope.drawSkull(cx: Float, cy: Float, cell: Float, overload: Float, bw: Float, ox: Float) {
    val ink = BrutalistPalette.Ink
    val crimson = Color(0xFFFF1E38)
    val n = SKULL.size
    val cols = SKULL[0].length
    val left = cx - cols * cell / 2f + ox
    val top = cy - n * cell / 2f
    fun filled(r: Int, c: Int) = r in 0 until n && c in 0 until cols && SKULL[r][c] != '.'
    val sh = cell * 0.7f
    for (r in 0 until n) for (c in 0 until cols) if (filled(r, c)) drawRect(ink, Offset(left + c * cell + sh, top + r * cell + sh), Size(cell, cell))
    for (r in 0 until n) for (c in 0 until cols) if (filled(r, c)) drawRect(ink, Offset(left + c * cell - bw, top + r * cell - bw), Size(cell + 2f * bw, cell + 2f * bw))
    val bone = lerp(BrutalistPalette.Paper, Color(0xFFFFB0B0), overload * 0.35f)
    val crack = ((overload - 0.35f) / 0.65f).coerceIn(0f, 1f)
    for (r in 0 until n) for (c in 0 until cols) {
        val ch = SKULL[r][c]
        if (ch == '.') continue
        val color = when (ch) {
            'e' -> lerp(ink, crimson, overload)
            'n' -> lerp(ink, Color(0xFF8A0618), overload)
            't' -> lerp(ink, crimson, overload * 0.8f)
            'c' -> lerp(bone, crimson, crack)
            else -> when {
                !filled(r - 1, c) || !filled(r, c - 1) -> lerp(bone, Color.White, 0.5f)
                !filled(r + 1, c) || !filled(r, c + 1) -> lerp(bone, ink, 0.3f)
                else -> bone
            }
        }
        drawRect(color, Offset(left + c * cell, top + r * cell), Size(cell, cell))
        if ((ch == 'e' || ch == 'c') && overload > 0.3f) drawRect(crimson.copy(alpha = 0.22f * overload), Offset(left + c * cell - cell * 0.5f, top + r * cell - cell * 0.5f),
            Size(cell * 2f, cell * 2f))
    }
}

// Plays when ultra mode is switched on. It does not block touches. Timeline in seconds (full version, about 3 s):
//   0.00 to 0.22   the skull pops in from small to full size
//   0.18 to 0.95   it overloads slowly: eyes, details and cracks turn crimson, it throbs and jitters harder and harder
//   0.70 to 1.00   glitch slices (bands of the skull jump sideways) and quick flashes, more and more often
//   1.00 to 2.10   it shatters into pixel and angular shards that fly outward, spin and fade
//   1.22 to 2.70   the stamp ULTRA MODE ACTIVATED lands and holds, then everything fades into the ultra screen
// With "UI animations" off only the stamp shows (short). With the animated background off there are fewer shards.
@Composable
fun UltraActivationOverlay(onDone: () -> Unit) {
    val cfg = LocalCfg.current
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val quality = if (!cfg.anim) 0 else if (!cfg.bgAnim) 1 else 2
    val total = if (quality == 0) 0.9f else 4.4f
    val glitchAt = 0.6f
    val shatterAt = 2.0f
    val stampAt = if (quality == 0) 0.05f else 2.22f
    val stampLen = if (quality == 0) 0.15f else 0.18f
    var t by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(Unit) {
        val start = withFrameNanos { it }
        while (true) {
            val nowN = withFrameNanos { it }
            t = (nowN - start) / 1_000_000_000f
            if (t >= total) { onDone(); break }
        }
    }
    LaunchedEffect(Unit) {
        if (quality > 0) Sfx.play(ctx, Sfx.THROTTLE)
        delay((stampAt * 1000).toLong())
        Sfx.play(ctx, Sfx.SLAM)
        delay(350)
        Sfx.play(ctx, Sfx.BRAAM)
    }
    // a heavy thud when the skull shatters and another one when the stamp lands (they follow the vibration setting)
    LaunchedEffect(Unit) {
        if (quality > 0) {
            delay((shatterAt * 1000).toLong())
            doBuzz(ctx, haptic, cfg.haptics, 2)
            delay(((stampAt - shatterAt) * 1000).toLong())
            doBuzz(ctx, haptic, cfg.haptics, 1)
        }
    }
    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val d = density
            val w = size.width
            val h = size.height
            val crimson = Color(0xFFFF1E38)
            val ink = BrutalistPalette.Ink
            drawRect(Color.Black.copy(alpha = 0.62f * seg(t, 0f, 0.1f) * (1f - seg(t, total - 0.3f, total))))
            if (quality == 0) return@Canvas
            val c = Offset(w / 2f, h * 0.42f)
            val cols = SKULL[0].length
            val rows = SKULL.size
            val cell = (minOf(w, h) * 0.56f / cols).roundToInt().toFloat().coerceAtLeast(2f)
            val bw = 2.dp.toPx()
            val frame = (t * 60f).toInt()
            if (t < shatterAt) {
                val scl = 0.12f + 0.88f * backOut(seg(t, 0f, 0.22f))
                val ov = seg(t, 0.18f, 1.95f)
                val jit = ov * ov * 7.dp.toPx()
                val throb = 1f + 0.05f * ov * sin(t * 24f)
                val glitch = t >= glitchAt
                val gl = seg(t, glitchAt, shatterAt)
                val dropout = rnd(frame / 2, 340) < 0.04f + 0.4f * gl * gl
                withTransform({ translate((rnd(frame, 301) - 0.5f) * 2f * jit, (rnd(frame, 304) - 0.5f) * 2f * jit); scale(scl * throb, scl * throb, c) }) {
                    if (!dropout) drawSkull(c.x, c.y, cell, ov * ov, bw, 0f)
                    if (glitch && rnd(frame, 302) > 0.85f - 0.5f * gl) for (k in 0 until 3) {
                        val y0 = c.y - rows / 2f * cell + rnd(frame, 310 + k) * (rows - 2) * cell
                        val bh = cell * (1f + 2f * rnd(frame, 313 + k))
                        val off = (rnd(frame, 316 + k) - 0.5f) * cell * 5f
                        clipRect(left = 0f, top = y0, right = w, bottom = y0 + bh) { drawSkull(c.x, c.y, cell, ov * ov, bw, off) }
                    }
                }
                if (glitch && rnd(frame, 320) > 0.95f - 0.3f * gl) drawRect((if (rnd(frame, 321) > 0.5f) Color.White else crimson).copy(alpha = 0.28f))
            } else {
                val ts = t - shatterAt
                val k = (ts / 1.1f).coerceIn(0f, 1f)
                if (k < 1f) {
                    val fl = (1f - ts / 0.14f).coerceIn(0f, 1f)
                    if (fl > 0f) drawRect(crimson.copy(alpha = fl * 0.55f))
                    val rk = seg(ts, 0f, 0.6f)
                    if (rk in 0.001f..0.999f) drawCircle(crimson.copy(alpha = (1f - rk) * 0.8f), radius = rk * minOf(w, h) * 0.7f, center = c,
                        style = Stroke(width = (1f - rk) * 10f * d + 2f * d))
                    val tri = Path().apply { moveTo(0f, -1f); lineTo(0.8f, 0.6f); lineTo(-0.8f, 0.6f); close() }
                    val bone = BrutalistPalette.Paper
                    var idx = 0
                    for (r in 0 until rows) for (cc in 0 until cols) {
                        val ch = SKULL[r][cc]
                        if (ch == '.') continue
                        idx++
                        if (quality == 1 && idx % 2 == 1) continue
                        val px = c.x - cols * cell / 2f + (cc + 0.5f) * cell
                        val py = c.y - rows * cell / 2f + (r + 0.5f) * cell
                        val ang = kotlin.math.atan2(py - c.y, px - c.x) + (rnd(idx, 330) - 0.5f) * 0.9f
                        val speed = (260f + 700f * rnd(idx, 331)) * d
                        val dist = speed * (1f - exp(-3.2f * ts)) / 3.2f
                        val x = px + cos(ang) * dist
                        val y = py + sin(ang) * dist + 260f * d * ts * ts
                        val rot = (rnd(idx, 332) - 0.5f) * 1080f * ts
                        val sz = cell * (0.8f + 0.9f * rnd(idx, 333))
                        val a = (1f - k).pow(1.3f)
                        val col = if (ch == 'e' || ch == 'c' || idx % 3 == 0) crimson else if (idx % 3 == 1) bone else Color(0xFFD8D3C4)
                        withTransform({ translate(x, y); rotate(rot, Offset.Zero) }) {
                            if (idx % 2 == 0) {
                                drawRect(ink.copy(alpha = a), Offset(-sz / 2f - bw, -sz / 2f - bw), Size(sz + 2f * bw, sz + 2f * bw))
                                drawRect(col.copy(alpha = a), Offset(-sz / 2f, -sz / 2f), Size(sz, sz))
                            } else {
                                withTransform({ scale(sz * 1.3f, sz * 1.3f, Offset.Zero) }) { drawPath(tri, ink.copy(alpha = a)) }
                                withTransform({ scale(sz, sz, Offset.Zero) }) { drawPath(tri, col.copy(alpha = a)) }
                            }
                        }
                    }
                }
            }
        }
        // The stamp: a bone block with a crimson striped band, ULTRA MODE in black and ACTIVATED in deep blood red.
        Box(Modifier.align(Alignment.Center)
            .graphicsLayer {
                val sIn = seg(t, stampAt, stampAt + stampLen)
                val out = 1f - seg(t, total - 0.3f, total)
                alpha = sIn * out
                val sc = if (quality == 0) 1f else 1f + 1.2f * (1f - backOut(sIn))
                scaleX = sc
                scaleY = sc
                rotationZ = -4f
                translationX = if (quality == 0 || t < stampAt + stampLen) 0f
                else sin(t * 140f) * exp(-28f * (t - stampAt - stampLen)) * 10f * density
            }
            .padding(end = 8.dp, bottom = 8.dp)) {
            Box(Modifier.matchParentSize().offset(8.dp, 8.dp).background(BrutalistPalette.Ink))
            Column(Modifier.background(BrutalistPalette.Paper).border(4.dp, BrutalistPalette.Ink), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.fillMaxWidth().height(12.dp).background(Color(0xFFFF1E38))) { QuestDiagonalStripes(Modifier.fillMaxSize(), 0.2f) }
                Box(Modifier.fillMaxWidth().height(3.dp).background(BrutalistPalette.Ink))
                Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(tx("ULTRA MODE"), color = BrutalistPalette.Ink, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 3.sp)
                    Text(tx("ACTIVATED"), color = Color(0xFF8A0618), fontSize = 40.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                }
            }
        }
    }
}

// ================= ultra mode cards =================
// Live status while ultra mode is on: the countdown to midnight and the streak quota.
@Composable
fun UltraStatusCard(p: Pal, s: State) {
    val cfg = LocalCfg.current
    val need = ultraNeed(s)
    val done = ultraDone(s)
    val met = done >= need
    var left by remember { mutableLongStateOf(msUntilMidnight()) }
    LaunchedEffect(Unit) { while (true) { left = msUntilMidnight(); delay(1000) } }
    val col = if (met) UltraGreen else UltraRed
    val sec = (left / 1000).toInt()
    Card2(p, Modifier.fillMaxWidth(), border = col) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tx("ULTRA ACTIVE"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.5.sp,
                modifier = Modifier.background(UltraRed).border(2.dp, BrutalistPalette.Ink).padding(horizontal = 6.dp, vertical = 2.dp))
            Spacer(Modifier.width(8.dp))
            Text(tx("Elite+ \u00B7 +40% XP"), color = p.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(10.dp))
        Text(tx("EXTRACTION DEADLINE"), color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text("%02d:%02d:%02d".format(sec / 3600, sec % 3600 / 60, sec % 60), color = col, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(10.dp))
        Text(tx("STREAK QUOTA"), color = p.muted, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        Text(fmtT(tx("ULTRA QUOTA: {0}/{1} FOR STREAK"), done, need), color = col, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(6.dp))
        BrutalistBar(if (need == 0) 1f else done.toFloat() / need, col, height = 14.dp, animate = cfg.anim)
        Spacer(Modifier.height(6.dp))
        Text(if (met) tx("Quota met. Your streak is safe tonight.")
        else fmtT(tx("Finish {0} more before midnight or the streak breaks."), need - done), color = p.muted, fontSize = 12.sp)
    }
}

// Shown on the Quests tab once ultra mode is unlocked and not switched on yet.
@Composable
fun UltraReadyCard(p: Pal, onActivate: () -> Unit) {
    Card2(p, Modifier.fillMaxWidth(), border = UltraRed) {
        Text(tx("ULTRA MODE READY"), color = UltraRed, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Spacer(Modifier.height(4.dp))
        Text(tx("Harder quests, +40% XP and a streak quota. Locked on until midnight."), color = p.muted, fontSize = 12.sp)
        Spacer(Modifier.height(10.dp))
        LqButton(onClick = onActivate, color = UltraRed, onColor = Color.White) { Text(tx("ACTIVATE ULTRA MODE"), fontWeight = FontWeight.ExtraBold) }
    }
}

// The Settings card: locked teaser before the level is reached, the switch when unlocked, the lock while it is on.
@Composable
fun UltraSettingsCard(p: Pal, s: State, lvl: Int, unlocked: Boolean, onActivate: () -> Unit) {
    val cfg = LocalCfg.current
    val live = unlocked || s.ultra
    Card2(p, Modifier.fillMaxWidth(), border = if (live) UltraRed else p.line) {
        Text(if (s.ultra) tx("ULTRA ACTIVE") else if (unlocked) tx("ULTRA MODE") else fmtT(tx("ULTRA MODE // LVL {0} REQUIRED"), ULTRA_LEVEL),
            color = if (live) UltraRed else p.muted, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
        Text(tx("A one-day challenge for players who want more."), color = p.muted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        ultraStakes().forEach { Text("\u2022 $it", color = if (live) p.ink else p.muted, fontSize = 13.sp) }
        Spacer(Modifier.height(10.dp))
        if (s.ultra) {
            Text(tx("LOCKED ON UNTIL MIDNIGHT"), color = UltraRed, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
            Text(tx("The quota tracker is at the top of the Quests tab."), color = p.muted, fontSize = 12.sp)
        } else if (unlocked) {
            LqButton(onClick = onActivate, color = UltraRed, onColor = Color.White) { Text(tx("ACTIVATE ULTRA MODE"), fontWeight = FontWeight.ExtraBold) }
        } else {
            Text("\uD83D\uDD12 " + fmtT(tx("Level {0} of {1}"), lvl, ULTRA_LEVEL), color = p.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            BrutalistBar(lvl.toFloat() / ULTRA_LEVEL, UltraRed, height = 12.dp, animate = cfg.anim)
        }
    }
}

// ================= app =================
@Composable
fun Game(resume: Int, user: String, splashDone: Boolean, onLogout: () -> Unit) {
    val ctx = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val tap = rememberTap()
    val toasts = rememberBrutalistToastState()
    val prefs = remember { ctx.getSharedPreferences("lq", Context.MODE_PRIVATE) }
    val boot = remember {
        val b0 = Behavior.load(prefs, user)
        val st0 = (try { parse(prefs.getString("s_" + user.lowercase(), "")!!) } catch (e: Exception) { seed() }).copy(name = user)
        rollover(st0, b0, System.currentTimeMillis())
    }
    var beh by remember { mutableStateOf(boot.second) }
    val sk = "s_" + user.lowercase()
    var s by remember { mutableStateOf(boot.first) }
    var tab by remember { mutableIntStateOf(0) }
    var levelUp by remember { mutableStateOf<Int?>(null) }
    var levelUpStyle by remember { mutableIntStateOf(0) }
    var showAdd by remember { mutableStateOf(false) }
    var showName by remember { mutableStateOf(false) }
    var proofId by remember { mutableStateOf<String?>(null) }
    var armed by remember { mutableStateOf(false) }
    val lowRam = remember { (ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).isLowRamDevice }
    var cfg by remember { mutableStateOf(loadCfg(prefs, if (lowRam) CFG_LOW else CFG_HIGH)) }
    var remindOn by remember { mutableStateOf(prefs.getBoolean("r_on", false)) }
    var remM by remember { mutableIntStateOf(prefs.getInt("r_m", 9)) }
    var remE by remember { mutableIntStateOf(prefs.getInt("r_e", 19)) }
    var askNotif by remember { mutableStateOf(false) }
    var auraDebug by remember { mutableIntStateOf(0) }
    var auraTest by remember { mutableIntStateOf(-1) }
    var auraStyle by remember { mutableIntStateOf(prefs.getInt("au_" + user.lowercase(), 0)) }
    var delArmed by remember { mutableStateOf(false) }
    var debugOn by remember { mutableStateOf(false) }
    var showPin by remember { mutableStateOf(false) }
    var pinTaps by remember { mutableIntStateOf(0) }
    var pinTapAt by remember { mutableLongStateOf(0L) }
    var showReason by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Pair<JSONObject, State>?>(null) }
    var backupTick by remember { mutableIntStateOf(0) }
    LaunchedEffect(delArmed) { if (delArmed) { delay(3000); delArmed = false } }
    var avatar by remember(user) { mutableStateOf<Bitmap?>(avatarFile(ctx, user).takeIf { it.exists() }?.let { BitmapFactory.decodeFile(it.absolutePath) }) }
    fun setCfg(c: Cfg) { cfg = c; saveCfg(prefs, c) }
    // Header style: false = wide header that shrinks when you scroll, true = always the slim bar. Saved per player (and in backups).
    var hudCompactPref by remember { mutableStateOf(prefs.getBoolean("hud_" + user.lowercase(), false)) }
    var headerCollapsed by remember { mutableStateOf(false) }
    fun setHud(v: Boolean) { hudCompactPref = v; prefs.edit().putBoolean("hud_" + user.lowercase(), v).apply() }
    var showUltra by remember { mutableStateOf(false) }
    var showUltraFx by remember { mutableStateOf(false) }
    var ultraBuzz by remember { mutableIntStateOf(0) }
    var dbgUltraAny by remember { mutableStateOf(false) }
    // The heavy double thud when ultra mode is switched on.
    LaunchedEffect(ultraBuzz) { if (ultraBuzz > 0) { doBuzz(ctx, haptic, cfg.haptics, 2); delay(170); doBuzz(ctx, haptic, cfg.haptics, 2) } }
    // Master of all quests stars: false = yellow and white, true = red and green. Profile look: accent colour index (-1 = match the aura), picture shape, tagline.
    var masterRG by remember { mutableStateOf(prefs.getBoolean("ms_" + user.lowercase(), false)) }
    var profAccent by remember { mutableIntStateOf(prefs.getInt("pa_" + user.lowercase(), -1)) }
    var profSquare by remember { mutableStateOf(prefs.getBoolean("ps_" + user.lowercase(), false)) }
    var profTag by remember { mutableStateOf(prefs.getString("pt_" + user.lowercase(), "") ?: "") }
    fun setMasterRG(v: Boolean) { masterRG = v; prefs.edit().putBoolean("ms_" + user.lowercase(), v).apply() }
    fun setProfAccent(i: Int) { profAccent = i; prefs.edit().putInt("pa_" + user.lowercase(), i).apply() }
    fun setProfSquare(v: Boolean) { profSquare = v; prefs.edit().putBoolean("ps_" + user.lowercase(), v).apply() }
    fun setProfTag(t: String) { profTag = t; prefs.edit().putString("pt_" + user.lowercase(), t).apply() }
    // Drafts of quests that are no longer on the list (an old day) are removed.
    fun cleanDrafts() {
        val k = "_" + user.lowercase()
        val live = s.quests.map { it.id }.toSet()
        val ed = prefs.edit()
        for (key in prefs.all.keys) if (key.startsWith("dr_") && key.endsWith(k)) {
            val id = key.removePrefix("dr_").removeSuffix(k)
            if (Regex("^[A-Za-z0-9]+$").matches(id) && id !in live) ed.remove(key)
        }
        ed.apply()
    }
    // Scrolling the list down shrinks the header, scrolling up grows it back. The list itself is not touched.
    val scrollConn = remember {
        object : NestedScrollConnection {
            var acc = 0f
            override fun onPreScroll(available: ScrollOffset, source: NestedScrollSource): ScrollOffset {
                val dy = available.y
                if (dy != 0f && tab != 4) {
                    if (dy * acc < 0f) acc = 0f
                    acc += dy
                    if (acc < -280f) headerCollapsed = true else if (acc > 160f) headerCollapsed = false
                }
                return ScrollOffset.Zero
            }
        }
    }
    LaunchedEffect(tab) { headerCollapsed = false }
    fun applyReminders(on: Boolean) {
        remindOn = on
        prefs.edit().putBoolean("r_on", on).putInt("r_m", remM).putInt("r_e", remE).apply()
        if (on) scheduleAll(ctx, prefs) else cancelAll(ctx)
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) applyReminders(true)
        else Toast.makeText(ctx, tx("Notifications are blocked. Allow them in system settings to get reminders."), Toast.LENGTH_LONG).show()
    }
    fun enableReminders() {
        if (Build.VERSION.SDK_INT >= 33 && ctx.checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED)
            permLauncher.launch("android.permission.POST_NOTIFICATIONS")
        else applyReminders(true)
    }
    LaunchedEffect(splashDone) { if (splashDone && !prefs.getBoolean("notif_asked", false)) askNotif = true }
    LaunchedEffect(Unit) { if (remindOn) scheduleAll(ctx, prefs) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var firstRun by remember { mutableStateOf(true) }
    LaunchedEffect(resume) {
        if (firstRun) { firstRun = false; delay(2500); cleanDrafts(); return@LaunchedEffect }
        val r = rollover(s, beh, System.currentTimeMillis())
        s = r.first
        beh = r.second
        saveState(prefs, sk, r.first)
        Behavior.save(prefs, user, r.second)
        now = System.currentTimeMillis()
        cleanDrafts()
    }
    LaunchedEffect(tab) { while (tab == 1) { now = System.currentTimeMillis(); delay(30000) } }
    val anyTimer = s.quests.any { it.timerStart > 0 && !it.done }
    LaunchedEffect(anyTimer) { while (anyTimer) { delay(1000); now = System.currentTimeMillis() } }

    // A new day: new quests, the streak is checked, the day is logged. It runs at midnight while the app is open and when the
    // date, time or time zone changes. Opening the app does it too (see LaunchedEffect(resume) above).
    fun refreshDay(announce: Boolean) {
        val oldDay = s.day
        val r = rollover(s, beh, System.currentTimeMillis())
        s = r.first
        beh = r.second
        saveState(prefs, sk, r.first)
        Behavior.save(prefs, user, r.second)
        now = System.currentTimeMillis()
        cleanDrafts()
        if (announce && r.first.day != oldDay) Toast.makeText(ctx, tx("New quests are ready"), Toast.LENGTH_SHORT).show()
    }
    LaunchedEffect(Unit) { while (true) { delay(msUntilMidnight() + 1500L); refreshDay(true) } }
    DisposableEffect(Unit) {
        val rc = object : BroadcastReceiver() { override fun onReceive(c: Context, i: Intent) { refreshDay(true) } }
        val f = IntentFilter().apply { addAction(Intent.ACTION_DATE_CHANGED); addAction(Intent.ACTION_TIME_CHANGED); addAction(Intent.ACTION_TIMEZONE_CHANGED) }
        if (Build.VERSION.SDK_INT >= 33) ctx.registerReceiver(rc, f, Context.RECEIVER_NOT_EXPORTED) else ctx.registerReceiver(rc, f)
        onDispose { try { ctx.unregisterReceiver(rc) } catch (e: Exception) { } }
    }

    fun commit(r: Pair<State, List<String>>) {
        val old = s
        val before = lvlOf(s.xp, 50)
        s = r.first
        saveState(prefs, sk, r.first)
        val after = lvlOf(r.first.xp, 50)
        if (r.first.xp > old.xp) Sfx.play(ctx, Sfx.STREAK)
        if (after > before) {
            levelUp = after
            // a newly unlocked aura gets its own celebration, otherwise the active aura is used
            levelUpStyle = AURAS.lastOrNull { it.unlock in (before + 1)..after }?.id
                ?: (if (auraStyle in AURAS.indices && after >= AURAS[auraStyle].unlock) auraStyle else 0)
        }
        // Brutalist toasts: one for a finished quest, one for each new achievement, and one for any other message.
        // (A new aura already has its own banner in the level-up screen.)
        val newlyDone = r.first.quests.filter { q -> q.done && old.quests.none { it.id == q.id && it.done } }
        val achNew = ACH.filter { it.id in r.first.ach && it.id !in old.ach }
        val achMsgs = achNew.map { tx("Achievement: {0}", tx(it.title)) }
        var rest = r.second.filter { it !in achMsgs }
        if (newlyDone.size == 1) {
            val q = newlyDone[0]
            val xpText = rest.firstOrNull() ?: ("+" + q.xp + " XP")
            toasts.show(ToastKind.QuestComplete, tx("Quest complete"), qt(q.title, q.custom) + "  " + xpText, 4500L)
            rest = rest.drop(1)
        }
        if (achNew.size <= 3) achNew.forEach { toasts.show(ToastKind.Info, tx("Achievement"), tx(it.title), 4500L) }
        rest.forEach { toasts.show(ToastKind.Info, it, "", 3500L) }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            val b = saveAvatar(ctx, uri, avatarFile(ctx, user))
            if (b != null) avatar = b else Toast.makeText(ctx, tx("Could not use that photo"), Toast.LENGTH_SHORT).show()
        }
    }
    fun pickPhoto() { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) try {
            val o = buildBackup(ctx, prefs, user, s)
            ctx.contentResolver.openOutputStream(uri)?.use { it.write(o.toString().toByteArray()) }
            prefs.edit().putLong("bk_" + user.lowercase(), System.currentTimeMillis()).apply()
            backupTick++
            Toast.makeText(ctx, tx("Backup saved"), Toast.LENGTH_SHORT).show()
        } catch (e: Exception) { Toast.makeText(ctx, tx("Could not save the backup"), Toast.LENGTH_SHORT).show() }
    }
    // Choosing a file only reads and checks it. Nothing is replaced until the player confirms.
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) try {
            val text = ctx.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } ?: ""
            val o = JSONObject(text)
            if (o.optString("app") != "lifequest") throw IllegalArgumentException("not a backup")
            val st = parse(o.getJSONObject("state").toString())
            pendingImport = o to st
        } catch (e: Exception) { Toast.makeText(ctx, tx("That is not a Life Quest backup"), Toast.LENGTH_SHORT).show() }
    }
    fun applyImport(o: JSONObject, st: State) {
        if (o.has("avatar")) {
            val f = avatarFile(ctx, user)
            f.writeBytes(Base64.decode(o.getString("avatar"), Base64.NO_WRAP))
            avatar = BitmapFactory.decodeFile(f.absolutePath)
        }
        applyBackupPrefs(prefs, user, o)
        beh = Behavior.load(prefs, user)
        auraStyle = prefs.getInt("au_" + user.lowercase(), 0)
        hudCompactPref = prefs.getBoolean("hud_" + user.lowercase(), false)
        masterRG = prefs.getBoolean("ms_" + user.lowercase(), false)
        profAccent = prefs.getInt("pa_" + user.lowercase(), -1)
        profSquare = prefs.getBoolean("ps_" + user.lowercase(), false)
        profTag = prefs.getString("pt_" + user.lowercase(), "") ?: ""
        val r = rollover(st.copy(name = user), beh, System.currentTimeMillis())
        beh = r.second
        Behavior.save(prefs, user, r.second)
        commit(r.first to emptyList())
        Toast.makeText(ctx, tx("Backup restored"), Toast.LENGTH_SHORT).show()
    }
    fun deleteAccount() {
        val k = user.lowercase()
        prefs.edit().remove("u_$k").remove("n_$k").apply()
        saveExec.execute { prefs.edit().remove(sk).apply() }
        Behavior.clear(prefs, user)
        Wellbeing.wipe(prefs, user)
        avatarFile(ctx, user).delete()
        onLogout()
    }
    // ----- hidden debug menu helpers -----
    fun dbgAddXp(n: Int) { commit(unlock(s.copy(xp = s.xp + n), mutableListOf())) }
    fun dbgSetLevel(l: Int) { commit(unlock(s.copy(xp = need(l, 50)), mutableListOf())) }
    fun dbgCompleteAll() {
        var st = s
        for (q in s.quests) if (!q.done) st = complete(st, q.id, "debug", "").first
        commit(st to emptyList())
    }
    fun dbgNewQuests() {
        val lv = lvlOf(s.xp, 50)
        val fresh = makeQuests(s.tiers, s.log, beh, LocalTime.now().hour, if (lv >= 8) 3 else 2, lv)
        commit(s.copy(quests = s.quests.filter { it.custom } + fresh) to emptyList())
    }
    fun activateUltra() {
        commit(ultraBoost(s) to emptyList())
        toasts.show(ToastKind.Streak, tx("ULTRA ACTIVE"), tx("Elite+ quests. +40% XP. Locked on until midnight."), 6000L)
        ultraBuzz++
        showUltraFx = true
    }
    fun dbgUltra(on: Boolean) {
        if (on) { commit(ultraBoost(s) to emptyList()); ultraBuzz++; showUltraFx = true }
        else { commit(s.copy(ultra = false) to emptyList()); dbgNewQuests() }
    }
    fun dbgBreak(gap: Int) {
        val r = rollover(s.copy(day = "", streak = if (s.streak > 0) s.streak else 12,
            lastActive = LocalDate.now().minusDays((gap + 1).toLong()).toString(), lost = 0, lostGap = 0, lostAt = ""),
            beh, System.currentTimeMillis())
        beh = r.second
        Behavior.save(prefs, user, r.second)
        commit(r.first to emptyList())
    }
    fun dbgBackupTest() {
        val msg = try {
            val back = parse(JSONObject(buildBackup(ctx, prefs, user, s).toString()).getJSONObject("state").toString())
            if (back == s) "Backup round trip: OK" else "Backup round trip: DIFFERENT"
        } catch (e: Exception) { "Backup round trip failed: " + e.message }
        Toast.makeText(ctx, msg, Toast.LENGTH_LONG).show()
    }
    fun dbgMidnight() {
        s = s.copy(day = LocalDate.now().minusDays(1).toString())
        refreshDay(true)
    }
    fun dbgBackupAge(days: Int) {
        val k = user.lowercase()
        val ed = prefs.edit()
        if (days < 0) ed.remove("bk_$k") else ed.putLong("bk_$k", System.currentTimeMillis() - days * 86_400_000L)
        ed.remove("bk_snooze_$k").remove("bk_nudge_$k").apply()
        backupTick++
    }
    fun dbgSetStreak(n: Int) {
        commit(s.copy(streak = n, bestStreak = maxOf(s.bestStreak, n), lastActive = LocalDate.now().minusDays(1).toString(),
            lost = 0, lostGap = 0, lostAt = "") to emptyList())
    }

    fun claimAllReady() {
        val nowMs = System.currentTimeMillis()
        val ready = s.quests.filter { it.proof == TIMER && it.timerStart > 0L && !it.done && (nowMs - it.timerStart) / 1000 >= it.param * 60L }
        if (ready.isEmpty()) return
        doBuzz(ctx, haptic, cfg.haptics, 2)
        val today = LocalDate.now()
        val hr = LocalTime.now().hour
        var st = s
        var b = beh
        var single: List<String> = emptyList()
        for (q in ready) {
            val bst = Behavior.xpBoost(b, q.cat, hr, nowMs, today.toEpochDay())
            val res = complete(st, q.id, "", "", bst.multiplier)
            st = res.first
            single = res.second
            b = Behavior.onCompleted(b, q.cat, q.tier, q.proof, hr, nowMs, today.toEpochDay())
        }
        val gained = st.xp - s.xp
        beh = b
        Behavior.save(prefs, user, b)
        commit(st to (if (ready.size == 1) single else emptyList()))
        if (ready.size > 1) toasts.show(ToastKind.QuestComplete, tx("Claim all"), "+" + gained + " XP", 4500L)
    }
    fun wellbeingBadDay(): Boolean {
        if (Wellbeing.badDayDone(prefs, user)) return false
        Wellbeing.markBadDay(prefs, user)
        val today = LocalDate.now().toString()
        val r = unlock(s.copy(xp = s.xp + 10, lastActive = if (s.streak > 0) today else s.lastActive, ultra = false), mutableListOf())
        commit(r.first to (listOf(tx("Rest day counted: +10 XP. Your streak is safe.")) + r.second))
        return true
    }

    fun wellbeingTransfer(title: String, proof: Int, param: Int): Boolean {
        if (SafetyCheck.check(title) != null) return false
        if (s.quests.any { it.title == title }) return false
        val q = Quest("mh" + System.currentTimeMillis(), title, 1, 0, proof, param, 20, System.currentTimeMillis(), custom = true)
        commit(s.copy(quests = s.quests + q) to emptyList())
        toasts.show(ToastKind.Info, tx("Quest added to your board"), "", 3500L)
        return true
    }
    val p = if (s.ultra) UltraPal else Dark
    val t = LocalDate.now().toString()
    val y = LocalDate.now().minusDays(1).toString()
    val lvl = lvlOf(s.xp, 50); val lo = need(lvl, 50); val hi = need(lvl + 1, 50)
    val liveStreak = if (s.lastActive == t || s.lastActive == y) s.streak else 0
    val ultraUnlocked = lvl >= ULTRA_LEVEL || dbgUltraAny
    val shownLvl = if (auraDebug > 0) auraDebug else lvl
    val realAura = if (auraStyle in AURAS.indices && shownLvl >= AURAS[auraStyle].unlock) auraStyle else 0
    val effAura = if (auraTest in AURAS.indices) auraTest else realAura
    // Offer a backup once there is progress worth saving and the last export is a week old (or there never was one).
    val needBackup = backupTick.let {
        s.total >= 3 && backupAgeDays(prefs, user).let { age -> age < 0 || age >= 7 } &&
                System.currentTimeMillis() > prefs.getLong("bk_snooze_" + user.lowercase(), 0L)
    }

    val beamAngle = rememberBeamAngle(cfg.bgAnim && !BRUTALIST_CARDS)

    MaterialTheme(typography = PixelTypography, colorScheme = if (s.ultra) UltraScheme else LqScheme, shapes = LqShapes) {
        CompositionLocalProvider(LocalCfg provides cfg, LocalLevel provides shownLvl, LocalAura provides effAura,
            LocalMasterStars provides masterRG,
            LocalLook provides ProfileLook(PROFILE_COLORS.getOrNull(profAccent)?.second, profSquare, profTag),
            LocalUltra provides s.ultra,
            LocalBrutalistShadow provides (if (s.ultra) UltraRed else BrutalistPalette.Ink)) {
            GlassBackdrop(p) {
                val wb = rememberWellbeingUi()
                LaunchedEffect(tab) { if (tab != 4) wb.unlocked = false }
                val wbF = rememberWellbeingOpen(tab == 4 && wb.unlocked)
                if (tab == 4) WellbeingSky(wbF, wb)
                Scaffold(containerColor = Color.Transparent, bottomBar = {
                    BrutalistTabBar(
                        tabs = listOf(BrutalistTab(BrutalistTabIcon.Quests, tx("Quests")), BrutalistTab(BrutalistTabIcon.History, tx("History")),
                            BrutalistTab(BrutalistTabIcon.Stats, tx("Stats")), BrutalistTab(BrutalistTabIcon.Trophies, tx("Trophies")),
                            BrutalistTab(BrutalistTabIcon.Wellbeing, tx("Wellbeing")),
                            BrutalistTab(BrutalistTabIcon.Settings, tx("Settings"))),
                        selected = tab, springy = cfg.anim, fancy = cfg.glows,
                        onSelect = { i -> tap(); tab = i },
                        modifier = Modifier.navigationBarsPadding().padding(horizontal = 12.dp, vertical = 8.dp))
                }) { inner ->
                    Column(Modifier.fillMaxSize().padding(inner).padding(horizontal = 16.dp).nestedScroll(scrollConn)) {
                        Spacer(Modifier.height(8.dp))
                        Hud(p, s, lvl, lo, hi, liveStreak, avatar, hudCompactPref || headerCollapsed || tab == 4,
                            if (!hudCompactPref && headerCollapsed && tab != 4) ({ headerCollapsed = false }) else null) { pickPhoto() }
                        Spacer(Modifier.height(12.dp))
                        AnimatedContent(targetState = tab, modifier = Modifier.weight(1f).fillMaxWidth(), label = "tabs", transitionSpec = {
                            if (!cfg.anim) EnterTransition.None togetherWith ExitTransition.None
                            else {
                                val dir = if (targetState > initialState) 1 else -1
                                (slideInHorizontally(tween(240)) { it / 8 * dir } + fadeIn(tween(240))) togetherWith
                                        (slideOutHorizontally(tween(160)) { -it / 8 * dir } + fadeOut(tween(120)))
                            }
                        }) { tabNow ->
                            val pastGroups = remember(s.log, t) {
                                if (tabNow == 1) s.log.filter { it.day != t }.asReversed().take(120).groupBy { it.day } else emptyMap()
                            }
                            LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = if (tabNow == 4) 0.dp else 16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                when (tabNow) {
                                    0 -> {
                                        // Ultra mode: the highest tier and the highest XP are pinned at the top, finished quests go to the bottom.
                                        val shownQuests = if (s.ultra) s.quests.sortedWith(compareBy<Quest>({ it.done }, { -it.tier }, { -it.xp })) else s.quests
                                        if (s.ultra) item { UltraStatusCard(p, s) }
                                        else if (ultraUnlocked) item { UltraReadyCard(p) { showUltra = true } }
                                        if (recoverable(s)) item {
                                            RecoveryCard(p, s, onRecover = {
                                                doBuzz(ctx, haptic, cfg.haptics, 2)
                                                val r = recover(s)
                                                commit(unlock(r, mutableListOf(tx("Streak recovered: {0} days", r.streak))))
                                            }, onUnlock = { showReason = true })
                                        }
                                        if (needBackup) item {
                                            Card2(p, Modifier.fillMaxWidth(), border = p.cat[1]) {
                                                Text("\uD83D\uDCBE " + tx("Back up your progress"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                                                Spacer(Modifier.height(4.dp))
                                                Text(tx("Your progress is saved only on this phone. Export a backup file so you never lose your XP, streak or trophies."),
                                                    color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(10.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    LqButton(onClick = { exporter.launch("lifequest-backup-$user-${LocalDate.now()}.json") }, color = p.xp, onColor = p.bg) {
                                                        Text(tx("Export now"), fontWeight = FontWeight.ExtraBold)
                                                    }
                                                    LqOutlinedButton(onClick = {
                                                        prefs.edit().putLong("bk_snooze_" + user.lowercase(), System.currentTimeMillis() + 3L * 86_400_000L).apply()
                                                        backupTick++
                                                    }) { Text(tx("Later"), color = p.ink) }
                                                }
                                            }
                                        }
                                        item {
                                            val d = s.quests.count { it.done }
                                            Column {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(tx("Today's quests"), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = p.ink)
                                                    Text(tx("{0} / {1} done", d, s.quests.size), color = p.muted)
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Bar(if (s.quests.isEmpty()) 0f else d.toFloat() / s.quests.size, p.cat[2], p.line, 8)
                                                Spacer(Modifier.height(6.dp))
                                                Text(tx("Every quest needs proof. Tomorrow's quests adapt to how you do."), color = p.muted, fontSize = 12.sp)
                                            }
                                        }
                                        val readyCount = s.quests.count { it.proof == TIMER && it.timerStart > 0L && !it.done && (now - it.timerStart) / 1000 >= it.param * 60L }
                                        if (readyCount > 0) item { ClaimAllCard(p, readyCount) { claimAllReady() } }
                                        itemsIndexed(shownQuests, key = { _, q -> q.id }) { idx, q ->
                                            val running = q.proof == TIMER && q.timerStart > 0 && !q.done
                                            val left = if (running) q.param * 60L - (now - q.timerStart) / 1000 else 0L
                                            val label = when {
                                                q.done -> "\u2713 " + tx("Proven")
                                                running && left > 0 -> "\u23F1 %d:%02d".format(left / 60, left % 60)
                                                running -> tx("Claim")
                                                else -> tx("Prove it")
                                            }
                                            val flash = remember { Animatable(0f) }
                                            var wasDone by remember { mutableStateOf(q.done) }
                                            LaunchedEffect(q.done) { if (q.done && !wasDone) { flash.snapTo(1f); flash.animateTo(0f, tween(900)) }; wasDone = q.done }
                                            if (BRUTALIST_CARDS) BrutalistQuestCard(p, q, idx, running, label, { flash.value }, cfg.glows,
                                                badge = if (!s.ultra || q.done) null else if (q.tier >= 4) tx("XTREME") else if (idx < 3) tx("PRIORITY") else null,
                                                onProve = { proofId = q.id },
                                                onRemove = { commit(s.copy(quests = s.quests.filter { it.id != q.id }) to emptyList()) })
                                            else QuestCard(p, q, idx, running, label, { flash.value }, cfg.glows, cfg.glows && cfg.bgAnim, { beamAngle.value },
                                                onProve = { proofId = q.id },
                                                onRemove = { commit(s.copy(quests = s.quests.filter { it.id != q.id }) to emptyList()) })
                                        }
                                    }
                                    1 -> {
                                        val fmt = DateTimeFormatter.ofPattern("EEE d MMM", Locale.forLanguageTag(appLang))
                                        item {
                                            val dayBars = remember(s) {
                                                (13 downTo 0).map { n ->
                                                    val ds = LocalDate.now().minusDays(n.toLong()).toString()
                                                    if (ds == t) Pair(s.quests.count { it.done && !it.custom }, s.quests.count { !it.custom })
                                                    else Pair(s.log.count { it.day == ds && it.done && !it.custom }, s.log.count { it.day == ds && !it.custom })
                                                }
                                            }
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Last 14 days"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Spacer(Modifier.height(10.dp))
                                                Row(Modifier.fillMaxWidth().height(70.dp), horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                    verticalAlignment = Alignment.Bottom) {
                                                    dayBars.forEach { pr ->
                                                        val f = if (pr.second == 0) 0.06f else (pr.first.toFloat() / pr.second).coerceAtLeast(0.06f)
                                                        Box(Modifier.weight(1f).fillMaxHeight(f).border(2.dp, BrutalistPalette.Ink)
                                                            .background(if (pr.second > 0 && pr.first == pr.second) p.cat[2] else if (pr.first > 0) p.xp else p.line))
                                                    }
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text(tx("Green: every quest done. Gold: some. Grey: none."), color = p.muted, fontSize = 12.sp)
                                            }
                                        }
                                        item { LearnedCard(p, s, beh, now) }
                                        item { Text(tx("Quest log"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, modifier = Modifier.padding(top = 6.dp)) }
                                        if (s.quests.isNotEmpty()) {
                                            item { Text(tx("Today"), color = p.muted, fontSize = 13.sp) }
                                            items(s.quests, key = { "t" + it.id }) { q ->
                                                val earned = s.log.lastOrNull { it.day == t && it.title == q.title }?.xp ?: q.xp
                                                HistoryRow(p, qt(q.title, q.custom), q.cat, if (q.custom) tx("Personal") else tierName(q.tier), proofName(q.proof), q.done, earned, !q.done)
                                            }
                                        }
                                        val past = pastGroups
                                        if (past.isEmpty()) item { Text(tx("Older days will show up here as you play."), color = p.muted, fontSize = 13.sp) }
                                        past.forEach { (day, list) ->
                                            item { Text(LocalDate.parse(day).format(fmt), color = p.muted, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp)) }
                                            items(list) { e ->
                                                HistoryRow(p, qt(e.title.ifEmpty { tx("Quest") }, e.custom), e.cat, if (e.custom) tx("Personal") else tierName(e.tier), proofName(e.proof), e.done, e.xp)
                                            }
                                        }
                                    }
                                    2 -> {
                                        item {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                listOf(tx("Quests done") to "${s.total}", tx("Total XP") to "${s.xp}", tx("Best streak") to "${s.bestStreak}").forEach { (l, v) ->
                                                    Card2(p, Modifier.weight(1f)) {
                                                        Text(v, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = p.xp)
                                                        Text(l, color = p.muted, fontSize = 12.sp)
                                                    }
                                                }
                                            }
                                        }
                                        items(4) { i ->
                                            val x = s.stat[i]; val l = lvlOf(x, 25)
                                            Card2(p, Modifier.popIn(i * 90).fillMaxWidth()) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                                    Text(catName(i), color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                                    Text(tx("Level {0}", l), color = p.cat[i], fontWeight = FontWeight.ExtraBold)
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Bar((x - need(l, 25)).toFloat() / (need(l + 1, 25) - need(l, 25)), p.cat[i], p.bg, 12)
                                                Spacer(Modifier.height(6.dp))
                                                Text(if (l >= MAX_LEVEL) tx("{0} XP \u00B7 max level", x) else tx("{0} XP \u00B7 {1} to next level", x, need(l + 1, 25) - x),
                                                    color = p.muted, fontSize = 12.sp)
                                                Text(tx("Quest difficulty now: {0}", tierName(s.tiers[i])), color = p.cat[i], fontSize = 12.sp)
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Personal quest"), color = p.ink, fontWeight = FontWeight.Bold)
                                                Text(tx("One of your own per day. Still needs proof, flat 10 XP."), color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(8.dp))
                                                LqOutlinedButton(onClick = { showAdd = true }) { Text(tx("Add personal quest"), color = p.ink) }
                                            }
                                        }
                                        item {
                                            LqOutlinedButton(onClick = {
                                                if (!armed) armed = true else {
                                                    armed = false
                                                    beh = BehaviorProfile()
                                                    Behavior.save(prefs, user, beh)
                                                    val r = rollover(seed().copy(name = s.name), beh, System.currentTimeMillis())
                                                    beh = r.second
                                                    Behavior.save(prefs, user, r.second)
                                                    commit(r.first to emptyList())
                                                }
                                            }) { Text(if (armed) tx("Tap again to erase everything") else tx("Reset progress"), color = p.muted) }
                                        }
                                    }
                                    4 -> {
                                        item { Box(Modifier.fillParentMaxSize()) { WellbeingTab(p, user, prefs, wb, wbF, { wellbeingBadDay() }, { t, pr, pa -> wellbeingTransfer(t, pr, pa) }) } }
                                    }
                                    5 -> {
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Avatar(p, avatar, user, lvl, 56.dp) { pickPhoto() }
                                                    Spacer(Modifier.width(14.dp))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(user, color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp,
                                                            modifier = Modifier.clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                                                                val nowT = System.currentTimeMillis()
                                                                pinTaps = if (nowT - pinTapAt < 1500L) pinTaps + 1 else 1
                                                                pinTapAt = nowT
                                                                if (pinTaps >= 7) { pinTaps = 0; if (!debugOn) showPin = true }
                                                            })
                                                        Text(tx("Level {0} \u00B7 saved on this phone only", lvl), color = p.muted, fontSize = 12.sp)
                                                    }
                                                }
                                                Spacer(Modifier.height(10.dp))
                                                Text(tx("Your progress never leaves this phone. There are no servers and no cloud copy. Use Export to keep a backup file of your own."),
                                                    color = p.muted, fontSize = 12.sp)
                                                val bkDays = backupTick.let { backupAgeDays(prefs, user) }
                                                Text(when {
                                                    bkDays < 0L -> tx("Last backup: never")
                                                    bkDays == 0L -> tx("Last backup: today")
                                                    bkDays == 1L -> tx("Last backup: yesterday")
                                                    else -> tx("Last backup: {0} days ago", bkDays)
                                                }, color = if (bkDays in 0L..6L) p.cat[2] else p.cat[0], fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                Spacer(Modifier.height(8.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    LqOutlinedButton(onClick = { pickPhoto() }) { Text(tx("Change photo"), color = p.ink) }
                                                    LqOutlinedButton(onClick = { exporter.launch("lifequest-backup-$user-${LocalDate.now()}.json") }) { Text(tx("Export"), color = p.ink) }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    LqOutlinedButton(onClick = { importer.launch(arrayOf("*/*")) }) { Text(tx("Import"), color = p.ink) }
                                                    LqOutlinedButton(onClick = onLogout) { Text(tx("Log out"), color = p.xp) }
                                                }
                                                LqTextButton(onClick = { if (!delArmed) delArmed = true else deleteAccount() }) {
                                                    Text(if (delArmed) tx("Tap again to delete this account") else tx("Delete account"), color = p.cat[0])
                                                }
                                            }
                                        }
                                        item { UltraSettingsCard(p, s, lvl, ultraUnlocked) { showUltra = true } }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Profile style"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("Make the box at the top yours."), color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(10.dp))
                                                Text(tx("Accent colour"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalAlignment = Alignment.CenterVertically) {
                                                    LqChip(selected = profAccent == -1, onClick = { setProfAccent(-1) }, label = { Text(tx("Match aura")) })
                                                    PROFILE_COLORS.forEachIndexed { i, pc -> ColorSwatch(pc.second, profAccent == i) { setProfAccent(i) } }
                                                }
                                                Spacer(Modifier.height(10.dp))
                                                Text(tx("Picture shape"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = !profSquare, onClick = { setProfSquare(false) }, label = { Text(tx("Round")) })
                                                    LqChip(selected = profSquare, onClick = { setProfSquare(true) }, label = { Text(tx("Square")) })
                                                }
                                                Spacer(Modifier.height(10.dp))
                                                Text(tx("Tagline"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                OutlinedTextField(value = profTag, onValueChange = { if (it.length <= 28) setProfTag(it) }, singleLine = true,
                                                    placeholder = { Text(tx("A short line under your name")) }, modifier = Modifier.fillMaxWidth())
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Language"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("Choose the language of the app."), color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(8.dp))
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LANGS.forEach { l ->
                                                        LqChip(selected = appLang == l.code,
                                                            onClick = { appLang = l.code; prefs.edit().putString("lang", l.code).apply() },
                                                            label = { Text(l.native) })
                                                    }
                                                }
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Streak recovery"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("Recoveries left this month: {0} of {1}", recLeft(s), REC_PER_MONTH), color = p.xp, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                Text(tx("Each missed day costs one recovery. A broken streak can be brought back for 3 days."), color = p.muted, fontSize = 12.sp)
                                                if (s.bonus > 0) Text(tx("Extra recovery ready: {0}", s.bonus), color = p.cat[2], fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                else if (canUnlockExtra(s)) {
                                                    Spacer(Modifier.height(8.dp))
                                                    LqOutlinedButton(onClick = { showReason = true }) { Text(tx("Unlock an extra recovery"), color = p.ink) }
                                                } else Text(tx("You already unlocked an extra recovery this month."), color = p.muted, fontSize = 12.sp)
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Aura style"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("New styles unlock as you level up. Pick any style you have unlocked."), color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(8.dp))
                                                AURAS.forEach { a ->
                                                    val open = shownLvl >= a.unlock
                                                    val on = realAura == a.id
                                                    val rowShape = RectangleShape
                                                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp).clip(rowShape)
                                                        .background(if (on) BrutalistPalette.Yellow.copy(alpha = 0.14f) else BrutalistPalette.SlateDark)
                                                        .border(3.dp, if (on) BrutalistPalette.Yellow else BrutalistPalette.Ink, rowShape)
                                                        .clickable {
                                                            tap()
                                                            if (open) { auraStyle = a.id; prefs.edit().putInt("au_" + user.lowercase(), a.id).apply() }
                                                            else Toast.makeText(ctx, tx("{0} unlocks at level {1}", tx(a.name), a.unlock), Toast.LENGTH_SHORT).show()
                                                        }
                                                        .alpha(if (open) 1f else 0.5f).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        Column(Modifier.weight(1f)) {
                                                            Text(tx(a.name), color = if (on) p.xp else p.ink, fontWeight = FontWeight.Bold)
                                                            Text(tx(a.blurb), color = p.muted, fontSize = 12.sp)
                                                        }
                                                        Spacer(Modifier.width(8.dp))
                                                        Text(if (on) tx("Active") else if (open) tx("Unlocked") else "\uD83D\uDD12 " + tx("Lv {0}", a.unlock),
                                                            color = if (on) p.xp else p.muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                                    }
                                                }
                                                if (shownLvl >= AURAS[6].unlock || auraTest == 6) {
                                                    Spacer(Modifier.height(8.dp))
                                                    Text(tx("Master of all quests stars"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        LqChip(selected = !masterRG, onClick = { setMasterRG(false) }, label = { Text(tx("Yellow & white")) })
                                                        LqChip(selected = masterRG, onClick = { setMasterRG(true) }, label = { Text(tx("Red & green")) })
                                                    }
                                                }
                                            }
                                        }
                                        if (debugOn) item {
                                            Card2(p, Modifier.fillMaxWidth(), border = p.cat[0]) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("Debug menu", color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp, modifier = Modifier.weight(1f))
                                                    LqTextButton(onClick = { debugOn = false }) { Text("Lock", color = p.xp) }
                                                }
                                                Text("Hidden test tools. These texts are not translated.", color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(6.dp))
                                                Text("Level $lvl \u00B7 ${s.xp} XP \u00B7 streak ${s.streak} \u00B7 lost ${s.lost} (missed ${s.lostGap}) \u00B7 recoveries used ${s.recUsed}, extra ${s.bonus}",
                                                    color = p.xp, fontSize = 12.sp)
                                                Spacer(Modifier.height(8.dp))
                                                Text("Add XP", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    listOf(50, 500, 5000, 50000).forEach { n -> LqChip(selected = false, onClick = { dbgAddXp(n) }, label = { Text("+$n") }) }
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Jump to level", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    listOf(1, 2, 3, 5, 8, 10, 13, 15, 20, 30, 40, 50, 75).forEach { l -> LqChip(selected = false, onClick = { dbgSetLevel(l) }, label = { Text("$l") }) }
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Today's quests", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = false, onClick = { dbgCompleteAll() }, label = { Text("Complete all") })
                                                    LqChip(selected = false, onClick = { dbgNewQuests() }, label = { Text("New quests for my level") })
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Streak", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = false, onClick = { dbgSetStreak(7) }, label = { Text("Set 7") })
                                                    LqChip(selected = false, onClick = { dbgSetStreak(30) }, label = { Text("Set 30") })
                                                    LqChip(selected = false, onClick = { dbgBreak(1) }, label = { Text("Break: miss 1 day") })
                                                    LqChip(selected = false, onClick = { dbgBreak(2) }, label = { Text("Break: miss 2 days") })
                                                    LqChip(selected = false, onClick = { dbgBreak(4) }, label = { Text("Break: miss 4 days") })
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Recoveries", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = false, onClick = { commit(s.copy(recMonth = monthKey(), recUsed = 0, bonus = 0, bonusMonth = "") to emptyList()) }, label = { Text("Reset all") })
                                                    LqChip(selected = false, onClick = { commit(s.copy(recMonth = monthKey(), recUsed = REC_PER_MONTH) to emptyList()) }, label = { Text("Use up the 4") })
                                                    LqChip(selected = false, onClick = { commit(s.copy(bonus = 1) to emptyList()) }, label = { Text("Give the extra") })
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Backup and midnight", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = false, onClick = { dbgBackupTest() }, label = { Text("Backup self-test") })
                                                    LqChip(selected = false, onClick = { dbgMidnight() }, label = { Text("Simulate midnight") })
                                                    LqChip(selected = false, onClick = { dbgBackupAge(-1) }, label = { Text("Backup: never") })
                                                    LqChip(selected = false, onClick = { dbgBackupAge(8) }, label = { Text("Backup: 8 days old") })
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Trophies", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = false, onClick = { commit(s.copy(ach = ACH.map { it.id }.toSet()) to emptyList()) }, label = { Text("Unlock all") })
                                                    LqChip(selected = false, onClick = { commit(s.copy(ach = emptySet()) to emptyList()) }, label = { Text("Lock all") })
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Ultra mode", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = dbgUltraAny, onClick = { dbgUltraAny = !dbgUltraAny }, label = { Text("Unlock at any level") })
                                                    LqChip(selected = false, onClick = { dbgUltra(true) }, label = { Text("Ultra ON now") })
                                                    LqChip(selected = false, onClick = { dbgUltra(false) }, label = { Text("Ultra OFF") })
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text("Toasts", color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = false, onClick = { toasts.showQuestComplete("Read for 15 minutes", 20) }, label = { Text("Quest complete") })
                                                    LqChip(selected = false, onClick = { toasts.showTimerUp("Deep work block for 50 minutes", actionLabel = "Claim", onAction = { dbgAddXp(50) }) }, label = { Text("Timer up + Claim") })
                                                    LqChip(selected = false, onClick = { toasts.showLevelUp(lvl + 1) }, label = { Text("Level up") })
                                                    LqChip(selected = false, onClick = { toasts.showStreak(7) }, label = { Text("Streak") })
                                                    LqChip(selected = false, onClick = { toasts.showQuestFailed("Run 5 km. Photo of your tracker", actionLabel = "Undo") }, label = { Text("Quest failed + Undo") })
                                                    LqChip(selected = false, onClick = {
                                                        toasts.showQuestComplete("One", 10); toasts.showStreak(3); toasts.showLevelUp(5); toasts.showQuestFailed("Four")
                                                    }, label = { Text("Spam 4 (max 3)") })
                                                }
                                            }
                                        }
                                        if (debugOn) item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Test tools (temporary)"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("Preview the level-up celebration and every aura style. Nothing here changes your real level or saved aura."),
                                                    color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(10.dp))
                                                Text(tx("Showing now: {0} at level {1}", tx(AURAS[effAura].name), shownLvl), color = p.xp, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                                Spacer(Modifier.height(10.dp))
                                                Text(tx("Level-up celebration"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    listOf(2, 5, 10, 20, 30, 40, 50, 60, 75).forEach { l ->
                                                        LqChip(selected = false, onClick = { levelUp = l; levelUpStyle = effAura }, label = { Text(tx("Level-up {0}", l)) })
                                                    }
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text(tx("Aura style (all unlocked for the preview)"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    LqChip(selected = auraTest == -1, onClick = { auraTest = -1 }, label = { Text(tx("My style")) })
                                                    AURAS.forEach { a ->
                                                        LqChip(selected = auraTest == a.id, onClick = { auraTest = a.id }, label = { Text(tx(a.name)) })
                                                    }
                                                }
                                                Spacer(Modifier.height(8.dp))
                                                Text(tx("Aura strength (level)"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    listOf(0, 3, 10, 20, 30, 40, 50, 60, 75).forEach { l ->
                                                        LqChip(selected = auraDebug == l, onClick = { auraDebug = l }, label = { Text(if (l == 0) tx("Real level") else tx("Level {0}", l)) })
                                                    }
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                LqOutlinedButton(onClick = { auraTest = -1; auraDebug = 0 }) { Text(tx("Reset preview"), color = p.ink) }
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Header"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("Choose how the box at the top looks."), color = p.muted, fontSize = 12.sp)
                                                ToggleRow(p, tx("Compact header"),
                                                    tx("A slim bar with your level, XP and streak. Off keeps the wide header, which shrinks into the slim bar when you scroll down."),
                                                    hudCompactPref) { setHud(it) }
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Graphics"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("Turn effects down if the app feels slow or drains battery."), color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(10.dp))
                                                // Low / Medium / High. No segment is lit when single effects were switched by hand below.
                                                PixelTierSelector(
                                                    selected = when {
                                                        sameLook(cfg, CFG_LOW) -> 0
                                                        sameLook(cfg, CFG_MED) -> 1
                                                        sameLook(cfg, CFG_HIGH) -> 2
                                                        else -> -1
                                                    },
                                                    onOptionSelected = { i ->
                                                        val c = when (i) { 0 -> CFG_LOW; 1 -> CFG_MED; else -> CFG_HIGH }
                                                        setCfg(c.copy(haptics = cfg.haptics, tapVib = cfg.tapVib))
                                                    })
                                                ToggleRow(p, tx("Animated background"), tx("Moving glows and streaks. The heaviest effect."), cfg.bgAnim) { setCfg(cfg.copy(bgAnim = it)) }
                                                ToggleRow(p, tx("Background streaks"), tx("The red and green lines."), cfg.streaks) { setCfg(cfg.copy(streaks = it)) }
                                                ToggleRow(p, tx("Background glows"), tx("The soft red and green light."), cfg.glows) { setCfg(cfg.copy(glows = it)) }
                                                ToggleRow(p, tx("UI animations"), tx("Cards sliding in, bars filling, glowing ring."), cfg.anim) { setCfg(cfg.copy(anim = it)) }
                                                ToggleRow(p, tx("Intro screen"), tx("The logo animation when the app opens."), cfg.intro) { setCfg(cfg.copy(intro = it)) }
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Vibration"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                Text(tx("How strongly the phone buzzes. Drag the slider to feel each step."), color = p.muted, fontSize = 12.sp)
                                                Spacer(Modifier.height(6.dp))
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Slider(value = cfg.haptics.toFloat(),
                                                        onValueChange = { v ->
                                                            val nv = ((v / 20f).roundToInt() * 20).coerceIn(0, 100)
                                                            if (nv != cfg.haptics) { setCfg(cfg.copy(haptics = nv)); doBuzz(ctx, haptic, nv, 1) }
                                                        },
                                                        valueRange = 0f..100f, steps = 4, modifier = Modifier.weight(1f),
                                                        colors = SliderDefaults.colors(thumbColor = p.xp, activeTrackColor = p.xp, inactiveTrackColor = p.line))
                                                    Spacer(Modifier.width(10.dp))
                                                    Text(vibLabel(cfg.haptics), color = p.xp, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                }
                                                ToggleRow(p, tx("Vibrate on taps"), tx("A small tick on buttons, tabs, chips and switches. Quest and level-up buzzes always follow the slider."),
                                                    cfg.tapVib) { setCfg(cfg.copy(tapVib = it)) }
                                            }
                                        }
                                        item {
                                            Card2(p, Modifier.fillMaxWidth()) {
                                                Text(tx("Reminders"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                                                ToggleRow(p, tx("Quest reminders"), tx("A morning nudge and an evening streak warning."), remindOn) { on ->
                                                    if (on) enableReminders() else applyReminders(false)
                                                }
                                                if (remindOn) {
                                                    Spacer(Modifier.height(6.dp))
                                                    HourRow(p, tx("Morning"), remM) { remM = it; applyReminders(true) }
                                                    HourRow(p, tx("Evening"), remE) { remE = it; applyReminders(true) }
                                                    LqTextButton(onClick = { postReminder(ctx, 9, tx("Test reminder"), tx("This is how your reminders will look.")) }) {
                                                        Text(tx("Send a test reminder"), color = p.xp)
                                                    }
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                Text(tx("On Xiaomi phones, also open the app info for Life Quest, allow Autostart and set battery to No restrictions. Otherwise Android may block reminders."),
                                                    color = p.muted, fontSize = 12.sp)
                                            }
                                        }
                                        item { SoundCard(p) }
                                        item { VersionBadge(p) }
                                    }
                                    3 -> {
                                        item { Text(tx("{0} of {1} unlocked", ACH.count { it.id in s.ach }, ACH.size), color = p.muted) }
                                        items(ACH_ROWS) { row ->
                                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                row.forEach { a ->
                                                    val on = a.id in s.ach
                                                    Card2(p, Modifier.weight(1f).fillMaxHeight().popIn(ACH.indexOf(a) * 45).alpha(if (on) 1f else 0.5f),
                                                        border = if (on) p.xp else p.line) {
                                                        Text(if (on) "\uD83C\uDFC6" else "\uD83D\uDD12", fontSize = 24.sp)
                                                        Spacer(Modifier.height(4.dp))
                                                        Text(tx(a.title), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                        Text(tx(a.desc), color = p.muted, fontSize = 12.sp)
                                                    }
                                                }
                                                if (row.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            val pq = proofId?.let { id -> s.quests.firstOrNull { it.id == id } }
            if (pq != null) {
                ProofDialog(p, pq, { now },
                    onTimer = { start ->
                        now = System.currentTimeMillis()
                        if (!start) {
                            beh = Behavior.onCancelled(beh, pq.cat, now)
                            Behavior.save(prefs, user, beh)
                        }
                        commit(s.copy(quests = s.quests.map { if (it.id == pq.id) it.copy(timerStart = if (start) now else 0L) else it }) to emptyList())
                    },
                    onSubmit = { note, photo ->
                        doBuzz(ctx, haptic, cfg.haptics, 1)
                        val nowMs = System.currentTimeMillis()
                        val today = LocalDate.now()
                        val hr = LocalTime.now().hour
                        val bst = Behavior.xpBoost(beh, pq.cat, hr, nowMs, today.toEpochDay())
                        val res = complete(s, pq.id, note, photo, bst.multiplier)
                        val msgs = if (bst.reasons.isNotEmpty() && res.second.isNotEmpty())
                            listOf(res.second[0] + " (" + bst.reasons.joinToString(", ") + ")") + res.second.drop(1)
                        else res.second
                        commit(res.first to msgs)
                        beh = Behavior.onCompleted(beh, pq.cat, pq.tier, pq.proof, hr, nowMs, today.toEpochDay())
                        Behavior.save(prefs, user, beh)
                        prefs.edit().remove("dr_" + pq.id + "_" + user.lowercase()).apply()
                        proofId = null
                    },
                    onDismiss = { proofId = null },
                    draft = prefs.getString("dr_" + pq.id + "_" + user.lowercase(), "") ?: "",
                    onDraft = { t ->
                        val dk = "dr_" + pq.id + "_" + user.lowercase()
                        if (t.isBlank()) prefs.edit().remove(dk).apply() else prefs.edit().putString(dk, t).apply()
                    })
            }

            if (showAdd) {
                BrutalistDialog(onDismissRequest = { showAdd = false }, containerColor = p.surface, confirmButton = {},
                    dismissButton = { LqTextButton(onClick = { showAdd = false }) { Text(tx("Cancel"), color = p.muted) } },
                    title = { Text(tx("Personal quest"), color = p.ink, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        AddForm(p) { name, cat, proof ->
                            if (s.quests.any { it.custom && !it.id.startsWith("test") && !it.id.startsWith("mh") }) {
                                Toast.makeText(ctx, tx("One personal quest per day"), Toast.LENGTH_SHORT).show()
                            } else {
                                val q = Quest("c" + System.currentTimeMillis(), name, cat, 0, proof,
                                    if (proof == TIMER) 20 else if (proof == NOTE) 60 else 0, 10, System.currentTimeMillis(), custom = true)
                                commit(unlock(s.copy(custom = s.custom + 1, quests = s.quests + q), mutableListOf()))
                                tab = 0
                            }
                            showAdd = false
                        }
                    })
            }

            if (showName) {
                var tmp by remember { mutableStateOf(s.name) }
                BrutalistDialog(onDismissRequest = { showName = false }, containerColor = p.surface,
                    confirmButton = {
                        LqTextButton(onClick = {
                            if (tmp.isNotBlank()) commit(s.copy(name = tmp.trim()) to emptyList())
                            showName = false
                        }) { Text(tx("Save"), color = p.xp, fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = { LqTextButton(onClick = { showName = false }) { Text(tx("Cancel"), color = p.muted) } },
                    title = { Text(tx("What should we call you?"), color = p.ink) },
                    text = { OutlinedTextField(value = tmp, onValueChange = { if (it.length <= 20) tmp = it }, singleLine = true) })
            }

            pendingImport?.let { pi ->
                BrutalistDialog(onDismissRequest = { pendingImport = null }, containerColor = p.surface,
                    title = { Text(tx("Restore this backup?"), color = p.ink, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        Text(tx("This replaces your current progress with the backup: level {0}, {1} XP, best streak {2}.",
                            lvlOf(pi.second.xp, 50), pi.second.xp, pi.second.bestStreak), color = p.muted)
                    },
                    confirmButton = {
                        LqButton(onClick = { applyImport(pi.first, pi.second); pendingImport = null }, color = p.xp, onColor = p.bg) {
                            Text(tx("Restore"), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = { LqTextButton(onClick = { pendingImport = null }) { Text(tx("Cancel"), color = p.muted) } })
            }

            if (showPin) {
                var pin by remember { mutableStateOf("") }
                BrutalistDialog(onDismissRequest = { showPin = false }, containerColor = p.surface,
                    title = { Text("PIN", color = p.ink, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        OutlinedTextField(value = pin, onValueChange = { v -> if (v.length <= 4 && v.all { it.isDigit() }) pin = v },
                            singleLine = true, visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
                    },
                    confirmButton = {
                        LqTextButton(onClick = {
                            if (pin == DEBUG_PIN) { debugOn = true; showPin = false }
                            else { Toast.makeText(ctx, "Wrong PIN", Toast.LENGTH_SHORT).show(); pin = "" }
                        }) { Text("OK", color = p.xp, fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = { LqTextButton(onClick = { showPin = false }) { Text("Cancel", color = p.muted) } })
            }

            if (showUltra) {
                BrutalistDialog(onDismissRequest = { showUltra = false }, containerColor = p.surface,
                    title = { Text(tx("ACTIVATE ULTRA MODE?"), color = UltraRed, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ultraStakes().forEach { Text("\u2022 $it", color = p.ink, fontSize = 13.sp) }
                        }
                    },
                    confirmButton = {
                        LqButton(onClick = { showUltra = false; activateUltra() }, color = UltraRed, onColor = Color.White) {
                            Text(tx("ACTIVATE"), fontWeight = FontWeight.ExtraBold)
                        }
                    },
                    dismissButton = { LqTextButton(onClick = { showUltra = false }) { Text(tx("Cancel"), color = p.muted) } })
            }

            if (showReason) {
                var reason by remember { mutableStateOf("") }
                BrutalistDialog(onDismissRequest = { showReason = false }, containerColor = p.surface,
                    title = { Text(tx("Unlock an extra recovery"), color = p.ink, fontWeight = FontWeight.ExtraBold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(tx("Write one good reason why you missed your quests. At least {0} characters.", REASON_MIN_CHARS), color = p.muted, fontSize = 13.sp)
                            OutlinedTextField(value = reason, onValueChange = { reason = it }, minLines = 3, label = { Text(tx("Your reason")) },
                                supportingText = { Text("${reason.trim().length} / $REASON_MIN_CHARS") }, modifier = Modifier.fillMaxWidth())
                        }
                    },
                    confirmButton = {
                        LqButton(onClick = {
                            if (canUnlockExtra(s)) commit(s.copy(bonus = 1, bonusMonth = monthKey()) to listOf(tx("Extra recovery unlocked")))
                            showReason = false
                        }, enabled = goodReason(reason), color = p.xp, onColor = p.bg) { Text(tx("Unlock"), fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = { LqTextButton(onClick = { showReason = false }) { Text(tx("Cancel"), color = p.muted) } })
            }

            levelUp?.let { L -> LevelUpOverlay(p, L, levelUpStyle) { levelUp = null } }

            if (showUltraFx) UltraActivationOverlay { showUltraFx = false }

            // brutalist toast stack: at most 3 at once, above the tab bar
            BrutalistToastHost(toasts, Modifier.fillMaxSize().navigationBarsPadding(),
                PaddingValues(start = 16.dp, end = 16.dp, bottom = 120.dp), onTap = tap)

            if (askNotif && splashDone) {
                BrutalistDialog(onDismissRequest = { askNotif = false; prefs.edit().putBoolean("notif_asked", true).apply() },
                    containerColor = p.surface,
                    title = { Text(tx("Stay on track?"), color = p.ink, fontWeight = FontWeight.ExtraBold) },
                    text = { Text(tx("Life Quest can remind you about your quests and warn you before a streak ends. You can change this any time in Settings."), color = p.muted) },
                    confirmButton = {
                        LqButton(onClick = { askNotif = false; prefs.edit().putBoolean("notif_asked", true).apply(); enableReminders() },
                            color = p.xp, onColor = p.bg) {
                            Text(tx("Turn on reminders"), fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        LqTextButton(onClick = { askNotif = false; prefs.edit().putBoolean("notif_asked", true).apply() }) { Text(tx("Not now"), color = p.muted) }
                    })
            }

        }
    }
}

// ================= root: intro, sign in, game =================
@Composable
fun Root(resume: Int) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("lq", Context.MODE_PRIVATE) }
    val lowRam = remember { (ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager).isLowRamDevice }
    val cfg0 = remember { loadCfg(prefs, if (lowRam) CFG_LOW else CFG_HIGH) }
    var user by remember { mutableStateOf(prefs.getString("session", null)) }
    var showSplash by rememberSaveable { mutableStateOf(cfg0.intro) }
    // The app flies in from behind while the intro zooms away. With no intro it is already landed.
    var landing by rememberSaveable { mutableStateOf(!cfg0.intro) }
    val land by animateFloatAsState(if (landing) 1f else 0f,
        if (cfg0.anim) spring(dampingRatio = 0.6f, stiffness = 55f) else tween(0), label = "land")
    val p = Dark
    MaterialTheme(typography = PixelTypography, colorScheme = LqScheme, shapes = LqShapes) {
        CompositionLocalProvider(LocalCfg provides cfg0, LocalTextStyle provides TextStyle(fontFamily = PixelFont)) {
            Box(Modifier.fillMaxSize().graphicsLayer {
                alpha = (land * 1.4f).coerceIn(0f, 1f)
                val sc = 1.7f - 0.7f * land
                scaleX = sc; scaleY = sc
            }) {
                val u = user
                if (u == null) AuthScreen(p, prefs) { n -> prefs.edit().putString("session", n).apply(); user = n }
                else key(u) { Game(resume, u, !showSplash) { prefs.edit().remove("session").apply(); user = null } }
            }
            AnimatedVisibility(visible = showSplash, exit = ExitTransition.None) {
                IntroSplash(p, onLeave = { landing = true }) { showSplash = false }
            }
        }
    }
}