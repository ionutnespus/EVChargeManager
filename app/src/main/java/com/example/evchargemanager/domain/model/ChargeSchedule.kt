package com.example.evchargemanager.domain.model

/** Everything the Scheduled Charging dialog edits, in one value. */
data class ChargeSchedule(
    val enabled: Boolean = false,
    val hour: Int = 11,                       // 1..12
    val minute: Int = 0,                      // 0..55, steps of 5
    val isPm: Boolean = true,
    val days: Set<Int> = setOf(0, 1, 2, 3, 4) // positions in WEEK_DAYS (Mon..Fri)
)