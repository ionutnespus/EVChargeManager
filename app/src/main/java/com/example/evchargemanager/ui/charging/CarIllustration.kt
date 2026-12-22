package com.example.evchargemanager.ui.charging

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.evchargemanager.R
import kotlin.math.abs

/** Width / height of ev_car.png and ev_car_unplugged.png. */
const val CAR_ASPECT_RATIO = 1200f / 309f

private val BatteryEmpty = Color(0xFF2A2B31)
private val BatteryCharge = Color(0xFF14E26A)

/**
 * The car picture (with or without the cable) and, drawn on top, the real battery level.
 * Give it a size with [CAR_ASPECT_RATIO], otherwise the battery won't line up with the picture.
 */
@Composable
fun CarIllustration(batteryPercent: Int, cableConnected: Boolean, modifier: Modifier = Modifier) {
    val picture = if (cableConnected) R.drawable.ev_car else R.drawable.ev_car_unplugged
    // Small steps (charging) glide. Big jumps, like the first value after the app starts,
    // are shown at once: gliding from 0% would look like charging in a second.
    val target = batteryPercent.coerceIn(0, 100) / 100f
    val level = remember { Animatable(target) }
    LaunchedEffect(target) {
        if (abs(target - level.value) > 0.05f) level.snapTo(target) else level.animateTo(target)
    }

    Box(modifier) {
        Image(
            painter = painterResource(picture),
            contentDescription = if (cableConnected) "Car, charging cable connected" else "Car, not plugged in",
            modifier = Modifier.matchParentSize()
        )
        Canvas(Modifier.matchParentSize()) {
            val s = size.width / 1200f  // image pixels -> screen pixels

            // The slanted battery, from its left edge up to f (0 = empty, 1 = full)
            fun fill(f: Float) = Path().apply {
                moveTo(302 * s, 159 * s)              // top left
                lineTo((302 + 326 * f) * s, 159 * s)  // top right
                lineTo((271 + 375 * f) * s, 228 * s)  // bottom right (the bottom edge is wider)
                lineTo(271 * s, 228 * s)              // bottom left
                close()
            }

            drawPath(fill(1f), BatteryEmpty)      // hides the green that is part of the picture
            drawPath(fill(level.value), BatteryCharge)
        }
    }
}

@Preview
@Composable
fun CarIllustrationPreview() {
    CarIllustration(batteryPercent = 88, cableConnected = false, modifier = Modifier.size(1200.dp, 309.dp))
}
