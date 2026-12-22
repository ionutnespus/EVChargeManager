package com.example.evchargemanager.ui.charging

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.ui.charging.dialogs.ChargeLimitDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingCompletedDialog
import com.example.evchargemanager.ui.charging.dialogs.ChargingInterruptedDialog
import com.example.evchargemanager.ui.charging.dialogs.ScheduledChargingDialog
import com.example.evchargemanager.ui.charging.dialogs.StopChargingDialog
import com.example.evchargemanager.ui.components.ScaledToDesign

/** Connects the ViewModel to the UI. MainActivity shows this. */
@Composable
fun ChargingRoute(
    modifier: Modifier = Modifier,
    viewModel: ChargingViewModel = viewModel(factory = ChargingViewModel.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ChargingContent(
        state = state,
        modifier = modifier,
        onStopClick = viewModel::onStopClick,
        onStartClick = viewModel::onStartClick,
        onChargeLimitClick = viewModel::onChargeLimitClick,
        onScheduleClick = viewModel::onScheduleClick,
        onRangeInfoClick = viewModel::onRangeInfoClick,
        onDismissDialog = viewModel::onDismissDialog,
        onConfirmStop = viewModel::onConfirmStop,
        onSaveChargeLimit = viewModel::onSaveChargeLimit,
        onSaveSchedule = viewModel::onSaveSchedule,
        onInterruptedClose = viewModel::onInterruptedClose,
        onRetry = viewModel::onRetry,
    )
}

/** The main screen plus at most one dialog on top. No state of its own: it draws [state]. */
@Composable
fun ChargingContent(
    state: ChargingUiState,
    modifier: Modifier = Modifier,
    onStopClick: () -> Unit = {},
    onStartClick: () -> Unit = {},
    onChargeLimitClick: () -> Unit = {},
    onScheduleClick: () -> Unit = {},
    onRangeInfoClick: () -> Unit = {},
    onDismissDialog: () -> Unit = {},
    onConfirmStop: () -> Unit = {},
    onSaveChargeLimit: (Int) -> Unit = {},
    onSaveSchedule: (ChargeSchedule) -> Unit = {},
    onInterruptedClose: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    ScaledToDesign(modifier = modifier) {
        Box(modifier = modifier.fillMaxSize()) {
            ChargingScreen(
                status = state.status,
                batteryPercent = state.batteryPercent,
                chargeLimit = state.chargeLimit,
                minutesRemaining = state.minutesRemaining,
                scheduleText = state.scheduleText,
                scheduledStartText = state.scheduledStartText,
                cableConnected = state.cableConnected,
                powerText = state.powerText,
                energyAddedText = state.energyAddedText,
                rangeText = state.rangeText,
                session = state.session,
                onStopClick = onStopClick,
                onStartClick = onStartClick,
                onChargeLimitClick = onChargeLimitClick,
                onScheduleClick = onScheduleClick,
                onRangeInfoClick = onRangeInfoClick,
            )

            when (state.openDialog) {
                EvDialog.STOP -> StopChargingDialog(onDismiss = onDismissDialog, onConfirm = onConfirmStop)
                EvDialog.CHARGE_LIMIT -> ChargeLimitDialog(
                    initialLimit = state.chargeLimit,
                    onDismiss = onDismissDialog,
                    onSave = onSaveChargeLimit,
                )
                EvDialog.SCHEDULE -> ScheduledChargingDialog(
                    initial = state.schedule,
                    onDismiss = onDismissDialog,
                    onSave = onSaveSchedule,
                )
                EvDialog.COMPLETED -> ChargingCompletedDialog(onDismiss = onDismissDialog)
                EvDialog.INTERRUPTED -> ChargingInterruptedDialog(onClose = onInterruptedClose, onRetry = onRetry)
                EvDialog.NONE -> Unit
            }
        }
    }
}

@Preview(widthDp = 1408, heightDp = 792)
@Composable
fun ChargingContentPreview() {
    ChargingContent(state = ChargingUiState())
}
