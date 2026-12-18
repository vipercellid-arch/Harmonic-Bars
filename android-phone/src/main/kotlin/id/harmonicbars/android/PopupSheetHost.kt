package id.harmonicbars.android

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import id.harmonicbars.core.DesignTokens

@Immutable
data class SheetEntry(
    val id: String,
    val title: String,
    val allowExpand: Boolean = false,
    val content: @Composable (isExpanded: Boolean, toggleExpand: () -> Unit, dismiss: () -> Unit) -> Unit
)

class PopupSheetController {
    val stack = mutableStateListOf<SheetEntry>()

    fun show(entry: SheetEntry) {
        stack.removeAll { it.id == entry.id }
        stack.add(entry)
    }

    fun dismissTop() {
        if (stack.isNotEmpty()) {
            stack.removeAt(stack.lastIndex)
        }
    }
}

val LocalPopupSheetController = staticCompositionLocalOf<PopupSheetController> {
    error("LocalPopupSheetController not provided")
}

/**
 * Native zoom-out overlay host inspired by Mochy / SwaraPopupSheet:
 * scales and rounds the background app smoothly when any sheet is presented.
 */
@Composable
fun PopupSheetHost(
    modifier: Modifier = Modifier,
    controller: PopupSheetController = remember { PopupSheetController() },
    content: @Composable () -> Unit
) {
    val hasSheet = controller.stack.isNotEmpty()
    val backdropProgress by animateFloatAsState(
        targetValue = if (hasSheet) 1f else 0f,
        animationSpec = tween(durationMillis = DesignTokens.MotionSheetMs, easing = FastOutSlowInEasing),
        label = "backdrop_zoom_progress"
    )
    val colors = LocalHarmonicColors.current

    CompositionLocalProvider(LocalPopupSheetController provides controller) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(if (colors.isDark) Color.Black else Color(0xFFDCD9D1))
        ) {
            // Zoom-out app backdrop (read animation inside graphicsLayer to avoid recomposition)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val scale = 1f - ((1f - DesignTokens.BackdropZoomScale) * backdropProgress)
                        scaleX = scale
                        scaleY = scale
                        val radiusPx = (DesignTokens.BackdropCornerRadiusDp.dp * backdropProgress).toPx()
                        shape = RoundedCornerShape(radiusPx)
                        clip = backdropProgress > 0.01f
                    }
            ) {
                content()
            }

            if (backdropProgress > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = DesignTokens.BackdropScrimMaxAlpha * backdropProgress))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { controller.dismissTop() }
                        )
                )
            }

            // Stacked receding sheets
            controller.stack.forEachIndexed { index, entry ->
                val depthFromTop = controller.stack.lastIndex - index
                var dragOffsetY by remember(entry.id) { mutableFloatStateOf(0f) }
                var isExpanded by remember(entry.id) { mutableStateOf(false) }

                val stackScale by animateFloatAsState(
                    targetValue = (1f - (depthFromTop * DesignTokens.StackedSheetZoomStep)).coerceAtLeast(0.84f),
                    animationSpec = tween(DesignTokens.MotionStandardMs, easing = FastOutSlowInEasing),
                    label = "sheet_stack_scale"
                )
                val stackOffsetDp = depthFromTop * 14

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = if (isExpanded) 12.dp else 56.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    HarmonicSheetSurface(
                        title = entry.title,
                        isExpanded = isExpanded,
                        allowExpand = entry.allowExpand,
                        dragProgress = (dragOffsetY / 320f).coerceIn(0f, 1f),
                        onToggleExpand = { isExpanded = !isExpanded },
                        onDismiss = { controller.dismissTop() },
                        modifier = Modifier
                            .graphicsLayer {
                                translationY = dragOffsetY.coerceAtLeast(0f) - stackOffsetDp.dp.toPx()
                                scaleX = stackScale
                                scaleY = stackScale
                            }
                            .pointerInput(entry.id, depthFromTop) {
                                if (depthFromTop == 0) {
                                    detectVerticalDragGestures(
                                        onDragEnd = {
                                            if (dragOffsetY > 180f) {
                                                controller.dismissTop()
                                            }
                                            dragOffsetY = 0f
                                        },
                                        onDragCancel = { dragOffsetY = 0f },
                                        onVerticalDrag = { _, dragAmount ->
                                            dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                                        }
                                    )
                                }
                            }
                    ) {
                        entry.content(
                            isExpanded,
                            { isExpanded = !isExpanded },
                            { controller.dismissTop() }
                        )
                    }
                }
            }
        }
    }
}
