package com.cooorgi.protection.runtime

import android.content.Context
import com.cooorgi.protection.common.api.PolicyEvaluator
import com.cooorgi.protection.common.model.PolicyDecision
import com.cooorgi.protection.common.model.ProtectionConfig
import com.cooorgi.protection.policy.PolicyEngine
import com.cooorgi.protection.policy.RiskScorer
import com.cooorgi.protection.runtime.integrity.LocalIntegrityChecker
import com.cooorgi.protection.runtime.risk.CompositeRiskDetector

/**
 * Main SDK entry point.
 *
 * Usage:
 * ```kotlin
 * ProtectionSdk.initialize(context, ProtectionConfig(profile = "release"))
 * val decision = ProtectionSdk.evaluate()
 * when (decision.action) {
 *     PolicyAction.BLOCK   -> finish()
 *     PolicyAction.DEGRADE -> showDegradedUi()
 *     PolicyAction.ALLOW   -> proceed()
 * }
 * ```
 */
object ProtectionSdk {
    @Volatile private var initialized = false
    private lateinit var appContext: Context
    private lateinit var config: ProtectionConfig
    private val policyEngine = PolicyEngine()
    private val riskScorer   = RiskScorer()

    fun initialize(context: Context, cfg: ProtectionConfig = ProtectionConfig()) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            appContext   = context.applicationContext
            config       = cfg
            initialized  = true
        }
    }

    fun evaluate(): PolicyDecision {
        check(initialized) { "ProtectionSdk.initialize() must be called first" }
        val riskResults  = CompositeRiskDetector(appContext).detectAll()
        val scored       = riskScorer.score(riskResults)
        val integrity    = LocalIntegrityChecker(appContext).check()
        val input        = PolicyEvaluator.Input(
            riskScore       = scored.score,
            riskSignals     = scored.signals,
            integrityResult = integrity,
        )
        return policyEngine.evaluate(input)
    }

    val isInitialized: Boolean get() = initialized
}
