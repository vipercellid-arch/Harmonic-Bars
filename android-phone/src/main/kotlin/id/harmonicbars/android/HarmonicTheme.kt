package id.harmonicbars.android

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.HarmonicPaletteTokens
import id.harmonicbars.core.PlayerVisualStyle
import id.harmonicbars.core.ThemeMode

@Immutable
data class HarmonicColors(
    val canvas: Color,
    val surface1: Color,
    val surface2: Color,
    val glassFill: Color,
    val hairlineBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val isDark: Boolean
)

private fun HarmonicPaletteTokens.toComposeColors() = HarmonicColors(
    canvas = Color(canvasHex),
    surface1 = Color(surface1Hex),
    surface2 = Color(surface2Hex),
    glassFill = Color(glassFillHex),
    hairlineBorder = Color(hairlineBorderHex),
    textPrimary = Color(textPrimaryHex),
    textSecondary = Color(textSecondaryHex),
    textMuted = Color(textMutedHex),
    accent = Color(accentHex),
    onAccent = Color(onAccentHex),
    isDark = isDark
)

@Immutable
data class HarmonicAppearanceState(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val useOledBlack: Boolean = true,
    val playerStyle: PlayerVisualStyle = PlayerVisualStyle.GLASS,
    val reduceBlur: Boolean = false
)

val LocalHarmonicColors = staticCompositionLocalOf {
    DesignTokens.OledDarkPalette.toComposeColors()
}

val LocalHarmonicAppearance = staticCompositionLocalOf {
    HarmonicAppearanceState()
}

@Composable
fun HarmonicTheme(
    appearance: HarmonicAppearanceState = HarmonicAppearanceState(),
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (appearance.themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val paletteTokens = when {
        !useDark -> DesignTokens.LightPalette
        appearance.useOledBlack -> DesignTokens.OledDarkPalette
        else -> DesignTokens.GraphiteDarkPalette
    }
    val colors = paletteTokens.toComposeColors()

    val materialScheme = if (useDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.canvas,
            onBackground = colors.textPrimary,
            surface = colors.surface1,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.hairlineBorder
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            background = colors.canvas,
            onBackground = colors.textPrimary,
            surface = colors.surface1,
            onSurface = colors.textPrimary,
            surfaceVariant = colors.surface2,
            onSurfaceVariant = colors.textSecondary,
            outline = colors.hairlineBorder
        )
    }

    CompositionLocalProvider(
        LocalHarmonicColors provides colors,
        LocalHarmonicAppearance provides appearance
    ) {
        MaterialTheme(
            colorScheme = materialScheme,
            content = content
        )
    }
}
