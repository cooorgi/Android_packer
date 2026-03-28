package com.cooorgi.protection.runtime.risk

import android.os.Debug
import com.cooorgi.protection.common.api.RiskDetector
import com.cooorgi.protection.common.model.RiskSignal

/**
 * T10 — Detects debugger attachment.
 *
 * Checks: Debug.isDebuggerConnected(), android:debuggable flag.
 * ## Status: MVP.
 * TODO(T10): Add TracerPid /proc/self/status check via native probe.
 */
class DebugDetector : RiskDetector {
    override fun detect(): RiskDetector.Result {
        val connected = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        return RiskDetector.Result(RiskSignal.DEBUGGER, connected)
    }
}
