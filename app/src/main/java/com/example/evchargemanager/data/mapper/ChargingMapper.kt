package com.example.evchargemanager.data.mapper

import com.example.evchargemanager.car.dto.ChargingReading
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.model.ChargingSession
import com.example.evchargemanager.domain.model.ChargingStatus
import java.time.LocalDateTime
import kotlin.math.roundToInt

/** Car units -> app model. Missing signals fall back to safe defaults. */
fun ChargingReading.toDomain(connected: Boolean = true): ChargingStatus {
    val battery = stateOfCharge?.roundToInt()?.coerceIn(0, 100) ?: 0
    val limit = chargeLimit?.coerceIn(0, 100) ?: 80
    val plugged = cableConnected ?: true  // older broker/provider without the signal: assume plugged
    val status = when {
        !plugged -> ChargeStatus.UNPLUGGED
        isCharging == true -> ChargeStatus.CHARGING
        battery >= limit -> ChargeStatus.COMPLETE
        else -> ChargeStatus.STOPPED
    }
    val charging = status == ChargeStatus.CHARGING
    return ChargingStatus(
        status = status,
        batteryPercent = battery,
        chargeLimit = limit,
        minutesToLimit = if (charging) ((timeToCompleteSeconds ?: 0) + 59) / 60 else 0,
        cableConnected = plugged,
        powerKw = if (charging) ((currentPowerWatts ?: 0f) / 1000f).coerceAtLeast(0f) else 0f,
        rangeKm = (rangeMeters ?: 0) / 1000,
        session = ChargingSession(
            startTime = sessionStartTime?.let { runCatching { LocalDateTime.parse(it) }.getOrNull() },
            durationMinutes = (sessionDurationSeconds ?: 0) / 60,
            energyAddedKwh = sessionEnergyKwh ?: 0f,
            averagePowerKw = averagePowerKw ?: 0f,
        ),
        connected = connected,
    )
}
