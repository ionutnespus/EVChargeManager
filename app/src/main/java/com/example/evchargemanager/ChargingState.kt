package com.example.evchargemanager

/** Where the charging is right now. */
enum class ChargeStatus { CHARGING, STOPPED, COMPLETE }

val WEEK_DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/** Everything the Scheduled Charging dialog edits, in one value. */
data class ChargeSchedule(
    val enabled: Boolean = false,
    val hour: Int = 11,                       // 1..12
    val minute: Int = 0,                      // 0..55, steps of 5
    val isPm: Boolean = true,
    val days: Set<Int> = setOf(0, 1, 2, 3, 4) // positions in WEEK_DAYS (Mon..Fri)
) {
    /** For example "11:00 PM" */
    fun timeText(): String = "$hour:${minute.toString().padStart(2, '0')} ${if (isPm) "PM" else "AM"}"
}
