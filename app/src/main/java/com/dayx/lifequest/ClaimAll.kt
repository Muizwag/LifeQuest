package com.dayx.lifequest

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// A card at the top of the Quests tab. It only appears while at least one timer quest has finished its time and is waiting to be claimed.
// Pressing the button claims all of them at once (the work is done by claimAllReady() in MainActivity.kt).
@Composable
fun ClaimAllCard(p: Pal, count: Int, onClaim: () -> Unit) {
    Card2(p, Modifier.fillMaxWidth(), border = p.cat[2]) {
        Text(fmtT(tx("Ready to claim: {0}"), count), color = p.ink, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
        Text(tx("Their timers are finished."), color = p.muted, fontSize = 12.sp)
        Spacer(Modifier.height(8.dp))
        LqButton(onClick = onClaim, color = p.xp, onColor = p.bg) { Text(tx("Claim all"), fontWeight = FontWeight.ExtraBold) }
    }
}