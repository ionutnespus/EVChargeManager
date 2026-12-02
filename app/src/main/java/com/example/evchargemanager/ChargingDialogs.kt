package com.example.evchargemanager

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

// ===========================================================================
// Shared building blocks for all dialogs
// ===========================================================================

/**
 * Dark overlay over the whole screen + a white card in the middle.
 * The overlay swallows taps so the screen behind cannot be clicked.
 */
@Composable
fun DialogShell(width: Int = 640, content: @Composable ColumnScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(EvColors.Scrim)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { },
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(width.dp)
                .padding(vertical = 24.dp),
            shape = RoundedCornerShape(20.dp),
            color = EvColors.Card
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState()) // in case the screen is short
                    .padding(32.dp),
                content = content
            )
        }
    }
}

/** Title in the middle, X button on the left (or right). */
@Composable
fun DialogHeader(title: String, onClose: () -> Unit, closeOnRight: Boolean = false) {
    Box(Modifier.fillMaxWidth()) {
        IconButton(onClick = onClose, modifier = Modifier.align(if (closeOnRight) Alignment.CenterEnd else Alignment.CenterStart)) {
            Icon(Icons.Filled.Close, contentDescription = "Close", tint = EvColors.TextPrimary, modifier = Modifier.size(32.dp))
        }
        if (title.isNotEmpty()) {
            Text(title, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary, modifier = Modifier.align(Alignment.Center))
        }
    }
}

/** Grey or black rounded button, used on the main screen and in every dialog. */
@Composable
fun EvButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, dark: Boolean) {
    Button(
        onClick = onClick,
        modifier = modifier.height(60.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (dark) EvColors.ButtonBlack else EvColors.ButtonGrey,
            contentColor = if (dark) Color.White else EvColors.TextPrimary
        )
    ) {
        Text(text, fontSize = 20.sp, fontWeight = FontWeight.Medium)
    }
}

/** Grey button on the left, black button on the right. */
@Composable
fun DialogButtons(cancelText: String, confirmText: String, onCancel: () -> Unit, onConfirm: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
        EvButton(cancelText, onCancel, Modifier.weight(1f), dark = false)
        EvButton(confirmText, onConfirm, Modifier.weight(1f), dark = true)
    }
}

/** (i) icon + text, used at the bottom of the settings dialogs. */
@Composable
private fun InfoNote(title: String?, text: String) {
    Row(Modifier.padding(horizontal = 16.dp)) {
        Icon(Icons.Outlined.Info, contentDescription = null, tint = EvColors.TextSecondary, modifier = Modifier.size(28.dp))
        Spacer(Modifier.width(20.dp))
        Column {
            if (title != null) Text(title, fontSize = 19.sp, fontWeight = FontWeight.Medium, color = EvColors.TextPrimary)
            Text(text, fontSize = 17.sp, color = EvColors.TextSecondary)
        }
    }
}

// ===========================================================================
// Scheduled Charging dialog (EVPulse-2)
// ===========================================================================

@Composable
fun ScheduledChargingDialog(initial: ChargeSchedule, onDismiss: () -> Unit, onSave: (ChargeSchedule) -> Unit) {
    var enabled by remember { mutableStateOf(initial.enabled) }
    var hour by remember { mutableIntStateOf(initial.hour) }
    var minute by remember { mutableIntStateOf(initial.minute) }
    var isPm by remember { mutableStateOf(initial.isPm) }
    var days by remember { mutableStateOf(initial.days) }

    DialogShell(width = 720) {
        DialogHeader("Scheduled Charging", onDismiss)
        Text(
            "Schedule when your vehicle starts charging. Charging will begin at the selected time when plugged in.",
            fontSize = 19.sp, color = EvColors.TextSecondary
        )
        Spacer(Modifier.height(24.dp))

        // On/off switch
        Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.6f)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Scheduled Charging", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = EvColors.TextPrimary, modifier = Modifier.weight(1f))
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = EvColors.Green, checkedThumbColor = Color.White)
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        // Time + days, greyed out while the switch is off
        Column(
            Modifier
                .alpha(if (enabled) 1f else 0.4f)
                .padding(horizontal = 24.dp)
        ) {
            Row {
                Text("Start Charging At", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = EvColors.TextPrimary, modifier = Modifier.weight(1f).padding(top = 12.dp))
                TimePicker(
                    hour = hour,
                    minute = minute,
                    isPm = isPm,
                    enabled = enabled,
                    onHourChange = { hour = it },
                    onMinuteChange = { minute = it },
                    onAmPmToggle = { isPm = !isPm },
                    modifier = Modifier.padding(end = 80.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text("Repeat", fontSize = 20.sp, fontWeight = FontWeight.Medium, color = EvColors.TextPrimary)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WEEK_DAYS.forEachIndexed { index, name ->
                    DayChip(
                        text = name,
                        selected = index in days,
                        enabled = enabled,
                        onClick = { days = if (index in days) days - index else days + index }
                    )
                }
            }
        }
        HorizontalDivider(color = EvColors.Divider, modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp))
        InfoNote(
            "Good to know",
            "Your vehicle will only start charging at the scheduled time when plugged in. You can still charge manually at any time."
        )
        Spacer(Modifier.height(24.dp))
        DialogButtons(
            "Cancel", "Save",
            onCancel = onDismiss,
            onConfirm = { onSave(ChargeSchedule(enabled, hour, minute, isPm, days)) }
        )
    }
}

/** 11 : 00 PM with up/down arrows above and below each part. */
@Composable
private fun TimePicker(
    hour: Int,
    minute: Int,
    isPm: Boolean,
    enabled: Boolean,
    onHourChange: (Int) -> Unit,
    onMinuteChange: (Int) -> Unit,
    onAmPmToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier) {
        TimeColumn(
            text = "$hour",
            shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp),
            enabled = enabled,
            onUp = { onHourChange(if (hour == 12) 1 else hour + 1) },
            onDown = { onHourChange(if (hour == 1) 12 else hour - 1) }
        )
        TimeColumn(text = ":", shape = RectangleShape, enabled = enabled, onUp = null, onDown = null, cellWidth = 32)
        TimeColumn(
            text = minute.toString().padStart(2, '0'),
            shape = RectangleShape,
            enabled = enabled,
            onUp = { onMinuteChange((minute + 5) % 60) },
            onDown = { onMinuteChange((minute + 55) % 60) }
        )
        // AM/PM: tap the text to switch
        TimeColumn(
            text = if (isPm) "PM" else "AM",
            shape = RoundedCornerShape(topEnd = 10.dp, bottomEnd = 10.dp),
            enabled = enabled,
            onUp = null,
            onDown = null,
            onTextClick = onAmPmToggle,
            cellWidth = 96
        )
    }
}

@Composable
private fun TimeColumn(
    text: String,
    shape: Shape,
    enabled: Boolean,
    onUp: (() -> Unit)?,
    onDown: (() -> Unit)?,
    onTextClick: (() -> Unit)? = null,
    cellWidth: Int = 80
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        ArrowButton(Icons.Filled.KeyboardArrowUp, onUp, enabled)
        Box(
            modifier = Modifier
                .width(cellWidth.dp)
                .height(60.dp)
                .background(EvColors.ButtonGrey.copy(alpha = 0.6f), shape)
                .then(if (onTextClick != null) Modifier.clickable(enabled = enabled, onClick = onTextClick) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Text(text, fontSize = 30.sp, color = EvColors.TextPrimary)
        }
        ArrowButton(Icons.Filled.KeyboardArrowDown, onDown, enabled)
    }
}

@Composable
private fun ArrowButton(icon: ImageVector, onClick: (() -> Unit)?, enabled: Boolean) {
    if (onClick == null) {
        Spacer(Modifier.size(48.dp)) // keeps the columns lined up
    } else {
        IconButton(onClick = onClick, enabled = enabled) {
            Icon(icon, contentDescription = null, tint = EvColors.TextPrimary)
        }
    }
}

@Composable
private fun DayChip(text: String, selected: Boolean, enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 76.dp, height = 60.dp)
            .background(if (selected) EvColors.Green else EvColors.ButtonGrey.copy(alpha = 0.7f), RoundedCornerShape(50))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 19.sp, color = if (selected) Color.White else EvColors.TextSecondary)
    }
}


// ===========================================================================
// Charge Limit dialog (EVPulse-3)
// ===========================================================================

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

        Text("$limit%", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = EvColors.TextPrimary)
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
                            Text(preset.title, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary)
                            Text(preset.subtitle, fontSize = 16.sp, color = EvColors.TextSecondary)
                        }
                        if (preset.badge != null) {
                            Text(
                                preset.badge,
                                fontSize = 15.sp,
                                color = EvColors.Green,
                                modifier = Modifier
                                    .background(EvColors.GreenLight, RoundedCornerShape(50))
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


// ===========================================================================
// Stop Charging confirmation (EVPulse-4)
// ===========================================================================

@Composable
fun StopChargingDialog(onDismiss: () -> Unit, onConfirm: () -> Unit) {
    DialogShell(width = 640) {
        DialogHeader("Stop Charging", onDismiss)
        Spacer(Modifier.height(16.dp))

        // Red circle with a bolt, and a small "pause" badge in the corner
        Box(Modifier.align(Alignment.CenterHorizontally)) {
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .border(3.dp, EvColors.Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = EvColors.Red, modifier = Modifier.size(56.dp))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(44.dp)
                    .background(EvColors.Red, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Pause, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Are you sure you want to stop charging?",
            fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Charging will stop now. You can resume charging at any time by tapping Start Charging.",
            fontSize = 19.sp, color = EvColors.TextSecondary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(32.dp))
        DialogButtons("Cancel", "Stop Charging", onCancel = onDismiss, onConfirm = onConfirm)
    }
}

// ===========================================================================
// Charging completed (EVPulse-5)
// ===========================================================================

@Composable
fun ChargingCompletedDialog(onDismiss: () -> Unit) {
    DialogShell(width = 560) {
        DialogHeader("", onDismiss, closeOnRight = true)
        Box(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .size(96.dp)
                .background(EvColors.Green, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(60.dp))
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Charging completed",
            fontSize = 32.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Your vehicle has reached the set charge limit.\nYou can now unplug the charging cable.",
            fontSize = 19.sp, color = EvColors.TextSecondary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(32.dp))
        DialogButtons("Close", "OK", onCancel = onDismiss, onConfirm = onDismiss)
    }
}

// ===========================================================================
// Charging interrupted
// ===========================================================================

@Composable
fun ChargingInterruptedDialog(onClose: () -> Unit, onRetry: () -> Unit) {
    DialogShell(width = 560) {
        DialogHeader("", onClose, closeOnRight = true)

        // Amber ring with a bolt, plus a small amber "!" badge on its bottom-right corner
        Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Box(
                modifier = Modifier.size(80.dp).border(2.dp, EvColors.Amber, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Bolt, contentDescription = null, tint = EvColors.Amber, modifier = Modifier.size(40.dp))
            }
            Box(
                modifier = Modifier.align(Alignment.BottomEnd).size(30.dp).background(EvColors.Amber, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PriorityHigh, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Charging interrupted", fontSize = 28.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Text("Unable to continue charging.\nPlease check the charging cable and power supply.",
            fontSize = 19.sp, color = EvColors.TextSecondary, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(32.dp))
        DialogButtons("Close", "Retry", onCancel = onClose, onConfirm = onRetry)
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun StopChargingDialogPreview() = StopChargingDialog(
    onDismiss = {},
    onConfirm = {}
)

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingCompletedDialogPreview() = ChargingCompletedDialog(
    onDismiss = {}
)

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargeLimitDialogPreview2() = ChargeLimitDialog(
    80,  onDismiss = {},  onSave = {}
)

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingInterruptedDialogreview() = ChargingInterruptedDialog(
    onClose = {},  onRetry = {}
)