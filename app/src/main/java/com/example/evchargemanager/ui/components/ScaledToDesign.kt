package com.example.evchargemanager.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.evchargemanager.ui.theme.EvColors
import kotlin.math.roundToInt

/**
 * Lays `content` out at exactly designWidth x designHeight, then zooms the result to fit the real space.
 * This is the Compose version of CSS `transform: scale(...)`.
 */
@Composable
fun ScaledToDesign(
    modifier: Modifier = Modifier,
    designWidth: Dp = 1408.dp,
    designHeight: Dp = 792.dp,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(EvColors.Background)
            .layout { measurable, constraints ->
                val realW = constraints.maxWidth
                val realH = constraints.maxHeight
                val designW = designWidth.roundToPx()
                val designH = designHeight.roundToPx()
                val zoom = minOf(realW / designW.toFloat(), realH / designH.toFloat())

                // Lay out "un-zoomed" in the real space: at least the design size, wider if the screen allows
                val layoutW = (realW / zoom).roundToInt()
                val layoutH = (realH / zoom).roundToInt()
                val placeable = measurable.measure(Constraints.fixed(layoutW, layoutH))

                layout(realW, realH) {
                    placeable.placeWithLayer(x = (realW - layoutW) / 2, y = (realH - layoutH) / 2) {
                        scaleX = zoom
                        scaleY = zoom
                    }
                }
            }
    ) {
        content()
    }
}
