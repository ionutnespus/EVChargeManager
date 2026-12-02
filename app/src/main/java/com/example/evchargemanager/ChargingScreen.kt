package com.example.evchargemanager

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

@Composable
fun ChargingScreen(
    status: ChargeStatus = ChargeStatus.CHARGING,
    batteryPercent: Int = 62,
    chargeLimit: Int = 80,
    scheduleText: String = "Off",
    onStopClick: () -> Unit = {},
    onStartClick: () -> Unit = {},
    onChargeLimitClick: () -> Unit = {},
    onScheduleClick: () -> Unit = {},
    onRangeInfoClick: () -> Unit = {}
) {
    // Rough estimate: about 1.9 minutes per percent (62% -> 80% in 34 min, like the design)
    val minutesRemaining =
        if (status == ChargeStatus.CHARGING) ((chargeLimit - batteryPercent) * 1.9).roundToInt() else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(EvColors.Background)
            .padding(horizontal = 32.dp, vertical = 24.dp)
    ) {
        // ---- Top area: fills the space that is left ----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // The car (keep your own modifier values here if you tuned them)
            Image(
                painter = painterResource(R.drawable.ev_car),
                contentDescription = "Car charging",
                contentScale = ContentScale.Fit,
                alignment = Alignment.BottomEnd,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 130.dp, bottom = 8.dp)
            )

            // Top-left texts: they change with the status
            Column(modifier = Modifier.align(Alignment.TopStart)) {
                Text("Charging", fontSize = 44.sp, fontWeight = FontWeight.Bold, color = EvColors.TextPrimary)
                val line1 = when (status) {
                    ChargeStatus.CHARGING -> "$minutesRemaining min remaining"
                    ChargeStatus.STOPPED -> "Charging stopped"
                    ChargeStatus.COMPLETE -> "Charging complete"
                }
                val line2 = when (status) {
                    ChargeStatus.CHARGING -> "to reach $chargeLimit%"
                    ChargeStatus.STOPPED -> "Tap Start Charging to resume."
                    ChargeStatus.COMPLETE -> "Your vehicle is ready to drive."
                }
                Text(line1, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = EvColors.TextPrimary)
                Text(line2, fontSize = 22.sp, color = EvColors.TextSecondary)
            }

            // Battery percent
            Text(
                text = "$batteryPercent %",
                fontSize = 72.sp,
                fontWeight = FontWeight.Bold,
                color = EvColors.TextPrimary,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 48.dp)
            )

            // Stop / Start button (no button once charging is complete)
            when (status) {
                ChargeStatus.CHARGING -> EvButton(
                    text = "Stop Charging",
                    onClick = onStopClick,
                    dark = false,
                    modifier = Modifier.align(Alignment.TopEnd).width(300.dp)
                )
                ChargeStatus.STOPPED -> EvButton(
                    text = "Start Charging",
                    onClick = onStartClick,
                    dark = true,
                    modifier = Modifier.align(Alignment.TopEnd).width(300.dp)
                )
                ChargeStatus.COMPLETE -> Unit
            }
        }

        // ---- Four numbers in a row ----
        Row(modifier = Modifier.fillMaxWidth()) {
            StatItem("125 kW", "Charging Power", Modifier.weight(1f))
            StatItem("+ 28 kWh", "Energy Added", Modifier.weight(1f))
            StatItem("$minutesRemaining min", "Time Remaining", Modifier.weight(1f))
            StatItem("310 km", "Estimated Range", Modifier.weight(1f), showInfo = true, onInfoClick = onRangeInfoClick)
        }

        // ---- Two cards ----
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            SettingsCard(
                chargeLimit = chargeLimit,
                scheduleText = scheduleText,
                onChargeLimitClick = onChargeLimitClick,
                onScheduleClick = onScheduleClick,
                modifier = Modifier.weight(1f)
            )
            SessionCard(Modifier.weight(1f))
        }
    }
}

@Composable
fun StatItem(value: String, label: String, modifier: Modifier = Modifier, showInfo: Boolean = false, onInfoClick: () -> Unit = {}) {
    Column(modifier = modifier) {
        Text(value, fontSize = 34.sp, fontWeight = FontWeight.Bold, color = EvColors.TextPrimary)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 20.sp, color = EvColors.TextSecondary)
            if (showInfo) {
                Spacer(Modifier.width(12.dp))
                Icon(
                    Icons.Outlined.Info,
                    contentDescription = "Info",
                    tint = EvColors.TextSecondary,
                    modifier = Modifier.size(24.dp).clickable { onInfoClick() }
                )
            }
        }
    }
}

@Composable
fun SettingRow(icon: ImageVector, title: String, subtitle: String, value: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(36.dp))
        Spacer(Modifier.width(24.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Medium, color = EvColors.TextPrimary)
            Text(subtitle, fontSize = 17.sp, color = EvColors.TextSecondary)
        }
        Text(value, fontSize = 20.sp)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}

@Composable
fun SettingsCard(
    chargeLimit: Int,
    scheduleText: String,
    onChargeLimitClick: () -> Unit,
    onScheduleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = EvColors.Card) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            SettingRow(
                icon = Icons.Outlined.Schedule,
                title = "Charge Limit",
                subtitle = "Set the maximum charge level",
                value = "$chargeLimit%",
                onClick = onChargeLimitClick
            )
            HorizontalDivider(color = EvColors.Divider)
            SettingRow(
                icon = Icons.Outlined.CalendarMonth,
                title = "Scheduled Charging",
                subtitle = "Charge during off-peak hours",
                value = scheduleText,
                onClick = onScheduleClick
            )
        }
    }
}

@Composable
fun SessionCard(modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(16.dp), color = EvColors.Card) {
        Column(modifier = Modifier.padding(horizontal = 32.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ShowChart, contentDescription = null)
                Spacer(Modifier.width(24.dp))
                Text(
                    "Charging Session",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = EvColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
            }
            HorizontalDivider(color = EvColors.Divider, modifier = Modifier.padding(vertical = 12.dp))
            SessionLine("Session Started", "9:50 AM")
            SessionLine("Duration", "34 min")
            SessionLine("Energy Added", "28 kWh")
            SessionLine("Average Power", "122 kW")
        }
    }
}

@Composable
fun SessionLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 17.sp, color = EvColors.TextSecondary, modifier = Modifier.weight(1f))
        Text(value, fontSize = 17.sp, color = EvColors.TextSecondary)
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingScreenPreview() {
    ChargingScreen()
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargeLimitDialogPreview() {
    ChargeLimitDialog(initialLimit = 80, onDismiss = { }, onSave = { })
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ScheduleDialogPreview() {
    ScheduledChargingDialog(initial = ChargeSchedule(), onDismiss = { }, onSave = { })
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun CompletedDialogPreview() {
    ChargingCompletedDialog(onDismiss = { })
}
