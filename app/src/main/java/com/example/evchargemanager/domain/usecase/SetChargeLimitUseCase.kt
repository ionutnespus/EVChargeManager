package com.example.evchargemanager.domain.usecase

import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository

/**
 * Saves a new charge limit.
 * Business rule: if charging had finished and the new limit is above the battery level, charge again.
 */
class SetChargeLimitUseCase(private val repository: VehicleEnergyRepository) {
    suspend operator fun invoke(percent: Int) {
        repository.setChargeLimit(percent)
        val now = repository.charging.value
        if (now.status == ChargeStatus.COMPLETE && percent > now.batteryPercent) {
            repository.startCharging()
        }
    }
}
