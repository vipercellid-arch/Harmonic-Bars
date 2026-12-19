package com.music.bitchord.harmonic

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Animated 4-bar Harmonic Bars equalizer mark for splash & onboarding screens.
 * Colors follow Konsep B: Warm Ivory (#F2EFE9) + focal Studio Amber (#D4A359).
 */
@Composable
fun HarmonicAnimatedBars(
    modifier: Modifier = Modifier,
    height: Dp = 64.dp,
    barWidth: Dp = 10.dp,
    spacing: Dp = 7.dp,
) {
    val transition = rememberInfiniteTransition(label = "harmonic_bars_pulse")
    val bar1 by transition.animateFloat(
        initialValue = 0.34f,
        targetValue = 0.72f,
        animationSpec = infiniteRepeatable(tween(680, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar1",
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.96f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(tween(560, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar2",
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.52f,
        targetValue = 0.88f,
        animationSpec = infiniteRepeatable(tween(620, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar3",
    )
    val bar4 by transition.animateFloat(
        initialValue = 0.68f,
        targetValue = 0.30f,
        animationSpec = infiniteRepeatable(tween(740, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bar4",
    )

    val ivory = Color(0xFFF2EFE9)
    val amber = Color(0xFFD4A359)
    val fractions = listOf(bar1 to ivory, bar2 to amber, bar3 to ivory, bar4 to ivory)

    Row(
        modifier = modifier.height(height),
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        fractions.forEach { (frac, color) ->
            Box(
                modifier = Modifier
                    .width(barWidth)
                    .height(height * frac)
                    .clip(RoundedCornerShape(percent = 50))
                    .background(color),
            )
        }
    }
}
