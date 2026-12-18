package id.harmonicbars.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.focusRestorer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.harmonicbars.core.DesignTokens

class TvActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HarmonicTvHome()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun HarmonicTvHome() {
    val palette = DesignTokens.OledDarkPalette
    val shelves = remember { listOf("Putar Lagi", "Harmonic Replay", "Album Pilihan", "Lossless DAC") }
    val firstFocus = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        firstFocus.requestFocus()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(palette.canvasHex))
            .padding(vertical = 36.dp)
    ) {
        Text(
            text = "Harmonic Bars TV",
            color = Color(palette.textPrimaryHex),
            fontSize = 30.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = DesignTokens.TvOverscanDp.dp)
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "v0.2.0 • Mode Classic ringan GPU dengan fokus D-pad presisi",
            color = Color(palette.textSecondaryHex),
            fontSize = 15.sp,
            modifier = Modifier.padding(horizontal = DesignTokens.TvOverscanDp.dp)
        )
        Spacer(modifier = Modifier.height(28.dp))

        LazyRow(
            contentPadding = PaddingValues(horizontal = DesignTokens.TvOverscanDp.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier
                .focusGroup()
                .focusRestorer()
        ) {
            itemsIndexed(
                items = shelves,
                key = { idx, title -> "shelf_${idx}_${title}" },
                contentType = { _, _ -> "tv_card" }
            ) { index, title ->
                TvShelfCard(
                    title = title,
                    modifier = if (index == 0) Modifier.focusRequester(firstFocus) else Modifier
                )
            }
        }
    }
}

@Composable
private fun TvShelfCard(title: String, modifier: Modifier = Modifier) {
    val palette = DesignTokens.OledDarkPalette
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .width(240.dp)
            .height(148.dp)
            .graphicsLayer {
                val scale = if (focused) 1.05f else 1.0f
                scaleX = scale
                scaleY = scale
            }
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .background(
                color = if (focused) Color(palette.surface2Hex) else Color(palette.surface1Hex),
                shape = RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp)
            )
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) Color(palette.accentHex) else Color(palette.hairlineBorderHex),
                shape = RoundedCornerShape(DesignTokens.CornerRadiusCardDp.dp)
            )
            .padding(20.dp)
    ) {
        Text(
            text = title,
            color = Color(palette.textPrimaryHex),
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium
        )
    }
}
