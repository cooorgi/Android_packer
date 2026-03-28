package com.cooorgi.protection.common.api

import com.cooorgi.protection.common.model.RiskSignal

/**
 * Contract for a single-signal risk detector.
 *
 * Each implementation focuses on ONE signal (Root, Debugger, Emulator, Hook).
 * Results are aggregated by RiskScorer.
 */
interface RiskDetector {
    data class Result(val signal: RiskSignal, val detected: Boolean, val confidence: Float = 1.0f)
    fun detect(): Result
}
