package id.harmonicbars.desktop

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.PlayerVisualStyle

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Harmonic Bars v0.2.0"
    ) {
        HarmonicDesktopShell()
    }
}

@Composable
fun HarmonicDesktopShell() {
    var darkMode by remember { mutableStateOf(true) }
    var style by remember { mutableStateOf(PlayerVisualStyle.GLASS) }
    var selectedNav by remember { mutableIntStateOf(0) }

    val palette = if (darkMode) DesignTokens.GraphiteDarkPalette else DesignTokens.LightPalette
    val canvas = Color(palette.canvasHex)
    val surface1 = Color(palette.surface1Hex)
    val surface2 = Color(palette.surface2Hex)
    val border = Color(palette.hairlineBorderHex)
    val textPrimary = Color(palette.textPrimaryHex)
    val textSecondary = Color(palette.textSecondaryHex)
    val accent = Color(palette.accentHex)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(canvas)
    ) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .fillMaxHeight()
                    .background(surface1)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Harmonic Bars", color = textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                listOf("Beranda", "Putar", "Harmonic Replay", "Pustaka", "Setelan").forEachIndexed { idx, item ->
                    Text(
                        text = item,
                        color = if (selectedNav == idx) accent else textSecondary,
                        fontSize = 14.sp,
                        fontWeight = if (selectedNav == idx) FontWeight.Medium else FontWeight.Normal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { selectedNav = idx }
                            .padding(vertical = 6.dp, horizontal = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                        .background(surface2)
                        .border(1.dp, border, RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                        .clickable { darkMode = !darkMode }
                        .padding(10.dp)
                ) {
                    Text(text = if (darkMode) "Tema: Gelap" else "Tema: Terang", color = textPrimary, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                        .background(surface2)
                        .border(1.dp, border, RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                        .clickable {
                            style = if (style == PlayerVisualStyle.GLASS) PlayerVisualStyle.CLASSIC else PlayerVisualStyle.GLASS
                        }
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (style == PlayerVisualStyle.GLASS) "Gaya: Glass" else "Gaya: Classic",
                        color = accent,
                        fontSize = 12.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(32.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (selectedNav == 2) "Harmonic Replay" else "Windows Desktop v0.2.0",
                        color = textPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Token tema Terang/Gelap dan gaya Glass/Classic tersinkronisasi dari modul core.",
                        color = textSecondary,
                        fontSize = 14.sp
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(surface1)
                .border(1.dp, border)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Sinyal Senja • Harmonic Collective", color = textPrimary, fontSize = 13.sp)
            Text(text = if (style == PlayerVisualStyle.GLASS) "GLASS" else "CLASSIC", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
    }
}
