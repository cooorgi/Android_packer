package com.cooorgi.protection.policy

import com.cooorgi.protection.common.api.PolicyEvaluator
import com.cooorgi.protection.common.api.IntegrityChecker
import com.cooorgi.protection.common.model.PolicyAction
import com.cooorgi.protection.common.model.PolicyDecision
import com.cooorgi.protection.common.model.RiskLevel

/**
 * T11 — Core policy decision engine.
 *
 * Decision rules (in priority order):
 *   1. riskScore >= blockThreshold                  → BLOCK
 *   2. integrity failed (score < minIntegrityScore) → BLOCK
 *   3. riskScore >= degradeThreshold                → DEGRADE
 *   4. integrity score < 100                        → DEGRADE
 *   5. else                                         → ALLOW
 *
 * Config is hot-swappable via PolicyManager.update().
 */
class PolicyEngine(
    @Volatile var blockThreshold:    Int = 70,
    @Volatile var degradeThreshold:  Int = 30,
    @Volatile var minIntegrityScore: Int = 60,
) {
    fun evaluate(input: PolicyEvaluator.Input): PolicyDecision {
        val reasons = mutableListOf<String>()

        if (input.riskScore >= blockThreshold) {
            reasons += "risk_score_block:${input.riskScore}"
            return PolicyDecision(PolicyAction.BLOCK, reasons)
        }
        val integrity = input.integrityResult
        if (integrity != null && integrity.score < minIntegrityScore) {
            reasons += "integrity_fail:${integrity.score}"
            return PolicyDecision(PolicyAction.BLOCK, reasons)
        }
        if (input.riskScore >= degradeThreshold) {
            reasons += "risk_score_degrade:${input.riskScore}"
            return PolicyDecision(PolicyAction.DEGRADE, reasons)
        }
        if (integrity != null && !integrity.passed) {
            reasons += "integrity_partial"
            return PolicyDecision(PolicyAction.DEGRADE, reasons)
        }
        return PolicyDecision(PolicyAction.ALLOW, emptyList())
    }
}
