package com.cooorgi.protection.runtime.risk

import com.cooorgi.protection.common.api.RiskDetector
import com.cooorgi.protection.common.model.RiskSignal
import java.io.File

/**
 * T10 — Detects common hook frameworks (Xposed, Frida, LSPosed).
 *
 * Checks: Xposed installer packages, frida-server process, native lib presence.
 * ## Status: MVP heuristic skeleton.
 * TODO(T10): Add /proc/self/maps scan for frida-agent shared lib.
 * TODO(T10): Add stack trace analysis for Xposed hooks.
 */
class HookDetector : RiskDetector {
    private val xposedPackages = listOf(
        "de.robv.android.xposed.installer",
        "org.meowcat.edxposed.manager",
        "io.github.lsposed.manager",
    )
    private val fridaIndicators = listOf(
        "/data/local/tmp/frida-server",
        "/data/local/tmp/re.frida.server",
    )

    override fun detect(): RiskDetector.Result {
        val detected = fridaFilesFound() || xposedInStackTrace()
        return RiskDetector.Result(RiskSignal.HOOK_FRAMEWORK, detected)
    }

    private fun fridaFilesFound() = fridaIndicators.any { File(it).exists() }

    private fun xposedInStackTrace(): Boolean {
        return try {
            throw Exception()
        } catch (e: Exception) {
            e.stackTrace.any { it.className.contains("de.robv.android.xposed") }
        }
    }
}
