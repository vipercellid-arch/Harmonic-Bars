package id.harmonicbars.android

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import id.harmonicbars.core.DesignTokens

private val HarmonicDarkScheme = darkColorScheme(
    primary = Color(DesignTokens.StudioAmberHex),
    onPrimary = Color(DesignTokens.IconCharcoalHex),
    background = Color(DesignTokens.OledBaseHex),
    onBackground = Color(DesignTokens.WarmIvoryHex),
    surface = Color(DesignTokens.SlateSurface1Hex),
    onSurface = Color(DesignTokens.WarmIvoryHex),
    surfaceVariant = Color(DesignTokens.SlateSurface2Hex),
    onSurfaceVariant = Color(DesignTokens.MutedAshHex),
    outline = Color(DesignTokens.HairlineBorderHex)
)

@Composable
fun HarmonicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HarmonicDarkScheme,
        content = content
    )
}
