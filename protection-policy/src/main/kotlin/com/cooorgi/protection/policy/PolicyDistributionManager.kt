package com.cooorgi.protection.policy

/**
 * T12 — Fetches remote policy config and falls back to local cache.
 *
 * ## Status: PoC skeleton — returns bundled default config.
 * TODO(T12): HTTP fetch from policy endpoint with HMAC validation.
 * TODO(T12): Persist last-known-good config to encrypted SharedPreferences.
 * TODO(T12): Implement rollback() to previous version.
 */
class PolicyDistributionManager(
    private val engine: PolicyEngine,
    private val policyEndpoint: String = "",
) {
    /** Attempt to refresh policy from remote; silently falls back on error. */
    fun refresh() {
        if (policyEndpoint.isBlank()) return
        // TODO(T12): HTTP GET policyEndpoint, validate HMAC, parse JSON, call apply()
    }

    /** Apply a validated config snapshot to the live engine. */
    fun apply(blockThreshold: Int, degradeThreshold: Int, minIntegrityScore: Int) {
        engine.blockThreshold    = blockThreshold
        engine.degradeThreshold  = degradeThreshold
        engine.minIntegrityScore = minIntegrityScore
    }

    /** Roll back to safe defaults. */
    fun rollback() {
        apply(blockThreshold = 70, degradeThreshold = 30, minIntegrityScore = 60)
    }
}
