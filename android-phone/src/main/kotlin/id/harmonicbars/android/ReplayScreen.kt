package id.harmonicbars.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.PlayEvent
import id.harmonicbars.core.ReplayEngine
import id.harmonicbars.core.ReplayPeriod

@Composable
fun ReplayScreen(
    events: List<PlayEvent>,
    onShareReplayCard: () -> Unit
) {
    val colors = LocalHarmonicColors.current
    var selectedPeriod by remember { mutableStateOf(ReplayPeriod.THIS_MONTH) }
    val summary = remember(events, selectedPeriod) {
        ReplayEngine.summarize(
            events = events,
            period = selectedPeriod,
            nowEpochMs = System.currentTimeMillis()
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Harmonic Replay",
                    color = colors.textPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.accent)
                        .clickable(onClick = onShareReplayCard)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "Bagikan",
                        color = colors.onAccent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReplayPeriod.entries.forEach { period ->
                    val active = period == selectedPeriod
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (active) colors.surface2 else colors.surface1)
                            .border(
                                width = 1.dp,
                                color = if (active) colors.accent else colors.hairlineBorder,
                                shape = CircleShape
                            )
                            .clickable { selectedPeriod = period }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = period.labelId,
                            color = if (active) colors.accent else colors.textSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ReplayStatCard(
                    label = "Total menit",
                    value = summary.totalMinutes.toString(),
                    modifier = Modifier.weight(1f)
                )
                ReplayStatCard(
                    label = "Putar valid",
                    value = summary.validPlayCount.toString(),
                    modifier = Modifier.weight(1f)
                )
                ReplayStatCard(
                    label = "Streak",
                    value = "${summary.longestStreakDays} hr",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Text(
                text = "Lagu paling sering diputar",
                color = colors.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (summary.topTracks.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
                        .background(colors.surface1)
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
                        .padding(20.dp)
                ) {
                    Text(
                        text = "Putar lagu minimal 30 detik agar statistik Replay mulai tercatat.",
                        color = colors.textSecondary,
                        fontSize = 13.sp
                    )
                }
            }
        } else {
            itemsIndexed(
                items = summary.topTracks,
                key = { idx, item -> "track_${idx}_${item.name}" }
            ) { index, stat ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                        .background(colors.surface1)
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${index + 1}. ${stat.name}",
                            color = colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = stat.subtitle,
                            color = colors.textSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Text(
                        text = "${stat.playCount}x • ${stat.totalMinutes} m",
                        color = colors.accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(96.dp))
        }
    }
}

@Composable
private fun ReplayStatCard(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = LocalHarmonicColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
            .background(colors.surface1)
            .border(1.dp, colors.hairlineBorder, RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
            .padding(16.dp)
    ) {
        Text(text = label, color = colors.textSecondary, fontSize = 12.sp)
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = value, color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}
