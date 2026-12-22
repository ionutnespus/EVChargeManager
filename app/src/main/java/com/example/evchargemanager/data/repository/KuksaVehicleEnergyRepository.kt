package com.example.evchargemanager.data.repository

import android.util.Log
import com.example.evchargemanager.car.dto.ChargingReading
import com.example.evchargemanager.car.dto.ScheduleReading
import com.example.evchargemanager.car.kuksa.KuksaConnection
import com.example.evchargemanager.car.kuksa.VssPaths
import com.example.evchargemanager.data.mapper.toDomain
import com.example.evchargemanager.data.mapper.toReading
import com.example.evchargemanager.domain.model.ChargeSchedule
import com.example.evchargemanager.domain.model.ChargingStatus
import com.example.evchargemanager.domain.repository.VehicleEnergyRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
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

    // Raw values from both subscriptions. update { } makes changes from the two loops safe.
    private val reading = MutableStateFlow(ChargingReading())
    private val connected = MutableStateFlow(false)

    override val charging: StateFlow<ChargingStatus> =
        combine(reading, connected) { r, c -> r.toDomain(connected = c) }
            .stateIn(scope, SharingStarted.Eagerly, ChargingReading().toDomain(connected = false))

    // The schedule uses our custom signals from kuksa/ev_charging_vss.json.
    private var scheduleReading = ScheduleReading()
    private val _schedule = MutableStateFlow(ChargeSchedule())
    override val schedule: StateFlow<ChargeSchedule> = _schedule.asStateFlow()

    init {
        scope.launch { keepSubscribed() }
        scope.launch { keepCustomSubscribed() }
    }

    private suspend fun keepSubscribed() {
        while (scope.isActive) {
            try {
                val connection = kuksa.get()
                val streams = VssPaths.SUBSCRIBED.map { path ->
                    connection.kuksaValV1.subscribe(SubscribeRequest(path, Types.Field.FIELD_VALUE))
                }
                merge(*streams.toTypedArray()).collect { response ->
                    connected.value = true  // data arrives, so the broker is there
                    response.updatesList.forEach { update -> apply(update.entry.path, update.entry.value) }
                }
            } catch (e: Exception) {
                Log.w(TAG, "KUKSA not reachable: ${e.message}")
            }
            // Stream ended or failed: show "disconnected", then try again.
            kuksa.reset()
            connected.value = false
            delay(3_000)
        }
    }

    /**
     * Our custom signals (schedule + session), separate on purpose: if the broker was started
     * without the overlay, these paths don't exist, and that must not break the battery data.
     */
    private suspend fun keepCustomSubscribed() {
        while (scope.isActive) {
            try {
                val connection = kuksa.get()
                val streams = (VssPaths.SCHEDULE_PATHS + VssPaths.SESSION_PATHS).map { path ->
                    connection.kuksaValV1.subscribe(SubscribeRequest(path, Types.Field.FIELD_VALUE))
                }
                merge(*streams.toTypedArray()).collect { response ->
                    response.updatesList.forEach { update ->
                        val path = update.entry.path
                        if (path in VssPaths.SCHEDULE_PATHS) {
                            applySchedule(path, update.entry.value)
                            _schedule.value = scheduleReading.toDomain(current = _schedule.value)
                        } else {
                            apply(path, update.entry.value)
                        }
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Custom signals not available (overlay loaded?): ${e.message}")
            }
            delay(5_000)
        }
    }

    private fun applySchedule(path: String, value: Types.Datapoint) {
        if (value.valueCase == Types.Datapoint.ValueCase.VALUE_NOT_SET) return
        scheduleReading = when (path) {
            VssPaths.SCHEDULE_ENABLED -> scheduleReading.copy(isEnabled = value.bool)
            VssPaths.SCHEDULE_START_TIME -> scheduleReading.copy(startTime = value.string)
            VssPaths.SCHEDULE_DAYS -> scheduleReading.copy(days = value.string)
            else -> scheduleReading
        }
    }

    /** Copies one signal value into the current reading. */
    private fun apply(path: String, value: Types.Datapoint) {
        if (value.valueCase == Types.Datapoint.ValueCase.VALUE_NOT_SET) return
        reading.update { r ->
            when (path) {
                VssPaths.STATE_OF_CHARGE -> r.copy(stateOfCharge = value.asFloat())
                VssPaths.IS_CHARGING -> r.copy(isCharging = value.bool)
                VssPaths.TIME_TO_COMPLETE -> r.copy(timeToCompleteSeconds = value.asFloat()?.toInt())
                VssPaths.CHARGE_LIMIT -> r.copy(chargeLimit = value.asFloat()?.toInt())
                VssPaths.CABLE_CONNECTED -> r.copy(cableConnected = value.bool)
                VssPaths.CURRENT_POWER -> r.copy(currentPowerWatts = value.asFloat())
                VssPaths.RANGE -> r.copy(rangeMeters = value.asFloat()?.toInt())
                VssPaths.AVERAGE_POWER -> r.copy(averagePowerKw = value.asFloat())
                VssPaths.SESSION_START_TIME -> r.copy(sessionStartTime = value.string.ifBlank { null })
                VssPaths.SESSION_DURATION -> r.copy(sessionDurationSeconds = value.asFloat()?.toInt())
                VssPaths.SESSION_ENERGY -> r.copy(sessionEnergyKwh = value.asFloat())
                else -> r
            }
        }
    }

    override suspend fun startCharging() = setTarget(VssPaths.START_STOP, datapoint { setString("START") })

    override suspend fun stopCharging() = setTarget(VssPaths.START_STOP, datapoint { setString("STOP") })

    override suspend fun setChargeLimit(percent: Int) {
        reading.update { it.copy(chargeLimit = percent) }  // show it at once; the car confirms later
        setTarget(VssPaths.CHARGE_LIMIT, datapoint { setUint32(percent) })
    }

    override suspend fun setSchedule(schedule: ChargeSchedule) {
        _schedule.value = schedule  // show it at once; the car confirms later
        val car = schedule.toReading()
        setTarget(VssPaths.SCHEDULE_ENABLED, datapoint { setBool(car.isEnabled == true) })
        setTarget(VssPaths.SCHEDULE_START_TIME, datapoint { setString(car.startTime.orEmpty()) })
        setTarget(VssPaths.SCHEDULE_DAYS, datapoint { setString(car.days.orEmpty()) })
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
