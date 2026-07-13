# 05 — Architecture and data flow

## Architectural style

Use a small functional core with an imperative shell.

```text
Karoo event stream
      │
      ▼
KarooEventAdapter (:app)
      │ RideEvent
      ▼
reduce(state, event) (:engine)
      │ GuardState
      ▼
App coordinator / renderer (:app)
      │
      ├── in-ride field
      ├── alert effect
      └── local configuration UI
```

The engine owns meaning. The app owns I/O.

## State transition contract

The engine exposes a single obvious state transition entry point, equivalent
to:

```kotlin
fun reduce(
    state: GuardState,
    event: RideEvent,
): GuardState
```

Equivalent names are acceptable. The function MUST be:

- deterministic;
- synchronous;
- side-effect free;
- total over all defined event variants;
- safe when sensor values are absent.

The engine MUST NOT use singleton mutable state.

## Immutability

Domain events and domain state SHOULD use immutable Kotlin data classes and
sealed interfaces. Mutable collections MUST NOT escape public engine APIs.

## Time model

All event time used by the engine must be explicit in the event. Use monotonic
ride-relative milliseconds or Kotlin `Duration`, not wall-clock timestamps.

The app adapter is responsible for obtaining and normalizing event time.

The engine MUST NOT call:

- `System.currentTimeMillis()`;
- `Clock.system*`;
- Android clock APIs;
- locale or timezone APIs.

## Units

Use explicit names or value types for units. Avoid ambiguous numeric fields.

Preferred examples:

```text
powerWatts
heartRateBpm
cadenceRpm
carbsGrams
fluidMilliliters
sodiumMilligrams
elapsedMillis
workKilojoules
```

A value-class unit system MAY be introduced later if it remains Android-free
and does not obscure simple arithmetic.

## Error handling

Invalid or out-of-order domain input must not crash an in-ride extension.

For bootstrap, define and document one policy:

- reject the event by returning unchanged state; and
- increment or append a bounded diagnostic indicator in state.

Do not throw for recoverable sensor anomalies.

Programmer errors and impossible internal invariants MAY use `require` or
`check`, but not on untrusted device samples.

## Configuration boundary

User configuration belongs to `:app` persistence. The engine receives an
immutable configuration snapshot or a configuration-change event.

The engine MUST NOT read preferences directly.

## Future algorithm boundary

Production policies SHOULD be represented behind pure interfaces or
functions, for example:

```kotlin
fun recommend(
    state: GuardState,
    configuration: GuardConfiguration,
): Recommendation?
```

Do not create a plugin framework during bootstrap. One clear function is
enough.

## Logging

The engine does not log. It may expose bounded diagnostics in state.

The app may use Android logging in debug builds. Logs MUST NOT contain precise
location, raw personal ride history, tokens, or nutrition/health profile
values by default.
