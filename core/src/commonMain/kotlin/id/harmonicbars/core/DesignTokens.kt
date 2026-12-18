package id.harmonicbars.core

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class PlayerVisualStyle {
    GLASS,
    CLASSIC
}

data class HarmonicPaletteTokens(
    val canvasHex: Long,
    val surface1Hex: Long,
    val surface2Hex: Long,
    val glassFillHex: Long,
    val hairlineBorderHex: Long,
    val textPrimaryHex: Long,
    val textSecondaryHex: Long,
    val textMutedHex: Long,
    val accentHex: Long,
    val onAccentHex: Long,
    val isDark: Boolean
)

/**
 * Single source of truth for Harmonic-Bars visual tokens across Android, iOS, TV, and Windows.
 */
object DesignTokens {
    val LightPalette = HarmonicPaletteTokens(
        canvasHex = 0xFFF6F5F2L,
        surface1Hex = 0xFFFFFFFFL,
        surface2Hex = 0xFFECEAE4L,
        glassFillHex = 0xCCFFFFFFL,
        hairlineBorderHex = 0x14141413L,
        textPrimaryHex = 0xFF141413L,
        textSecondaryHex = 0xFF575B64L,
        textMutedHex = 0xFF7B8089L,
        accentHex = 0xFFA67527L,
        onAccentHex = 0xFFFFFFFFL,
        isDark = false
    )

    val GraphiteDarkPalette = HarmonicPaletteTokens(
        canvasHex = 0xFF111214L,
        surface1Hex = 0xFF191B1FL,
        surface2Hex = 0xFF22252AL,
        glassFillHex = 0xB8191B1FL,
        hairlineBorderHex = 0x1AFFFFFFL,
        textPrimaryHex = 0xFFF2EFE9L,
        textSecondaryHex = 0xFF9CA3AFL,
        textMutedHex = 0xFF6B7280L,
        accentHex = 0xFFD4A359L,
        onAccentHex = 0xFF151413L,
        isDark = true
    )

    val OledDarkPalette = HarmonicPaletteTokens(
        canvasHex = 0xFF0A0A0CL,
        surface1Hex = 0xFF141416L,
        surface2Hex = 0xFF1E2024L,
        glassFillHex = 0xBA141416L,
        hairlineBorderHex = 0x14FFFFFFL,
        textPrimaryHex = 0xFFF2EFE9L,
        textSecondaryHex = 0xFF9CA3AFL,
        textMutedHex = 0xFF6B7280L,
        accentHex = 0xFFD4A359L,
        onAccentHex = 0xFF151413L,
        isDark = true
    )

    const val IconCharcoalHex: Long = 0xFF151413L
    const val SignalVermilionHex: Long = 0xFFE84A27L
    const val SuccessOliveHex: Long = 0xFF4ADE80L

    // Spacing & Geometry (4px base grid)
    const val BaseGridDp: Int = 4
    const val TvOverscanDp: Int = 48
    const val PhoneBottomPillHeightDp: Int = 64
    const val CornerRadiusControlDp: Int = 10
    const val CornerRadiusCardDp: Int = 14
    const val CornerRadiusSheetPhoneDp: Int = 24
    const val CornerRadiusSheetTabletDp: Int = 28

    // Motion & Zoom-Out Sheet Physics
    const val MotionFastMs: Int = 180
    const val MotionStandardMs: Int = 260
    const val MotionSheetMs: Int = 300
    const val BackdropZoomScale: Float = 0.94f
    const val StackedSheetZoomStep: Float = 0.04f
    const val BackdropCornerRadiusDp: Int = 22
    const val BackdropScrimMaxAlpha: Float = 0.48f
}
