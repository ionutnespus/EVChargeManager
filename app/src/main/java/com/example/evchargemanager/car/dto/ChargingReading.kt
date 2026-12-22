package com.example.evchargemanager.car.dto

/**
 * Raw charging values as KUKSA delivers them. Null = that signal has no value yet.
 * Units are the car's (VSS): percent as Float, time in seconds, power in W, range in m.
 */
data class ChargingReading(
    // Standard VSS
    val stateOfCharge: Float? = null,
    val isCharging: Boolean? = null,
    val timeToCompleteSeconds: Int? = null,
    val chargeLimit: Int? = null,
    val cableConnected: Boolean? = null,
    val currentPowerWatts: Float? = null,   // + into the battery, - out of it
    val rangeMeters: Int? = null,
    val averagePowerKw: Float? = null,
    // Custom overlay (Vehicle.EvCharging.Session.*)
    val sessionStartTime: String? = null,   // ISO-8601 local, "2026-12-17T09:50:00"
    val sessionDurationSeconds: Int? = null,
    val sessionEnergyKwh: Float? = null,
)
