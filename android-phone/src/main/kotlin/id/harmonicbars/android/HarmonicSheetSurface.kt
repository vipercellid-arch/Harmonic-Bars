package id.harmonicbars.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens
import id.harmonicbars.core.PlayerVisualStyle

/**
 * Adaptive sheet container matching both Glass (BitChord) and Classic (Mochy) styles.
 * Bottom-docked (24 dp) on phones, floating centered card (28 dp) on tablets.
 */
@Composable
fun HarmonicSheetSurface(
    title: String,
    isExpanded: Boolean,
    allowExpand: Boolean,
    dragProgress: Float,
    onToggleExpand: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalHarmonicColors.current
    val appearance = LocalHarmonicAppearance.current
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600
    val useGlass = appearance.playerStyle == PlayerVisualStyle.GLASS && !appearance.reduceBlur

    val shape = if (isTablet && !isExpanded) {
        RoundedCornerShape(DesignTokens.CornerRadiusSheetTabletDp.dp)
    } else {
        RoundedCornerShape(
            topStart = DesignTokens.CornerRadiusSheetPhoneDp.dp,
            topEnd = DesignTokens.CornerRadiusSheetPhoneDp.dp
        )
    }

    val surfaceColor = if (useGlass) colors.glassFill else colors.surface1
    val sheenColor = if (colors.isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.55f)

    Column(
        modifier = modifier
            .then(
                if (isTablet && !isExpanded) {
                    Modifier.widthIn(max = 560.dp).padding(bottom = 28.dp)
                } else {
                    Modifier.fillMaxWidth()
                }
            )
            .clip(shape)
            .background(surfaceColor)
            .then(
                if (useGlass) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(sheenColor, Color.Transparent),
                            endY = 120f
                        )
                    )
                } else {
                    Modifier
                }
            )
            .border(width = 1.dp, color = colors.hairlineBorder, shape = shape)
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Grabber bar that subtly widens during drag
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .width((38 + (dragProgress * 18)).dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(colors.textMuted.copy(alpha = 0.55f))
        )
        Spacer(modifier = Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = colors.textPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (allowExpand) {
                    SheetActionPill(label = if (isExpanded) "Kecilkan" else "Luas", onClick = onToggleExpand)
                }
                SheetActionPill(label = "Tutup", onClick = onDismiss)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        content()
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun SheetActionPill(label: String, onClick: () -> Unit) {
    val colors = LocalHarmonicColors.current
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.surface2)
            .border(1.dp, colors.hairlineBorder, CircleShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = colors.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
