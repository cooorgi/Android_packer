package com.cooorgi.protection.loader

import android.app.Application
import android.content.Context

/**
 * Replacement Application class for protected APKs.
 *
 * Declare in AndroidManifest.xml:
 * ```xml
 * <application android:name="com.cooorgi.protection.loader.ShellApplication">
 * ```
 * Or subclass and set [realApplicationClass] to delegate to the original Application.
 *
 * Lifecycle:
 *   attachBaseContext → ShellLoaderCoordinator.onAttach() → loads DEX
 *   onCreate          → ShellLoaderCoordinator.onCreate() → policy check + ClassLoader install
 */
open class ShellApplication : Application() {
    /** FQN of the original Application class, or null if none. */
    open val realApplicationClass: String? = null

    private val coordinator by lazy { ShellLoaderCoordinator(this) }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        coordinator.onAttach()
    }

    override fun onCreate() {
        super.onCreate()
        coordinator.onCreate()
        delegateToRealApplication()
    }

    private fun delegateToRealApplication() {
        val cls = realApplicationClass ?: return
        // TODO(T26): proper Application delegation via reflection
        // (attach real Application's classLoader, call its onCreate)
        android.util.Log.d("ShellApplication", "TODO: delegate to $cls")
    }
}
