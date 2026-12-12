package com.example.asciifish

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager

class FishOverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private var fishView: FishView? = null

    override fun onCreate() {
        super.onCreate()
        createNotification()
        startForeground(41, buildNotification())
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        fishView = FishView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        windowManager.addView(fishView, params)
    }

    private fun createNotification() {
        if (Build.VERSION.SDK_INT >= 26) {
            val channel = NotificationChannel("fish_overlay", "ASCII Fish", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "fish_overlay")
            else @Suppress("DEPRECATION") Notification.Builder(this)
        return builder.setContentTitle("ASCII Fish")
            .setContentText("Рыбки плавают поверх экрана")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        fishView?.let { windowManager.removeView(it) }
        fishView = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
