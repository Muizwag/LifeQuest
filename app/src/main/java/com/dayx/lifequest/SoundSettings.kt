package com.dayx.lifequest

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.dayx.lifequest.ui.components.BrutalistDialog

// The Settings card for sound effects: a mute switch, a volume slider with - and + buttons, and a boost.
// Boost +1 and +2 play louder versions of every sound. They ask first, because they can be very loud.
@Composable
fun SoundCard(p: Pal) {
    val ctx = LocalContext.current
    var soundOn by remember { Sfx.ensurePrefs(ctx); mutableStateOf(!Sfx.muted) }
    var vol by remember { mutableIntStateOf(Sfx.volumePct) }
    var boost by remember { mutableIntStateOf(Sfx.boost) }
    var asking by remember { mutableIntStateOf(0) }   // 0 = no question, 1 or 2 = the boost the player just picked

    fun setVol(v: Int) {
        val nv = v.coerceIn(0, 100)
        if (nv != vol) {
            vol = nv
            Sfx.setVolumePct(ctx, nv)
            Sfx.play(ctx, Sfx.STREAK)   // a short preview at the new volume
        }
    }

    Card2(p, Modifier.fillMaxWidth()) {
        Text(tx("Sound"), color = p.ink, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        Text(tx("Sound effects for switches, XP and Ultra mode."), color = p.muted, fontSize = 12.sp)
        ToggleRow(p, tx("Sound effects"), tx("Turn all sound effects on or off."), soundOn) { on ->
            soundOn = on
            Sfx.setMuted(ctx, !on)
        }
        Spacer(Modifier.height(10.dp))
        Text(tx("Volume"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            LqTextButton(onClick = { setVol(((vol - 1) / 10) * 10) }) { Text("\u2212", color = p.xp, fontSize = 20.sp) }
            Slider(value = vol.toFloat(),
                onValueChange = { v -> setVol((v / 10f).roundToInt() * 10) },
                valueRange = 0f..100f, steps = 9, modifier = Modifier.weight(1f),
                colors = SliderDefaults.colors(thumbColor = p.xp, activeTrackColor = p.xp, inactiveTrackColor = p.line))
            LqTextButton(onClick = { setVol(((vol / 10) + 1) * 10) }) { Text("+", color = p.xp, fontSize = 20.sp) }
            Spacer(Modifier.width(6.dp))
            Text("$vol%", color = p.xp, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Spacer(Modifier.height(10.dp))
        Text(tx("Boost"), color = p.ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Text(tx("Louder versions of every sound. They can be very loud and a little distorted."), color = p.muted, fontSize = 12.sp)
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LqChip(selected = boost == 0, onClick = { boost = 0; Sfx.setBoost(ctx, 0); Sfx.play(ctx, Sfx.STREAK) }, label = { Text(tx("Off")) })
            LqChip(selected = boost == 1, onClick = { if (boost != 1) asking = 1 }, label = { Text("+1") })
            LqChip(selected = boost == 2, onClick = { if (boost != 2) asking = 2 }, label = { Text("+2") })
        }
        if (boost > 0) {
            Spacer(Modifier.height(6.dp))
            Text(tx("Boost is on. Keep the phone away from your ears."), color = p.cat[0], fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }

    if (asking > 0) {
        BrutalistDialog(onDismissRequest = { asking = 0 }, containerColor = p.surface,
            title = { Text(tx("Turn on boost?"), color = p.ink, fontWeight = FontWeight.ExtraBold) },
            text = {
                Text(tx("Boost makes the sounds much louder and a little distorted. Keep the phone away from your ears, and turn it off if it hurts. Do you really want it?"),
                    color = p.muted)
            },
            confirmButton = {
                LqButton(onClick = {
                    boost = asking
                    Sfx.setBoost(ctx, asking)
                    asking = 0
                    Sfx.play(ctx, Sfx.STREAK)
                }, color = p.xp, onColor = p.bg) { Text(tx("Yes, boost"), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { LqTextButton(onClick = { asking = 0 }) { Text(tx("Cancel"), color = p.muted) } })
    }
}