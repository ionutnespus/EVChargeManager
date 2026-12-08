package com.example.evchargemanager

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.ui.charging.ChargingScreen
import com.example.evchargemanager.ui.charging.dialogs.ChargeLimitDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingCompletedDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingInterruptedDialog
import com.example.evchargemanager.ui.charging.dialogs.ScheduledChargingDialog
import com.example.evchargemanager.ui.charging.dialogs.StopChargingDialog
import com.example.evchargemanager.ui.components.ScaledToDesign
import com.example.evchargemanager.util.timeText
import kotlinx.coroutines.delay

/** Which dialog is open on top of the main screen (NONE = no dialog). */
enum class EvDialog { NONE, STOP, CHARGE_LIMIT, SCHEDULE, COMPLETED, INTERRUPTED }

/**
 * The whole app: the main screen, plus at most one dialog drawn on top of it.
 * This function owns all the state; the screens only show it and report clicks back.
 */
@Composable
fun EvChargeApp(modifier: Modifier = Modifier, simulateCharging: Boolean = true) {
    var openDialog by remember { mutableStateOf(EvDialog.NONE) }
    var status by remember { mutableStateOf(ChargeStatus.CHARGING) }
    var batteryPercent by remember { mutableIntStateOf(62) }
    var chargeLimit by remember { mutableIntStateOf(80) }
    var schedule by remember { mutableStateOf(ChargeSchedule()) }

    // Fake charging: while status is CHARGING, add 1% every 2 seconds.
    // LaunchedEffect(status) restarts this block every time `status` changes.
    LaunchedEffect(status) {
        while (simulateCharging && status == ChargeStatus.CHARGING) {
            delay(2000)
            if (batteryPercent + 1 >= chargeLimit) {
                batteryPercent = chargeLimit
                status = ChargeStatus.COMPLETE
                openDialog = EvDialog.COMPLETED
            } else {
                batteryPercent += 1
            }
        }
    }
    ScaledToDesign(modifier = modifier) {
        Box(modifier = modifier.fillMaxSize()) {
            ChargingScreen(
                status = status,
                batteryPercent = batteryPercent,
                chargeLimit = chargeLimit,
                scheduleText = if (schedule.enabled) schedule.timeText() else "Off",
                onStopClick = { openDialog = EvDialog.STOP },
                onStartClick = { status = ChargeStatus.CHARGING },
                onChargeLimitClick = { openDialog = EvDialog.CHARGE_LIMIT },
                onScheduleClick = { openDialog = EvDialog.SCHEDULE },
                onRangeInfoClick = { openDialog = EvDialog.INTERRUPTED }
            )

            when (openDialog) {
                EvDialog.STOP -> StopChargingDialog(
                    onDismiss = { openDialog = EvDialog.NONE },
                    onConfirm = {
                        status = ChargeStatus.STOPPED
                        openDialog = EvDialog.NONE
                    }
                )

                EvDialog.CHARGE_LIMIT -> ChargeLimitDialog(
                    initialLimit = chargeLimit,
                    onDismiss = { openDialog = EvDialog.NONE },
                    onSave = { newLimit ->
                        chargeLimit = newLimit
                        // Raised the limit after charging finished? Then charge again.
                        if (status == ChargeStatus.COMPLETE && newLimit > batteryPercent) {
                            status = ChargeStatus.CHARGING
                        }
                        openDialog = EvDialog.NONE
                    }
                )

                EvDialog.SCHEDULE -> ScheduledChargingDialog(
                    initial = schedule,
                    onDismiss = { openDialog = EvDialog.NONE },
                    onSave = { newSchedule ->
                        schedule = newSchedule
                        openDialog = EvDialog.NONE
                    }
                )

                EvDialog.COMPLETED -> ChargingCompletedDialog(
                    onDismiss = { openDialog = EvDialog.NONE }
                )

                EvDialog.INTERRUPTED -> ChargingInterruptedDialog(
                    onClose = {
                        status = ChargeStatus.STOPPED   // charging did stop
                        openDialog = EvDialog.NONE
                    },
                    onRetry = {
                        status = ChargeStatus.CHARGING  // try again
                        openDialog = EvDialog.NONE
                    }
                )

                EvDialog.NONE -> Unit // no dialog
            }
        }
    }
}
