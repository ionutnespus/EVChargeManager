package com.example.evchargemanager.domain.usecase

import com.example.evchargemanager.domain.repository.VehicleEnergyRepository

class StartChargingUseCase(private val repository: VehicleEnergyRepository) {
    suspend operator fun invoke() = repository.startCharging()
}
