package io.github.initor.karoo.enduranceguard.engine.reducer

import io.github.initor.karoo.enduranceguard.engine.model.GuardState
import io.github.initor.karoo.enduranceguard.engine.model.NutritionLedger
import io.github.initor.karoo.enduranceguard.engine.model.RideEvent
import io.github.initor.karoo.enduranceguard.engine.model.RidePhase
import io.github.initor.karoo.enduranceguard.engine.model.SensorSnapshot

/**
 * Deterministic, synchronous, side-effect-free state transition for the
 * Endurance Guard engine. Replaying the same ordered events from the same
 * initial state always produces a structurally equal [GuardState].
 *
 * ## Bootstrap validation policy (docs/spec/05 and /06)
 *
 * An event is either accepted in full or rejected in full. A rejected event
 * returns the previous state unchanged except for bounded diagnostics:
 * [GuardState.rejectedEventCount] is incremented (saturating at
 * [Int.MAX_VALUE]), and, when the rejected event is a
 * [RideEvent.SensorSample], [GuardState.lastSampleAccepted] becomes `false`.
 * Rejection never throws; recoverable sensor anomalies must not crash an
 * in-ride extension.
 *
 * Rejection rules, in evaluation order:
 * 1. Negative event time.
 * 2. Out-of-order event time: earlier than the last accepted event's time.
 *    An event time *equal* to the last accepted time is accepted, because
 *    independent sources (multiple sensors, intake logging) can legitimately
 *    report within the same millisecond.
 * 3. Invalid lifecycle transition: started only from IDLE, paused only from
 *    ACTIVE, resumed only from PAUSED, stopped from ACTIVE or PAUSED. A
 *    FINISHED ride accepts no further events; a new ride starts from
 *    [GuardState.Initial].
 * 4. Sensor samples are accepted only while ACTIVE. Samples during PAUSED,
 *    IDLE, or FINISHED are rejected (Milestone 2 device evidence may revise
 *    the pause policy).
 * 5. A sensor sample containing any negative channel value is rejected as a
 *    whole; negative power, heart rate, or cadence is implausible.
 *    Missing (`null`) channels are accepted, and zero power or zero cadence
 *    is a valid coasting observation, never treated as missing.
 * 6. Intake is accepted while ACTIVE or PAUSED (riders eat during stops) and
 *    rejected in IDLE or FINISHED. Any negative quantity rejects the whole
 *    event; zero quantities are valid.
 *
 * The bootstrap emits no recommendation: [GuardState.recommendation] stays
 * `null` and [GuardState.confidence] stays UNAVAILABLE regardless of input.
 */
fun reduce(state: GuardState, event: RideEvent): GuardState {
    if (event.atElapsedMillis < 0) return state.rejecting(event)
    val lastAccepted = state.lastAcceptedEventAtMillis
    if (lastAccepted != null && event.atElapsedMillis < lastAccepted) return state.rejecting(event)

    return when (event) {
        is RideEvent.RideStarted ->
            if (state.phase == RidePhase.IDLE) {
                state.accepting(event).copy(phase = RidePhase.ACTIVE)
            } else {
                state.rejecting(event)
            }

        is RideEvent.RidePaused ->
            if (state.phase == RidePhase.ACTIVE) {
                state.accepting(event).copy(phase = RidePhase.PAUSED)
            } else {
                state.rejecting(event)
            }

        is RideEvent.RideResumed ->
            if (state.phase == RidePhase.PAUSED) {
                state.accepting(event).copy(phase = RidePhase.ACTIVE)
            } else {
                state.rejecting(event)
            }

        is RideEvent.RideStopped ->
            if (state.phase == RidePhase.ACTIVE || state.phase == RidePhase.PAUSED) {
                state.accepting(event).copy(phase = RidePhase.FINISHED)
            } else {
                state.rejecting(event)
            }

        is RideEvent.SensorSample ->
            if (state.phase == RidePhase.ACTIVE && event.hasNoNegativeChannel()) {
                state.accepting(event).copy(
                    latestSensors = SensorSnapshot(
                        atElapsedMillis = event.atElapsedMillis,
                        powerWatts = event.powerWatts,
                        heartRateBpm = event.heartRateBpm,
                        cadenceRpm = event.cadenceRpm,
                    ),
                    lastSampleAccepted = true,
                )
            } else {
                state.rejecting(event)
            }

        is RideEvent.IntakeLogged ->
            if ((state.phase == RidePhase.ACTIVE || state.phase == RidePhase.PAUSED) &&
                event.carbsGrams >= 0 && event.fluidMilliliters >= 0 && event.sodiumMilligrams >= 0
            ) {
                state.accepting(event).copy(
                    intake = NutritionLedger(
                        carbsGrams = state.intake.carbsGrams + event.carbsGrams,
                        fluidMilliliters = state.intake.fluidMilliliters + event.fluidMilliliters,
                        sodiumMilligrams = state.intake.sodiumMilligrams + event.sodiumMilligrams,
                    ),
                )
            } else {
                state.rejecting(event)
            }
    }
}

private fun RideEvent.SensorSample.hasNoNegativeChannel(): Boolean =
    (powerWatts == null || powerWatts >= 0) &&
        (heartRateBpm == null || heartRateBpm >= 0) &&
        (cadenceRpm == null || cadenceRpm >= 0)

private fun GuardState.accepting(event: RideEvent): GuardState =
    copy(lastAcceptedEventAtMillis = event.atElapsedMillis)

private fun GuardState.rejecting(event: RideEvent): GuardState = copy(
    rejectedEventCount = if (rejectedEventCount == Int.MAX_VALUE) Int.MAX_VALUE else rejectedEventCount + 1,
    lastSampleAccepted = if (event is RideEvent.SensorSample) false else lastSampleAccepted,
)
