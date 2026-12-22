package com.example.evchargemanager.domain.model

/** One snapshot of the car's charging, as the rest of the app sees it. */
data class ChargingStatus(
    val status: ChargeStatus = ChargeStatus.STOPPED,
    val batteryPercent: Int = 0,
    val chargeLimit: Int = 80,
    val minutesToLimit: Int = 0,
    val cableConnected: Boolean = true,
    val powerKw: Float = 0f,          // 0 when not charging
    val rangeKm: Int = 0,
    val session: ChargingSession = ChargingSession(),
    val connected: Boolean = true,    // false = the car (or KUKSA) can't be reached
)
