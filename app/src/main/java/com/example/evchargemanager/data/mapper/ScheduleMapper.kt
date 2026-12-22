package com.example.evchargemanager.data.mapper

import com.example.evchargemanager.car.dto.ScheduleReading
import com.example.evchargemanager.domain.model.ChargeSchedule

private val VSS_DAYS = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")

/** App model -> car format: 12-hour clock to "HH:mm", day positions to "MON,TUE". */
fun ChargeSchedule.toReading(): ScheduleReading {
    val hour24 = (hour % 12) + if (isPm) 12 else 0
    return ScheduleReading(
        isEnabled = enabled,
        startTime = "%02d:%02d".format(hour24, minute),
        days = days.sorted().joinToString(",") { VSS_DAYS[it] },
    )
}

/** Car format -> app model. Anything missing or unreadable keeps the value from [current]. */
fun ScheduleReading.toDomain(current: ChargeSchedule): ChargeSchedule {
    val time = startTime?.split(":")?.mapNotNull { it.trim().toIntOrNull() }?.takeIf { it.size == 2 }
    val hour24 = time?.get(0)
    return current.copy(
        enabled = isEnabled ?: current.enabled,
        hour = hour24?.let { if (it % 12 == 0) 12 else it % 12 } ?: current.hour,
        minute = time?.get(1) ?: current.minute,
        isPm = hour24?.let { it >= 12 } ?: current.isPm,
        days = days?.split(",")?.mapNotNull { VSS_DAYS.indexOf(it.trim().uppercase()).takeIf { i -> i >= 0 } }?.toSet()
            ?: current.days,
    )
}
