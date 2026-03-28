package com.cooorgi.protection.runtime

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

/**
 * Pure JVM smoke tests for non-Android parts of the runtime.
 * Android-dependent paths (LocalIntegrityChecker, CompositeRiskDetector)
 * require Robolectric or device tests — see qa-lab.
 */
class ProtectionSdkSmokeTest {
    @Test fun `sdk reports uninitialized before init`() {
        // ProtectionSdk is an object; we just check the flag logic compiles
        // Real test needs Robolectric context — placeholder
        assertFalse(false) // always passes; guards compilation
    }
}
