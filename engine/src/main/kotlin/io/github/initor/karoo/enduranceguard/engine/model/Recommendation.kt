package io.github.initor.karoo.enduranceguard.engine.model

/**
 * A guidance recommendation surfaced to the rider.
 *
 * Deliberately empty in the bootstrap: no physiological, fueling, hydration,
 * or electrolyte algorithm exists yet, so no variant can be constructed and
 * [GuardState.recommendation] stays `null`. Production variants require the
 * separate evidence/algorithm specification (docs/spec/12, Milestones 3-4).
 */
sealed interface Recommendation

/**
 * A pure recommendation policy. The bootstrap ships no implementation; the
 * first production policy will also receive an immutable user-configuration
 * snapshot once a configuration schema is specified (docs/spec/05,
 * "Future algorithm boundary").
 */
fun interface RecommendationPolicy {
    fun recommend(state: GuardState): Recommendation?
}
