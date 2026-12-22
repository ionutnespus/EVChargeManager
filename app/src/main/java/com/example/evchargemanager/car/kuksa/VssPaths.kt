package com.example.evchargemanager.car.kuksa

/** The VSS signals the app uses. Check them with the CLI: `metadata Vehicle.Powertrain.TractionBattery` */
object VssPaths {
    private const val BATTERY = "Vehicle.Powertrain.TractionBattery"
    private const val CHARGING = "$BATTERY.Charging"

    // ---- Standard VSS (built into the broker, vss_release_6.0.json) ----
    const val STATE_OF_CHARGE = "$BATTERY.StateOfCharge.Displayed"  // sensor, float %
    const val CURRENT_POWER = "$BATTERY.CurrentPower"                 // sensor, float W (+ = into the battery)
    const val RANGE = "$BATTERY.Range"                                // sensor, uint32 m
    const val IS_CHARGING = "$CHARGING.IsCharging"                    // sensor, bool
    const val TIME_TO_COMPLETE = "$CHARGING.TimeToComplete"           // sensor, uint32 seconds
    const val AVERAGE_POWER = "$CHARGING.AveragePower"                // sensor, float kW (current/last session)
    const val CABLE_CONNECTED = "$CHARGING.ChargingPort.AnyPosition.IsChargingCableConnected" // sensor, bool
    const val CHARGE_LIMIT = "$CHARGING.ChargeLimit"                  // actuator, uint8 %
    const val START_STOP = "$CHARGING.StartStopCharging"              // actuator, string START / STOP

    /** Standard charging signals the app subscribes to. */
    val SUBSCRIBED = listOf(
        STATE_OF_CHARGE, IS_CHARGING, TIME_TO_COMPLETE, CHARGE_LIMIT,
        CABLE_CONNECTED, CURRENT_POWER, RANGE, AVERAGE_POWER,
    )

    // ---- Custom signals: kuksa/ev_charging_vss.json (the broker must be started with it) ----
    private const val SCHEDULE = "Vehicle.EvCharging.Schedule"
    const val SCHEDULE_ENABLED = "$SCHEDULE.IsEnabled"      // actuator, bool
    const val SCHEDULE_START_TIME = "$SCHEDULE.StartTime"   // actuator, string "23:00"
    const val SCHEDULE_DAYS = "$SCHEDULE.Days"              // actuator, string "MON,TUE"
    val SCHEDULE_PATHS = listOf(SCHEDULE_ENABLED, SCHEDULE_START_TIME, SCHEDULE_DAYS)

    private const val SESSION = "Vehicle.EvCharging.Session"
    const val SESSION_START_TIME = "$SESSION.StartTime"     // sensor, string ISO-8601 local date-time
    const val SESSION_DURATION = "$SESSION.Duration"        // sensor, uint32 seconds of charging
    const val SESSION_ENERGY = "$SESSION.EnergyAdded"       // sensor, float kWh
    val SESSION_PATHS = listOf(SESSION_START_TIME, SESSION_DURATION, SESSION_ENERGY)
}
