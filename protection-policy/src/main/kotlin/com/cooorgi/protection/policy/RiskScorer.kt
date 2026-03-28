package com.cooorgi.protection.policy

import com.cooorgi.protection.common.model.RiskLevel
import com.cooorgi.protection.common.model.RiskSignal
import com.cooorgi.protection.common.api.RiskDetector

data class RiskScoringResult(
    val score: Int,
    val level: RiskLevel,
    val signals: List<RiskSignal>,
)

/**
 * T10/T11 — Converts raw detector results into a numeric risk score + level.
 *
 * Default weights (overridable via config):
 *   ROOT            = 50
 *   HOOK_FRAMEWORK  = 40
 *   DEBUGGER        = 25
 *   EMULATOR        = 20
 *
 * Score is capped at 100. Level thresholds: HIGH >= 70, MEDIUM >= 30, else LOW.
 */
class RiskScorer(
    private val weights: Map<RiskSignal, Int> = mapOf(
        RiskSignal.ROOT           to 50,
        RiskSignal.HOOK_FRAMEWORK to 40,
        RiskSignal.DEBUGGER       to 25,
        RiskSignal.EMULATOR       to 20,
    )
) {
    fun score(results: List<RiskDetector.Result>): RiskScoringResult {
        val triggered = results.filter { it.detected }.map { it.signal }
        val raw = triggered.sumOf { weights[it] ?: 10 }
        val capped = raw.coerceAtMost(100)
        val level = when {
            capped >= 70 -> RiskLevel.HIGH
            capped >= 30 -> RiskLevel.MEDIUM
            else         -> RiskLevel.LOW
        }
        return RiskScoringResult(capped, level, triggered)
    }
}
