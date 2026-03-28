package com.cooorgi.protection.runtime.risk

import android.os.Build
import com.cooorgi.protection.common.api.RiskDetector
import com.cooorgi.protection.common.model.RiskSignal

/**
 * T10 — Detects Android emulator environments.
 *
 * Checks: Build fingerprint, hardware, product, brand heuristics.
 * ## Status: MVP heuristic — known to have false positives on some custom ROMs.
 * TODO(T10): Add ROM whitelist config to reduce false positives.
 */
class EmulatorDetector : RiskDetector {
    override fun detect(): RiskDetector.Result {
        val detected = isEmulatorBuild()
        return RiskDetector.Result(RiskSignal.EMULATOR, detected, confidence = 0.7f)
    }

    private fun isEmulatorBuild(): Boolean {
        val fp = Build.FINGERPRINT.lowercase()
        return fp.contains("generic") || fp.contains("unknown")
            || Build.MODEL.contains("Emulator", ignoreCase = true)
            || Build.MODEL.contains("Android SDK built for", ignoreCase = true)
            || Build.MANUFACTURER.equals("Genymotion", ignoreCase = true)
            || (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
            || Build.PRODUCT.equals("google_sdk", ignoreCase = true)
            || Build.HARDWARE.equals("goldfish", ignoreCase = true)
            || Build.HARDWARE.equals("ranchu", ignoreCase = true)
    }
}
