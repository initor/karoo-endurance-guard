package io.github.initor.karoo.enduranceguard.engine

import io.github.initor.karoo.enduranceguard.engine.model.GuardState
import io.github.initor.karoo.enduranceguard.engine.model.IntakeSource
import io.github.initor.karoo.enduranceguard.engine.model.RideEvent
import io.github.initor.karoo.enduranceguard.engine.reducer.reduce
import kotlin.test.Test
import kotlin.test.assertEquals

class DeterministicReplayTest {

    /**
     * A fixed ride mixing accepted and rejected events: lifecycle, samples
     * with and without sensors, intake, out-of-order and negative-value
     * anomalies. No randomness and no wall-clock time.
     */
    private val fixture: List<RideEvent> = listOf(
        RideEvent.SensorSample(0, powerWatts = 100), // rejected: ride not started
        RideEvent.RideStarted(1_000),
        RideEvent.SensorSample(2_000, powerWatts = 180, heartRateBpm = 130, cadenceRpm = 85),
        RideEvent.SensorSample(3_000, powerWatts = 0, heartRateBpm = 131, cadenceRpm = 0),
        RideEvent.SensorSample(2_500, powerWatts = 400), // rejected: out of order
        RideEvent.IntakeLogged(600_000, 25, 150, 100, IntakeSource.GEL),
        RideEvent.SensorSample(600_000, heartRateBpm = 140), // duplicate timestamp: accepted
        RideEvent.RidePaused(900_000),
        RideEvent.SensorSample(901_000, powerWatts = 150), // rejected: paused
        RideEvent.IntakeLogged(950_000, 30, 500, 300, IntakeSource.DRINK),
        RideEvent.RideResumed(1_000_000),
        RideEvent.SensorSample(1_001_000, powerWatts = 210, heartRateBpm = -1), // rejected: negative
        RideEvent.SensorSample(1_002_000, powerWatts = 210, heartRateBpm = 138),
        RideEvent.IntakeLogged(1_200_000, -5, 0, 0, IntakeSource.CUSTOM), // rejected: negative
        RideEvent.RideStopped(3_600_000),
        RideEvent.RideStarted(3_700_000), // rejected: ride already finished
    )

    private fun replay(events: List<RideEvent>): GuardState =
        events.fold(GuardState.Initial, ::reduce)

    @Test
    fun `replaying the same events from the initial state produces a structurally equal final state`() {
        val first = replay(fixture)
        val second = replay(fixture)
        assertEquals(first, second)
    }

    @Test
    fun `replay reproduces every intermediate state, not only the final one`() {
        val firstTrace = fixture.runningFold(GuardState.Initial, ::reduce)
        val secondTrace = fixture.runningFold(GuardState.Initial, ::reduce)
        assertEquals(firstTrace, secondTrace)
    }

    @Test
    fun `the fixture exercises both accepted and rejected events`() {
        val final = replay(fixture)
        assertEquals(6, final.rejectedEventCount)
        assertEquals(55, final.intake.carbsGrams)
        assertEquals(650, final.intake.fluidMilliliters)
        assertEquals(400, final.intake.sodiumMilligrams)
    }
}
