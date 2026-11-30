// From Uiverse.io by WattoRex - https://uiverse.io/WattoRex/odd-fish-37
// MIT License, Copyright (c) WattoRex (Valentin Manier)
//
// Brutalist horizontal quest card for Life Quest. The profile card of the Uiverse element was reshaped into a quest card:
//   .card-profile border + box-shadow   a 4 dp #0A0A0A border and a hard 6 dp offset shadow with no blur, sharp corners
//   .prof-photo (yellow, stripes)       the left block: diagonal 45 degree stripes at 12% alpha, a black icon box,
//                                       a black tier tag and an oversized watermark of the category code
//   .prof-status-badge                  the status badge (Active / Timer / Proven) with its own hard shadow
//   .prof-bio (red left border)         the short quest description (how to prove it) with a thick #E8180A left border
//   .prof-stats                         the strip of cells under the card: XP reward and proof kind
//   .prof-btn                           the action key. It inverts its colours and slides into its hard shadow when pressed
// The card keeps the same state, callbacks and data wiring as the old QuestCard.
// Graphics setting: with "Background glows" off (Low) the stripes and the watermark are not drawn and the card is flat.
// Text never gets cut off: titles, tags and labels wrap onto more lines and the card grows taller.
package com.dayx.lifequest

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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dayx.lifequest.ui.components.LocalBrutalistShadow

// true = use this card for the quests. false = go back to the old glass card.
const val BRUTALIST_CARDS = true

// false = dark slate surface (blends with the app). true = the light #F5F5F0 surface of the original element.
const val BRUTALIST_LIGHT_SURFACE = false

private val BR_INK = Color(0xFF0A0A0A)
private val BR_YELLOW = Color(0xFFF5E642)
private val BR_GREEN = Color(0xFF00E060)
private val BR_RED = Color(0xFFE8180A)
private val BR_PAPER = Color(0xFFF5F5F0)
private val BR_SLATE = Color(0xFF141418)
private val BR_MUTED = Color(0xFFA8A49A)
private val BR_DISABLED = Color(0xFF2A2A30)
private val BR_SURFACE = if (BRUTALIST_LIGHT_SURFACE) BR_PAPER else BR_SLATE
private val BR_TEXT = if (BRUTALIST_LIGHT_SURFACE) BR_INK else BR_PAPER

// Repeating 45 degree stripes, 2 dp wide and 10 dp apart (measured across the stripes), like the CSS repeating-linear-gradient.
@Composable
fun QuestDiagonalStripes(modifier: Modifier = Modifier, alpha: Float = 0.12f) {
    Canvas(modifier) {
        val gap = 10.dp.toPx() * 1.4142f
        val sw = 2.dp.toPx()
        val c = Color.Black.copy(alpha = alpha)
        var x = -size.height
        while (x < size.width) {
            drawLine(c, Offset(x, 0f), Offset(x + size.height, size.height), strokeWidth = sw)
            x += gap
        }
    }
}

// The status badge: a bordered label with a hard shadow.
@Composable
private fun QuestStatusBadge(text: String, bg: Color, fg: Color) {
    val sh = 3.dp
    Box(Modifier.padding(end = sh, bottom = sh)) {
        Box(Modifier.matchParentSize().offset(sh, sh).background(BR_INK))
        Text(text.uppercase(), color = fg, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
            modifier = Modifier.background(bg).border(3.dp, BR_INK).padding(horizontal = 6.dp, vertical = 3.dp))
    }
}

// Removes a personal quest.
@Composable
private fun QuestRemoveBox(onRemove: () -> Unit) {
    val tap = rememberTap()
    Box(Modifier.size(26.dp).background(BR_RED).border(3.dp, BR_INK).clickable(role = Role.Button) { tap(); onRemove() },
        contentAlignment = Alignment.Center) {
        Text("\u00D7", color = BR_PAPER, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
    }
}

// One cell of the strip under the card: a big value and a small label.
@Composable
private fun QuestStatCell(value: String, label: String, valueColor: Color, modifier: Modifier = Modifier) {
    Column(modifier.padding(horizontal = 6.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center) {
        Text(value, color = valueColor, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(label.uppercase(), color = BR_MUTED, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
    }
}

// The action key. Yellow with black text and a hard shadow. Pressed: the colours invert and the key slides into its shadow.
@Composable
private fun QuestActionKey(label: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val tap = rememberTap()
    val anim = LocalCfg.current.anim
    val sh = 4.dp
    val push by animateFloatAsState(if (pressed && enabled) 1f else 0f, tween(if (anim) 60 else 0), label = "brutalPush")
    val bg = if (!enabled) BR_DISABLED else if (pressed) BR_INK else BR_YELLOW
    val fg = if (!enabled) BR_MUTED else if (pressed) BR_YELLOW else BR_INK
    Box(modifier.padding(end = sh, bottom = sh)) {
        if (enabled) Box(Modifier.matchParentSize().offset(sh, sh).background(BR_INK))
        Box(Modifier.fillMaxSize()
            .graphicsLayer { translationX = push * sh.toPx(); translationY = push * sh.toPx() }
            .background(bg).border(3.dp, BR_INK)
            .clickable(interactionSource = src, indication = null, enabled = enabled, role = Role.Button) { tap(); onClick() },
            contentAlignment = Alignment.Center) {
            Text(label, color = fg, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 4.dp))
        }
    }
}

// One quest, horizontal: [ left block | title, tag, status, description ] over [ XP | proof | action key ].
// Same inputs as the old QuestCard, so it plugs into the same list. flash() is the gold pulse on completion.
@Composable
fun BrutalistQuestCard(p: Pal, q: Quest, idx: Int, running: Boolean, label: String, flash: () -> Float, glows: Boolean,
                       onProve: () -> Unit, onRemove: () -> Unit, badge: String? = null) {
    val tierTxt = if (q.id.startsWith("test")) "TEST" else if (q.custom) tx("Personal") else tierName(q.tier)
    val tag = (catName(q.cat) + " \u00B7 " + tierTxt).uppercase()
    val blockColor = if (q.done) BR_GREEN else BR_YELLOW
    val statusText = if (q.done) tx("Proven") else if (running) tx("Timer") else tx("Active")
    val statusBg = if (q.done) BR_GREEN else if (running) BR_RED else BR_YELLOW
    val statusFg = if (running && !q.done) BR_PAPER else BR_INK
    val proofValue = when (q.proof) { TIMER -> "${q.param}m"; NOTE -> "${q.param}+"; else -> "\uD83D\uDCF7" }
    val shadow = 6.dp
    Box(Modifier.popIn(idx * 45)
        .fillMaxWidth()
        .then(if (q.done) Modifier.alpha(0.72f) else Modifier)
        .graphicsLayer { val f = flash(); scaleX = 1f + 0.02f * f; scaleY = 1f + 0.02f * f }
        .padding(end = shadow, bottom = shadow)) {
        Box(Modifier.matchParentSize().offset(shadow, shadow).background(LocalBrutalistShadow.current))
        Column(Modifier.fillMaxWidth().background(BR_SURFACE).border(4.dp, BR_INK).padding(4.dp)
            .drawWithContent {
                drawContent()
                val f = flash()
                if (f > 0f) drawRect(BR_YELLOW.copy(alpha = 0.35f * f))
            }) {
            Row(Modifier.fillMaxWidth().heightIn(min = 104.dp).height(IntrinsicSize.Min)) {
                // left block: stripes, tier tag, watermark, icon box
                Box(Modifier.width(88.dp).fillMaxHeight().background(blockColor).clipToBounds()) {
                    if (glows) {
                        QuestDiagonalStripes(Modifier.fillMaxSize())
                        Text(catName(q.cat).uppercase().take(2), color = BR_INK.copy(alpha = 0.08f), fontSize = 52.sp,
                            fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false,
                            modifier = Modifier.align(Alignment.BottomEnd).offset(x = 8.dp, y = 10.dp))
                    }
                    Text(tierTxt.uppercase(), color = BR_YELLOW, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp,
                        modifier = Modifier.align(Alignment.TopStart).padding(8.dp).background(BR_INK).padding(horizontal = 5.dp, vertical = 2.dp))
                    Box(Modifier.align(Alignment.BottomStart).size(48.dp).background(BR_INK), contentAlignment = Alignment.Center) {
                        if (q.done) Text("\u2713", color = BR_GREEN, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        else Text(catIcon(q.cat), fontSize = 22.sp)
                    }
                }
                Box(Modifier.width(4.dp).fillMaxHeight().background(BR_INK))
                // main body
                Column(Modifier.weight(1f).padding(start = 12.dp, end = 8.dp, top = 10.dp, bottom = 10.dp)) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f)) {
                            Text(tag, color = BR_MUTED, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                            Spacer(Modifier.height(2.dp))
                            Text(qt(q.title, q.custom), color = BR_TEXT, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold,
                                lineHeight = 19.sp)
                        }
                        Spacer(Modifier.width(6.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            QuestStatusBadge(statusText, statusBg, statusFg)
                            if (badge != null) {
                                Spacer(Modifier.height(4.dp))
                                QuestStatusBadge(badge, Color(0xFFFF1E38), BR_PAPER)
                            }
                            if (q.custom) {
                                Spacer(Modifier.height(6.dp))
                                QuestRemoveBox(onRemove)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(proofLabel(q), color = BR_TEXT.copy(alpha = 0.85f), fontSize = 11.sp, lineHeight = 15.sp,
                        modifier = Modifier.drawBehind { drawRect(BR_RED, size = Size(4.dp.toPx(), size.height)) }.padding(start = 10.dp))
                }
            }
            Box(Modifier.fillMaxWidth().height(3.dp).background(BR_INK))
            // strip: reward, proof kind, action key
            Row(Modifier.fillMaxWidth().heightIn(min = 60.dp).height(IntrinsicSize.Min)) {
                QuestStatCell("+${q.xp}", "XP", if (q.done) BR_GREEN else BR_YELLOW, Modifier.weight(1f).fillMaxHeight())
                Box(Modifier.width(3.dp).fillMaxHeight().background(BR_INK))
                QuestStatCell(proofValue, proofName(q.proof), BR_TEXT, Modifier.weight(1f).fillMaxHeight())
                Box(Modifier.width(3.dp).fillMaxHeight().background(BR_INK))
                Box(Modifier.weight(1.7f).fillMaxHeight().padding(8.dp)) {
                    QuestActionKey(label, !q.done, onProve, Modifier.fillMaxSize())
                }
            }
        }
    }
}