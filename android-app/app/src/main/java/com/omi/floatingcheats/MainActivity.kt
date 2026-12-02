package com.omi.floatingcheats

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private val cheats = listOf(
        "Max Health & Armor" to "TURTLE", "Invincibility (5 min)" to "PAINKILLER",
        "Weapons & Ammo" to "TOOLUP", "Raise Wanted Level" to "FUGITIVE",
        "Lower Wanted Level" to "LAWYERUP", "Recharge Special Ability" to "POWERUP",
        "Fast Run" to "CATCHME", "Fast Swim" to "GOTGILLS", "Give Parachute" to "SKYDIVE",
        "Slow Motion" to "SLOWMO", "Slow Motion Aim" to "DEADEYE", "Drunk Mode" to "LIQUOR",
        "Super Jump" to "HOPTOIT", "Moon Gravity" to "FLOATER", "Skyfall" to "SKYFALL",
        "Slidey Cars" to "SNOWDAY", "Explosive Melee" to "HOTHANDS", "Explosive Ammo" to "HIGHEX",
        "Flaming Bullets" to "INCENDIARY", "Change Weather" to "MAKEITRAIN",
        "Spawn BMX" to "BANDIT", "Spawn Buzzard" to "BUZZOFF", "Spawn Caddy" to "HOLEIN1",
        "Spawn Comet" to "COMET", "Spawn Duster" to "FLYSPRAY", "Spawn Mallard" to "BARNSTORM",
        "Spawn PCJ-600" to "ROCKET", "Spawn Rapid GT" to "RAPIDGT", "Spawn Sanchez" to "OFFROAD",
        "Spawn Stretch Limo" to "VINEWOOD", "Spawn Trashmaster" to "TRASHED",
        "Spawn Dodo (unlock)" to "EXTINCT", "Spawn Duke O'Death (unlock)" to "DEATHCAR",
        "Spawn Kraken (unlock)" to "BUBBLES", "Director Mode" to "JRTALENT"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildNormalScreen()
    }

    private fun copyCode(code: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText("GTA V cheat", code))
        Toast.makeText(this, "$code copied", Toast.LENGTH_SHORT).show()
    }

    private fun buildNormalScreen() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setBackgroundColor(0xFF171A22.toInt())
        }
        root.addView(TextView(this).apply {
            text = "Omi GTA V Cheats"
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
        }, LinearLayout.LayoutParams(-1, dp(48)))

        root.addView(TextView(this).apply {
            text = "সব cheat code এক জায়গায় — Floating ছাড়াও ব্যবহার করুন"
            textSize = 13f
            setTextColor(0xFFCDD3DF.toInt())
        }, LinearLayout.LayoutParams(-1, dp(30)))

        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(Button(this).apply {
            text = "Copy All Codes"
            setOnClickListener { copyCode(cheats.joinToString("\n") { it.second }) }
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        actions.addView(Button(this).apply {
            text = "Enable Floating"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) startFloating()
                else startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        }, LinearLayout.LayoutParams(0, dp(48), 1f))
        root.addView(actions)

        val search = EditText(this).apply {
            hint = "Search cheats..."
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(0xFF9AA4B2.toInt())
        }
        root.addView(search, LinearLayout.LayoutParams(-1, dp(48)))

        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        scroll.addView(list)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        fun render(query: String = "") {
            list.removeAllViews()
            cheats.filter { it.first.contains(query, true) || it.second.contains(query, true) }.forEach { (name, code) ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(6), dp(3), dp(4), dp(3))
                }
                row.addView(TextView(this).apply {
                    text = "$name\n$code"
                    textSize = 13f
                    setTextColor(Color.WHITE)
                    setPadding(dp(4), dp(4), dp(4), dp(4))
                }, LinearLayout.LayoutParams(0, dp(54), 1f))
                row.addView(Button(this).apply {
                    text = "Copy"
                    setOnClickListener { copyCode(code) }
                })
                list.addView(row)
                list.addView(android.view.View(this).apply {
                    setBackgroundColor(0xFF414957.toInt())
                }, LinearLayout.LayoutParams(-1, dp(1)))
            }
        }
        search.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) { render(s?.toString().orEmpty()) }
            override fun afterTextChanged(s: android.text.Editable?) {}
        })
        render()

        root.addView(Button(this).apply {
            text = "Stop Floating Window"
            setOnClickListener { stopService(Intent(this@MainActivity, FloatingService::class.java)) }
        }, LinearLayout.LayoutParams(-1, dp(42)))

        val ownerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), dp(7), dp(10), dp(7))
            setBackgroundColor(0xFF252C39.toInt())
        }
        ownerCard.addView(TextView(this).apply {
            text = "CREATOR / OWNER"
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(0xFF9EABC0.toInt())
        })
        ownerCard.addView(TextView(this).apply {
            text = "Contact the developer"
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        })
        ownerCard.addView(TextView(this).apply {
            text = "Facebook"
            textSize = 14f
            setTextColor(0xFF79AFFF.toInt())
            paintFlags = paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
            setPadding(0, dp(7), 0, dp(7))
            setOnClickListener { openContact("https://www.facebook.com/61561645647195") }
        })
        ownerCard.addView(TextView(this).apply {
            text = "Telegram"
            textSize = 14f
            setTextColor(0xFF55C7F2.toInt())
            paintFlags = paintFlags or android.graphics.Paint.UNDERLINE_TEXT_FLAG
            setPadding(0, dp(7), 0, dp(7))
            setOnClickListener { openContact("https://t.me/dark_shades1") }
        })
        root.addView(ownerCard, LinearLayout.LayoutParams(-1, -2))
        setContentView(root)
    }

    private fun openContact(url: String) {
        try {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Exception) {
            Toast.makeText(this, "Unable to open link", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startFloating() {
        val intent = Intent(this, FloatingService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        Toast.makeText(this, "Floating bubble started", Toast.LENGTH_SHORT).show()
    }
}
