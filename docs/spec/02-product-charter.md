# 02 — Product charter and scope

## Product statement

Endurance Guard will estimate ride load and nutrition-plan adherence from
observable cycling signals, then provide low-noise, real-time guidance for
long road rides.

The eventual observation set is expected to include:

- power;
- heart rate;
- cadence;
- active ride time and pause state;
- manually logged carbohydrate, fluid, and sodium intake;
- later, route/climb and environment context.

## What the product is

Endurance Guard is a state estimator and decision-support tool. It combines a
user-configured plan with sensor observations and explicit intake events.

It may eventually answer questions such as:

- Am I on track with carbohydrate intake?
- When is the next small intake due?
- Is sustained effort materially above the planned endurance load?
- Is heart-rate response drifting relative to power?
- How confident is the recommendation given missing or stale sensors?

## What the product is not

The product MUST NOT claim to directly measure:

- glycogen;
- blood glucose;
- hydration status;
- sweat sodium concentration;
- core temperature;
- medical risk.

It MUST NOT present estimates as diagnoses or guarantees. User-facing language
must distinguish plans, estimates, confidence, and observed data.

## Bootstrap scope

The bootstrap exists to prove repository quality and architecture. It includes:

- a compilable Android/Kotlin Karoo extension;
- a pure Kotlin engine module;
- deterministic domain events and state;
- tests for lifecycle, missing data, and intake logging;
- secure CI foundations.

The bootstrap MUST NOT include a production recommendation algorithm.

## Product principles

1. **Offline first.** A ride must not depend on internet connectivity.
2. **Low distraction.** Alerts must be sparse, actionable, and dismissible.
3. **Explainable.** A recommendation must eventually expose its principal
   reasons and confidence.
4. **Graceful degradation.** Missing HR or cadence must reduce confidence, not
   crash the app.
5. **User-controlled intake ledger.** The app never assumes a gel was consumed
   merely because a reminder was shown.
6. **Power-led estimation.** When reliable power is available, it is the
   primary workload observation; HR is a physiological response signal and
   cadence is context.
7. **No hidden telemetry.** The default product does not send ride or health
   data off the device.
8. **Deterministic core.** Recorded events can be replayed to reproduce engine
   state exactly.

## Initial user and hardware context

The primary design/test context is:

- high-volume recreational road riding, not competition;
- Hammerhead Karoo;
- SRAM Force AXS with a dual-sided power meter;
- heart-rate and cadence observations when available;
- long rides in SF Bay Area conditions.

The architecture MUST remain useful to other Karoo riders and MUST NOT encode
Cervélo- or Wayne-specific values in source code.
