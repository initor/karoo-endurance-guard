package io.github.initor.karoo.enduranceguard.extension

import io.github.initor.karoo.enduranceguard.BuildConfig
import io.hammerhead.karooext.extension.DataTypeImpl
import io.hammerhead.karooext.extension.KarooExtension
import io.hammerhead.karooext.internal.Emitter
import io.hammerhead.karooext.models.StreamState

/**
 * Karoo extension service for Endurance Guard.
 *
 * Deliberately thin: it only registers the placeholder [FuelStatusDataType].
 * Ride-event subscriptions and engine wiring arrive with the physical-device
 * milestone (docs/spec/12, Milestone 2).
 */
class EnduranceGuardExtension : KarooExtension(EXTENSION_ID, BuildConfig.VERSION_NAME) {

    override val types: List<DataTypeImpl> by lazy {
        listOf(FuelStatusDataType(extension))
    }

    companion object {
        /** Stable extension ID (docs/spec/01). Must never change once published. */
        const val EXTENSION_ID = "endurance-guard"
    }
}

/**
 * Placeholder `fuel-status` ride field. No fueling plan exists yet, so it
 * only reports [StreamState.NotAvailable]; it must not pretend to provide a
 * nutrition recommendation (docs/spec/07).
 */
class FuelStatusDataType(extension: String) : DataTypeImpl(extension, TYPE_ID) {

    override fun startStream(emitter: Emitter<StreamState>) {
        emitter.onNext(StreamState.NotAvailable)
        emitter.setCancellable { }
    }

    companion object {
        /** Stable data-type ID (docs/spec/01). Must never change once published. */
        const val TYPE_ID = "fuel-status"
    }
}
