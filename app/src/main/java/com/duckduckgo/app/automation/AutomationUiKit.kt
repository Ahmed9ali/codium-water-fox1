package com.duckduckgo.app.automation

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duckduckgo.common.ui.compose.theme.DuckDuckGoTheme

/**
 * Design tokens for the Automation feature: a calm, premium palette (soft teal, sky, sand, coral).
 * No purple, no hard primaries. Backgrounds and text still follow the app theme (light / dark).
 */
internal object AutoUi {
    val accent = Color(0xFF4FA89B)      // soft teal
    val accentDeep = Color(0xFF3A8D83)  // deeper teal (buttons, gradient start)
    val sky = Color(0xFF6AA7D4)         // soft sky (gradient end)
    val sand = Color(0xFFE6C89A)        // warm sand
    val success = Color(0xFF6FBF9A)     // sea-green
    val danger = Color(0xFFE0877A)      // soft coral
    val warn = Color(0xFFE7B96F)        // amber sand

    val cardRadius = 20.dp
    val buttonRadius = 16.dp

    val gradient: Brush get() = Brush.linearGradient(listOf(accentDeep, sky))
    val softGradient: Brush get() = Brush.linearGradient(listOf(accent.copy(alpha = 0.20f), sky.copy(alpha = 0.10f)))
    val borderGradient: Brush get() = Brush.linearGradient(listOf(accent.copy(alpha = 0.65f), sky.copy(alpha = 0.35f)))

    /** thin divider / outline colour that works on light and dark surfaces */
    @Composable
    fun hairline(): Color = DuckDuckGoTheme.colors.text.secondary.copy(alpha = 0.14f)
}

/** "2 hours ago", "Yesterday", "Nov 27" */
internal fun autoRelativeTime(ms: Long): String = try {
    DateUtils.getRelativeTimeSpanString(ms, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString()
} catch (_: Exception) {
    ""
}

/** rounded square with a soft tinted background and an icon inside */
@Composable
internal fun AutoIconTile(
    iconRes: Int,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = AutoUi.accent,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(tint.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(size * 0.5f),
        )
    }
}

/** rounded square showing one letter (the first letter of a website), like a favicon */
@Composable
internal fun AutoLetterTile(
    letter: String,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(AutoUi.softGradient),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = letter.take(1).uppercase(),
            color = AutoUi.accentDeep,
            fontFamily = VarelaRound,
            fontSize = (size.value * 0.42f).sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** small pill: "3 steps", "Ready", "NEW" */
@Composable
internal fun AutoChip(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = AutoUi.accent,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = VarelaRound,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
internal fun AutoDot(color: Color, size: Dp = 8.dp, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(size).clip(CircleShape).background(color))
}
