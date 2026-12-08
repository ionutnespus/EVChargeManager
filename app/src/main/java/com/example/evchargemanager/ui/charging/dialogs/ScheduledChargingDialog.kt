package com.example.evchargemanager.ui.charging.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.util.WEEK_DAYS
import com.example.evchargemanager.ui.theme.EvColors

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
                Text(
                    "Scheduled Charging",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = EvColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                    colors = SwitchDefaults.colors(
                        checkedTrackColor = EvColors.Green,
                        checkedThumbColor = Color.White
                    )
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
                Text(
                    "Start Charging At",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = EvColors.TextPrimary,
                    modifier = Modifier.weight(1f).padding(top = 12.dp)
                )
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
            Text(
                "Repeat",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = EvColors.TextPrimary
            )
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
        HorizontalDivider(
            color = EvColors.Divider,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)
        )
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
    modifier: Modifier = Modifier.Companion
) {
    Row(modifier) {
        TimeColumn(
            text = "$hour",
            shape = RoundedCornerShape(topStart = 10.dp, bottomStart = 10.dp),
            enabled = enabled,
            onUp = { onHourChange(if (hour == 12) 1 else hour + 1) },
            onDown = { onHourChange(if (hour == 1) 12 else hour - 1) }
        )
        TimeColumn(
            text = ":",
            shape = RectangleShape,
            enabled = enabled,
            onUp = null,
            onDown = null,
            cellWidth = 32
        )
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
                .then(
                    if (onTextClick != null) Modifier.clickable(
                        enabled = enabled,
                        onClick = onTextClick
                    ) else Modifier.Companion
                ),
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
            .background(
                if (selected) EvColors.Green else EvColors.ButtonGrey.copy(alpha = 0.7f),
                androidx.compose.foundation.shape.RoundedCornerShape(50)
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(text, fontSize = 19.sp, color = if (selected) Color.White else EvColors.TextSecondary)
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ScheduleDialogPreview() {
    ScheduledChargingDialog(initial = ChargeSchedule(), onDismiss = { }, onSave = { })
}