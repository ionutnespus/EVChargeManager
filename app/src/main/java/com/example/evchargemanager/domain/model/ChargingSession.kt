package com.example.evchargemanager.domain.model

import java.time.LocalDateTime

/**
 * The current (or last) charging session: from plugging the cable in until unplugging it.
 * startTime = null means nothing has charged since the cable was plugged in.
 */
data class ChargingSession(
    val startTime: LocalDateTime? = null,
    val durationMinutes: Int = 0,
    val energyAddedKwh: Float = 0f,
    val averagePowerKw: Float = 0f,
)
