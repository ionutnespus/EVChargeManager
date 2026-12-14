package com.example.evchargemanager.car.dto

/**
 * Raw charging values as KUKSA delivers them. Null = that signal has no value yet.
 * Units are the car's: percent as Float, time in seconds.
 */
data class ChargingReading(
    val stateOfCharge: Float? = null,
    val isCharging: Boolean? = null,
    val timeToCompleteSeconds: Int? = null,
    val chargeLimit: Int? = null,
)
