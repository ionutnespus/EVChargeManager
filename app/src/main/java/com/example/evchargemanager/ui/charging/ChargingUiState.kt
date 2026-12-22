package com.example.evchargemanager.ui.charging

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus

/** Which dialog is open on top of the main screen (NONE = no dialog). */
enum class EvDialog { NONE, STOP, CHARGE_LIMIT, SCHEDULE, COMPLETED, INTERRUPTED }

/** Everything the charging screen draws, already prepared as text. The defaults match the design. */
data class ChargingUiState(
    val status: ChargeStatus = ChargeStatus.CHARGING,
    val batteryPercent: Int = 62,
    val chargeLimit: Int = 80,
    val minutesRemaining: Int = 34,
    val cableConnected: Boolean = true,
    val powerText: String = "125 kW",
    val energyAddedText: String = "+ 28 kWh",
    val rangeText: String = "310 km",
    val session: SessionUi = SessionUi(),
    val schedule: ChargeSchedule = ChargeSchedule(),
    val scheduleText: String = "Off",
    val scheduledStartText: String? = null,  // "11:00 PM" when a schedule is on, else null
    val openDialog: EvDialog = EvDialog.NONE,
)

/** The lines of the Charging Session card. */
data class SessionUi(
    val started: String = "9:50 AM",
    val duration: String = "34 min",
    val energyAdded: String = "28 kWh",
    val averagePower: String = "122 kW",
)
