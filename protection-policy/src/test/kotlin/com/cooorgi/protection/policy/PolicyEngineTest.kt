package com.cooorgi.protection.policy

import com.cooorgi.protection.common.api.PolicyEvaluator
import com.cooorgi.protection.common.api.IntegrityChecker
import com.cooorgi.protection.common.model.PolicyAction
import com.cooorgi.protection.common.model.RiskSignal
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class PolicyEngineTest {
    private val engine = PolicyEngine()

    private fun input(risk: Int, intScore: Int = 100, intPassed: Boolean = true) =
        PolicyEvaluator.Input(
            riskScore        = risk,
            riskSignals      = emptyList(),
            integrityResult  = IntegrityChecker.Result(intPassed, intScore, emptyMap()),
        )

    @Test fun `low risk clean integrity → ALLOW`() {
        assertEquals(PolicyAction.ALLOW, engine.evaluate(input(0)).action)
    }

    @Test fun `risk at block threshold → BLOCK`() {
        assertEquals(PolicyAction.BLOCK, engine.evaluate(input(70)).action)
    }

    @Test fun `risk above block threshold → BLOCK`() {
        assertEquals(PolicyAction.BLOCK, engine.evaluate(input(90)).action)
    }

    @Test fun `risk in degrade band → DEGRADE`() {
        assertEquals(PolicyAction.DEGRADE, engine.evaluate(input(50)).action)
    }

    @Test fun `integrity score below min → BLOCK`() {
        assertEquals(PolicyAction.BLOCK, engine.evaluate(input(0, intScore = 40, intPassed = false)).action)
    }

    @Test fun `integrity partial fail with low risk → DEGRADE`() {
        assertEquals(PolicyAction.DEGRADE, engine.evaluate(input(0, intScore = 80, intPassed = false)).action)
    }

    @Test fun `reason codes are populated on block`() {
        val d = engine.evaluate(input(70))
        assertTrue(d.reasonCodes.any { it.startsWith("risk_score_block") })
    }
}
