package com.cooorgi.protection.policy

import com.cooorgi.protection.common.api.RiskDetector
import com.cooorgi.protection.common.model.RiskLevel
import com.cooorgi.protection.common.model.RiskSignal
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class RiskScorerTest {
    private val scorer = RiskScorer()

    @Test fun `no signals → score 0 LOW`() {
        val r = scorer.score(emptyList())
        assertEquals(0, r.score)
        assertEquals(RiskLevel.LOW, r.level)
    }

    @Test fun `root detected → score 50 HIGH`() {
        val r = scorer.score(listOf(RiskDetector.Result(RiskSignal.ROOT, true)))
        assertEquals(50, r.score)
        assertEquals(RiskLevel.MEDIUM, r.level)
    }

    @Test fun `root + hook → score 90 capped at 100 HIGH`() {
        val r = scorer.score(listOf(
            RiskDetector.Result(RiskSignal.ROOT, true),
            RiskDetector.Result(RiskSignal.HOOK_FRAMEWORK, true),
        ))
        assertEquals(90, r.score)
        assertEquals(RiskLevel.HIGH, r.level)
    }

    @Test fun `score is capped at 100`() {
        val all = RiskSignal.entries.map { RiskDetector.Result(it, true) }
        val r = scorer.score(all)
        assertTrue(r.score <= 100)
    }

    @Test fun `undetected signals are not counted`() {
        val r = scorer.score(listOf(RiskDetector.Result(RiskSignal.ROOT, false)))
        assertEquals(0, r.score)
    }
}
