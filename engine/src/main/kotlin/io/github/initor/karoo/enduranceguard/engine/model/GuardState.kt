package io.github.initor.karoo.enduranceguard.engine.model

/** Lifecycle phase of the current ride. */
enum class RidePhase { IDLE, ACTIVE, PAUSED, FINISHED }

/**
 * How trustworthy the engine's current estimate is. The bootstrap engine
 * always reports [UNAVAILABLE]; a real confidence model is a later milestone.
 */
enum class Confidence { UNAVAILABLE, LOW, MEDIUM, HIGH }

/**
 * The most recently accepted sensor observation. `null` channels mean the
 * sensor value was absent in that sample, not zero.
 */
data class SensorSnapshot(
    /** Ride-relative time of the sample this snapshot came from. */
    val atElapsedMillis: Long,
    val powerWatts: Int? = null,
    val heartRateBpm: Int? = null,
    val cadenceRpm: Int? = null,
)

/**
 * Totals of explicitly logged intake, in integer base units so accumulation
 * is exact. The ledger only ever reflects what the rider logged; the engine
 * never assumes consumption.
 */
data class NutritionLedger(
    val carbsGrams: Int = 0,
    val fluidMilliliters: Int = 0,
    val sodiumMilligrams: Int = 0,
)

/**
 * Immutable engine state produced by `reduce`. Contains no Android or Karoo
 * SDK types and no wall-clock values; replaying the same events from
 * [Initial] always reproduces a structurally equal state.
 *
 * @property phase current ride lifecycle phase.
 * @property lastAcceptedEventAtMillis ride-relative time of the last accepted
 *   event, or `null` before any event has been accepted.
 * @property latestSensors last accepted sensor snapshot, or `null` before any
 *   sample has been accepted.
 * @property intake totals of explicitly logged intake.
 * @property lastSampleAccepted whether the most recent [RideEvent.SensorSample]
 *   was accepted; `null` until the first sample is observed. Only sample
 *   events change this flag.
 * @property rejectedEventCount bounded diagnostic counter of rejected events.
 *   Saturates at [Int.MAX_VALUE] instead of overflowing.
 * @property recommendation always `null` in the bootstrap: no production
 *   recommendation policy exists yet.
 * @property confidence always [Confidence.UNAVAILABLE] in the bootstrap.
 */
data class GuardState(
    val phase: RidePhase = RidePhase.IDLE,
    val lastAcceptedEventAtMillis: Long? = null,
    val latestSensors: SensorSnapshot? = null,
    val intake: NutritionLedger = NutritionLedger(),
    val lastSampleAccepted: Boolean? = null,
    val rejectedEventCount: Int = 0,
    val recommendation: Recommendation? = null,
    val confidence: Confidence = Confidence.UNAVAILABLE,
) {
    companion object {
        /** State before any ride activity. */
        val Initial: GuardState = GuardState()
    }
}
