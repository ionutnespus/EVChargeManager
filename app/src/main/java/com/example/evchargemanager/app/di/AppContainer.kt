package com.example.evchargemanager.app.di

import com.example.evchargemanager.car.kuksa.KuksaConnection
import com.example.evchargemanager.data.fake.FakeVehicleEnergyRepository
import com.example.evchargemanager.data.repository.KuksaVehicleEnergyRepository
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

/** true = pretend car (no Docker needed). false = real signals from the KUKSA Databroker. */
const val USE_FAKE_VEHICLE = false

/** Manual DI: builds every long-lived object once. The only place that picks fake vs. real car. */
class AppContainer {
    // Lives as long as the app. SupervisorJob: one failing task doesn't cancel the others.
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val kuksaConnection by lazy { KuksaConnection(host = "10.0.2.2", port = 55555) }

    val vehicleEnergyRepository: VehicleEnergyRepository by lazy {
        if (USE_FAKE_VEHICLE) FakeVehicleEnergyRepository(appScope)
        else KuksaVehicleEnergyRepository(kuksaConnection, appScope)
    }

    // Use cases are tiny and stateless, so `by lazy` just avoids building them before use.
    val observeCharging by lazy { ObserveChargingUseCase(vehicleEnergyRepository) }
    val observeSchedule by lazy { ObserveScheduleUseCase(vehicleEnergyRepository) }
    val startCharging by lazy { StartChargingUseCase(vehicleEnergyRepository) }
    val stopCharging by lazy { StopChargingUseCase(vehicleEnergyRepository) }
    val setChargeLimit by lazy { SetChargeLimitUseCase(vehicleEnergyRepository) }
    val saveSchedule by lazy { SaveScheduleUseCase(vehicleEnergyRepository) }
}
