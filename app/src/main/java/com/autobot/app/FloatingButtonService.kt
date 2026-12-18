package com.autobot.app

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import android.widget.Button

class FloatingButtonService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var button: Button
    private var isAutoOn = false
    private val handler = Handler(Looper.getMainLooper())
    private var stepRight = true

    private val botLoop = object : Runnable {
        override fun run() {
            if (!isAutoOn) return
            val service = GameInputAccessibilityService.instance
            if (service != null) {
                // Coordenadas base de toque (ajustáveis para a resolução do ecrã)
                if (stepRight) service.tap(320f, 800f, 250L)
                else service.tap(120f, 800f, 250L)
                stepRight = !stepRight
            }
            handler.postDelayed(this, 800L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        button = Button(this).apply {
            text = "AUTO OFF"
            setBackgroundColor(Color.parseColor("#CC3333"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                isAutoOn = !isAutoOn
                if (isAutoOn) {
                    text = "AUTO ON"
                    setBackgroundColor(Color.parseColor("#2E7D32"))
                    handler.post(botLoop)
                } else {
                    text = "AUTO OFF"
                    setBackgroundColor(Color.parseColor("#CC3333"))
                    handler.removeCallbacks(botLoop)
                }
            }
        }

        val type = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 50
            y = 200
        }

        windowManager.addView(button, params)
    }

    override fun onDestroy() {
        handler.removeCallbacks(botLoop)
        if (::button.isInitialized) windowManager.removeView(button)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
