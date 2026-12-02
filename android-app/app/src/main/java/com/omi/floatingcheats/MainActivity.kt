package com.omi.floatingcheats

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(0xFF171A22.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Omi Floating Cheats"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
            gravity = Gravity.CENTER
        }, LinearLayout.LayoutParams(-1, dp(64)))
        root.addView(TextView(this).apply {
            text = "অন্য অ্যাপের ওপর GTA V cheat bubble দেখাতে Overlay permission দিন। Bubble টেনে সরানো যাবে; চাপলে cheat list খুলবে।"
            textSize = 16f
            setTextColor(0xFFCDD3DF.toInt())
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(24))
        })
        root.addView(Button(this).apply {
            text = "Allow Floating Permission"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                } else startFloating()
            }
        }, LinearLayout.LayoutParams(-1, dp(54)))
        root.addView(Button(this).apply {
            text = "Start Floating Cheats"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startFloating()
                else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }, LinearLayout.LayoutParams(-1, dp(54)))
        root.addView(Button(this).apply {
            text = "Stop Floating Window"
            setOnClickListener { stopService(Intent(this@MainActivity, FloatingService::class.java)) }
        }, LinearLayout.LayoutParams(-1, dp(54)))
        setContentView(root)
    }
    private fun startFloating() {
        val intent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        finish()
    }
    override fun onResume() {
        super.onResume()
    }
}
