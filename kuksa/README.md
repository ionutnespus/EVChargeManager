# KUKSA files for EV Charge Manager

- `ev_charging_vss.json`: custom VSS overlay. Adds `Vehicle.EvCharging.Schedule.IsEnabled / StartTime / Days`,
  which standard VSS doesn't have. The broker loads it **on top of** its built-in standard VSS file.
- `charging_provider.py`: pretend car. Publishes battery data, obeys START/STOP, charge limit and schedule.

## Start the broker with the overlay (PowerShell)

1. Find the name of the built-in VSS file (once per image version):

       docker inspect ghcr.io/eclipse-kuksa/kuksa-databroker:latest --format "{{json .Config.Env}}"

   Look for `KUKSA_DATABROKER_METADATA_FILE=vss_release_X.Y.json`.

2. Start the broker with both files (6.0 for the current image; replace if step 1 shows another version):

       docker run -it --rm --name kuksa-databroker --network kuksa -p 55555:55555 `
         -v C:\Work\in-tech\Android\EVChargeManager\kuksa:/overlay `
         -e KUKSA_DATABROKER_METADATA_FILE=vss_release_6.0.json,/overlay/ev_charging_vss.json `
         ghcr.io/eclipse-kuksa/kuksa-databroker:latest --insecure

3. Check in the CLI: `metadata Vehicle.EvCharging` should list the 3 schedule signals.

## Custom signals

- `Vehicle.EvCharging.Schedule.*` (actuators): IsEnabled, StartTime "HH:mm", Days "MON,WED".
- `Vehicle.EvCharging.Session.*` (sensors, written by the provider): StartTime (ISO date-time), Duration (s), EnergyAdded (kWh).

After changing `ev_charging_vss.json`, restart the broker (and then the provider and the app).

## Test like a real car (CLI)

    # Pull the cable out: charging stops, the app shows "Not plugged in" (+ Interrupted dialog if it was charging)
    publish Vehicle.Powertrain.TractionBattery.Charging.ChargingPort.AnyPosition.IsChargingCableConnected false
    # Plug it back in: new session, charging starts at once (or waits for the schedule if it's on)
    publish Vehicle.Powertrain.TractionBattery.Charging.ChargingPort.AnyPosition.IsChargingCableConnected true
    # Scheduled start: set a time 1-2 minutes ahead, then plug in
    actuate Vehicle.EvCharging.Schedule.IsEnabled true
    actuate Vehicle.EvCharging.Schedule.StartTime 14:35
    actuate Vehicle.EvCharging.Schedule.Days MON,TUE,WED,THU,FRI,SAT,SUN

`publish` = what the car reports (sensors). `actuate` = a request; the provider has to run to apply it.

## Reset the values (CLI, provider running)

    actuate Vehicle.Powertrain.TractionBattery.Charging.StartStopCharging STOP
    actuate Vehicle.Powertrain.TractionBattery.Charging.ChargeLimit 80
    publish Vehicle.Powertrain.TractionBattery.StateOfCharge.Displayed 30

Unplugging and plugging the cable back in resets the session values. Slower charging: raise `STEP_SECONDS` in the provider.
