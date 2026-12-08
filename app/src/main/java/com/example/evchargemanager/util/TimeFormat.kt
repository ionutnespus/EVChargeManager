package com.example.evchargemanager.util

import com.example.evchargemanager.domain.model.ChargeSchedule

/** Day names, in the order ChargeSchedule.days uses (0 = Mon). */
val WEEK_DAYS = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/** For example "11:00 PM" */
fun ChargeSchedule.timeText(): String =
    "$hour:${minute.toString().padStart(2, '0')} ${if (isPm) "PM" else "AM"}"
