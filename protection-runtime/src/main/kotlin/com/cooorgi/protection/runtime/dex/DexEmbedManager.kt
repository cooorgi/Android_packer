package com.cooorgi.protection.runtime.dex

import android.content.Context
import com.cooorgi.protection.common.model.DexEmbedConfig
import com.cooorgi.protection.common.model.DexEmbedMode
import dalvik.system.DexClassLoader
import java.io.File
import java.util.zip.ZipInputStream

/**
 * T17/T24/T25 — Loads encrypted DEX from .so or assets carrier at runtime.
 *
 * Load order:
 *   1. If mode == SO or BOTH: try NativeDexProvider (libcore_payload.so)
 *   2. If mode == RES or BOTH (or SO failed): try ResourceDexProvider (assets ZIP)
 *   3. Decrypt segments with AES-GCM (key from env or keystore)
 *   4. Write decrypted DEX to app's code_cache directory
 *   5. Create DexClassLoader with parent = provided classLoader
 *
 * ## Status: MVP skeleton
 * - AES-GCM decryption: stubbed (passthrough) — key management in TODO(T21).
 * - SO provider: stubbed — requires JNI (TODO T22).
 * - Memory-only load: TODO(T25) — InMemoryDexClassLoader path.
 */
class DexEmbedManager(private val context: Context, private val config: DexEmbedConfig) {

    sealed class LoadResult {
        data class Success(val classLoader: ClassLoader) : LoadResult()
        data class Failure(val reason: String)           : LoadResult()
    }

    fun load(parent: ClassLoader): LoadResult {
        return try {
            val dexFile = extractPayload() ?: return LoadResult.Failure("no payload extracted")
            val cl = DexClassLoader(
                dexFile.absolutePath,
                context.codeCacheDir.absolutePath,
                null,
                parent,
            )
            LoadResult.Success(cl)
        } catch (e: Exception) {
            LoadResult.Failure(e.message ?: "unknown")
        }
    }

    /** Extracts and decrypts the payload, returns a ready-to-load .dex file. */
    private fun extractPayload(): File? {
        val outDir = File(context.codeCacheDir, "protection_dex").also { it.mkdirs() }
        return when (config.dexEmbedMode) {
            DexEmbedMode.SO   -> extractFromSo(outDir) ?: return null
            DexEmbedMode.RES  -> extractFromAssets(outDir) ?: return null
            DexEmbedMode.BOTH -> extractFromSo(outDir) ?: extractFromAssets(outDir) ?: return null
        }
    }

    private fun extractFromSo(outDir: File): File? {
        // TODO(T22): JNI call to nativeReadPayload(), decrypt, write to outDir
        return null
    }

    private fun extractFromAssets(outDir: File): File? {
        val assetName = config.resPayloadName
        val zis = runCatching {
            context.assets.open(assetName)
        }.getOrNull() ?: return null

        ZipInputStream(zis).use { zip ->
            var entry = zip.nextEntry
            val segments = mutableListOf<ByteArray>()
            while (entry != null) {
                if (entry.name.endsWith(".enc") || entry.name.endsWith(".bin")) {
                    segments += zip.readBytes()
                }
                entry = zip.nextEntry
            }
            if (segments.isEmpty()) return null
            // TODO(T21/T24): real decrypt chain here; for now passthrough
            val combined = segments.reduce { a, b -> a + b }
            val outFile = File(outDir, "payload.dex")
            outFile.writeBytes(combined)
            return outFile
        }
    }
}
