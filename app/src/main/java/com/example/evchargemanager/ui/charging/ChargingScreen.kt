package com.example.evchargemanager.ui.charging

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.evchargemanager.ui.charging.dialogs.ChargeLimitDialog
import com.example.evchargemanager.ChargeSchedule
import com.example.evchargemanager.ChargeStatus
import com.example.evchargemanager.ui.charging.dialogs.ChargingCompletedDialog
import com.example.evchargemanager.ui.charging.dialogs.EvButton
import com.example.evchargemanager.R
import com.example.evchargemanager.ui.charging.dialogs.ScheduledChargingDialog
import com.example.evchargemanager.ui.components.SessionCard
import com.example.evchargemanager.ui.components.SettingsCard
import com.example.evchargemanager.ui.components.StatItem
import com.example.evchargemanager.ui.theme.EvColors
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
            StatItem(
                "310 km",
                "Estimated Range",
                Modifier.weight(1f),
                showInfo = true,
                onInfoClick = onRangeInfoClick
            )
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


@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingScreenPreview() {
    ChargingScreen()
}
