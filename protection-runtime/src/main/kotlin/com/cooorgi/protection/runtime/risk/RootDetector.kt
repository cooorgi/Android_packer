package com.cooorgi.protection.runtime.risk

import android.content.Context
import com.cooorgi.protection.common.api.RiskDetector
import com.cooorgi.protection.common.model.RiskSignal
import java.io.File

/**
 * T10 — Detects common root indicators.
 *
 * Checks: su binary presence, test-keys build, known root package names.
 * ## Status: MVP — heuristic probes only, no native checks.
 * TODO(T22): Add native su open() probe via JNI for stronger signal.
 */
class RootDetector(private val context: Context) : RiskDetector {
    private val suPaths = listOf(
        "/system/bin/su", "/system/xbin/su",
        "/sbin/su", "/data/local/su", "/data/local/xbin/su"
    )
    private val rootPackages = listOf(
        "com.noshufou.android.su", "com.thirdparty.superuser",
        "eu.chainfire.supersu", "com.koushikdutta.superuser",
        "com.zachspong.temprootremovejb", "com.ramdroid.appquarantine"
    )

    override fun detect(): RiskDetector.Result {
        val detected = suBinaryFound() || testKeysBuild() || rootPackageInstalled()
        return RiskDetector.Result(RiskSignal.ROOT, detected)
    }

    private fun suBinaryFound() = suPaths.any { File(it).exists() }

    private fun testKeysBuild() =
        android.os.Build.TAGS?.contains("test-keys") == true

    private fun rootPackageInstalled(): Boolean {
        val pm = context.packageManager
        return rootPackages.any {
            runCatching { pm.getPackageInfo(it, 0); true }.getOrDefault(false)
        }
    }
}
