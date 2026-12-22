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
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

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
                // Lost the car (e.g. Docker stopped) or the cable was pulled out while charging
                val lostCar = previous?.connected == true && !charging.connected
                val unplugged = previous?.status == ChargeStatus.CHARGING && charging.status == ChargeStatus.UNPLUGGED
                if (lostCar || unplugged) {
                    openDialog.value = EvDialog.INTERRUPTED
                }
                // Charging again (cable back in, or the car is reachable again): the warning is out of date
                if (previous?.isActive() == false && charging.isActive() && openDialog.value == EvDialog.INTERRUPTED) {
                    openDialog.value = EvDialog.NONE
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

    /** Cable out: the car has already stopped, so only close. Otherwise make sure it stops. */
    fun onInterruptedClose() {
        if (uiState.value.cableConnected) onConfirmStop() else onDismissDialog()
    }

    /** Without a cable there is nothing to retry: keep the dialog open. */
    fun onRetry() {
        if (!uiState.value.cableConnected) return
        openDialog.value = EvDialog.NONE
        viewModelScope.launch { startCharging() }
    }

    /** Really charging right now, and we can see it. */
    private fun ChargingStatus.isActive() = connected && status == ChargeStatus.CHARGING

    private fun toUiState(charging: ChargingStatus, schedule: ChargeSchedule, dialog: EvDialog): ChargingUiState {
        val isCharging = charging.status == ChargeStatus.CHARGING
        val session = charging.session
        val hasSession = session.startTime != null
        return ChargingUiState(
            status = charging.status,
            batteryPercent = charging.batteryPercent,
            chargeLimit = charging.chargeLimit,
            minutesRemaining = if (isCharging) charging.minutesToLimit else 0,
            cableConnected = charging.cableConnected,
            powerText = if (isCharging) "${charging.powerKw.roundToInt()} kW" else "--",
            energyAddedText = if (hasSession) "+ ${session.energyAddedKwh.kwhText()} kWh" else "--",
            rangeText = "${charging.rangeKm} km",
            session = SessionUi(
                started = session.startTime?.format(TIME_FORMAT) ?: "--",
                duration = if (hasSession) "${session.durationMinutes} min" else "--",
                energyAdded = if (hasSession) "${session.energyAddedKwh.kwhText()} kWh" else "--",
                averagePower = if (hasSession) "${session.averagePowerKw.roundToInt()} kW" else "--",
            ),
            schedule = schedule,
            scheduleText = if (schedule.enabled) schedule.timeText() else "Off",
            scheduledStartText = if (schedule.enabled) schedule.timeText() else null,
            openDialog = dialog,
        )
    }

    /** 0.75 -> "0.8", 28.4 -> "28": one decimal only for small numbers. */
    private fun Float.kwhText(): String =
        if (this < 10f) String.format(Locale.US, "%.1f", this) else roundToInt().toString()

    companion object {
        private val TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a", Locale.US)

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
