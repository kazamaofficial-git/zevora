package com.kazamatech.zevora.core

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Overlay "Monitor Sesi": CPU, RAM, baterai, suhu, dan jam di atas game. */
class OverlayService : Service() {
    private var wm: WindowManager? = null
    private var view: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() {
            view?.text = buildText()
            handler.postDelayed(this, 1000)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundCompat()
        if (view == null) {
            if (Settings.canDrawOverlays(this)) addOverlay() else { stopSelf(); return START_NOT_STICKY }
        }
        return START_NOT_STICKY
    }

    private fun startForegroundCompat() {
        val ch = "zevora_monitor"
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(NotificationChannel(ch, "Monitor Sesi", NotificationManager.IMPORTANCE_LOW))
        val n: Notification = Notification.Builder(this, ch)
            .setContentTitle("Zevora Monitor Sesi aktif")
            .setContentText("Overlay performa sedang berjalan")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
    }

    private fun addOverlay() {
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val density = resources.displayMetrics.density
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.TOP or Gravity.START; x = (16 * density).toInt(); y = (60 * density).toInt() }

        val tv = TextView(this).apply {
            setTextColor(0xFFF4F6FF.toInt())
            textSize = 11f
            typeface = Typeface.MONOSPACE
            val p = (8 * density).toInt()
            setPadding(p, p, p, p)
            background = GradientDrawable().apply { setColor(0xCC080A14.toInt()); cornerRadius = 12 * density }
        }
        var sx = 0; var sy = 0; var tx = 0f; var ty = 0f
        tv.setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> { sx = params.x; sy = params.y; tx = e.rawX; ty = e.rawY }
                MotionEvent.ACTION_MOVE -> {
                    params.x = sx + (e.rawX - tx).toInt(); params.y = sy + (e.rawY - ty).toInt()
                    wm?.updateViewLayout(tv, params)
                }
            }
            true
        }
        wm?.addView(tv, params)
        view = tv
        handler.post(tick)
    }

    private fun buildText(): String {
        val fields = Prefs(this).monFields
        val s = SystemStats.snapshot(this)
        val parts = mutableListOf<String>()
        if ("cpu" in fields) parts += "CPU " + (s.cpuGhz?.let { String.format(Locale.US, "%.2f GHz", it) } ?: "-")
        if ("ram" in fields) parts += "RAM ${s.ramPct}%"
        if ("batt" in fields) parts += "BAT ${s.battPct}%"
        if ("temp" in fields) parts += String.format(Locale.US, "SUHU %.1f°C", s.battTemp)
        if ("clock" in fields) parts += SimpleDateFormat("HH:mm", Locale.US).format(Date())
        return parts.joinToString("\n").ifEmpty { "Zevora" }
    }

    override fun onDestroy() {
        handler.removeCallbacks(tick)
        view?.let { runCatching { wm?.removeView(it) } }
        view = null
        super.onDestroy()
    }

    companion object {
        fun start(ctx: Context) {
            ctx.startForegroundService(Intent(ctx, OverlayService::class.java))
        }
        fun stop(ctx: Context) {
            ctx.stopService(Intent(ctx, OverlayService::class.java))
        }
    }
}
