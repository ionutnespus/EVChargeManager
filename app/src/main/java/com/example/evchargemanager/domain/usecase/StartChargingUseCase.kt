package com.example.evchargemanager.domain.usecase

import com.example.evchargemanager.domain.repository.VehicleEnergyRepository

/**
 * Asks the car to start charging.
 * Business rule: only when a charging cable is plugged in (otherwise there is nothing to charge from).
 */
class StartChargingUseCase(private val repository: VehicleEnergyRepository) {
    suspend operator fun invoke() {
        if (repository.charging.value.cableConnected) repository.startCharging()
    }
}
