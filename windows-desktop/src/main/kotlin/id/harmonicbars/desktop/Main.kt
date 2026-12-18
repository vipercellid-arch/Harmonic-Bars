package id.harmonicbars.desktop

import androidx.compose.foundation.background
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

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Harmonic Bars"
    ) {
        HarmonicDesktopShell()
    }
}

@Composable
fun HarmonicDesktopShell() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(DesignTokens.GraphiteCanvasHex))
    ) {
        Row(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .width(240.dp)
                    .fillMaxHeight()
                    .background(Color(DesignTokens.OledBaseHex))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Harmonic Bars",
                    color = Color(DesignTokens.WarmIvoryHex),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(8.dp))
                listOf("Beranda", "Cari", "Pustaka", "Unduhan", "Audio Lab").forEachIndexed { idx, item ->
                    Text(
                        text = item,
                        color = if (idx == 0) Color(DesignTokens.StudioAmberHex) else Color(DesignTokens.MutedAshHex),
                        fontSize = 14.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(32.dp)
            ) {
                Column {
                    Text(
                        text = "Windows Desktop v0.1.0",
                        color = Color(DesignTokens.WarmIvoryHex),
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Siap dihubungkan dengan adapter libmpv/VLC, SMTC media keys, dan system tray.",
                        color = Color(DesignTokens.MutedAshHex),
                        fontSize = 14.sp
                    )
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(Color(DesignTokens.SlateSurface1Hex))
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = "Belum ada lagu diputar", color = Color(DesignTokens.MutedAshHex), fontSize = 13.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
                    .background(Color(DesignTokens.SlateSurface2Hex))
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(text = "Ready", color = Color(DesignTokens.StudioAmberHex), fontSize = 12.sp)
            }
        }
    }
}
