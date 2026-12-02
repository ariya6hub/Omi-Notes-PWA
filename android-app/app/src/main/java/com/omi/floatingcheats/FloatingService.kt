package com.omi.floatingcheats

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class FloatingService : Service() {
    private lateinit var wm: WindowManager
    private var bubble: View? = null
    private var panel: View? = null
    private var bubbleParams: WindowManager.LayoutParams? = null
    private var panelParams: WindowManager.LayoutParams? = null
    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()
    private val windowType get() = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE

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

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
        startAsForeground()
        showBubble()
    }
    private fun startAsForeground() {
        val channelId = "omi_floating"
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) nm.createNotificationChannel(NotificationChannel(channelId, "Floating Cheats", NotificationManager.IMPORTANCE_LOW))
        val n = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, channelId) else Notification.Builder(this)
        val notification = n.setContentTitle("Omi Floating Cheats")
            .setContentText("Floating cheat bubble is active")
            .setSmallIcon(android.R.drawable.ic_menu_info_details)
            .setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(7, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(7, notification)
    }
    private fun bg(color: Int, radius: Float) = GradientDrawable().apply { setColor(color); cornerRadius = dp(radius.toInt()).toFloat() }
    private fun showBubble() {
        val v = ImageView(this).apply {
            setImageResource(R.drawable.omi_icon_foreground)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setPadding(dp(3), dp(3), dp(3), dp(3))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(0x805865F2.toInt())
                setStroke(dp(1), 0x80A7F34A.toInt())
            }
            elevation = dp(8).toFloat()
        }
        val p = WindowManager.LayoutParams(dp(30), dp(30), windowType, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dp(12); y = dp(180)
        }
        v.setOnTouchListener(object : View.OnTouchListener {
            var sx=0f; var sy=0f; var ox=0; var oy=0; var moved=false
            override fun onTouch(view: View, event: MotionEvent): Boolean {
                when(event.action) {
                    MotionEvent.ACTION_DOWN -> { sx=event.rawX; sy=event.rawY; ox=p.x; oy=p.y; moved=false; return true }
                    MotionEvent.ACTION_MOVE -> { val dx=(event.rawX-sx).toInt(); val dy=(event.rawY-sy).toInt(); if(abs(dx)+abs(dy)>dp(5)) moved=true; p.x=ox+dx; p.y=oy+dy; wm.updateViewLayout(v,p); return true }
                    MotionEvent.ACTION_UP -> { if(!moved) togglePanel(); return true }
                }
                return true
            }
        })
        bubble=v; bubbleParams=p
        wm.addView(v,p)
    }
    private fun togglePanel() { if(panel == null) showPanel() else closePanel() }
    private fun showPanel() {
        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(8),dp(6),dp(8),dp(6))
            background = bg(0xFF202633.toInt(),18f)
            elevation=dp(12).toFloat()
        }
        val header = LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL }
        header.addView(TextView(this).apply { text="GTA V Cheats"; textSize=15f; typeface=android.graphics.Typeface.DEFAULT_BOLD; setTextColor(Color.WHITE) }, LinearLayout.LayoutParams(0,dp(36),1f))
        header.addView(Button(this).apply { text="×"; setOnClickListener { closePanel() } })
        outer.addView(header)
        val scroll=ScrollView(this)
        val list=LinearLayout(this).apply { orientation=LinearLayout.VERTICAL }
        cheats.forEach { (name,code) ->
            val row=LinearLayout(this).apply { orientation=LinearLayout.HORIZONTAL; gravity=Gravity.CENTER_VERTICAL; setPadding(dp(3),dp(2),dp(3),dp(2)) }
            row.addView(TextView(this).apply { text=name; textSize=11f; setTextColor(0xFFF1F3F8.toInt()) }, LinearLayout.LayoutParams(0,dp(36),1f))
            row.addView(TextView(this).apply { text=code; textSize=12f; typeface=android.graphics.Typeface.MONOSPACE; setTextColor(Color.WHITE); gravity=Gravity.CENTER; setPadding(dp(6),0,dp(6),0) })
            row.addView(Button(this).apply {
                text="Copy"
                setOnClickListener {
                    val cm=getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("cheat",code))
                    Toast.makeText(this@FloatingService,"$code copied",Toast.LENGTH_SHORT).show()
                }
            })
            list.addView(row)
            val line=View(this).apply { setBackgroundColor(0xFF414957.toInt()) }
            list.addView(line,LinearLayout.LayoutParams(-1,dp(1)))
        }
        scroll.addView(list)
        outer.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        outer.addView(Button(this).apply { text="Hide Bubble"; setOnClickListener { closePanel(); stopSelf() } })
        val p=WindowManager.LayoutParams((resources.displayMetrics.widthPixels*0.76).toInt(), (resources.displayMetrics.heightPixels*0.55).toInt(), windowType, WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT).apply {
            gravity=Gravity.CENTER
        }
        panel=outer; panelParams=p; wm.addView(outer,p)
    }
    private fun closePanel() { panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }; panel=null; panelParams=null }
    override fun onDestroy() {
        closePanel()
        bubble?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        bubble=null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
