package com.example.evchargemanager.ui.charging

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus

/** Which dialog is open on top of the main screen (NONE = no dialog). */
enum class EvDialog { NONE, STOP, CHARGE_LIMIT, SCHEDULE, COMPLETED, INTERRUPTED }

/** Everything the charging screen draws, already prepared. The defaults match the design. */
data class ChargingUiState(
    val status: ChargeStatus = ChargeStatus.CHARGING,
    val batteryPercent: Int = 62,
    val chargeLimit: Int = 80,
    val minutesRemaining: Int = 34,
    val schedule: ChargeSchedule = ChargeSchedule(),
    val scheduleText: String = "Off",
    val openDialog: EvDialog = EvDialog.NONE,
)
