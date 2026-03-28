package com.cooorgi.protection.common.api

import com.cooorgi.protection.common.api.IntegrityChecker
import com.cooorgi.protection.common.model.PolicyDecision
import com.cooorgi.protection.common.model.RiskSignal

/**
 * Contract for the policy decision engine.
 *
 * Implementations receive aggregated risk and integrity data
 * and return a [PolicyDecision] instructing the host app.
 */
interface PolicyEvaluator {
    data class Input(
        val riskScore:       Int,
        val riskSignals:     List<RiskSignal>,
        val integrityResult: IntegrityChecker.Result?,
    )
    fun evaluate(input: Input): PolicyDecision
}
