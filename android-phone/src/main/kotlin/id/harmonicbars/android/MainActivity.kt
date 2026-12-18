package id.harmonicbars.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HarmonicTheme {
                HarmonicPhoneHome()
            }
        }
    }
}

@Composable
fun HarmonicPhoneHome() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(DesignTokens.OledBaseHex))
            .padding(horizontal = 20.dp, vertical = 28.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HarmonicBarsMark()
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "Harmonic Bars",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "v0.1.0 scaffold siap untuk Android Phone & Tablet",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(28.dp))
            Surface(
                color = Color(DesignTokens.SlateSurface1Hex),
                shape = RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Sekarang siap disambungkan",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Modul inti AudioEngine, CatalogSource, LyricsEngine, dan LibraryStore siap diisi adapter Media3.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Placeholder floating bottom pill matching OLED standard
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(DesignTokens.PhoneBottomPillHeightDp.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(DesignTokens.SlateSurface2Hex))
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Beranda", color = Color(DesignTokens.StudioAmberHex), fontSize = 13.sp)
            Text(text = "Cari", color = Color(DesignTokens.MutedAshHex), fontSize = 13.sp)
            Text(text = "Pustaka", color = Color(DesignTokens.MutedAshHex), fontSize = 13.sp)
            Text(text = "Setelan", color = Color(DesignTokens.MutedAshHex), fontSize = 13.sp)
        }
    }
}

@Composable
fun HarmonicBarsMark() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier = Modifier.width(6.dp).height(16.dp).clip(RoundedCornerShape(3.dp)).background(Color(DesignTokens.WarmIvoryHex)))
        Box(modifier = Modifier.width(6.dp).height(32.dp).clip(RoundedCornerShape(3.dp)).background(Color(DesignTokens.StudioAmberHex)))
        Box(modifier = Modifier.width(6.dp).height(24.dp).clip(RoundedCornerShape(3.dp)).background(Color(DesignTokens.WarmIvoryHex)))
        Box(modifier = Modifier.width(6.dp).height(16.dp).clip(RoundedCornerShape(3.dp)).background(Color(DesignTokens.WarmIvoryHex)))
    }
}
