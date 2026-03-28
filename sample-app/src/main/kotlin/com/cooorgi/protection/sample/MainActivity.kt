package com.cooorgi.protection.sample

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply {
            text = "Protection SDK sample — check Logcat for loader state."
            setPadding(32, 32, 32, 32)
        }
        setContentView(tv)
    }
}
