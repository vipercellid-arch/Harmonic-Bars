package id.harmonicbars.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.PlayEvent
import id.harmonicbars.core.PlayerVisualStyle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var appearance by remember { mutableStateOf(HarmonicAppearanceState()) }
            HarmonicTheme(appearance = appearance) {
                PopupSheetHost {
                    HarmonicAppShell(
                        appearance = appearance,
                        onUpdateAppearance = { appearance = it }
                    )
                }
            }
        }
    }
}

@Composable
fun HarmonicAppShell(
    appearance: HarmonicAppearanceState,
    onUpdateAppearance: (HarmonicAppearanceState) -> Unit
) {
    val colors = LocalHarmonicColors.current
    val sheetController = LocalPopupSheetController.current
    var selectedTab by remember { mutableIntStateOf(0) }

    val sampleEvents = remember {
        val now = System.currentTimeMillis()
        listOf(
            PlayEvent("t1", "Sinyal Senja", "Harmonic Collective", "Studio Sessions", 215_000L, 252_000L, now - 3_600_000L, 20261218, 21),
            PlayEvent("t1", "Sinyal Senja", "Harmonic Collective", "Studio Sessions", 252_000L, 252_000L, now - 86_400_000L, 20261217, 21),
            PlayEvent("t2", "Ruang Tenang", "Nada Timur", "Akustik Malam", 198_000L, 240_000L, now - 172_800_000L, 20261216, 22),
            PlayEvent("t3", "Alur Kota", "Malam Proyek", "Analogue Tape", 180_000L, 210_000L, now - 259_200_000L, 20261215, 20)
        )
    }

    val openAppearanceSheet: () -> Unit = {
        sheetController.show(
            SheetEntry(
                id = "appearance",
                title = "Tampilan & Tema"
            ) { _, _, _ ->
                AppearanceSettingsContent(current = appearance, onChange = onUpdateAppearance)
            }
        )
    }

    val openLyricsSheet: () -> Unit = {
        sheetController.show(
            SheetEntry(
                id = "lyrics",
                title = "Lirik Tersinkronisasi",
                allowExpand = true
            ) { _, _, _ ->
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Baris aktif mengikuti ketukan dengan transisi tenang.", color = colors.accent, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Text(text = "Provider fallback: LRCLIB, LyricsPlus, BetterLyrics, KuGou.", color = colors.textSecondary, fontSize = 14.sp)
                }
            }
        )
    }

    val openReplayShareSheet: () -> Unit = {
        sheetController.show(
            SheetEntry(
                id = "replay_share",
                title = "Kartu Harmonic Replay"
            ) { _, _, _ ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.canvas)
                        .border(1.dp, colors.hairlineBorder, RoundedCornerShape(18.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HarmonicBarsMark()
                    Text(text = "Harmonic Replay", color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    Text(text = "4 putar valid • 3 hari streak • puncak jam 21:00", color = colors.textSecondary, fontSize = 13.sp)
                    Text(text = "Top 1: Sinyal Senja — Harmonic Collective", color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.canvas)
    ) {
        when (selectedTab) {
            0 -> HarmonicPhoneHome(
                onOpenAppearance = openAppearanceSheet,
                onOpenReplay = { selectedTab = 2 }
            )
            1 -> PlayerScreen(
                onOpenAppearance = openAppearanceSheet,
                onOpenLyricsSheet = openLyricsSheet
            )
            2 -> ReplayScreen(
                events = sampleEvents,
                onShareReplayCard = openReplayShareSheet
            )
            else -> Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = "Setelan", color = colors.textPrimary, fontSize = 24.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(16.dp))
                AppearanceSettingsContent(current = appearance, onChange = onUpdateAppearance)
            }
        }

        val isGlass = appearance.playerStyle == PlayerVisualStyle.GLASS && !appearance.reduceBlur
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp, vertical = 18.dp)
                .fillMaxWidth()
                .height(DesignTokens.PhoneBottomPillHeightDp.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(if (isGlass) colors.glassFill else colors.surface2)
                .border(1.dp, colors.hairlineBorder, RoundedCornerShape(32.dp))
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val labels = listOf("Beranda", "Putar", "Replay", "Setelan")
            labels.forEachIndexed { idx, label ->
                Text(
                    text = label,
                    color = if (selectedTab == idx) colors.accent else colors.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = if (selectedTab == idx) FontWeight.Medium else FontWeight.Normal,
                    modifier = Modifier
                        .clickable { selectedTab = idx }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun HarmonicPhoneHome(
    onOpenAppearance: () -> Unit,
    onOpenReplay: () -> Unit
) {
    val colors = LocalHarmonicColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            HarmonicBarsMark()
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(colors.surface2)
                    .border(1.dp, colors.hairlineBorder, RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenAppearance)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(text = "Tema & Gaya", color = colors.textPrimary, fontSize = 12.sp)
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "Harmonic Bars",
            color = colors.textPrimary,
            fontSize = 26.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "v0.2.0 • Mode Glass/Classic, Terang/Gelap & Replay",
            color = colors.textSecondary,
            fontSize = 14.sp
        )
        Spacer(modifier = Modifier.height(24.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
                .background(colors.surface1)
                .border(1.dp, colors.hairlineBorder, RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp))
                .clickable(onClick = onOpenReplay)
                .padding(20.dp)
        ) {
            Column {
                Text(
                    text = "Harmonic Replay siap dibuka",
                    color = colors.textPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Pantau total menit, streak harian, lagu teratas, dan bagikan kartu ringkasan.",
                    color = colors.textSecondary,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun HarmonicBarsMark(scale: Float = 1f) {
    val colors = LocalHarmonicColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy((4 * scale).dp)
    ) {
        Box(modifier = Modifier.width((6 * scale).dp).height((16 * scale).dp).clip(RoundedCornerShape((3 * scale).dp)).background(colors.textPrimary))
        Box(modifier = Modifier.width((6 * scale).dp).height((32 * scale).dp).clip(RoundedCornerShape((3 * scale).dp)).background(colors.accent))
        Box(modifier = Modifier.width((6 * scale).dp).height((24 * scale).dp).clip(RoundedCornerShape((3 * scale).dp)).background(colors.textPrimary))
        Box(modifier = Modifier.width((6 * scale).dp).height((16 * scale).dp).clip(RoundedCornerShape((3 * scale).dp)).background(colors.textPrimary))
    }
}
