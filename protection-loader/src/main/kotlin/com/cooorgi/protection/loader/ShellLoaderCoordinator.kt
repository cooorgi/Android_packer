package com.cooorgi.protection.loader

import android.content.Context
import com.cooorgi.protection.common.model.DexEmbedConfig
import com.cooorgi.protection.common.model.PolicyAction
import com.cooorgi.protection.runtime.ProtectionSdk
import com.cooorgi.protection.runtime.dex.DexEmbedManager

/**
 * Drives the [LoaderStateMachine] through the application lifecycle.
 *
 * Called from [ShellApplication]:
 *   1. attachBaseContext  → onAttach()
 *   2. onCreate           → onCreate()
 *
 * ## Status: MVP skeleton
 * TODO(T25): Add in-memory load path (no disk write).
 * TODO(T28): Wire risk/policy result into state machine events.
 */
class ShellLoaderCoordinator(private val context: Context) {
    val stateMachine = LoaderStateMachine()
    var loadedClassLoader: ClassLoader? = null
        private set

    fun onAttach() {
        stateMachine.transition(LoaderStateMachine.Event.ATTACH_START)
        try {
            ProtectionSdk.initialize(context)
            stateMachine.transition(LoaderStateMachine.Event.ATTACH_SUCCESS)
        } catch (e: Exception) {
            android.util.Log.e("ShellLoader", "attach phase failed", e)
            stateMachine.transition(LoaderStateMachine.Event.ATTACH_FAIL)
        }
    }

    fun onCreate() {
        if (stateMachine.state == LoaderStateMachine.State.FAILED) return
        stateMachine.transition(LoaderStateMachine.Event.CREATE_START)

        val decision = runCatching { ProtectionSdk.evaluate() }.getOrNull()
        if (decision?.action == PolicyAction.BLOCK) {
            stateMachine.transition(LoaderStateMachine.Event.CREATE_FAIL)
            return
        }
        if (decision?.action == PolicyAction.DEGRADE) {
            stateMachine.transition(LoaderStateMachine.Event.DEGRADE)
            return
        }

        val config  = DexEmbedConfig()
        val manager = DexEmbedManager(context, config)
        val result  = manager.load(context.classLoader)
        when (result) {
            is DexEmbedManager.LoadResult.Success -> {
                loadedClassLoader = result.classLoader
                stateMachine.transition(LoaderStateMachine.Event.CREATE_SUCCESS)
            }
            is DexEmbedManager.LoadResult.Failure -> {
                android.util.Log.e("ShellLoader", "dex load failed: ${result.reason}")
                if (config.failFast) {
                    stateMachine.transition(LoaderStateMachine.Event.CREATE_FAIL)
                } else {
                    stateMachine.transition(LoaderStateMachine.Event.DEGRADE)
                }
            }
        }
    }
}
