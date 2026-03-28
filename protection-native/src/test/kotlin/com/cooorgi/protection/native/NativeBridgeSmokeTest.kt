package com.cooorgi.protection.native

import kotlin.test.Test
import kotlin.test.assertFalse

class NativeBridgeSmokeTest {
    @Test fun `load returns false when so is absent`() {
        // On JVM without the .so, load() must return false gracefully
        val result = NativeBridge.load()
        assertFalse(result, "Expected false when native lib is not present")
    }
}
