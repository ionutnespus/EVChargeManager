package com.example.evchargemanager.data.fake

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * A pretend car for the emulator, previews and tests: while charging, the battery
 * goes up 1% every 2 seconds until it reaches the charge limit.
 */
class FakeVehicleEnergyRepository(
    private val scope: CoroutineScope
) : VehicleEnergyRepository {

    private val _charging = MutableStateFlow(
        ChargingStatus(
            status = ChargeStatus.CHARGING,
            batteryPercent = 62,
            chargeLimit = 80,
            minutesToLimit = minutesToLimit(62, 80)
        )
    )
    override val charging: StateFlow<ChargingStatus> = _charging.asStateFlow()

    private val _schedule = MutableStateFlow(ChargeSchedule())
    override val schedule: StateFlow<ChargeSchedule> = _schedule.asStateFlow()

    /** The running simulation, so stopCharging() can cancel it. */
    private var simulation: Job? = null

    init {
        simulation = scope.launch { simulate() }
    }

    override suspend fun startCharging() {
        simulation?.cancel()  // never run two loops at once
        _charging.update { it.copy(status = ChargeStatus.CHARGING) }
        simulation = scope.launch { simulate() }
    }

    override suspend fun stopCharging() {
        simulation?.cancel()
        simulation = null
        _charging.update { it.copy(status = ChargeStatus.STOPPED, minutesToLimit = 0) }
    }

    override suspend fun setChargeLimit(percent: Int) {
        _charging.update {
            it.copy(
                chargeLimit = percent,
                minutesToLimit = if (it.status == ChargeStatus.CHARGING) minutesToLimit(it.batteryPercent, percent) else 0
            )
        }
    }

    override suspend fun setSchedule(schedule: ChargeSchedule) {
        _schedule.value = schedule
    }

    /** Adds 1% every 2 seconds while charging; marks COMPLETE at the limit. */
    private suspend fun simulate() {
        while (_charging.value.status == ChargeStatus.CHARGING) {
            delay(2000)
            _charging.update {
                if (it.batteryPercent + 1 >= it.chargeLimit) {
                    it.copy(batteryPercent = it.chargeLimit, status = ChargeStatus.COMPLETE, minutesToLimit = 0)
                } else {
                    val newPercent = it.batteryPercent + 1
                    it.copy(batteryPercent = newPercent, minutesToLimit = minutesToLimit(newPercent, it.chargeLimit))
                }
            }
        }
    }

    // Rough estimate: about 1.9 minutes per percent (62% -> 80% in 34 min, like the design)
    private fun minutesToLimit(battery: Int, limit: Int): Int =
        ((limit - battery).coerceAtLeast(0) * 1.9).roundToInt()
}
