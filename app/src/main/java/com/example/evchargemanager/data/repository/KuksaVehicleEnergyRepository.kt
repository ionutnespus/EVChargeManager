package com.example.evchargemanager.data.repository

import android.util.Log
import com.example.evchargemanager.car.dto.ChargingReading
import com.example.evchargemanager.car.kuksa.KuksaConnection
import com.example.evchargemanager.car.kuksa.VssPaths
import com.example.evchargemanager.data.mapper.toDomain
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargeStatus
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.eclipse.kuksa.connectivity.databroker.v1.request.SubscribeRequest
import org.eclipse.kuksa.connectivity.databroker.v1.request.UpdateRequest
import org.eclipse.kuksa.proto.v1.Types

/**
 * The real car, through the KUKSA Databroker (kuksa.val.v1, like the team's KuksaManager).
 * Subscribes to the charging signals and keeps reconnecting every 3 s if the broker is down.
 */
class KuksaVehicleEnergyRepository(
    private val kuksa: KuksaConnection,
    private val scope: CoroutineScope,
) : VehicleEnergyRepository {

    private var reading = ChargingReading()

    private val _charging = MutableStateFlow(ChargingStatus(status = ChargeStatus.STOPPED, connected = false))
    override val charging: StateFlow<ChargingStatus> = _charging.asStateFlow()

    // No standard VSS signal for a weekly schedule yet, so it stays in the app for now.
    private val _schedule = MutableStateFlow(ChargeSchedule())
    override val schedule: StateFlow<ChargeSchedule> = _schedule.asStateFlow()

    init {
        scope.launch { keepSubscribed() }
    }

    private suspend fun keepSubscribed() {
        while (scope.isActive) {
            try {
                val connection = kuksa.get()
                val streams = VssPaths.SUBSCRIBED.map { path ->
                    connection.kuksaValV1.subscribe(SubscribeRequest(path, Types.Field.FIELD_VALUE))
                }
                merge(*streams.toTypedArray()).collect { response ->
                    response.updatesList.forEach { update -> apply(update.entry.path, update.entry.value) }
                    _charging.value = reading.toDomain(connected = true)
                }
            } catch (e: Exception) {
                Log.w(TAG, "KUKSA not reachable: ${e.message}")
            }
            // Stream ended or failed: show "disconnected", then try again.
            kuksa.reset()
            _charging.update { it.copy(connected = false) }
            delay(3_000)
        }
    }

    /** Copies one signal value into the current reading. */
    private fun apply(path: String, value: Types.Datapoint) {
        if (value.valueCase == Types.Datapoint.ValueCase.VALUE_NOT_SET) return
        reading = when (path) {
            VssPaths.STATE_OF_CHARGE -> reading.copy(stateOfCharge = value.asFloat())
            VssPaths.IS_CHARGING -> reading.copy(isCharging = value.bool)
            VssPaths.TIME_TO_COMPLETE -> reading.copy(timeToCompleteSeconds = value.asFloat()?.toInt())
            VssPaths.CHARGE_LIMIT -> reading.copy(chargeLimit = value.asFloat()?.toInt())
            else -> reading
        }
    }

    override suspend fun startCharging() = setTarget(VssPaths.START_STOP, datapoint { setString("START") })

    override suspend fun stopCharging() = setTarget(VssPaths.START_STOP, datapoint { setString("STOP") })

    override suspend fun setChargeLimit(percent: Int) {
        _charging.update { it.copy(chargeLimit = percent) }  // show it at once; the car confirms later
        setTarget(VssPaths.CHARGE_LIMIT, datapoint { setUint32(percent) })
    }

    override suspend fun setSchedule(schedule: ChargeSchedule) {
        _schedule.value = schedule
    }

    /** Asks the car to change an actuator. A provider (charging_provider.py) does the actual change. */
    private suspend fun setTarget(path: String, value: Types.Datapoint) {
        try {
            kuksa.get().kuksaValV1.update(UpdateRequest(path, value, Types.Field.FIELD_ACTUATOR_TARGET))
        } catch (e: Exception) {
            Log.w(TAG, "Could not set $path: ${e.message}")
        }
    }

    private fun datapoint(build: Types.Datapoint.Builder.() -> Unit): Types.Datapoint =
        Types.Datapoint.newBuilder().apply(build).build()

    /** Numbers can arrive as float, double or integer types depending on the VSS datatype. */
    private fun Types.Datapoint.asFloat(): Float? = when (valueCase) {
        Types.Datapoint.ValueCase.FLOAT -> float
        Types.Datapoint.ValueCase.DOUBLE -> double.toFloat()
        Types.Datapoint.ValueCase.UINT32 -> uint32.toFloat()
        Types.Datapoint.ValueCase.INT32 -> int32.toFloat()
        Types.Datapoint.ValueCase.UINT64 -> uint64.toFloat()
        Types.Datapoint.ValueCase.INT64 -> int64.toFloat()
        else -> null
    }

    private companion object { const val TAG = "KuksaVehicleRepo" }
}
