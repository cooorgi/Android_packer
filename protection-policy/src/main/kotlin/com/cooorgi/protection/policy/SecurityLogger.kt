package com.cooorgi.protection.policy

import com.cooorgi.protection.common.model.PolicyDecision
import com.cooorgi.protection.common.model.RiskLevel

/**
 * T13 — Security event logger with sampling and PII scrubbing.
 *
 * ## Status: MVP skeleton — writes to logcat.
 * TODO(T13): Add offline ring-buffer cache, upload channel, sampling rate.
 * TODO(T13): Strip all PII before emitting events.
 */
class SecurityLogger(
    private val tag: String = "ProtectionSDK",
    private val samplingRate: Float = 1.0f,   // 1.0 = log everything
) {
    fun logDecision(decision: PolicyDecision, riskLevel: RiskLevel) {
        if (!shouldSample()) return
        // TODO(T13): replace with structured event sink
        android.util.Log.i(tag, "[policy] action=${decision.action} risk=$riskLevel reasons=${decision.reasonCodes}")
    }

    fun logEvent(category: String, message: String) {
        if (!shouldSample()) return
        android.util.Log.d(tag, "[$category] $message")
    }

    private fun shouldSample(): Boolean =
        samplingRate >= 1.0f || Math.random() < samplingRate
}
