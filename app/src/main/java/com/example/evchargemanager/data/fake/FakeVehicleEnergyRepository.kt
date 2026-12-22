package com.example.evchargemanager.data.fake

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.model.ChargingSession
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
import java.time.LocalDateTime
import kotlin.math.roundToInt

/**
 * A pretend car for the emulator, previews and tests: while charging, the battery
 * goes up 1% every 2 seconds until it reaches the charge limit. The cable is always plugged in.
 */
class FakeVehicleEnergyRepository(
    private val scope: CoroutineScope
) : VehicleEnergyRepository {

    private val _charging = MutableStateFlow(
        ChargingStatus(
            status = ChargeStatus.CHARGING,
            batteryPercent = 62,
            chargeLimit = 80,
            minutesToLimit = minutesToLimit(62, 80),
            powerKw = POWER_KW,
            rangeKm = rangeKm(62),
            session = ChargingSession(startTime = LocalDateTime.now()),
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
        _charging.update { it.copy(status = ChargeStatus.CHARGING, powerKw = POWER_KW) }
        simulation = scope.launch { simulate() }
    }

    override suspend fun stopCharging() {
        simulation?.cancel()
        simulation = null
        _charging.update { it.copy(status = ChargeStatus.STOPPED, minutesToLimit = 0, powerKw = 0f) }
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
                val newPercent = (it.batteryPercent + 1).coerceAtMost(it.chargeLimit)
                val done = newPercent >= it.chargeLimit
                val session = it.session.copy(
                    durationMinutes = it.session.durationMinutes + 1,
                    energyAddedKwh = it.session.energyAddedKwh + KWH_PER_PERCENT,
                    averagePowerKw = POWER_KW,
                )
                it.copy(
                    batteryPercent = newPercent,
                    status = if (done) ChargeStatus.COMPLETE else ChargeStatus.CHARGING,
                    minutesToLimit = if (done) 0 else minutesToLimit(newPercent, it.chargeLimit),
                    powerKw = if (done) 0f else POWER_KW,
                    rangeKm = rangeKm(newPercent),
                    session = session,
                )
            }
        }
    }

    // Rough estimate: about 1.9 minutes per percent (62% -> 80% in 34 min, like the design)
    private fun minutesToLimit(battery: Int, limit: Int): Int =
        ((limit - battery).coerceAtLeast(0) * 1.9).roundToInt()

    private fun rangeKm(percent: Int) = (percent * KM_PER_PERCENT).roundToInt()

    private companion object {
        const val POWER_KW = 24f
        const val KWH_PER_PERCENT = 0.75f   // 75 kWh battery
        const val KM_PER_PERCENT = 4.5f
    }
}
