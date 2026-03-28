package com.cooorgi.protection.sample

import com.cooorgi.protection.loader.ShellApplication

/**
 * Sample app entry point that delegates to ShellApplication.
 *
 * In a real integration this class is the only change needed in
 * the target app's AndroidManifest.xml.
 */
class SampleShellApp : ShellApplication() {
    // realApplicationClass = "com.example.realapp.MyApplication"
    // Leave null to skip delegation — fine for smoke testing.
    override val realApplicationClass: String? = null
}
