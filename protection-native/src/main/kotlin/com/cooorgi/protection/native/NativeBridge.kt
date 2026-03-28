package com.cooorgi.protection.native

/**
 * T22 — JNI bridge to libcore_payload.so.
 *
 * The native library stores encrypted DEX segments and exposes
 * them via JNI. This class is the Kotlin-side bridge.
 *
 * ## Status: PoC skeleton — no real NDK build yet.
 * TODO(T22): Wire CMakeLists.txt into an Android library module.
 * TODO(T22): Implement readSegment() in C to read ELF section data.
 */
object NativeBridge {

    private var loaded = false

    /** Attempt to load the native library. Returns true on success. */
    fun load(): Boolean {
        if (loaded) return true
        return runCatching {
            System.loadLibrary("core_payload")
            loaded = true
        }.isSuccess
    }

    /**
     * Read encrypted DEX segment by index from the native carrier.
     *
     * @param segmentIndex zero-based segment index
     * @return encrypted bytes, or null if native lib unavailable
     */
    external fun readSegment(segmentIndex: Int): ByteArray?

    /**
     * Return the total segment count stored in the native carrier.
     * Returns -1 if native lib is unavailable.
     */
    external fun segmentCount(): Int
}
