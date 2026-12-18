package id.harmonicbars.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.PlayerVisualStyle
import id.harmonicbars.core.ThemeMode

@Composable
fun AppearanceSettingsContent(
    current: HarmonicAppearanceState,
    onChange: (HarmonicAppearanceState) -> Unit
) {
    val colors = LocalHarmonicColors.current

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(text = "Tema warna", color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionChip(
                label = "Sistem",
                selected = current.themeMode == ThemeMode.SYSTEM,
                onClick = { onChange(current.copy(themeMode = ThemeMode.SYSTEM)) },
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = "Terang",
                selected = current.themeMode == ThemeMode.LIGHT,
                onClick = { onChange(current.copy(themeMode = ThemeMode.LIGHT)) },
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = "Gelap",
                selected = current.themeMode == ThemeMode.DARK,
                onClick = { onChange(current.copy(themeMode = ThemeMode.DARK)) },
                modifier = Modifier.weight(1f)
            )
        }

        Text(text = "Gaya pemutar", color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionChip(
                label = "Glass (BitChord)",
                selected = current.playerStyle == PlayerVisualStyle.GLASS,
                onClick = { onChange(current.copy(playerStyle = PlayerVisualStyle.GLASS)) },
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = "Classic (Mochy)",
                selected = current.playerStyle == PlayerVisualStyle.CLASSIC,
                onClick = { onChange(current.copy(playerStyle = PlayerVisualStyle.CLASSIC)) },
                modifier = Modifier.weight(1f)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeOptionChip(
                label = if (current.useOledBlack) "OLED: Aktif" else "OLED: Graphite",
                selected = current.useOledBlack,
                onClick = { onChange(current.copy(useOledBlack = !current.useOledBlack)) },
                modifier = Modifier.weight(1f)
            )
            ThemeOptionChip(
                label = if (current.reduceBlur) "Blur: Hemat" else "Blur: Penuh",
                selected = current.reduceBlur,
                onClick = { onChange(current.copy(reduceBlur = !current.reduceBlur)) },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun ThemeOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalHarmonicColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp))
            .background(if (selected) colors.surface2 else colors.canvas)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colors.accent else colors.hairlineBorder,
                shape = RoundedCornerShape(DesignTokens.CornerRadiusControlDp.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Text(
            text = label,
            color = if (selected) colors.accent else colors.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
