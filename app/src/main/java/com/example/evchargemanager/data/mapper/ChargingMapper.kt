package com.example.evchargemanager.data.mapper

import com.example.evchargemanager.car.dto.ChargingReading
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.model.ChargingStatus
import kotlin.math.roundToInt

/** Car units -> app model. Missing signals fall back to safe defaults. */
fun ChargingReading.toDomain(connected: Boolean = true): ChargingStatus {
    val battery = stateOfCharge?.roundToInt()?.coerceIn(0, 100) ?: 0
    val limit = chargeLimit?.coerceIn(0, 100) ?: 80
    val status = when {
        isCharging == true -> ChargeStatus.CHARGING
        battery >= limit -> ChargeStatus.COMPLETE
        else -> ChargeStatus.STOPPED
    }
    val minutes = if (status == ChargeStatus.CHARGING) ((timeToCompleteSeconds ?: 0) + 59) / 60 else 0
    return ChargingStatus(
        status = status,
        batteryPercent = battery,
        chargeLimit = limit,
        minutesToLimit = minutes,
        connected = connected,
    )
}
