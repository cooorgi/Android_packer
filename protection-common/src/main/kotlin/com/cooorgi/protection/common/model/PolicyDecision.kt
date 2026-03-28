package com.cooorgi.protection.common.model

/**
 * The final output of the policy engine.
 *
 * @param action      What the app should do.
 * @param reasonCodes Machine-readable codes explaining the decision.
 */
data class PolicyDecision(
    val action:      PolicyAction,
    val reasonCodes: List<String>,
)
