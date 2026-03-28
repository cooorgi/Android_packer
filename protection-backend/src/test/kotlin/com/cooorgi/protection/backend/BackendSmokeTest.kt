package com.cooorgi.protection.backend

import com.cooorgi.protection.common.model.PolicyAction
import kotlin.test.Test
import kotlin.test.assertEquals

class BackendSmokeTest {

    @Test fun `PolicyService returns ALLOW for clean signals`() {
        val svc = PolicyService()
        val d   = svc.decide(riskScore = 0, integrityScore = 100)
        assertEquals(PolicyAction.ALLOW, d.action)
    }

    @Test fun `PolicyService returns BLOCK for high risk`() {
        val svc = PolicyService()
        val d   = svc.decide(riskScore = 80, integrityScore = 100)
        assertEquals(PolicyAction.BLOCK, d.action)
    }

    @Test fun `PolicyService returns DEGRADE for medium risk`() {
        val svc = PolicyService()
        val d   = svc.decide(riskScore = 50, integrityScore = 100)
        assertEquals(PolicyAction.DEGRADE, d.action)
    }

    @Test fun `PolicyService returns DEGRADE for low integrity`() {
        val svc = PolicyService()
        val d   = svc.decide(riskScore = 0, integrityScore = 20)
        assertEquals(PolicyAction.DEGRADE, d.action)
    }
}
