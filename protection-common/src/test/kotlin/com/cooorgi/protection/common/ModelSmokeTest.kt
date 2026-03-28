package com.cooorgi.protection.common

import com.cooorgi.protection.common.model.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class ModelSmokeTest {
    @Test fun `PolicyDecision ALLOW has no reason codes`() {
        val d = PolicyDecision(PolicyAction.ALLOW, emptyList())
        assertEquals(PolicyAction.ALLOW, d.action)
        assertTrue(d.reasonCodes.isEmpty())
    }

    @Test fun `DexEmbedConfig defaults are sensible`() {
        val c = DexEmbedConfig()
        assertEquals(DexEmbedMode.RES, c.dexEmbedMode)
        assertFalse(c.failFast)
    }

    @Test fun `ProtectionConfig default profile is release`() {
        assertEquals("release", ProtectionConfig().profile)
    }

    @Test fun `all RiskSignal values are accessible`() {
        assertTrue(RiskSignal.entries.isNotEmpty())
    }
}
