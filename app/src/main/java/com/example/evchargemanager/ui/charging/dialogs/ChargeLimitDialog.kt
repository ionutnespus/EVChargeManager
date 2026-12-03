package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.theme.EvColors
import kotlin.math.roundToInt

private data class LimitPreset(val title: String, val subtitle: String, val limit: Int, val badge: String? = null)

private val LIMIT_PRESETS = listOf(
    LimitPreset("50–80%", "Recommended for daily driving", 80, badge = "Best for battery health"),
    LimitPreset("90%", "Recommended for long trips", 90),
    LimitPreset("100%", "Use for maximum range (e.g., before a road trip)", 100)
)

@Composable
fun ChargeLimitDialog(initialLimit: Int, onDismiss: () -> Unit, onSave: (Int) -> Unit) {
    // Local copy: only goes back to the app when the user presses Save.
    var limit by remember { mutableIntStateOf(initialLimit) }
    val selectedPreset = when {
        limit <= 80 -> 0
        limit <= 90 -> 1
        else -> 2
    }

    DialogShell(width = 720) {
        DialogHeader("Charge Limit", onDismiss)
        Text(
            "Set the maximum charge level for your battery.\nCharging will stop automatically when the selected limit is reached.",
            fontSize = 19.sp, color = EvColors.TextSecondary
        )
        Spacer(Modifier.height(24.dp))

        Text(
            "$limit%",
            fontSize = 44.sp,
            fontWeight = FontWeight.Bold,
            color = EvColors.TextPrimary
        )
        val limitHint = when (selectedPreset) {
            0 -> "Recommended for daily use"
            1 -> "Recommended for long trips"
            else -> "Maximum range"
        }
        Text(limitHint, fontSize = 18.sp, color = EvColors.TextSecondary)

        // Slider 50..100 in steps of 10 (steps = number of stops BETWEEN the ends)
        Slider(
            value = limit.toFloat(),
            onValueChange = { limit = it.roundToInt() },
            valueRange = 50f..100f,
            steps = 4,
            colors = SliderDefaults.colors(
                thumbColor = EvColors.ButtonBlack,
                activeTrackColor = EvColors.GreenBright,
                inactiveTrackColor = EvColors.Divider,
                activeTickColor = EvColors.TextSecondary,
                inactiveTickColor = EvColors.TextSecondary
            )
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            for (value in 50..100 step 10) {
                Text(
                    "$value%",
                    fontSize = 17.sp,
                    fontWeight = if (value == limit) FontWeight.Bold else FontWeight.Normal,
                    color = if (value == limit) EvColors.TextPrimary else EvColors.TextSecondary
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // Preset list with radio buttons
        Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.6f)) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                LIMIT_PRESETS.forEachIndexed { index, preset ->
                    if (index > 0) HorizontalDivider(color = EvColors.Divider)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { limit = preset.limit }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                preset.title,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = EvColors.TextPrimary
                            )
                            Text(preset.subtitle, fontSize = 16.sp, color = EvColors.TextSecondary)
                        }
                        if (preset.badge != null) {
                            Text(
                                preset.badge,
                                fontSize = 15.sp,
                                color = EvColors.Green,
                                modifier = Modifier
                                    .background(
                                        EvColors.GreenLight,
                                        androidx.compose.foundation.shape.RoundedCornerShape(50)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                            Spacer(Modifier.width(24.dp))
                        }
                        RadioButton(
                            selected = index == selectedPreset,
                            onClick = { limit = preset.limit },
                            colors = RadioButtonDefaults.colors(selectedColor = EvColors.ButtonBlack)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(20.dp))
        InfoNote(null, "Keeping your charge limit at 80% can help extend battery lifespan over time.")
        Spacer(Modifier.height(24.dp))
        DialogButtons("Cancel", "Save", onCancel = onDismiss, onConfirm = { onSave(limit) })
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargeLimitDialogPreview() = ChargeLimitDialog(
    80,  onDismiss = {},  onSave = {}
)