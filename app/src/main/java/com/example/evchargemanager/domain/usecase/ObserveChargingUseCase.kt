package com.example.evchargemanager.domain.usecase

import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.flow.StateFlow

/** The live charging state of the car. */
class ObserveChargingUseCase(private val repository: VehicleEnergyRepository) {
    operator fun invoke(): StateFlow<ChargingStatus> = repository.charging
}
