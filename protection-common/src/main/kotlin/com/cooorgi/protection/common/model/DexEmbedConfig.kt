package com.cooorgi.protection.common.model

/**
 * Runtime configuration for the DEX embedding / loading subsystem.
 *
 * @param dexEmbedMode      Where the encrypted payload lives: SO, RES, or BOTH.
 * @param dexPayloadKeyId   Key identifier; must match the key used at build time.
 * @param failFast          If true, any load error causes hard FAIL instead of DEGRADED.
 * @param soCarrierName     Name of the .so file carrying the encrypted DEX.
 * @param resPayloadName    Name of the assets ZIP carrying the encrypted DEX.
 */
data class DexEmbedConfig(
    val dexEmbedMode:   DexEmbedMode = DexEmbedMode.RES,
    val dexPayloadKeyId: String      = "kek-v1",
    val failFast:       Boolean      = false,
    val soCarrierName:  String       = "libcore_payload.so",
    val resPayloadName: String       = "protection_payload.zip",
)

enum class DexEmbedMode { SO, RES, BOTH }
