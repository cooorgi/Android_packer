package com.cooorgi.protection.runtime.risk

import android.content.Context
import com.cooorgi.protection.common.api.RiskDetector
import com.cooorgi.protection.common.model.RiskSignal

/**
 * Aggregates all risk detectors into a single list of results.
 *
 * Usage:
 * ```kotlin
 * val results = CompositeRiskDetector(context).detectAll()
 * val scored  = RiskScorer().score(results)
 * ```
 */
class CompositeRiskDetector(context: Context) {
    private val detectors: List<RiskDetector> = listOf(
        RootDetector(context),
        DebugDetector(),
        EmulatorDetector(),
        HookDetector(),
    )

    fun detectAll(): List<RiskDetector.Result> = detectors.map { it.detect() }
}
