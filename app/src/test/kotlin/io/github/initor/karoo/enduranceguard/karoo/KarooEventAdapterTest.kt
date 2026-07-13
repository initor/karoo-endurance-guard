package io.github.initor.karoo.enduranceguard.karoo

import io.github.initor.karoo.enduranceguard.engine.model.RideEvent
import io.hammerhead.karooext.models.DataPoint
import io.hammerhead.karooext.models.DataType
import io.hammerhead.karooext.models.RideState
import io.hammerhead.karooext.models.StreamState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Pure JVM tests for the SDK-to-domain translation, using the smallest
 * possible SDK-facing fixtures (docs/spec/08-testing.md, "Adapter tests").
 */
class KarooEventAdapterTest {

    private fun streaming(value: Double): StreamState = StreamState.Streaming(
        DataPoint(
            dataTypeId = DataType.Type.POWER,
            values = mapOf(DataType.Field.SINGLE to value),
        ),
    )

    // Ride-state transitions

    @Test
    fun `idle to recording maps to ride started`() {
        assertEquals(
            RideEvent.RideStarted(1_000),
            KarooEventAdapter.rideStateTransition(RideState.Idle, RideState.Recording, 1_000),
        )
    }

    @Test
    fun `recording to paused maps to ride paused for manual and auto pause`() {
        assertEquals(
            RideEvent.RidePaused(2_000),
            KarooEventAdapter.rideStateTransition(RideState.Recording, RideState.Paused(auto = false), 2_000),
        )
        assertEquals(
            RideEvent.RidePaused(2_000),
            KarooEventAdapter.rideStateTransition(RideState.Recording, RideState.Paused(auto = true), 2_000),
        )
    }

    @Test
    fun `paused to recording maps to ride resumed`() {
        assertEquals(
            RideEvent.RideResumed(3_000),
            KarooEventAdapter.rideStateTransition(RideState.Paused(auto = false), RideState.Recording, 3_000),
        )
    }

    @Test
    fun `recording or paused to idle maps to ride stopped`() {
        assertEquals(
            RideEvent.RideStopped(4_000),
            KarooEventAdapter.rideStateTransition(RideState.Recording, RideState.Idle, 4_000),
        )
        assertEquals(
            RideEvent.RideStopped(4_000),
            KarooEventAdapter.rideStateTransition(RideState.Paused(auto = true), RideState.Idle, 4_000),
        )
    }

    @Test
    fun `meaningless transitions map to no event`() {
        assertNull(KarooEventAdapter.rideStateTransition(RideState.Recording, RideState.Recording, 5_000))
        assertNull(KarooEventAdapter.rideStateTransition(RideState.Idle, RideState.Idle, 5_000))
        assertNull(
            KarooEventAdapter.rideStateTransition(
                RideState.Paused(auto = false),
                RideState.Paused(auto = true),
                5_000,
            ),
        )
        assertNull(KarooEventAdapter.rideStateTransition(RideState.Idle, RideState.Paused(auto = true), 5_000))
    }

    // Sensor sample building

    @Test
    fun `streaming values are rounded to whole units per channel`() {
        val sample = KarooEventAdapter.sensorSample(
            atElapsedMillis = 10_000,
            power = streaming(249.6),
            heartRate = streaming(140.2),
            cadence = streaming(89.5),
        )
        assertEquals(
            RideEvent.SensorSample(10_000, powerWatts = 250, heartRateBpm = 140, cadenceRpm = 90),
            sample,
        )
    }

    @Test
    fun `non streaming states and absent streams map to missing channels`() {
        val sample = KarooEventAdapter.sensorSample(
            atElapsedMillis = 11_000,
            power = StreamState.Searching,
            heartRate = StreamState.NotAvailable,
            cadence = null,
        )
        assertEquals(RideEvent.SensorSample(11_000), sample)

        assertNull(
            KarooEventAdapter.sensorSample(12_000, power = StreamState.Idle).powerWatts,
        )
    }

    @Test
    fun `non finite streaming values map to missing instead of throwing`() {
        val sample = KarooEventAdapter.sensorSample(
            atElapsedMillis = 13_000,
            power = streaming(Double.NaN),
            heartRate = streaming(Double.POSITIVE_INFINITY),
            cadence = streaming(Double.NEGATIVE_INFINITY),
        )
        assertEquals(RideEvent.SensorSample(13_000), sample)
    }

    @Test
    fun `streaming data point without values maps to missing`() {
        val empty = StreamState.Streaming(DataPoint(dataTypeId = DataType.Type.POWER))
        assertNull(KarooEventAdapter.sensorSample(14_000, power = empty).powerWatts)
    }
}
