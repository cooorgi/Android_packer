package com.cooorgi.protection.backend

import com.cooorgi.protection.common.model.PolicyAction
import com.cooorgi.protection.common.model.PolicyDecision

/**
 * T16 — Policy distribution service stub.
 *
 * Provides the current active policy config to SDK clients.
 * In production: fetches from DB/config-center, verifies HMAC, caches.
 *
 * ## Status: PoC — returns a hardcoded default policy.
 */
class PolicyService {

    data class PolicyConfig(
        val version: String,
        val minIntegrityScore: Int,
        val riskScoreDegradeThreshold: Int,
        val riskScoreBlockThreshold: Int,
        val blockOnPlayFail: Boolean,
    )

    fun getActivePolicy(): PolicyConfig = PolicyConfig(
        version                     = "1.0.0",
        minIntegrityScore           = 60,
        riskScoreDegradeThreshold   = 30,
        riskScoreBlockThreshold     = 70,
        blockOnPlayFail             = true,
    )

    /**
     * Simulate a policy-driven decision for a given risk score.
     * Real impl: evaluate against DB-stored rules.
     */
    fun decide(riskScore: Int, integrityScore: Int): PolicyDecision {
        val config = getActivePolicy()
        val action = when {
            riskScore >= config.riskScoreBlockThreshold    -> PolicyAction.BLOCK
            riskScore >= config.riskScoreDegradeThreshold  -> PolicyAction.DEGRADE
            integrityScore < config.minIntegrityScore      -> PolicyAction.DEGRADE
            else                                           -> PolicyAction.ALLOW
        }
        val reasons = buildList {
            if (riskScore >= config.riskScoreBlockThreshold)   add("RISK_SCORE_BLOCK")
            if (riskScore >= config.riskScoreDegradeThreshold) add("RISK_SCORE_DEGRADE")
            if (integrityScore < config.minIntegrityScore)     add("LOW_INTEGRITY")
        }
        return PolicyDecision(action, reasons)
    }
}
