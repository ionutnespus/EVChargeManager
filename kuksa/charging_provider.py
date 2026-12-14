"""
Pretend EV charger for the KUKSA Databroker (the "provider" side).

- Publishes battery %, IsCharging and TimeToComplete every 2 s.
- Obeys what the app asks for: StartStopCharging (START/STOP) and ChargeLimit targets.

Run (broker must be running on port 55555):
    cd C:\\Work\\in-tech\\Android\\kuksa-demo
    .\\.venv\\Scripts\\Activate.ps1
    python C:\\Work\\in-tech\\Android\\EVChargeManager\\kuksa\\charging_provider.py
"""
import time

from kuksa_client.grpc import Datapoint, VSSClient

CHG = "Vehicle.Powertrain.TractionBattery.Charging"
SOC = "Vehicle.Powertrain.TractionBattery.StateOfCharge.Displayed"
IS_CHARGING = f"{CHG}.IsCharging"
TIME_TO_COMPLETE = f"{CHG}.TimeToComplete"
CHARGE_LIMIT = f"{CHG}.ChargeLimit"
START_STOP = f"{CHG}.StartStopCharging"

SECONDS_PER_PERCENT = 114  # about 1.9 min per %, like the design (62% -> 80% in 34 min)

soc = 62.0
limit = 80
charging = False
last_command = None

with VSSClient("127.0.0.1", 55555) as client:
    print("Connected to KUKSA. Ctrl+C to stop.")
    client.set_current_values({CHARGE_LIMIT: Datapoint(limit)})

    while True:
        # 1. What does the app want?
        targets = client.get_target_values([START_STOP, CHARGE_LIMIT])
        cmd = targets.get(START_STOP)
        if cmd is not None and cmd.value != last_command:
            last_command = cmd.value
            print(f"App asked: {last_command}")
        new_limit = targets.get(CHARGE_LIMIT)
        if new_limit is not None and int(new_limit.value) != limit:
            limit = int(new_limit.value)
            print(f"App set charge limit: {limit}%")
            client.set_current_values({CHARGE_LIMIT: Datapoint(limit)})

        # 2. Charge unless the app said STOP or we're at the limit; one step = +1%
        was_charging = charging
        charging = last_command != "STOP" and soc < limit
        if charging:
            soc = min(soc + 1, limit)
            charging = soc < limit
        if was_charging and not charging and soc >= limit:
            print("Reached the limit: charging complete")

        # 3. Publish what the car is doing now
        remaining = int((limit - soc) * SECONDS_PER_PERCENT) if charging else 0
        client.set_current_values({
            SOC: Datapoint(soc),
            IS_CHARGING: Datapoint(charging),
            TIME_TO_COMPLETE: Datapoint(remaining),
        })
        print(f"SoC {soc:.0f}%  charging={charging}  limit={limit}%")
        time.sleep(2)
