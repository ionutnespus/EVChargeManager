package com.example.evchargemanager.app.di

import com.example.evchargemanager.data.fake.FakeVehicleEnergyRepository
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import com.example.evchargemanager.domain.usecase.ObserveChargingUseCase
import com.example.evchargemanager.domain.usecase.ObserveScheduleUseCase
import com.example.evchargemanager.domain.usecase.SaveScheduleUseCase
import com.example.evchargemanager.domain.usecase.SetChargeLimitUseCase
import com.example.evchargemanager.domain.usecase.StartChargingUseCase
import com.example.evchargemanager.domain.usecase.StopChargingUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Manual DI: builds every long-lived object once. The only place that picks fake vs. real car. */
class AppContainer {
    // Lives as long as the app. SupervisorJob: one failing task doesn't cancel the others.
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val vehicleEnergyRepository: VehicleEnergyRepository by lazy {
        FakeVehicleEnergyRepository(appScope)   // Phase C swaps this for the KUKSA repository
    }

    // Use cases are tiny and stateless, so `by lazy` just avoids building them before use.
    val observeCharging by lazy { ObserveChargingUseCase(vehicleEnergyRepository) }
    val observeSchedule by lazy { ObserveScheduleUseCase(vehicleEnergyRepository) }
    val startCharging by lazy { StartChargingUseCase(vehicleEnergyRepository) }
    val stopCharging by lazy { StopChargingUseCase(vehicleEnergyRepository) }
    val setChargeLimit by lazy { SetChargeLimitUseCase(vehicleEnergyRepository) }
    val saveSchedule by lazy { SaveScheduleUseCase(vehicleEnergyRepository) }
}
