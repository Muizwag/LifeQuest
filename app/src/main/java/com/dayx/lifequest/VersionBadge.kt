package com.dayx.lifequest

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// The version shown in the badge. Change it here when you release a new version.
const val APP_VERSION = "v1.0.0"

// A tiny, quiet version tag for the bottom of Settings: pixel font, muted colour, hard 2 dp border like the rest of the app.
// It has no safe-area padding of its own because it sits inside the Settings list, and the list already stays clear of the
// tab bar and the system bars.
@Composable
fun VersionBadge(p: Pal, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp), horizontalArrangement = Arrangement.Center) {
        Text(APP_VERSION, color = p.muted.copy(alpha = 0.55f), fontSize = 10.sp, fontFamily = PixelFont, fontWeight = FontWeight.Normal,
            maxLines = 1, softWrap = false,
            modifier = Modifier.border(2.dp, p.line.copy(alpha = 0.6f)).padding(horizontal = 6.dp, vertical = 2.dp))
    }
}