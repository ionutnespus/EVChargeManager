package com.example.evchargemanager.ui.charging

import com.example.evchargemanager.ui.components.StatDivider
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.foundation.layout.IntrinsicSize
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
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.R
import com.example.evchargemanager.ui.charging.dialogs.EvButton
import com.example.evchargemanager.ui.components.SessionCard
import com.example.evchargemanager.ui.components.SettingsCard
import com.example.evchargemanager.ui.components.StatItem
import com.example.evchargemanager.ui.theme.EvColors

@Composable
fun ChargingScreen(
    status: ChargeStatus = ChargeStatus.CHARGING,
    batteryPercent: Int = 62,
    chargeLimit: Int = 80,
    minutesRemaining: Int = 34,
    scheduleText: String = "Off",
    scheduledStartText: String? = null,
    cableConnected: Boolean = true,
    powerText: String = "125 kW",
    energyAddedText: String = "+ 28 kWh",
    rangeText: String = "310 km",
    session: SessionUi = SessionUi(),
    onStopClick: () -> Unit = {},
    onStartClick: () -> Unit = {},
    onChargeLimitClick: () -> Unit = {},
    onScheduleClick: () -> Unit = {},
    onRangeInfoClick: () -> Unit = {}
) {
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
                val title = when (status) {
                    ChargeStatus.CHARGING -> "Charging"
                    ChargeStatus.STOPPED -> "Charging stopped"
                    ChargeStatus.COMPLETE -> "Charging complete"
                    ChargeStatus.UNPLUGGED -> "Not plugged in"
                }
                Text(title, fontSize = 44.sp, fontWeight = FontWeight.Bold, color = EvColors.TextPrimary)
                Spacer(Modifier.height(20.dp))
                when (status) {
                    ChargeStatus.CHARGING -> {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(fontSize = 40.sp, fontWeight = FontWeight.Bold)) {
                                    append("$minutesRemaining")
                                }
                                append(" min remaining")
                            },
                            fontSize = 34.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = EvColors.TextPrimary
                        )
                        Text("to reach $chargeLimit%", fontSize = 24.sp, color = EvColors.TextSecondary)
                    }
                    ChargeStatus.STOPPED ->
                        Text(
                            if (scheduledStartText != null) "Scheduled to start at $scheduledStartText"
                            else "Tap Start Charging to resume",
                            fontSize = 24.sp,
                            color = EvColors.TextSecondary
                        )
                    ChargeStatus.UNPLUGGED ->
                        Text("Plug in the charging cable to start", fontSize = 24.sp, color = EvColors.TextSecondary)
                    ChargeStatus.COMPLETE ->
                        Text("Charged to $chargeLimit%. Ready to drive.", fontSize = 24.sp, color = EvColors.TextSecondary)
                }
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
                // No cable: show Start, but greyed out (the car can't charge)
                ChargeStatus.UNPLUGGED -> EvButton(
                    text = "Start Charging",
                    onClick = onStartClick,
                    dark = true,
                    enabled = cableConnected,
                    modifier = Modifier.align(Alignment.TopEnd).width(300.dp)
                )
                ChargeStatus.COMPLETE -> Unit
            }
        }

        // ---- Four numbers in a row ----
        // the row is as tall as its tallest item, so the dividers can fill it
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            StatItem(powerText, "Charging Power", Modifier.weight(1f))
            StatDivider()
            StatItem(energyAddedText, "Energy Added", Modifier.weight(1f).padding(start = 24.dp))
            StatDivider()
            StatItem(
                if (status == ChargeStatus.CHARGING) "$minutesRemaining min" else "--",
                "Time Remaining",
                Modifier.weight(1f).padding(start = 24.dp)
            )
            StatDivider()
            StatItem(
                rangeText,
                "Estimated Range",
                Modifier.weight(1f).padding(start = 24.dp),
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
            SessionCard(
                modifier = Modifier.weight(1f),
                started = session.started,
                duration = session.duration,
                energyAdded = session.energyAdded,
                averagePower = session.averagePower,
            )
        }
    }
}


@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingScreenPreview() {
    ChargingScreen()
}
