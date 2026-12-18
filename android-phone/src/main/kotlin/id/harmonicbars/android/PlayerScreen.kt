package id.harmonicbars.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.PlayerVisualStyle

@Composable
fun PlayerScreen(
    onOpenAppearance: () -> Unit,
    onOpenLyricsSheet: () -> Unit
) {
    val colors = LocalHarmonicColors.current
    val appearance = LocalHarmonicAppearance.current
    val isGlass = appearance.playerStyle == PlayerVisualStyle.GLASS && !appearance.reduceBlur
    var isPlaying by remember { mutableStateOf(true) }

    val backdropBrush = if (isGlass) {
        Brush.verticalGradient(
            colors = listOf(
                colors.accent.copy(alpha = if (colors.isDark) 0.24f else 0.16f),
                colors.canvas
            )
        )
    } else {
        Brush.verticalGradient(colors = listOf(colors.canvas, colors.canvas))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(backdropBrush)
            .padding(horizontal = 24.dp, vertical = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isGlass) "Mode Glass" else "Mode Classic",
                color = colors.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (isGlass) colors.glassFill else colors.surface2)
                    .border(1.dp, colors.hairlineBorder, CircleShape)
                    .clickable(onClick = onOpenAppearance)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = "Tampilan", color = colors.textPrimary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Album artwork slot
        Box(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(if (isGlass) 24.dp else 14.dp))
                .background(colors.surface1)
                .border(1.dp, colors.hairlineBorder, RoundedCornerShape(if (isGlass) 24.dp else 14.dp)),
            contentAlignment = Alignment.Center
        ) {
            HarmonicBarsMark(scale = 1.8f)
        }

        Spacer(modifier = Modifier.height(28.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Sinyal Senja",
                color = colors.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Contoh Track • FLAC 24-bit / 96 kHz",
                color = colors.textSecondary,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Progress bar
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(colors.surface2)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.42f)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "01:48", color = colors.textMuted, fontSize = 12.sp)
                Text(text = "04:12", color = colors.textMuted, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransportPill(label = "Prev", isGlass = isGlass, onClick = {})
            Box(
                modifier = Modifier
                    .width(96.dp)
                    .height(52.dp)
                    .clip(CircleShape)
                    .background(colors.accent)
                    .clickable { isPlaying = !isPlaying },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (isPlaying) "Jeda" else "Putar",
                    color = colors.onAccent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            TransportPill(label = "Next", isGlass = isGlass, onClick = {})
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
                .background(if (isGlass) colors.glassFill else colors.surface1)
                .border(1.dp, colors.hairlineBorder, RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
                .clickable(onClick = onOpenLyricsSheet)
                .padding(16.dp)
        ) {
            Text(
                text = "Buka lirik tersinkronisasi (pop-up zoom-out)",
                color = colors.textSecondary,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
private fun TransportPill(label: String, isGlass: Boolean, onClick: () -> Unit) {
    val colors = LocalHarmonicColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(if (isGlass) colors.glassFill else colors.surface2)
            .border(1.dp, colors.hairlineBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(text = label, color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
