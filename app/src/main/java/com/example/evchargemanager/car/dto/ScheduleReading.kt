package com.example.evchargemanager.car.dto

/** The schedule as the car stores it (custom VSS overlay). Null = not set yet. */
data class ScheduleReading(
    val isEnabled: Boolean? = null,
    val startTime: String? = null,   // "23:00"
    val days: String? = null,        // "MON,TUE,WED,THU,FRI"
)
