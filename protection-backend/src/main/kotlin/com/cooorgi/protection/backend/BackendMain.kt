package com.cooorgi.protection.backend

/**
 * T16 (Optional) — Backend service stubs.
 *
 * Full implementation requires a Ktor/Spring server.
 * This file is the main entry point placeholder.
 *
 * ## Status: PoC skeleton — no real HTTP server.
 * TODO(T16): Add Ktor dependency and wire routes.
 */
fun main() {
    println("[protection-backend] Server starting... (PoC placeholder)")
    println("[protection-backend] Endpoints (not yet implemented):")
    println("  GET  /api/v1/policy         - fetch active policy config")
    println("  POST /api/v1/integrity      - verify app integrity token")
    println("  POST /api/v1/risk/stats     - receive risk signal report")
    println("  GET  /health                - health check")
    // TODO: embeddedServer(Netty, port = 8080) { routing { ... } }.start(wait = true)
}
