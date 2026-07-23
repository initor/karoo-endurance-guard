package io.github.initor.karoo.enduranceguard.engine

import io.github.initor.karoo.enduranceguard.engine.model.Confidence
import io.github.initor.karoo.enduranceguard.engine.model.GuardState
import io.github.initor.karoo.enduranceguard.engine.model.IntakeSource
import io.github.initor.karoo.enduranceguard.engine.model.NutritionLedger
import io.github.initor.karoo.enduranceguard.engine.model.RideEvent
import io.github.initor.karoo.enduranceguard.engine.model.RidePhase
import io.github.initor.karoo.enduranceguard.engine.model.SensorSnapshot
import io.github.initor.karoo.enduranceguard.engine.reducer.reduce
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class GuardReducerTest {

    private fun ride(vararg events: RideEvent): GuardState =
        events.fold(GuardState.Initial, ::reduce)

    private fun intake(
        at: Long,
        carbs: Int = 0,
        fluid: Int = 0,
        sodium: Int = 0,
        source: IntakeSource = IntakeSource.CUSTOM,
    ) = RideEvent.IntakeLogged(at, carbs, fluid, sodium, source)

    // Lifecycle

    @Test
    fun `start pause resume stop transitions are accepted in order`() {
        var state = GuardState.Initial

        state = reduce(state, RideEvent.RideStarted(0))
        assertEquals(RidePhase.ACTIVE, state.phase)

        state = reduce(state, RideEvent.RidePaused(60_000))
        assertEquals(RidePhase.PAUSED, state.phase)

        state = reduce(state, RideEvent.RideResumed(120_000))
        assertEquals(RidePhase.ACTIVE, state.phase)

        state = reduce(state, RideEvent.RideStopped(180_000))
        assertEquals(RidePhase.FINISHED, state.phase)

        assertEquals(0, state.rejectedEventCount)
        assertEquals(180_000, state.lastAcceptedEventAtMillis)
    }

    @Test
    fun `stop is accepted directly from pause`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.RidePaused(1_000),
            RideEvent.RideStopped(2_000),
        )
        assertEquals(RidePhase.FINISHED, state.phase)
        assertEquals(0, state.rejectedEventCount)
    }

    @Test
    fun `invalid lifecycle transitions are rejected without changing phase`() {
        val idle = GuardState.Initial
        assertEquals(RidePhase.IDLE, reduce(idle, RideEvent.RidePaused(0)).phase)
        assertEquals(RidePhase.IDLE, reduce(idle, RideEvent.RideResumed(0)).phase)
        assertEquals(RidePhase.IDLE, reduce(idle, RideEvent.RideStopped(0)).phase)
        assertEquals(1, reduce(idle, RideEvent.RideStopped(0)).rejectedEventCount)

        val active = ride(RideEvent.RideStarted(0))
        val doubleStart = reduce(active, RideEvent.RideStarted(1_000))
        assertEquals(RidePhase.ACTIVE, doubleStart.phase)
        assertEquals(1, doubleStart.rejectedEventCount)

        val resumedWhileActive = reduce(active, RideEvent.RideResumed(1_000))
        assertEquals(RidePhase.ACTIVE, resumedWhileActive.phase)
        assertEquals(1, resumedWhileActive.rejectedEventCount)
    }

    @Test
    fun `finished ride accepts no further events`() {
        val finished = ride(RideEvent.RideStarted(0), RideEvent.RideStopped(1_000))

        val afterStart = reduce(finished, RideEvent.RideStarted(2_000))
        assertEquals(RidePhase.FINISHED, afterStart.phase)
        assertEquals(1, afterStart.rejectedEventCount)

        val afterSample = reduce(finished, RideEvent.SensorSample(2_000, powerWatts = 200))
        assertEquals(RidePhase.FINISHED, afterSample.phase)
        assertNull(afterSample.latestSensors)
        assertEquals(1, afterSample.rejectedEventCount)

        val afterIntake = reduce(finished, intake(2_000, carbs = 25))
        assertEquals(NutritionLedger(), afterIntake.intake)
        assertEquals(1, afterIntake.rejectedEventCount)
    }

    // Sensor samples

    @Test
    fun `sample with all sensors present updates the snapshot`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 210, heartRateBpm = 141, cadenceRpm = 88),
        )
        assertEquals(
            SensorSnapshot(5_000, powerWatts = 210, heartRateBpm = 141, cadenceRpm = 88),
            state.latestSensors,
        )
        assertEquals(true, state.lastSampleAccepted)
        assertEquals(0, state.rejectedEventCount)
    }

    @Test
    fun `sample with missing power is accepted and power stays absent`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = null, heartRateBpm = 140, cadenceRpm = 90),
        )
        assertEquals(true, state.lastSampleAccepted)
        assertNull(state.latestSensors?.powerWatts)
        assertEquals(140, state.latestSensors?.heartRateBpm)
    }

    @Test
    fun `sample with missing heart rate is accepted and heart rate stays absent`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 200, heartRateBpm = null, cadenceRpm = 90),
        )
        assertEquals(true, state.lastSampleAccepted)
        assertNull(state.latestSensors?.heartRateBpm)
        assertEquals(200, state.latestSensors?.powerWatts)
    }

    @Test
    fun `sample with missing cadence is accepted and cadence stays absent`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 200, heartRateBpm = 140, cadenceRpm = null),
        )
        assertEquals(true, state.lastSampleAccepted)
        assertNull(state.latestSensors?.cadenceRpm)
    }

    @Test
    fun `sample with every sensor missing is still accepted`() {
        val state = ride(RideEvent.RideStarted(0), RideEvent.SensorSample(5_000))
        assertEquals(true, state.lastSampleAccepted)
        assertEquals(SensorSnapshot(5_000), state.latestSensors)
        assertEquals(0, state.rejectedEventCount)
    }

    @Test
    fun `zero cadence is preserved as a valid coasting observation`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 0, heartRateBpm = 120, cadenceRpm = 0),
        )
        assertEquals(0, state.latestSensors?.cadenceRpm)
        assertEquals(0, state.latestSensors?.powerWatts)
        assertEquals(true, state.lastSampleAccepted)
        assertEquals(0, state.rejectedEventCount)
    }

    @Test
    fun `sample with a negative sensor value is rejected as a whole`() {
        val before = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 200, heartRateBpm = 140, cadenceRpm = 90),
        )
        val after = reduce(before, RideEvent.SensorSample(6_000, powerWatts = -5, heartRateBpm = 141))

        assertEquals(before.latestSensors, after.latestSensors)
        assertEquals(false, after.lastSampleAccepted)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
        assertEquals(before.lastAcceptedEventAtMillis, after.lastAcceptedEventAtMillis)
    }

    @Test
    fun `sample with negative heart rate is rejected as a whole`() {
        val before = ride(RideEvent.RideStarted(0))
        val after = reduce(before, RideEvent.SensorSample(5_000, heartRateBpm = -1))

        assertNull(after.latestSensors)
        assertEquals(false, after.lastSampleAccepted)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
    }

    @Test
    fun `sample with negative cadence is rejected as a whole`() {
        val before = ride(RideEvent.RideStarted(0))
        val after = reduce(before, RideEvent.SensorSample(5_000, powerWatts = 200, cadenceRpm = -30))

        assertNull(after.latestSensors)
        assertEquals(false, after.lastSampleAccepted)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
    }

    @Test
    fun `sample during pause is rejected without changing latest sensors`() {
        val paused = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 200),
            RideEvent.RidePaused(10_000),
        )
        val after = reduce(paused, RideEvent.SensorSample(11_000, powerWatts = 180))

        assertEquals(paused.latestSensors, after.latestSensors)
        assertEquals(false, after.lastSampleAccepted)
        assertEquals(paused.rejectedEventCount + 1, after.rejectedEventCount)
        assertEquals(RidePhase.PAUSED, after.phase)
    }

    @Test
    fun `sample before the ride starts is rejected`() {
        val state = reduce(GuardState.Initial, RideEvent.SensorSample(0, powerWatts = 150))
        assertNull(state.latestSensors)
        assertEquals(false, state.lastSampleAccepted)
        assertEquals(1, state.rejectedEventCount)
    }

    // Intake ledger

    @Test
    fun `valid intake accumulates exactly in integer base units`() {
        val state = ride(
            RideEvent.RideStarted(0),
            intake(600_000, carbs = 25, fluid = 150, sodium = 100, source = IntakeSource.GEL),
            intake(1_200_000, carbs = 30, fluid = 500, sodium = 300, source = IntakeSource.DRINK),
            intake(1_800_000, carbs = 0, fluid = 250, sodium = 0, source = IntakeSource.DRINK),
        )
        assertEquals(
            NutritionLedger(carbsGrams = 55, fluidMilliliters = 900, sodiumMilligrams = 400),
            state.intake,
        )
        assertEquals(0, state.rejectedEventCount)
    }

    @Test
    fun `intake during pause is accepted`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.RidePaused(1_000),
            intake(2_000, carbs = 40, fluid = 300, sodium = 200, source = IntakeSource.FOOD),
        )
        assertEquals(
            NutritionLedger(carbsGrams = 40, fluidMilliliters = 300, sodiumMilligrams = 200),
            state.intake,
        )
        assertEquals(0, state.rejectedEventCount)
    }

    @Test
    fun `negative intake is rejected and does not change the ledger`() {
        val before = ride(RideEvent.RideStarted(0), intake(1_000, carbs = 25))
        val after = reduce(before, intake(2_000, carbs = -10, fluid = 100))

        assertEquals(before.intake, after.intake)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
        assertEquals(before.lastAcceptedEventAtMillis, after.lastAcceptedEventAtMillis)
    }

    @Test
    fun `negative fluid intake is rejected and does not change the ledger`() {
        val before = ride(RideEvent.RideStarted(0), intake(1_000, fluid = 500))
        val after = reduce(before, intake(2_000, carbs = 10, fluid = -100))

        assertEquals(before.intake, after.intake)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
    }

    @Test
    fun `negative sodium intake is rejected and does not change the ledger`() {
        val before = ride(RideEvent.RideStarted(0), intake(1_000, sodium = 300))
        val after = reduce(before, intake(2_000, sodium = -50))

        assertEquals(before.intake, after.intake)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
    }

    @Test
    fun `intake before the ride starts is rejected`() {
        val state = reduce(GuardState.Initial, intake(0, carbs = 25))
        assertEquals(NutritionLedger(), state.intake)
        assertEquals(1, state.rejectedEventCount)
    }

    // Event-time validation

    @Test
    fun `negative event time is rejected`() {
        val state = reduce(GuardState.Initial, RideEvent.RideStarted(-1))
        assertEquals(RidePhase.IDLE, state.phase)
        assertEquals(1, state.rejectedEventCount)
        assertNull(state.lastAcceptedEventAtMillis)
    }

    @Test
    fun `out of order sensor sample is rejected without changing latest sensors`() {
        val before = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(10_000, powerWatts = 200, heartRateBpm = 140),
        )
        val after = reduce(before, RideEvent.SensorSample(9_000, powerWatts = 500))

        assertEquals(before.latestSensors, after.latestSensors)
        assertEquals(before.lastAcceptedEventAtMillis, after.lastAcceptedEventAtMillis)
        assertEquals(false, after.lastSampleAccepted)
        assertEquals(before.rejectedEventCount + 1, after.rejectedEventCount)
    }

    @Test
    fun `event with a duplicate timestamp is accepted`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 200),
            intake(5_000, carbs = 25),
        )
        assertEquals(0, state.rejectedEventCount)
        assertEquals(25, state.intake.carbsGrams)
        assertEquals(5_000, state.lastAcceptedEventAtMillis)
    }

    @Test
    fun `rejected event count saturates instead of overflowing`() {
        val nearLimit = GuardState.Initial.copy(rejectedEventCount = Int.MAX_VALUE)
        val state = reduce(nearLimit, RideEvent.RideStopped(0))
        assertEquals(Int.MAX_VALUE, state.rejectedEventCount)
    }

    // No recommendation in bootstrap

    @Test
    fun `bootstrap never emits a recommendation or confidence`() {
        val state = ride(
            RideEvent.RideStarted(0),
            RideEvent.SensorSample(5_000, powerWatts = 250, heartRateBpm = 155, cadenceRpm = 95),
            intake(600_000, carbs = 30, fluid = 500, sodium = 300, source = IntakeSource.DRINK),
            RideEvent.RidePaused(1_000_000),
            RideEvent.RideResumed(1_100_000),
            RideEvent.SensorSample(1_200_000, powerWatts = 180),
            RideEvent.RideStopped(3_600_000),
        )
        assertNull(state.recommendation)
        assertEquals(Confidence.UNAVAILABLE, state.confidence)
    }
}
