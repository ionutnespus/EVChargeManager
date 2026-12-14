package com.example.evchargemanager.domain.usecase

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.flow.StateFlow

/** The scheduled-charging settings. */
class ObserveScheduleUseCase(private val repository: VehicleEnergyRepository) {
    operator fun invoke(): StateFlow<ChargeSchedule> = repository.schedule
}
