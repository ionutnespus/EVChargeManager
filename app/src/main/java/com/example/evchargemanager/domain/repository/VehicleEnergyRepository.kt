package com.example.evchargemanager.domain.repository

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus
import kotlinx.coroutines.flow.StateFlow

/** What the app needs from the car. The fake and (later) KUKSA both implement it. */
interface VehicleEnergyRepository {
    val charging: StateFlow<ChargingStatus>
    val schedule: StateFlow<ChargeSchedule>
    suspend fun startCharging()
    suspend fun stopCharging()
    suspend fun setChargeLimit(percent: Int)
    suspend fun setSchedule(schedule: ChargeSchedule)
}
