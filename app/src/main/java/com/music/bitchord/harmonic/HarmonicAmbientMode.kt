package com.music.bitchord.harmonic

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full-screen Ambient Mode for Harmonic Bars with live digital clock,
 * Indonesian date, animated equalizer mark, and landscape/portrait layout.
 */
@Composable
fun HarmonicAmbientModeDialog(
    onDismiss: () -> Unit,
    trackTitle: String? = null,
    trackArtist: String? = null,
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.screenWidthDp > configuration.screenHeightDp

    var nowMillis by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val timeText = remember(nowMillis / 1000L) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateText = remember(nowMillis / 60_000L) {
        SimpleDateFormat("EEEE, d MMMM yyyy", Locale("id", "ID")).format(Date(nowMillis))
    }

    val amber = Color(0xFFD4A359)
    val ivory = Color(0xFFF2EFE9)
    val bgBrush = Brush.verticalGradient(
        colors = listOf(Color(0xFF151413), Color(0xFF1E1913), Color(0xFF0E0D0C)),
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
        ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgBrush)
                .clickable(onClick = onDismiss)
                .padding(horizontal = 28.dp, vertical = 24.dp),
        ) {
            // Subtle close pill at top-right
            Surface(
                color = Color.White.copy(alpha = 0.08f),
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .clickable(onClick = onDismiss),
            ) {
                Text(
                    text = "Tutup",
                    color = ivory.copy(alpha = 0.85f),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                )
            }

            if (isLandscape) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = timeText,
                            fontSize = 86.sp,
                            fontWeight = FontWeight.Light,
                            color = ivory,
                            letterSpacing = (-2).sp,
                        )
                        Text(
                            text = dateText,
                            fontSize = 16.sp,
                            color = amber.copy(alpha = 0.9f),
                        )
                    }
                    AmbientNowPlayingCard(
                        trackTitle = trackTitle,
                        trackArtist = trackArtist,
                        ivory = ivory,
                        amber = amber,
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = timeText,
                        fontSize = 76.sp,
                        fontWeight = FontWeight.Light,
                        color = ivory,
                        letterSpacing = (-2).sp,
                    )
                    Text(
                        text = dateText,
                        fontSize = 15.sp,
                        color = amber.copy(alpha = 0.9f),
                    )
                    Spacer(modifier = Modifier.height(36.dp))
                    AmbientNowPlayingCard(
                        trackTitle = trackTitle,
                        trackArtist = trackArtist,
                        ivory = ivory,
                        amber = amber,
                    )
                }
            }

            Text(
                text = "Ketuk layar mana saja untuk keluar dari Mode Ambient",
                fontSize = 11.sp,
                color = ivory.copy(alpha = 0.42f),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
            )
        }
    }
}

@Composable
private fun AmbientNowPlayingCard(
    trackTitle: String?,
    trackArtist: String?,
    ivory: Color,
    amber: Color,
) {
    Surface(
        color = Color(0xFF1E1C1A).copy(alpha = 0.85f),
        shape = RoundedCornerShape(24.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 32.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            HarmonicAnimatedBars(
                height = 54.dp,
                barWidth = 9.dp,
                spacing = 7.dp,
            )
            Text(
                text = trackTitle ?: "Harmonic Bars",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = ivory,
                textAlign = TextAlign.Center,
            )
            Text(
                text = trackArtist ?: "Mode Ambient Aktif",
                fontSize = 13.sp,
                color = amber.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
            )
        }
    }
}
