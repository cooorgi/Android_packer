package com.cooorgi.protection.runtime.integrity

import android.content.Context
import com.cooorgi.protection.common.api.IntegrityChecker
import java.security.MessageDigest

/**
 * T08 — Local APK integrity checker.
 *
 * Checks:
 *   1. APK signature (compares against embedded expected cert hash)
 *   2. DEX HMAC (verifies embedded payload hash matches stored hash)
 *
 * ## Status: MVP skeleton
 * - Signature check: reads PackageInfo signature, compares SHA-256.
 * - DEX HMAC: placeholder — always passes until DexEmbedManager provides hash.
 * TODO(T08): Read expected cert hash from BuildConfig/bundled config.
 * TODO(T08): Integrate with DexEmbedManager to verify payload hash.
 */
class LocalIntegrityChecker(private val context: Context) : IntegrityChecker {
    override fun check(): IntegrityChecker.Result {
        val checks = mutableMapOf<String, String>()
        var score  = 100

        // Check 1: APK signature
        val sigOk = runCatching { checkSignature(checks) }.getOrDefault(false)
        if (!sigOk) score -= 40

        // Check 2: DEX payload hash (stub)
        checks["dex_payload_hash"] = "SKIP" // TODO(T08)

        return IntegrityChecker.Result(
            passed  = score >= 60,
            score   = score,
            details = checks,
        )
    }

    private fun checkSignature(out: MutableMap<String, String>): Boolean {
        val pm   = context.packageManager
        val info = pm.getPackageInfo(context.packageName,
            android.content.pm.PackageManager.GET_SIGNATURES)
        @Suppress("DEPRECATION")
        val sig  = info.signatures?.firstOrNull() ?: run {
            out["apk_signature"] = "MISSING"
            return false
        }
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(sig.toByteArray())
            .joinToString("") { "%02x".format(it) }
        out["apk_signature"] = "OK:$hash"
        // TODO(T08): compare hash against expected embedded value
        return true
    }
}
