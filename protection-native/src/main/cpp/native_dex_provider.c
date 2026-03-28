/*
 * T22 — Native DEX payload carrier stub.
 *
 * Status: PoC placeholder.
 * This file will hold the encrypted DEX payload embedded as a byte array
 * by NativeCarrierAssemblerTask during the build phase.
 *
 * TODO(T22): Inject payload bytes at build time via objcopy / custom linker script.
 * TODO(T22): Add section integrity check before returning bytes.
 */

#include <jni.h>
#include <stddef.h>

/* Payload placeholder — replaced by NativeCarrierAssemblerTask. */
static const unsigned char g_payload[] = { 0x00 };
static const size_t g_payload_len = 0;

JNIEXPORT jbyteArray JNICALL
Java_com_cooorgi_protection_runtime_dex_NativeDexProvider_nativeReadPayload(
        JNIEnv *env, jclass clazz) {
    if (g_payload_len == 0) {
        return NULL; /* No payload embedded yet */
    }
    jbyteArray result = (*env)->NewByteArray(env, (jsize)g_payload_len);
    if (result == NULL) return NULL;
    (*env)->SetByteArrayRegion(env, result, 0, (jsize)g_payload_len,
                               (const jbyte *)g_payload);
    return result;
}
