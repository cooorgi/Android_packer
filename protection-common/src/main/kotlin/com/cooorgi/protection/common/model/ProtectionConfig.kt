package com.cooorgi.protection.common.model

/**
 * Immutable configuration for the Protection SDK runtime.
 *
 * @param profile    Build profile label (e.g. "release", "debug").
 * @param strict     When true, any load failure causes BLOCK instead of DEGRADE.
 * @param logEnabled Whether security events should be logged.
 */
data class ProtectionConfig(
    val profile:    String  = "release",
    val strict:     Boolean = false,
    val logEnabled: Boolean = true,
)
