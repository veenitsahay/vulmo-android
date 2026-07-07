package com.vulmo.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vulmo.app.R
import com.vulmo.app.ui.theme.BabyBlue
import com.vulmo.app.ui.theme.White

/**
 * The Vulmo brand lockup — the colored origami-"V" mark on a white rounded tile next to the
 * lowercase `vulmo` wordmark — mirroring the web app's logo (favicon + Navbar). Pass
 * [showWordmark] = false for just the mark.
 */
@Composable
fun VulmoLogo(
    modifier: Modifier = Modifier,
    markSize: Dp = 44.dp,
    textSize: TextUnit = 34.sp,
    showWordmark: Boolean = true,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(markSize)
                .clip(RoundedCornerShape(markSize * 0.22f))
                .background(White)
                .border(1.dp, BabyBlue, RoundedCornerShape(markSize * 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(R.drawable.ic_vulmo_v),
                contentDescription = "Vulmo",
                modifier = Modifier.size(markSize * 0.66f),
            )
        }
        if (showWordmark) {
            Spacer(Modifier.width(10.dp))
            Text(
                "vulmo",
                fontSize = textSize,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1).sp,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
