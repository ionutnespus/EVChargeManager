package com.example.evchargemanager.car.kuksa

/** The VSS signals the app uses. Check them with the CLI: `metadata Vehicle.Powertrain.TractionBattery` */
object VssPaths {
    private const val CHARGING = "Vehicle.Powertrain.TractionBattery.Charging"

    const val STATE_OF_CHARGE = "Vehicle.Powertrain.TractionBattery.StateOfCharge.Displayed" // sensor, float %
    const val IS_CHARGING = "$CHARGING.IsCharging"                 // sensor, bool
    const val TIME_TO_COMPLETE = "$CHARGING.TimeToComplete"         // sensor, uint32 seconds
    const val CHARGE_LIMIT = "$CHARGING.ChargeLimit"                // actuator, uint8 %
    const val START_STOP = "$CHARGING.StartStopCharging"            // actuator, string START / STOP

    /** Everything the app subscribes to. */
    val SUBSCRIBED = listOf(STATE_OF_CHARGE, IS_CHARGING, TIME_TO_COMPLETE, CHARGE_LIMIT)
}
