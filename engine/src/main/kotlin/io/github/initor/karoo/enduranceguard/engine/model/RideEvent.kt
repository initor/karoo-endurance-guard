package io.github.initor.karoo.enduranceguard.engine.model

/**
 * A domain event observed during a ride.
 *
 * Events carry their own time: [atElapsedMillis] is milliseconds relative to
 * the ride-recording epoch chosen by the adapter, monotonic and never
 * wall-clock. The engine never reads a clock; the `:app` adapter is
 * responsible for normalizing event time before events reach the engine.
 */
sealed interface RideEvent {
    /** Ride-relative event time in milliseconds. Never wall-clock. */
    val atElapsedMillis: Long

    /** The ride recording started. Valid only from [RidePhase.IDLE]. */
    data class RideStarted(override val atElapsedMillis: Long) : RideEvent

    /** The ride was paused (manually or by auto-pause). Valid only from [RidePhase.ACTIVE]. */
    data class RidePaused(override val atElapsedMillis: Long) : RideEvent

    /** The ride resumed from pause. Valid only from [RidePhase.PAUSED]. */
    data class RideResumed(override val atElapsedMillis: Long) : RideEvent

    /** The ride ended. Valid from [RidePhase.ACTIVE] or [RidePhase.PAUSED]. */
    data class RideStopped(override val atElapsedMillis: Long) : RideEvent

    /**
     * A sensor observation. Every channel is optional: a missing sensor is
     * represented as `null`, never as a sentinel number. Zero is a valid
     * observation for power (coasting/stopped pedaling) and cadence
     * (coasting); it is not a missing value.
     */
    data class SensorSample(
        override val atElapsedMillis: Long,
        val powerWatts: Int? = null,
        val heartRateBpm: Int? = null,
        val cadenceRpm: Int? = null,
    ) : RideEvent

    /**
     * The rider explicitly logged nutrition intake. Quantities use integer
     * base units (grams, milliliters, milligrams) so ledger accumulation is
     * exact (docs/spec/08-testing.md numeric policy). Zero quantities are
     * valid (plain water carries no carbohydrate or sodium); negative
     * quantities are rejected by the reducer.
     */
    data class IntakeLogged(
        override val atElapsedMillis: Long,
        val carbsGrams: Int,
        val fluidMilliliters: Int,
        val sodiumMilligrams: Int,
        val source: IntakeSource,
    ) : RideEvent
}

/** What kind of item an [RideEvent.IntakeLogged] entry came from. */
enum class IntakeSource { GEL, DRINK, FOOD, ELECTROLYTE, CUSTOM }
