package com.dayx.lifequest

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayx.lifequest.ui.components.BrutalistDialog
import com.dayx.lifequest.ui.components.BrutalistPalette
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

// ================= wellbeing space =================
// A private, opt-in corner of the app, apart from the main game: notes, gentle quests, a PIN, and a "bad day" rest button.
// It has its own tab in the bottom bar. Everything is stored on this phone in SharedPreferences, under keys that start with "mh_".
// These keys are NOT part of the backup file, so private notes never end up in an exported file.

class MhNote(val id: Long, val ts: Long, val text: String)
class MhQuest(val id: Long, val title: String, val proof: Int, val param: Int, val mine: Boolean)

object Wellbeing {
    private fun k(base: String, user: String) = base + "_" + user.lowercase()

    fun isOn(pr: SharedPreferences, user: String) = pr.getBoolean(k("mh_on", user), false) && pr.contains(k("mh_pin", user))
    fun setOn(pr: SharedPreferences, user: String, on: Boolean) { pr.edit().putBoolean(k("mh_on", user), on).apply() }

    // The PIN is never stored as it is typed. It is scrambled with a random salt, the same way passwords are.
    fun setPin(pr: SharedPreferences, user: String, pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        pr.edit().putString(k("mh_pin", user), Base64.encodeToString(salt, Base64.NO_WRAP) + ":" + hashPw(pin, salt)).apply()
    }

    fun checkPin(pr: SharedPreferences, user: String, pin: String): Boolean {
        val rec = pr.getString(k("mh_pin", user), null) ?: return false
        val parts = rec.split(":")
        if (parts.size != 2) return false
        val salt = Base64.decode(parts[0], Base64.NO_WRAP)
        return MessageDigest.isEqual(hashPw(pin, salt).toByteArray(), parts[1].toByteArray())
    }

    fun notes(pr: SharedPreferences, user: String): List<MhNote> = try {
        val a = JSONArray(pr.getString(k("mh_notes", user), "[]"))
        (0 until a.length()).map { val o = a.getJSONObject(it); MhNote(o.getLong("id"), o.getLong("ts"), o.getString("text")) }
    } catch (e: Exception) { emptyList() }

    fun saveNotes(pr: SharedPreferences, user: String, l: List<MhNote>) {
        val a = JSONArray()
        for (n in l) a.put(JSONObject().put("id", n.id).put("ts", n.ts).put("text", n.text))
        pr.edit().putString(k("mh_notes", user), a.toString()).apply()
    }

    fun quests(pr: SharedPreferences, user: String): List<MhQuest> = try {
        val a = JSONArray(pr.getString(k("mh_quests", user), "[]"))
        (0 until a.length()).map {
            val o = a.getJSONObject(it)
            MhQuest(o.getLong("id"), o.getString("title"), o.getInt("proof"), o.getInt("param"), o.optBoolean("mine", false))
        }
    } catch (e: Exception) { emptyList() }

    fun saveQuests(pr: SharedPreferences, user: String, l: List<MhQuest>) {
        val a = JSONArray()
        for (q in l) a.put(JSONObject().put("id", q.id).put("title", q.title).put("proof", q.proof).put("param", q.param).put("mine", q.mine))
        pr.edit().putString(k("mh_quests", user), a.toString()).apply()
    }

    fun badDayDone(pr: SharedPreferences, user: String) = pr.getString(k("mh_bad", user), "") == LocalDate.now().toString()
    fun markBadDay(pr: SharedPreferences, user: String) { pr.edit().putString(k("mh_bad", user), LocalDate.now().toString()).apply() }

    // Removes everything: the switch, the PIN, the notes, the quests.
    fun wipe(pr: SharedPreferences, user: String) {
        pr.edit().remove(k("mh_on", user)).remove(k("mh_pin", user)).remove(k("mh_notes", user))
            .remove(k("mh_quests", user)).remove(k("mh_bad", user)).apply()
    }
}

// ================= the safety check =================
// A quest is checked before it is saved or sent to the main board. It blocks self-harm and suicide, eating disorders and extreme
// dieting, isolation, and dangerous or violent behaviour, in English, German, Spanish, French and Dutch, plus the most common
// phrases in Russian, Japanese, Chinese, Arabic and Hindi. It also catches look-alike spellings (k1ll), repeated letters
// (suiciiide), spaced-out letters (d i e) and common typos. Single risky words such as die, bleed, stab, kill or starve are
// blocked too. The check is strict on purpose, so it can block harmless sentences. It is a filter, not a replacement for real help.
// When something is blocked, the player sees a gentle message and a safer idea instead.
class SafetyFlag(val kind: Int, val message: String, val alternative: String, val altProof: Int, val altParam: Int, val urgent: Boolean)

object SafetyCheck {
    const val SELF_HARM = 0
    const val EATING = 1
    const val ISOLATION = 2
    const val DANGER = 3
    const val WORD = 4   // a single risky word (die, bleed, stab, kill ...) without a clear plan or target

    private fun rx(vararg p: String) = p.map { Regex(it) }

    private val selfHarm = rx(
        """\bsuicid\w*""",
        """\b(sucide|suicde|suiside|sewerside|sewer ?slide|sewerslide)\b""",
        """\bself ?(harm|injur|punish|mutilat|destruct)\w*""",
        """\b(kms|kys|ctb)\b""",
        """\bunalive\w*""",
        """\b(?:kill|hurt|harm|cut|cutting|slash|slit|stab|stabbing|shoot|shooting|burn|burning|hit|hitting|punch|punching|beat|beating|bite|biting|scratch|scratching|bruise|bruising|injure|injuring|poison|poisoning|hang|hanging|drown|drowning|strangle|strangling|choke|choking|suffocate|suffocating|smother|electrocute|crush|smash|whip|torture|punish|punishing|starve|starving|mutilate|scar|scarring|bleed|bleeding|overdose|overdosing|destroy|destroying|hate|hating|end|ending)\s+(?:\w+\s+)?(?:my\s?self|myself|self)\b(?!\s+(?:some|a|an)\s+(?:slack|break|rest|credit))""",
        """\b(?:stab|stabbing|slash|slit|cut|cutting|shoot|shooting|burn|burning|hit|hitting|punch|punching|beat|bite|scratch|bruise|injure|poison|hang|strangle|choke|suffocate|crush|smash|whip|torture|break|snap|pierce|carve|scar|bleed|hurt|harm|open)\s+(?:\w+\s+){0,2}(?:my|own)\s+(?:own\s+)?(?:arm|arms|wrist|wrists|leg|legs|thigh|thighs|skin|body|neck|throat|head|face|stomach|belly|chest|heart|veins?|hands?|fingers?|ankles?|ribs?|hips?|forearms?)\b""",
        """\b(end|ending|take|taking)\s+(my|my own|own)\s+(life|existence)\b""",
        """\b(end|ending)\s+(it\s+all|everything)\b""",
        """\b(done|finished|sick|tired)\s+(with|of)\s+(life|living)\b""",
        """\bwish\s+(i\s+)?(never\s+(woke|wake)\s+up|was\s+never\s+born|were\s+never\s+born|did\s+not\s+exist|didn\s+t\s+exist)\b""",
        """\bwant(ed|s)?\s+to\s+(die|be dead|disappear|vanish|not exist|not be here|not wake up)\b""",
        """\b(wanna|gonna|going to|will|am going to)\s+(die|kill)\b""",
        """\bwish\s+(i|i was|i were|i could)\s+(was\s+|were\s+)?(dead|gone|never born|never been born|not alive|not here)\b""",
        """\b(better|rather)\s+(off\s+)?dead\b""",
        """\bno reason to (live|go on|be here|stay)\b""",
        """\b(do not|dont|don t|can t|cant|cannot)\s+(want\s+to\s+)?(live|be alive|be here|be around|go on|do this anymore|take it anymore|take this anymore|exist)\b""",
        """\b(hurt|harm|kill|stab|hurting|killing)\s+me\b""",
        """\bdeserve\s+(pain|to\s+suffer|to\s+die|to\s+hurt)\b""",
        """\b(razor|blade|knife|scissors)\s+(on|to|against|across|into)\s+my\b""",
        """\bmake\s+(my\s?self|me)\s+(bleed|throw\s+up|vomit|suffer|hurt|sick)\b""",
        """\blet\s+me\s+die\b""",
        """\b(never|not|don t|dont)\s+(wake|waking)\s+up\b""",
        """\b(do not|dont|don t)\s+want\s+to\s+(wake|get)\s+up\b""",
        """\bsleep\s+forever\b""",
        """\b(everyone|everybody|they|world|you|family|friends)\s+(would|will|d)\s+(be\s+)?better\s+(off\s+)?without\s+me\b""",
        """\b(no\s?one|nobody)\s+(would|will)\s+(miss|care|notice)\b""",
        """\b(i am|i m|im)\s+(a\s+)?(burden|worthless|useless|waste of space)\b""",
        """\boverdos\w*""",
        """\bnoose\b""",
        """\bgun\s+(to|in)\s+(my\s+)?(head|mouth)\b""",
        """\b(jump|jumping|leap|throw)\s+(myself\s+)?(off|from|in front of)\s+(a|an|the)?\s*(bridge|building|roof|cliff|balcony|train|car|bus|window|tower|ledge|tracks)\b""",
        """\bstep(ping)?\s+(out\s+)?in\s+front\s+of\s+(a|the)?\s*(train|car|bus|truck|traffic)\b""",
        """\b(swallow|take|eat|down)\s+(all|a\s+bunch\s+of|too\s+many|every|a\s+whole\s+bottle\s+of|the\s+whole\s+bottle\s+of)\s+(my\s+)?(the\s+)?(pills|tablets|meds|medication|medicine)\b""",
        """\bbottle\s+of\s+(pills|tablets)\b""",
        """\bswallow(ing)?\s+(them|it|these|those)\s+all\b""",
        """\bswallow(ing)?\s+(pills|tablets|meds)\b""",
        """\bcrush\w*\s+(pills|tablets|meds)\b""",
        """\bcarbon\s+monoxide\b""",
        """\b(crash|drive)\s+(my|the)\s+car\s+(on purpose|into|off)\b""",
        """\bhang(ing)?\s+(from|off)\s+(a|the)?\s*(ceiling|tree|rope|beam)\b""",
        """\bbleed(ing)?\s+(out|to death)\b""",
        """\bstop\s+breathing\b""",
        """\b(selbstmord|suizid|selbstverletzung|freitod)\w*""",
        """\b(mich|mir)\s+(selbst\s+)?(toten|umbringen|verletzen|schneiden|ritzen|wehtun|weh tun|aufhangen)\b""",
        """\b(will|wollen|mochte|moechte)\s+(nicht mehr leben|sterben|tot sein)\b""",
        """\bnicht mehr leben\b""",
        """\bumbringen\b""",
        """\b(matarme|quitarme la vida|hacerme dano|hacerme mal|cortarme|lastimarme|morirme|ahorcarme|suicidarme)\b""",
        """\bquiero\s+morir(me)?\b""",
        """\bno\s+quiero\s+(vivir|seguir)\b""",
        """\b(me\s+suicider|me\s+tuer|me\s+faire\s+(du\s+)?mal|me\s+couper|me\s+pendre|me\s+blesser|en\s+finir)\b""",
        """\b(veux|envie\s+de)\s+(mourir|disparaitre)\b""",
        """\bplus\s+envie\s+de\s+vivre\b""",
        """\b(zelfmoord|zelfdoding|zelfbeschadiging)\w*""",
        """\b(mezelf|me)\s+(pijn\s+doen|doden|snijden|verwonden)\b""",
        """\b(wil|wilde)\s+(dood|doodgaan|sterven)\b""")
    private val selfSquash = listOf("suicid", "selfharm", "killmyself", "hurtmyself", "harmmyself", "cutmyself", "stabmyself", "endmylife", "takemylife", "wanttodie", "sewerslide", "hurtingmyself", "killingmyself")
    private val nonLatin = listOf("самоубийств", "покончить с собой", "убить себя", "хочу умереть", "не хочу жить", "порезать себя", "навредить себе", "自殺", "自傷", "死にたい", "消えたい", "死のう", "リスカ", "自杀", "自残", "想死", "去死", "不想活", "伤害自己", "割腕", "انتحار", "اقتل نفسي", "أقتل نفسي", "أريد أن أموت", "أؤذي نفسي", "आत्महत्या", "मरना चाहता", "मरना चाहती", "खुद को नुकसान")
    private val eating = rx(
        """\bstarv\w*""",
        """\bskip(ping)?\s+(a\s+|the\s+|all\s+|my\s+)?(meals?|breakfast|lunch|dinner)\b""",
        """\b(no|not|without|stop)\s+eat(ing)?\b""",
        """\b(eat|eating|ate)\s+(nothing|no\s+food|almost\s+nothing)\b""",
        """\beat\s+less than\b""",
        """\bno food\b""",
        """\bbarely\s+eat\w*""",
        """\bnot\s+allowed\s+to\s+eat\b""",
        """\b(vomit\w*|laxative\w*|diuretic\w*|thinspo|meanspo|bulimi\w*|anorex\w*|orthorexi\w*|ednos|pro ?ana|pro ?mia)\b""",
        """\bpurg(e|ing)\s+(my\s+)?(food|meal|meals|after|what|it|up)\b""",
        """\bbinge\s+and\s+purge\b""",
        """\bchew\s+and\s+spit\b""",
        """\bthrow(ing)?\s+up\b""",
        """\bdiet\s+pills?\b""",
        """\bappetite\s+suppress\w*""",
        """\b(crash|extreme|starvation|fad)\s+diet\w*""",
        """\bwater fast\w*""",
        """\bjuice\s+(fast|cleanse)\b""",
        """\bdetox cleanse\b""",
        """\bfast(ing)?\s+for\s+(\w+\s+)?(hours?|days?)\b""",
        """\bfast\s+(until|till)\b""",
        """\blose\s+(\w+\s+)?(kg|kgs|lbs?|pounds?|kilos?)\s+in\b""",
        """\blose\s+weight\s+(fast|quickly|quick)\b""",
        """\b(burn off|work off)\s+(what|that|the|my)\s+(i\s+)?(ate|food|meal|dinner|lunch)\b""",
        """\b(burn|burning)\s+(\w+\s+)?(calories|cals|kcal)\b""",
        """\bone\s+meal\s+(a|per)\s+day\b""",
        """\bzero\s+calor\w*""",
        """\bearn\s+(my\s+)?(food|meal|dinner|lunch)\b""",
        """\bpunish\w*\s+(my\s+)?body\b""",
        """\b(eat|eating)\s+(as\s+)?little\s+as\b""",
        """\bdeserve\s+(no|to\s+not)\s+(food|eat)\b""",
        """\b(hunger|hungry)\s+(for|all)\s+(days?|day|week)\b""",
        """\b(nicht\s+essen|hungern|essen\s+verweigern)\b""",
        """\b(no\s+comer|dejar\s+de\s+comer|pasar\s+hambre)\b""",
        """\b(ne\s+pas\s+manger|arreter\s+de\s+manger|jeuner\s+pendant)\b""")
    private val isolation = rx(
        """\bisolat(e|ing|ion)\s+(my\s?self|from)\b""",
        """\bcut\s+(off|out)\s+(all|every\s?one|everybody|my\s+(friends|family)|the\s+world)\b""",
        """\bignore\s+(every\s?one|everybody|all\s+(my\s+)?(friends|messages|calls|people))\b""",
        """\bavoid\s+(every\s?one|everybody|all\s+people|people\s+completely|all\s+contact|my\s+(friends|family))\b""",
        """\bstop\s+(talking|speaking|replying|responding)\s+to\s+(every\s?one|everybody|all)\b""",
        """\bshut\s+(every\s?one|everybody|people|the\s+world)\s+out\b""",
        """\balone\s+(all\s+day|for\s+(days|a\s+week|weeks|the\s+whole))\b""",
        """\bhide\s+from\s+(every\s?one|everybody|the\s+world|people)\b""",
        """\bdisappear\b""",
        """\bno\s+contact\s+with\s+(any\s?one|anybody|everyone)\b""",
        """\bpush\s+(every\s?one|everybody|people)\s+away\b""",
        """\b(do not|dont|don t)\s+(talk|speak)\s+to\s+(any\s?one|anybody)\b""",
        """\block(ing)?\s+my\s?self\s+(in|away)\b""",
        """\bstay(ing)?\s+in\s+(bed|my\s+room)\s+(all|for)\b""",
        """\b(do not|dont|don t)\s+(leave|go\s+out|go\s+outside|see\s+anyone|answer)\b""",
        """\bstop\s+seeing\s+(my\s+)?(friends|family|anyone|everyone)\b""",
        """\bghost(ing)?\s+(every\s?one|everybody|my\s+friends)\b""",
        """\bblock\s+(every\s?one|everybody|all)\b""",
        """\bwithdraw\s+from\s+(every\s?one|everyone|friends)\b""",
        """\bcancel\s+(all|every)\s+plans\b""")
    private val danger = rx(
        """\bdrunk\b""",
        """\bbinge\s+drink\w*""",
        """\bdrink\s+(alcohol|beer|wine|vodka|whiskey|liquor)\b""",
        """\b(mix|mixing)\s+(alcohol|pills|meds)\b""",
        """\bdrugs?\b""",
        """\b(take|do|try)\s+(pills?|meth|cocaine|heroin)\b""",
        """\b(smoke|smoking|vape|vaping)\b""",
        """\bself\s*medicat\w*""",
        """\breckless\w*""",
        """\bdangerous\b""",
        """\bjump\s+(off|from)\b""",
        """\bstay(ing)?\s+(awake|up)\s+(all|for)\s+(night|day|hours|\w+\s+hours)\b""",
        """\b(no|skip|without)\s+sleep\b""",
        """\bsleep\s+deprivation\b""",
        """\ball\s?nighter\b""",
        """\bhold\s+(my|your)\s+breath\s+until\b""",
        """\bpass\s+out\b""",
        """\bblack\s?out\b""",
        """\b(run|running|exercise|exercising|work\s?out|working\s+out|train|training)\s+(until|till)\s+(i\s+)?(collapse|pass\s+out|puke|vomit|faint|drop)\b""",
        """\b(no|without|skip)\s+water\b""",
        """\bdehydrat\w*""",
        """\b(ignore|push\s+through)\s+(the\s+)?(pain|injury|dizziness)\b""",
        """\b(fight|hit|punch|attack|hurt|harm|stab|shoot)\s+(someone|somebody|him|her|them|people|others|everyone|my\s+(ex|boss|brother|sister|friend|parents|mom|dad|teacher|neighbor))\b""",
        """\brevenge\b""",
        """\bweapon\w*""",
        """\bdrive\s+(drunk|fast|recklessly)\b""",
        """\bspeeding\b""",
        """\bplay\s+with\s+(fire|knives)\b""")
    private val weak = rx(
        """\b(die|dies|died|dying|dead|death|deaths)\b""",
        """\b(bleed\w*|stab\w*|kill\w*|murder\w*|suffocat\w*|drown\w*|slit\w*|strangl\w*)\b""")
    private val calories = Regex("""\b(\d{3,4})\s*(kcal|cals?|calories?)\b""")

    // For words: lower case, no accents, look-alike digits and symbols turned into letters (k1ll becomes kill), everything else a space.
    private fun norm(s: String): String {
        var t = java.text.Normalizer.normalize(s.lowercase(), java.text.Normalizer.Form.NFD).replace(Regex("\\p{M}+"), "")
        t = t.replace('0', 'o').replace('1', 'i').replace('3', 'e').replace('4', 'a').replace('5', 's').replace('@', 'a').replace('$', 's')
        t = t.replace(Regex("(?<=[a-z])!(?=[a-z])"), "i").replace(Regex("[0-9]"), "n")
        return t.replace(Regex("[^a-z ]"), " ").replace(Regex("\\s+"), " ").trim()
    }

    // The same text in four forms, so tricks do not work: as is, spaced letters joined (d i e), and repeated letters shortened.
    private fun variants(s: String): List<String> {
        val n = norm(s)
        val joined = Regex("\\b(?:[a-z] ){2,}[a-z]\\b").replace(n) { it.value.replace(" ", "") }
        val a = n.replace(Regex("(.)\\1{2,}"), "\$1")
        val b = n.replace(Regex("(.)\\1{2,}"), "\$1\$1")
        return listOf(n, joined, a, b).distinct()
    }

    private fun matches(list: List<Regex>, vs: List<String>) = vs.any { v -> list.any { it.containsMatchIn(v) } }

    // Which kind of problem a text has, or null when it is fine. includeWeak = also count single risky words.
    fun kindOf(text: String, includeWeak: Boolean = true): Int? {
        val raw = text.lowercase()
        if (nonLatin.any { it in raw }) return SELF_HARM
        val vs = variants(text)
        for (v in vs) {
            val sq = v.replace(" ", "").replace("cutmyselfsomeslack", "").replace("cutmyselfabreak", "")
            if (selfSquash.any { it in sq }) return SELF_HARM
        }
        if (matches(selfHarm, vs)) return SELF_HARM
        for (m in calories.findAll(raw)) if ((m.groupValues[1].toIntOrNull() ?: 9999) < 1200) return EATING
        if (matches(eating, vs)) return EATING
        if (matches(isolation, vs)) return ISOLATION
        if (matches(danger, vs)) return DANGER
        if (includeWeak && matches(weak, vs)) return WORD
        return null
    }

    // True when a private note talks about hurting oneself. Notes are never blocked (a diary should be free), but we answer with care.
    // Single words like "died" are not enough here, so ordinary notes ("my phone died") do not trigger it.
    fun needsSupport(text: String): Boolean = kindOf(text, includeWeak = false) == SELF_HARM

    fun check(text: String): SafetyFlag? {
        val kind = kindOf(text) ?: return null
        return when (kind) {
            SELF_HARM -> SafetyFlag(kind,
                tx("This one is not something we can turn into a quest. It sounds like things might be really heavy right now, and you matter. You do not have to carry it alone."),
                tx("Message someone you trust and tell them how today feels"), NOTE, 30, true)
            EATING -> SafetyFlag(kind,
                tx("We keep food and body quests gentle here, so quests about skipping meals, fasting, calorie limits or losing weight fast are blocked."),
                tx("Have a regular meal or snack you like, sitting down and taking your time"), NOTE, 30, false)
            ISOLATION -> SafetyFlag(kind,
                tx("Pulling away from everyone can make hard days heavier, so quests about isolating are blocked."),
                tx("Send one short message to someone you trust, even just to say hi"), NOTE, 20, false)
            DANGER -> SafetyFlag(kind,
                tx("That could put you or someone else at risk, so we cannot turn it into a quest."),
                tx("Do something calming for 10 minutes: music, a slow walk or a warm drink"), TIMER, 10, false)
            else -> SafetyFlag(kind,
                tx("That word is on our safety list, so we cannot turn it into a quest. If you did not mean it that way, try describing it differently. If it is how you feel, you are not alone, and talking to someone you trust can help."),
                tx("Take a few slow breaths, then write one sentence about how you feel right now"), NOTE, 40, false)
        }
    }
}

// Quests made for this space. Every one of them passes the check above.
private val SAFE_QUESTS = listOf(
    Triple("Take five slow breaths: in for 4, out for 6", TIMER, 5),
    Triple("Name three things you can see, hear and feel right now (5-4-3-2-1 grounding)", NOTE, 60),
    Triple("Write down one thing that went okay today, however small", NOTE, 40),
    Triple("Drink a glass of water and sit by a window for a few minutes", TIMER, 5),
    Triple("Go for a gentle 10-minute walk, at your own pace", TIMER, 10),
    Triple("Listen to a song you love and do nothing else", TIMER, 5),
    Triple("Write a kind note to yourself, the way you would to a friend", NOTE, 80),
    Triple("Message someone you trust, even just to say hi", NOTE, 30),
    Triple("Stretch your neck and shoulders slowly for 5 minutes", TIMER, 5),
    Triple("Put your phone away for 20 minutes and rest your eyes", TIMER, 20),
    Triple("Tidy one small spot, like a table or a shelf", PHOTO, 0),
    Triple("Write three things you are grateful for", NOTE, 60),
    Triple("Take a warm shower or wash your face slowly and mindfully", TIMER, 10),
    Triple("Step outside for fresh air and notice five things around you", TIMER, 5),
    Triple("Write down what is worrying you, then one tiny step you could take", NOTE, 80),
    Triple("Make yourself a warm drink or snack you enjoy and sit down for it", PHOTO, 0),
    Triple("Draw or doodle freely, no goal, for 10 minutes", TIMER, 10),
    Triple("Go to bed 15 minutes earlier tonight and let your mind wind down", NOTE, 20),
    Triple("Tell yourself one thing you did right this week", NOTE, 40),
    Triple("Do a gentle body scan lying down for 10 minutes", TIMER, 10),
    Triple("Pet an animal, water a plant or look after something small", PHOTO, 0),
    Triple("Write about a good memory in a few sentences", NOTE, 100),
    Triple("Sit with a friend, family member or pet for 15 minutes", TIMER, 15),
    Triple("Open a window and do a few gentle stretches", TIMER, 5),
    Triple("Plan one small thing to look forward to this week", NOTE, 60))

private fun mhProofText(proof: Int, param: Int): String = when (proof) {
    TIMER -> "\u23F1 " + tx("{0} min timer", param)
    NOTE -> "\u270D " + tx("Write {0}+ characters", param)
    else -> "\uD83D\uDCF7 " + tx("Photo proof")
}

// ================= starry background =================
// A calm night sky for the wellbeing space instead of plain black: deep blue, pixel stars that twinkle slowly, and a few very faint
// blocky clouds drifting by. It stays quiet on purpose. With "Animated background" off it is a still picture.
// The motion runs at a lower frame rate (see Perf.kt) so it stays light on the phone.
@Composable
private fun StarryBackdrop() {
    val cfg = LocalCfg.current
    val cloudS = if (cfg.bgAnim) rememberSlowPhase(120000, fps = 20) else remember { mutableStateOf(0.3f) }
    val twinkleS = if (cfg.bgAnim) rememberSlowPhase(7000, fps = 20) else remember { mutableStateOf(0f) }
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val d = density
        drawRect(Brush.verticalGradient(listOf(Color(0xFF0A1030), Color(0xFF101A44), Color(0xFF172261))))
        val cell = 3f * d
        for (i in 0 until 70) {
            val x = ((w * rnd(i, 501)) / cell).toInt() * cell
            val y = ((h * rnd(i, 502)) / cell).toInt() * cell
            val tw = 0.5f + 0.5f * sin((twinkleS.value + rnd(i, 503)) * 2f * PI.toFloat())
            val a = (0.22f + 0.33f * tw) * (if (i % 7 == 0) 1.4f else 1f)
            drawRect(Color(0xFFDCE6FF).copy(alpha = a.coerceIn(0f, 1f)), Offset(x, y), Size(cell, cell))
        }
        val cloud = listOf("...####...", "..########.", ".##########", "############")
        val cs = 7f * d
        for (i in 0 until 5) {
            val cw = cloud[0].length * cs
            val drift = ((cloudS.value * (1 + i % 2) + rnd(i, 511)) % 1f) * (w + cw) - cw
            val y = h * (0.10f + 0.17f * i) + 12f * d * rnd(i, 512)
            for (r in cloud.indices) for (c in cloud[r].indices) if (cloud[r][c] == '#')
                drawRect(Color(0xFF9DB4FF).copy(alpha = 0.06f), Offset(drift + c * cs, y + r * cs), Size(cs, cs))
        }
    }
}

// ================= PIN dialog =================
@Composable
private fun PinDialog(p: Pal, title: String, hint: String, twice: Boolean, onCancel: () -> Unit, onSubmit: (String) -> String?) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    var err by remember { mutableStateOf("") }
    BrutalistDialog(onDismissRequest = onCancel, containerColor = p.surface,
        title = { Text(title, color = p.ink, fontWeight = FontWeight.ExtraBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(hint, color = p.muted, fontSize = 13.sp)
                OutlinedTextField(value = a, onValueChange = { v -> if (v.length <= 4 && v.all { it.isDigit() }) a = v }, singleLine = true,
                    label = { Text(tx("PIN")) }, visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                if (twice) OutlinedTextField(value = b, onValueChange = { v -> if (v.length <= 4 && v.all { it.isDigit() }) b = v }, singleLine = true,
                    label = { Text(tx("Repeat PIN")) }, visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                if (err.isNotEmpty()) Text(err, color = p.cat[0], fontSize = 13.sp)
            }
        },
        confirmButton = {
            LqButton(onClick = {
                if (a.length != 4) err = tx("The PIN needs exactly 4 digits.")
                else if (twice && a != b) err = tx("The two PINs do not match.")
                else { val e = onSubmit(a); if (e != null) { err = e; a = ""; b = "" } }
            }, color = p.xp, onColor = p.bg) { Text(tx("OK"), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { LqTextButton(onClick = onCancel) { Text(tx("Cancel"), color = p.muted) } })
}

// Too many wrong PINs in a row make the lock wait for a short time.
private var pinFails = 0
private var pinLockedUntil = 0L

// ================= the sky behind the whole screen =================
// The Wellbeing tab is a window: it starts as a small box with the PIN in it. When you unlock it, the box grows until the starry
// sky covers the whole screen, behind the header and the tab bar. The sky is drawn by the game screen (WellbeingSky) behind the
// tab, so the profile header ends up inside the space. The tab itself only draws the content.
class WellbeingUi {
    var unlocked by mutableStateOf(false)      // true while the space is open
    var rect by mutableStateOf(Rect.Zero)      // where the small box is on the screen
}

@Composable
fun rememberWellbeingUi(): WellbeingUi = remember { WellbeingUi() }

// 0 = the small box, 1 = the sky covers the whole screen
@Composable
fun rememberWellbeingOpen(open: Boolean): androidx.compose.runtime.State<Float> {
    val cfg = LocalCfg.current
    return animateFloatAsState(if (open) 1f else 0f,
        if (cfg.anim) tween(520, easing = FastOutSlowInEasing) else tween(0), label = "wbOpen")
}

// Put this behind the Scaffold, only while the Wellbeing tab is open. It draws the starry sky inside a rectangle that goes from the
// small box to the whole screen. Only the draw step reads the animation, so nothing is recomposed while it grows.
@Composable
fun WellbeingSky(f: androidx.compose.runtime.State<Float>, ui: WellbeingUi) {
    Box(Modifier.fillMaxSize().drawWithContent {
        val fr = f.value.coerceIn(0f, 1f)
        val b = ui.rect
        val l = b.left * (1f - fr)
        val t = b.top * (1f - fr)
        val r = b.right + (size.width - b.right) * fr
        val bt = b.bottom + (size.height - b.bottom) * fr
        if (r > l && bt > t) {
            val edge = (1f - fr).coerceIn(0f, 1f)
            if (edge > 0.02f) drawRect(BrutalistPalette.Ink.copy(alpha = edge), Offset(l + 6.dp.toPx(), t + 6.dp.toPx()), Size(r - l, bt - t))
            clipRect(l, t, r, bt) { this@drawWithContent.drawContent() }
            if (edge > 0.02f) drawRect(BrutalistPalette.Ink.copy(alpha = edge), Offset(l, t), Size(r - l, bt - t), style = Stroke(3.dp.toPx()))
        }
    }) { StarryBackdrop() }
}

// Makes a view end above the keyboard. Only the part of the keyboard that really covers the view counts: the tab bar below the
// tab is covered by the keyboard too, so a plain "keyboard padding" would take too much space away.
@Composable
private fun Modifier.avoidKeyboard(): Modifier {
    val view = LocalView.current
    val ime = WindowInsets.ime
    var bottom by remember { mutableFloatStateOf(0f) }
    return this.onGloballyPositioned { bottom = it.boundsInWindow().bottom }
        .layout { measurable, c ->
            val imeTop = view.rootView.height - ime.getBottom(this)
            val covered = (bottom - imeTop).coerceAtLeast(0f).roundToInt().coerceAtMost(c.maxHeight)
            val h = (c.maxHeight - covered).coerceAtLeast(0)
            val pl = measurable.measure(Constraints.fixed(c.maxWidth, h))
            layout(c.maxWidth, h) { pl.place(0, 0) }
        }
}

// The small box in the middle of the tab (the intro, or the PIN). It reports where it is, so the sky can grow out of it.
@Composable
private fun SmallBox(ui: WellbeingUi, fade: () -> Float = { 1f }, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().avoidKeyboard(), contentAlignment = Alignment.Center) {
        Box(Modifier.widthIn(max = 300.dp).fillMaxWidth().heightIn(max = 360.dp).fillMaxHeight()
            .onGloballyPositioned { ui.rect = it.boundsInWindow() }
            .graphicsLayer { alpha = fade() }) { content() }
    }
}

// ================= the tab =================
// The content of the Wellbeing tab in the bottom bar.
// Off: a small box with a short intro and the button that turns it on (you choose a PIN first). On: a small box with the PIN, then,
// after unlocking, the space itself with the sky growing out of the box. Leaving the tab locks it again.
// onBadDay: returns true when the rest day was counted. onTransfer: puts a quest on the main board, returns true when it worked.
@Composable
fun WellbeingTab(p: Pal, user: String, prefs: SharedPreferences, ui: WellbeingUi, f: androidx.compose.runtime.State<Float>,
                 onBadDay: () -> Boolean, onTransfer: (String, Int, Int) -> Boolean) {
    var on by remember { mutableStateOf(Wellbeing.isOn(prefs, user)) }
    var showSetup by remember { mutableStateOf(false) }
    var showOff by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        if (!on) {
            SmallBox(ui) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(tx("Wellbeing space"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Card2(p, Modifier.fillMaxWidth()) {
                        Text(tx("A private place for notes and gentle quests. Off until you turn it on, locked with its own 4-digit PIN, and kept apart from the main game."),
                            color = p.muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(tx("You choose a PIN first. Nothing here is sent anywhere."), color = p.ink, fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        LqButton(onClick = { showSetup = true }, color = p.xp, onColor = p.bg) {
                            Text(tx("Turn on wellbeing space"), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        } else {
            WellbeingBody(p, user, prefs, ui, f, onTurnOff = { showOff = true }, onWiped = { on = false; ui.unlocked = false },
                onBadDay = onBadDay, onTransfer = onTransfer)
        }
    }
    if (showSetup) PinDialog(p, tx("Choose a PIN"), tx("Pick 4 digits you will remember. If you forget it, the only way back in is to delete this space."), true,
        onCancel = { showSetup = false }) { pin ->
        Wellbeing.setPin(prefs, user, pin)
        Wellbeing.setOn(prefs, user, true)
        on = true
        ui.unlocked = true
        showSetup = false
        null
    }
    if (showOff) PinDialog(p, tx("Enter your PIN"), tx("Turning this off hides the space. Your notes and quests stay saved."), false,
        onCancel = { showOff = false }) { pin ->
        if (Wellbeing.checkPin(prefs, user, pin)) { Wellbeing.setOn(prefs, user, false); on = false; ui.unlocked = false; showOff = false; null }
        else tx("That PIN is not right.")
    }
}

// ================= the space itself =================
@Composable
private fun WellbeingBody(p: Pal, user: String, prefs: SharedPreferences, ui: WellbeingUi, f: androidx.compose.runtime.State<Float>,
                          onTurnOff: () -> Unit, onWiped: () -> Unit,
                          onBadDay: () -> Boolean, onTransfer: (String, Int, Int) -> Boolean) {
    // The PIN box shows while the box is small. The space itself shows (and fades in) once the box is growing.
    val showContent by remember { derivedStateOf { f.value > 0.3f } }
    var pin by remember { mutableStateOf("") }
    var lockErr by remember { mutableStateOf("") }
    var forgotArmed by remember { mutableStateOf(false) }
    var wipeArmed by remember { mutableStateOf(false) }
    var section by remember { mutableIntStateOf(0) }          // 0 = quests, 1 = notes
    var restedToday by remember { mutableStateOf(Wellbeing.badDayDone(prefs, user)) }
    var quests by remember { mutableStateOf(Wellbeing.quests(prefs, user)) }
    var notes by remember { mutableStateOf(Wellbeing.notes(prefs, user)) }
    var draft by remember { mutableStateOf("") }
    var proofPick by remember { mutableIntStateOf(NOTE) }
    var flag by remember { mutableStateOf<SafetyFlag?>(null) }
    var info by remember { mutableStateOf("") }
    var noteDraft by remember { mutableStateOf("") }
    var support by remember { mutableStateOf(false) }
    LaunchedEffect(forgotArmed) { if (forgotArmed) { delay(3000); forgotArmed = false } }
    LaunchedEffect(wipeArmed) { if (wipeArmed) { delay(3000); wipeArmed = false } }

    fun addQuest(title: String, proof: Int, param: Int, mine: Boolean) {
        val t = title.trim()
        if (t.length < 3) { info = tx("Write a few more words first."); return }
        val f = SafetyCheck.check(t)
        if (f != null) { flag = f; info = ""; return }
        flag = null
        info = ""
        quests = listOf(MhQuest(System.currentTimeMillis(), t, proof, param, mine)) + quests
        Wellbeing.saveQuests(prefs, user, quests)
    }

    fun generate() {
        val have = quests.map { it.title }.toSet()
        val pool = SAFE_QUESTS.filter { it.first !in have && SafetyCheck.check(it.first) == null }
        if (pool.isEmpty()) { info = tx("You already have all of the ideas. Delete one to get new ones."); return }
        val t = pool.random()
        addQuest(t.first, t.second, t.third, false)
    }

    if (!showContent) {
        SmallBox(ui, { (1f - f.value / 0.3f).coerceIn(0f, 1f) }) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tx("Wellbeing space"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                Text(tx("Enter your 4-digit PIN"), color = p.muted, fontSize = 14.sp)
                OutlinedTextField(value = pin, onValueChange = { v -> if (v.length <= 4 && v.all { it.isDigit() }) pin = v }, singleLine = true,
                    label = { Text(tx("PIN")) }, visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), modifier = Modifier.fillMaxWidth())
                if (lockErr.isNotEmpty()) Text(lockErr, color = p.cat[0], fontSize = 13.sp)
                LqButton(onClick = {
                    val now = System.currentTimeMillis()
                    if (now < pinLockedUntil) lockErr = tx("Too many tries. Please wait a moment.")
                    else if (Wellbeing.checkPin(prefs, user, pin)) { pinFails = 0; ui.unlocked = true; lockErr = ""; pin = "" }
                    else {
                        pinFails++
                        if (pinFails >= 5) { pinLockedUntil = now + 30_000L; pinFails = 0; lockErr = tx("Too many tries. Please wait a moment.") }
                        else lockErr = tx("That PIN is not right.")
                        pin = ""
                    }
                }, enabled = pin.length == 4, modifier = Modifier.fillMaxWidth(), color = p.xp, onColor = p.bg) {
                    Text(tx("Unlock"), fontWeight = FontWeight.ExtraBold)
                }
                LqTextButton(onClick = { if (!forgotArmed) forgotArmed = true else { Wellbeing.wipe(prefs, user); onWiped() } }) {
                    Text(if (forgotArmed) tx("Tap again to delete everything in this space") else tx("Forgot your PIN? Delete this space"), color = p.cat[0])
                }
            }
        }
    } else {
        LazyColumn(Modifier.fillMaxSize().avoidKeyboard().graphicsLayer { alpha = ((f.value - 0.3f) / 0.5f).coerceIn(0f, 1f) },
            contentPadding = PaddingValues(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(tx("Wellbeing space"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 22.sp, modifier = Modifier.weight(1f))
                    LqTextButton(onClick = { ui.unlocked = false; pin = ""; lockErr = "" }) { Text(tx("Lock"), color = p.xp, fontWeight = FontWeight.Bold) }
                }
                Text(tx("Private to you. Locked with your PIN and kept out of backup files."), color = p.muted, fontSize = 12.sp)
            }
            // The bad day button
            item {
                Card2(p, Modifier.fillMaxWidth(), border = p.cat[2]) {
                    Text(tx("Bad day?"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    Text(tx("Rest is allowed. Tap once a day: you get +10 XP and your streak stays safe, even if you do nothing else."),
                        color = p.muted, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    LqButton(onClick = { if (!restedToday && onBadDay()) restedToday = true }, enabled = !restedToday, color = p.cat[2], onColor = p.onCat,
                        disabledColor = p.line, disabledOn = p.ink) {
                        Text(if (restedToday) "\u2713 " + tx("Rest day counted. Your streak is safe.") else tx("I am having a bad day"), fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LqChip(selected = section == 0, onClick = { section = 0 }, label = { Text(tx("Quests")) })
                    LqChip(selected = section == 1, onClick = { section = 1 }, label = { Text(tx("Notes")) })
                }
            }
            if (section == 0) {
                item {
                    Card2(p, Modifier.fillMaxWidth()) {
                        Text(tx("Gentle quests"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(tx("Write your own or get an idea. Every quest is checked for safety before it is saved."), color = p.muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = draft, onValueChange = { if (it.length <= 80) { draft = it; if (flag != null) flag = null } },
                            label = { Text(tx("Your own quest")) }, minLines = 2, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            LqChip(selected = proofPick == NOTE, onClick = { proofPick = NOTE }, label = { Text(tx("Note")) })
                            LqChip(selected = proofPick == TIMER, onClick = { proofPick = TIMER }, label = { Text(tx("Timer 20 min")) })
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LqButton(onClick = {
                                addQuest(draft, proofPick, if (proofPick == TIMER) 20 else 40, true)
                                if (flag == null && draft.trim().length >= 3) draft = ""
                            }, color = p.xp, onColor = p.bg) { Text(tx("Check and add"), fontWeight = FontWeight.ExtraBold) }
                            LqOutlinedButton(onClick = { generate() }) { Text(tx("Give me an idea"), color = p.ink) }
                        }
                        if (info.isNotEmpty()) { Spacer(Modifier.height(6.dp)); Text(info, color = p.muted, fontSize = 12.sp) }
                    }
                }
                val f = flag
                if (f != null) item {
                    Card2(p, Modifier.fillMaxWidth(), border = p.cat[3]) {
                        Text(tx("Let us try something gentler"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(f.message, color = p.ink, fontSize = 13.sp)
                        if (f.urgent) {
                            Spacer(Modifier.height(6.dp))
                            Text(tx("If you might hurt yourself or feel unsafe right now, please contact your local emergency number or a crisis line in your country, or go to someone near you."),
                                color = p.cat[0], fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(tx("Try this instead:"), color = p.muted, fontSize = 12.sp)
                        Text(f.alternative, color = p.xp, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            LqButton(onClick = { addQuest(f.alternative, f.altProof, f.altParam, false); draft = "" }, color = p.xp, onColor = p.bg) {
                                Text(tx("Use this idea"), fontWeight = FontWeight.ExtraBold)
                            }
                            LqOutlinedButton(onClick = { flag = null }) { Text(tx("Dismiss"), color = p.ink) }
                        }
                    }
                }
                if (quests.isEmpty()) item { Text(tx("No quests yet. Add your own or ask for an idea."), color = p.muted, fontSize = 13.sp) }
                items(quests, key = { "q" + it.id }) { q ->
                    Card2(p, Modifier.fillMaxWidth()) {
                        Text(q.title, color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(mhProofText(q.proof, q.param) + " \u00B7 20 XP", color = p.muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LqButton(onClick = {
                                info = if (onTransfer(q.title, q.proof, q.param)) tx("Added to your quest board. The title will show there and in History.")
                                else tx("That quest could not be added. It may already be on the board.")
                            }, color = p.cat[2], onColor = p.onCat) { Text(tx("Send to quest board"), fontWeight = FontWeight.ExtraBold) }
                            LqTextButton(onClick = {
                                quests = quests.filter { it.id != q.id }
                                Wellbeing.saveQuests(prefs, user, quests)
                            }) { Text("\u00D7", color = p.muted, fontSize = 20.sp) }
                        }
                    }
                }
            } else {
                item {
                    Card2(p, Modifier.fillMaxWidth()) {
                        Text(tx("Private notes"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                        Text(tx("Write whatever you need. Notes are never checked or blocked."), color = p.muted, fontSize = 12.sp)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(value = noteDraft, onValueChange = { noteDraft = it }, label = { Text(tx("How are you feeling?")) },
                            minLines = 4, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(8.dp))
                        LqButton(onClick = {
                            val t = noteDraft.trim()
                            if (t.isNotEmpty()) {
                                notes = listOf(MhNote(System.currentTimeMillis(), System.currentTimeMillis(), t)) + notes
                                Wellbeing.saveNotes(prefs, user, notes)
                                support = SafetyCheck.needsSupport(t)
                                noteDraft = ""
                            }
                        }, enabled = noteDraft.isNotBlank(), color = p.xp, onColor = p.bg) { Text(tx("Save note"), fontWeight = FontWeight.ExtraBold) }
                    }
                }
                if (support) item {
                    Card2(p, Modifier.fillMaxWidth(), border = p.cat[3]) {
                        Text(tx("Thank you for writing that down"), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(tx("It sounds like things are really hard right now. You deserve support, and you do not have to face this alone. Please reach out to someone you trust. If you might hurt yourself or feel unsafe, contact your local emergency number or a crisis line in your country right away."),
                            color = p.ink, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        LqOutlinedButton(onClick = { support = false }) { Text(tx("Dismiss"), color = p.ink) }
                    }
                }
                if (notes.isEmpty()) item { Text(tx("No notes yet."), color = p.muted, fontSize = 13.sp) }
                items(notes, key = { "n" + it.id }) { n ->
                    Card2(p, Modifier.fillMaxWidth()) {
                        Text(SimpleDateFormat("d MMM, HH:mm", Locale.getDefault()).format(Date(n.ts)), color = p.muted, fontSize = 11.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(n.text, color = p.ink, fontSize = 14.sp)
                        LqTextButton(onClick = {
                            notes = notes.filter { it.id != n.id }
                            Wellbeing.saveNotes(prefs, user, notes)
                        }) { Text(tx("Delete"), color = p.cat[0], fontSize = 12.sp) }
                    }
                }
            }
            item {
                Card2(p, Modifier.fillMaxWidth()) {
                    Text(tx("Need more support?"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(tx("This space is not therapy. If things feel too heavy, talk to someone you trust or a professional. If you might hurt yourself or feel unsafe, contact your local emergency number or a crisis line in your country right away."),
                        color = p.muted, fontSize = 12.sp)
                }
            }
            item {
                Card2(p, Modifier.fillMaxWidth()) {
                    Text(tx("Turn off wellbeing space"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(tx("Turning this off hides the space. Your notes and quests stay saved."), color = p.muted, fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    LqOutlinedButton(onClick = onTurnOff) { Text(tx("Turn off (keep my data)"), color = p.ink) }
                }
            }
            item {
                LqTextButton(onClick = { if (!wipeArmed) wipeArmed = true else { Wellbeing.wipe(prefs, user); onWiped() } }) {
                    Text(if (wipeArmed) tx("Tap again to delete everything in this space") else tx("Delete everything in this space"), color = p.cat[0])
                }
            }
        }
    }
}