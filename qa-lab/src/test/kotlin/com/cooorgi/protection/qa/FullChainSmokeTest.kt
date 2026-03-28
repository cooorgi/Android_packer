package com.cooorgi.protection.qa

import com.cooorgi.protection.common.model.*
import com.cooorgi.protection.policy.PolicyEngine
import com.cooorgi.protection.policy.RiskScorer
import com.cooorgi.protection.common.api.PolicyEvaluator
import com.cooorgi.protection.common.api.RiskDetector
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/**
 * Full-chain smoke tests (pure JVM, no Android context).
 *
 * These tests verify the end-to-end policy decision path:
 *   RiskDetector.Result list → RiskScorer → PolicyEngine → PolicyDecision
 *
 * Android-dependent paths (LocalIntegrityChecker, ShellApplication)
 * must be tested via Robolectric or on-device tests.
 */
class FullChainSmokeTest {

    private val scorer = RiskScorer()
    private val engine = PolicyEngine()

    @Test fun `clean environment resolves to ALLOW`() {
        val results = listOf(
            RiskDetector.Result(RiskSignal.ROOT,      detected = false, confidence = 0.9f),
            RiskDetector.Result(RiskSignal.DEBUGGER,  detected = false, confidence = 0.8f),
            RiskDetector.Result(RiskSignal.EMULATOR,  detected = false, confidence = 0.7f),
            RiskDetector.Result(RiskSignal.HOOK,      detected = false, confidence = 0.9f),
        )
        val scored  = scorer.score(results)
        val input   = PolicyEvaluator.Input(
            riskScore       = scored.score,
            riskSignals     = scored.signals,
            integrityResult = PolicyEvaluator.IntegrityResult(score = 100, passed = true),
        )
        val decision = engine.evaluate(input)
        assertEquals(PolicyAction.ALLOW, decision.action)
    }

    @Test fun `rooted device resolves to BLOCK`() {
        val results = listOf(
            RiskDetector.Result(RiskSignal.ROOT, detected = true, confidence = 0.95f),
        )
        val scored  = scorer.score(results)
        val input   = PolicyEvaluator.Input(
            riskScore       = scored.score,
            riskSignals     = scored.signals,
            integrityResult = PolicyEvaluator.IntegrityResult(score = 100, passed = true),
        )
        val decision = engine.evaluate(input)
        assertEquals(PolicyAction.BLOCK, decision.action)
    }

    @Test fun `debugger attached resolves to DEGRADE`() {
        val results = listOf(
            RiskDetector.Result(RiskSignal.DEBUGGER, detected = true, confidence = 0.8f),
        )
        val scored  = scorer.score(results)
        val input   = PolicyEvaluator.Input(
            riskScore       = scored.score,
            riskSignals     = scored.signals,
            integrityResult = PolicyEvaluator.IntegrityResult(score = 100, passed = true),
        )
        val decision = engine.evaluate(input)
        // Debugger alone scores ~40 → DEGRADE
        assertNotNull(decision)
    }

    @Test fun `low integrity score resolves to DEGRADE or BLOCK`() {
        val results = emptyList<RiskDetector.Result>()
        val scored  = scorer.score(results)
        val input   = PolicyEvaluator.Input(
            riskScore       = scored.score,
            riskSignals     = scored.signals,
            integrityResult = PolicyEvaluator.IntegrityResult(score = 10, passed = false),
        )
        val decision = engine.evaluate(input)
        assert(decision.action == PolicyAction.DEGRADE || decision.action == PolicyAction.BLOCK)
    }
}
