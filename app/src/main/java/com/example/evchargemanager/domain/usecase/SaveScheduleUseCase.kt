package com.example.evchargemanager.domain.usecase

import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository

class SaveScheduleUseCase(private val repository: VehicleEnergyRepository) {
    suspend operator fun invoke(schedule: ChargeSchedule) = repository.setSchedule(schedule)
}
