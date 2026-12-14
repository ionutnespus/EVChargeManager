package com.example.evchargemanager.ui.charging

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.evchargemanager.app.EvChargeApplication
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.usecase.ObserveChargingUseCase
import com.example.evchargemanager.domain.usecase.ObserveScheduleUseCase
import com.example.evchargemanager.domain.usecase.SaveScheduleUseCase
import com.example.evchargemanager.domain.usecase.SetChargeLimitUseCase
import com.example.evchargemanager.domain.usecase.StartChargingUseCase
import com.example.evchargemanager.domain.usecase.StopChargingUseCase
import com.example.evchargemanager.util.timeText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Turns car data into ChargingUiState and turns clicks into use-case calls.
 * Survives rotation; the screen only reads [uiState] and calls the on...() functions.
 */
class ChargingViewModel(
    observeCharging: ObserveChargingUseCase,
    observeSchedule: ObserveScheduleUseCase,
    private val startCharging: StartChargingUseCase,
    private val stopCharging: StopChargingUseCase,
    private val setChargeLimit: SetChargeLimitUseCase,
    private val saveSchedule: SaveScheduleUseCase,
) : ViewModel() {

    private val openDialog = MutableStateFlow(EvDialog.NONE)

    val uiState: StateFlow<ChargingUiState> =
        combine(observeCharging(), observeSchedule(), openDialog) { charging, schedule, dialog ->
            toUiState(charging, schedule, dialog)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = toUiState(observeCharging().value, observeSchedule().value, EvDialog.NONE)
        )

    init {
        // Open dialogs on changes coming from the car.
        viewModelScope.launch {
            var previous: ChargingStatus? = null
            observeCharging().collect { charging ->
                if (previous?.status == ChargeStatus.CHARGING && charging.status == ChargeStatus.COMPLETE) {
                    openDialog.value = EvDialog.COMPLETED
                }
                // Lost the car (e.g. Docker stopped) -> "Charging interrupted"
                if (previous?.connected == true && !charging.connected) {
                    openDialog.value = EvDialog.INTERRUPTED
                }
                previous = charging
            }
        }
    }

    // ---- Clicks on the main screen ----
    fun onStopClick() { openDialog.value = EvDialog.STOP }
    fun onStartClick() { viewModelScope.launch { startCharging() } }
    fun onChargeLimitClick() { openDialog.value = EvDialog.CHARGE_LIMIT }
    fun onScheduleClick() { openDialog.value = EvDialog.SCHEDULE }
    fun onRangeInfoClick() { openDialog.value = EvDialog.INTERRUPTED }  // temporary trigger

    // ---- Dialog results ----
    fun onDismissDialog() { openDialog.value = EvDialog.NONE }

    fun onConfirmStop() {
        openDialog.value = EvDialog.NONE
        viewModelScope.launch { stopCharging() }
    }

    fun onSaveChargeLimit(percent: Int) {
        openDialog.value = EvDialog.NONE
        viewModelScope.launch { setChargeLimit(percent) }
    }

    fun onSaveSchedule(schedule: ChargeSchedule) {
        openDialog.value = EvDialog.NONE
        viewModelScope.launch { saveSchedule(schedule) }
    }

    fun onInterruptedClose() = onConfirmStop()  // charging did stop
    fun onRetry() {
        openDialog.value = EvDialog.NONE
        viewModelScope.launch { startCharging() }
    }

    private fun toUiState(charging: ChargingStatus, schedule: ChargeSchedule, dialog: EvDialog) =
        ChargingUiState(
            status = charging.status,
            batteryPercent = charging.batteryPercent,
            chargeLimit = charging.chargeLimit,
            minutesRemaining = if (charging.status == ChargeStatus.CHARGING) charging.minutesToLimit else 0,
            schedule = schedule,
            scheduleText = if (schedule.enabled) schedule.timeText() else "Off",
            openDialog = dialog,
        )

    companion object {
        /** Tells viewModel() how to build this ViewModel from the AppContainer (manual DI). */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as EvChargeApplication
                val c = app.container
                ChargingViewModel(
                    observeCharging = c.observeCharging,
                    observeSchedule = c.observeSchedule,
                    startCharging = c.startCharging,
                    stopCharging = c.stopCharging,
                    setChargeLimit = c.setChargeLimit,
                    saveSchedule = c.saveSchedule,
                )
            }
        }
    }
}
