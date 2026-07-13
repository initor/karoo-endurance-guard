# 06 — Initial domain model

## Objective

Create enough domain structure to prove deterministic replay and missing-data
handling without implementing a real coaching algorithm.

## Required event model

The exact Kotlin syntax may vary, but the model MUST cover these concepts:

```kotlin
sealed interface RideEvent {
    val atElapsedMillis: Long

    data class RideStarted(...)
    data class RidePaused(...)
    data class RideResumed(...)
    data class RideStopped(...)

    data class SensorSample(
        override val atElapsedMillis: Long,
        val powerWatts: Int?,
        val heartRateBpm: Int?,
        val cadenceRpm: Int?,
    ) : RideEvent

    data class IntakeLogged(
        override val atElapsedMillis: Long,
        val carbsGrams: Double,
        val fluidMilliliters: Double,
        val sodiumMilligrams: Double,
        val source: IntakeSource,
    ) : RideEvent
}
```

The initial implementation MAY combine lifecycle events if it remains
exhaustive and clear.

## Required supporting concepts

At minimum, define:

- `RidePhase`: idle, active, paused, finished;
- `IntakeSource`: gel, drink, food, electrolyte, custom;
- `Confidence`: unavailable, low, medium, high;
- `SensorSnapshot` with optional sensor values and their event time;
- `NutritionLedger` with consumed carbohydrate, fluid, and sodium totals;
- `GuardState`;
- `Recommendation`, initially nullable or `None`;
- a bounded diagnostics count or summary.

## Guard state requirements

`GuardState` MUST contain enough information to test:

- current ride phase;
- last accepted event time;
- latest sensor snapshot;
- intake totals;
- whether the last sample was accepted;
- diagnostic count for rejected input;
- recommendation placeholder;
- confidence placeholder.

It MUST NOT contain Android or Karoo SDK types.

## Validation policy

The reducer MUST handle:

- negative event time;
- event time older than the last accepted event;
- negative intake quantities;
- implausible negative sensor values;
- missing power;
- missing HR;
- missing cadence;
- cadence equal to zero;
- samples during pause;
- duplicate timestamps.

Bootstrap policy:

- negative intake is rejected;
- missing sensor values are accepted;
- zero power and zero cadence are valid observations;
- negative sensor values are treated as missing or rejected consistently;
- out-of-order events do not mutate normal state and increment diagnostics;
- no event causes a recoverable sensor anomaly to throw.

The chosen details MUST be documented in KDoc and tests.

## No production recommendation algorithm

During bootstrap:

```text
recommendation = null / None
confidence     = unavailable
```

is acceptable and preferred.

Do not infer glycogen, calories, dehydration, sodium loss, or cardiac drift in
this milestone.

## Deterministic replay property

Given identical initial state and an identical ordered event sequence, the
final state MUST be structurally equal.

Tests must demonstrate this property without randomness or wall-clock time.
