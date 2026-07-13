package io.github.initor.karoo.enduranceguard.karoo

import io.github.initor.karoo.enduranceguard.engine.model.RideEvent
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.RideState
import io.hammerhead.karooext.models.StreamState
import kotlin.math.roundToInt

/**
 * Pure translation between Karoo SDK models and engine domain events.
 *
 * This is the only place SDK types may be converted to domain types; SDK
 * objects must never cross into `:engine` (docs/spec/07). The adapter holds
 * no state and performs no I/O: callers own subscriptions and supply the
 * ride-relative event time explicitly. Live wiring to `KarooSystemService`
 * is the physical-device milestone (docs/spec/12, Milestone 2).
 */
object KarooEventAdapter {

    /**
     * Stream identifiers the adapter will subscribe to in Milestone 2.
     * Verified against `DataType.Type` in karoo-ext 1.1.9 source; all three
     * are exported, documented constants.
     */
    val SENSOR_STREAM_IDS: List<String> = listOf(
        DataType.Type.POWER,
        DataType.Type.HEART_RATE,
        DataType.Type.CADENCE,
    )

    /**
     * Maps a [RideState] transition to a lifecycle [RideEvent].
     *
     * karoo-ext 1.1.9 models three ride states: `Idle` ("recording not yet
     * started or already finished"), `Recording`, and `Paused` (manual or
     * auto). Manual and auto pause are treated identically for now.
     * Returns `null` for transitions that carry no domain meaning (for
     * example, a repeated state or `Paused(auto = true)` replacing
     * `Paused(auto = false)`).
     */
    fun rideStateTransition(
        previous: RideState,
        next: RideState,
        atElapsedMillis: Long,
    ): RideEvent? = when {
        previous is RideState.Idle && next is RideState.Recording ->
            RideEvent.RideStarted(atElapsedMillis)

        previous is RideState.Recording && next is RideState.Paused ->
            RideEvent.RidePaused(atElapsedMillis)

        previous is RideState.Paused && next is RideState.Recording ->
            RideEvent.RideResumed(atElapsedMillis)

        (previous is RideState.Recording || previous is RideState.Paused) && next is RideState.Idle ->
            RideEvent.RideStopped(atElapsedMillis)

        else -> null
    }

    /**
     * Builds a domain sensor sample from the latest per-channel stream
     * states. A channel is present only while its stream is
     * [StreamState.Streaming] with a finite numeric value; `Searching`,
     * `Idle`, `NotAvailable`, absent streams, and non-finite values (NaN,
     * infinity) all become `null` (missing), which the engine accepts
     * without crashing. Conversion must never throw for a degenerate
     * sensor value (docs/spec/05, "Error handling").
     */
    fun sensorSample(
        atElapsedMillis: Long,
        power: StreamState? = null,
        heartRate: StreamState? = null,
        cadence: StreamState? = null,
    ): RideEvent.SensorSample = RideEvent.SensorSample(
        atElapsedMillis = atElapsedMillis,
        powerWatts = power.singleValueOrNull(),
        heartRateBpm = heartRate.singleValueOrNull(),
        cadenceRpm = cadence.singleValueOrNull(),
    )

    private fun StreamState?.singleValueOrNull(): Int? =
        (this as? StreamState.Streaming)?.dataPoint?.singleValue
            ?.takeIf { it.isFinite() }
            ?.roundToInt()
}
