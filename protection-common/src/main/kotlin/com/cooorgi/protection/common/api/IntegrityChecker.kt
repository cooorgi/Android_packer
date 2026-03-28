package com.cooorgi.protection.common.api

/**
 * Contract for local APK/DEX integrity checking.
 */
interface IntegrityChecker {
    data class Result(
        val passed:  Boolean,
        val score:   Int,                    // 0-100
        val details: Map<String, String>,    // check name → status
    )
    fun check(): Result
}
