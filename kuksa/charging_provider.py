"""
Pretend EV (the "provider" side) for the KUKSA Databroker. It plays the car:

- Reads what the app (or the CLI) asks for: StartStopCharging, ChargeLimit, schedule targets.
- Reads the charging cable sensor. YOU plug/unplug the cable from the CLI:
      publish Vehicle.Powertrain.TractionBattery.Charging.ChargingPort.AnyPosition.IsChargingCableConnected false
- Lets YOU set the battery level from the CLI (it continues from that value):
      publish Vehicle.Powertrain.TractionBattery.StateOfCharge.Displayed 30
- Publishes every 2 s: battery %, IsCharging, TimeToComplete, power, range, session data.

Rules (like a real car):
- No cable -> no charging. Pulling the cable out ends the charging (target set to STOP).
- Plugging the cable in starts a new session and starts charging at once,
  unless scheduled charging is on: then it waits for the scheduled time and day.
- The simulation is fast: +1% every 2 s, but times/energy are what a real car would report.

Run (broker must be running on port 55555, ideally with ev_charging_vss.json):
    cd C:\\Work\\in-tech\\Android\\kuksa-demo
    .\\.venv\\Scripts\\Activate.ps1
    python C:\\Work\\in-tech\\Android\\EVChargeManager\\kuksa\\charging_provider.py
"""
import time
from datetime import datetime

from kuksa_client.grpc import Datapoint, VSSClient

BAT = "Vehicle.Powertrain.TractionBattery"
CHG = f"{BAT}.Charging"
SOC = f"{BAT}.StateOfCharge.Displayed"
CURRENT_POWER = f"{BAT}.CurrentPower"          # W, + = into the battery
RANGE = f"{BAT}.Range"                         # m
IS_CHARGING = f"{CHG}.IsCharging"
TIME_TO_COMPLETE = f"{CHG}.TimeToComplete"     # s
AVERAGE_POWER = f"{CHG}.AveragePower"          # kW
CHARGE_LIMIT = f"{CHG}.ChargeLimit"
START_STOP = f"{CHG}.StartStopCharging"
CABLE = f"{CHG}.ChargingPort.AnyPosition.IsChargingCableConnected"

# Custom signals from ev_charging_vss.json (broker must be started with the overlay)
SCH = "Vehicle.EvCharging.Schedule"
SCHEDULE = [f"{SCH}.IsEnabled", f"{SCH}.StartTime", f"{SCH}.Days"]
SES = "Vehicle.EvCharging.Session"
SESSION_START, SESSION_DURATION, SESSION_ENERGY = f"{SES}.StartTime", f"{SES}.Duration", f"{SES}.EnergyAdded"

CAPACITY_KWH = 75.0
KWH_PER_PERCENT = CAPACITY_KWH / 100
KM_PER_KWH = 6.0
STEP_SECONDS = 2  # one step = +1 %. Bigger number = slower charging
DAYS = ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"]


def power_kw(soc):
    """DC fast charging curve: full power up to 50 %, then it slows down to protect the battery."""
    if soc < 50:
        return 120.0
    return max(120.0 - (soc - 50) * 2.5, 10.0)


def seconds_for_one_percent(soc):
    return KWH_PER_PERCENT / power_kw(soc) * 3600


def seconds_to_limit(soc, limit):
    return int(sum(seconds_for_one_percent(s) for s in range(int(soc), int(limit))))


soc = 62.0
published_soc = None  # what we wrote last; another value in the broker means the CLI changed it
limit = 80
charging = False
plugged = None
session = {"start": "", "seconds": 0.0, "kwh": 0.0}
schedule_echo = {}
last_schedule_trigger = None
overlay_ok = True


def value(dp, default=None):
    return default if dp is None or dp.value is None else dp.value


def custom(action):
    """Runs a call that uses the custom overlay signals; warns once if the overlay is missing."""
    global overlay_ok
    try:
        return action()
    except Exception as e:
        if overlay_ok:
            print(f"Custom signals not available ({e}). Start the broker with ev_charging_vss.json.")
            overlay_ok = False
        return None


with VSSClient("127.0.0.1", 55555) as client:
    print("Connected to KUKSA. Ctrl+C to stop.")
    client.set_current_values({CHARGE_LIMIT: Datapoint(limit)})
    if value(client.get_current_values([CABLE]).get(CABLE)) is None:
        client.set_current_values({CABLE: Datapoint(True)})  # start with the cable plugged in

    while True:
        # 1. Schedule: accept what the app asked (target) and report it back (current value)
        def echo_schedule():
            for path, dp in client.get_target_values(SCHEDULE).items():
                if dp is not None and schedule_echo.get(path) != dp.value:
                    schedule_echo[path] = dp.value
                    print(f"Schedule {path.split('.')[-1]} = {dp.value}")
                    client.set_current_values({path: Datapoint(dp.value)})
            return client.get_current_values(SCHEDULE)
        sch = custom(echo_schedule) or {}
        sch_enabled = bool(value(sch.get(SCHEDULE[0]), False))
        sch_time = value(sch.get(SCHEDULE[1]), "")
        sch_days = [d.strip() for d in value(sch.get(SCHEDULE[2]), "").split(",") if d.strip()]

        # 2. Cable (a sensor: the CLI/you change it, we only read it)
        now_plugged = bool(value(client.get_current_values([CABLE]).get(CABLE), True))
        if now_plugged != plugged:
            if now_plugged:
                print("Cable plugged in: new session" + (" (waiting for schedule)" if sch_enabled else ""))
                session = {"start": "", "seconds": 0.0, "kwh": 0.0}
                client.set_target_values({START_STOP: Datapoint("STOP" if sch_enabled else "START")})
            elif plugged is not None:
                print("Cable unplugged: charging ends")
                client.set_target_values({START_STOP: Datapoint("STOP")})
            plugged = now_plugged

        # 3. Scheduled start: right day, right minute, cable in
        now = datetime.now()
        key = now.strftime("%Y-%m-%d %H:%M")
        if (plugged and sch_enabled and sch_time == now.strftime("%H:%M")
                and DAYS[now.weekday()] in sch_days and last_schedule_trigger != key):
            last_schedule_trigger = key
            print(f"Scheduled time {sch_time} reached: starting")
            client.set_target_values({START_STOP: Datapoint("START")})

        # 4. What does the app want?
        targets = client.get_target_values([START_STOP, CHARGE_LIMIT])
        wants_charge = value(targets.get(START_STOP)) == "START"
        new_limit = value(targets.get(CHARGE_LIMIT))
        if new_limit is not None and int(new_limit) != limit:
            limit = int(new_limit)
            print(f"Charge limit: {limit}%")
            client.set_current_values({CHARGE_LIMIT: Datapoint(limit)})

        # The battery level: did someone publish a new one from the CLI?
        broker_soc = value(client.get_current_values([SOC]).get(SOC))
        if published_soc is not None and broker_soc is not None and abs(broker_soc - published_soc) > 0.01:
            soc = min(max(float(broker_soc), 0.0), 100.0)
            print(f"Battery level set from outside: {soc:.0f}%")

        # 5. Charge one step (+1 %) if allowed
        was_charging = charging
        charging = plugged and wants_charge and soc < limit
        power = 0.0
        if charging:
            power = power_kw(soc)
            if not session["start"]:
                session["start"] = now.isoformat(timespec="seconds")
            session["seconds"] += seconds_for_one_percent(soc)
            session["kwh"] += KWH_PER_PERCENT
            soc = min(soc + 1, limit)
            if soc >= limit:
                charging = False
                print("Reached the limit: charging complete")
        elif was_charging:
            print("Charging stopped")

        # 6. Publish what the car is doing now
        avg = session["kwh"] / (session["seconds"] / 3600) if session["seconds"] else 0.0
        client.set_current_values({
            SOC: Datapoint(soc),
            IS_CHARGING: Datapoint(charging),
            TIME_TO_COMPLETE: Datapoint(seconds_to_limit(soc, limit) if charging else 0),
            CURRENT_POWER: Datapoint(power * 1000 if charging else 0.0),
            RANGE: Datapoint(int(soc / 100 * CAPACITY_KWH * KM_PER_KWH * 1000)),
            AVERAGE_POWER: Datapoint(round(avg, 1)),
        })
        published_soc = soc
        custom(lambda: client.set_current_values({
            SESSION_START: Datapoint(session["start"]),
            SESSION_DURATION: Datapoint(int(session["seconds"])),
            SESSION_ENERGY: Datapoint(round(session["kwh"], 2)),
        }))
        print(f"SoC {soc:.0f}%  cable={'in' if plugged else 'out'}  charging={charging}  "
              f"power={power:.0f} kW  limit={limit}%")
        time.sleep(STEP_SECONDS)
