package com.amjtok.app

import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class FloatingWindowService : Service() {
    private var windowManager: WindowManager? = null
    private var panel: LinearLayout? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (panel == null) showPanel()
        return START_NOT_STICKY
    }

    private fun showPanel() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 16, 18, 16)
            background = rounded(0xFF151821.toInt(), 24)
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val title = TextView(this).apply {
            text = "AMJTOK"
            textSize = 17f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
        }
        val close = TextView(this).apply {
            text = "✕"
            textSize = 21f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            contentDescription = "إغلاق AMJTOK"
            background = rounded(0xFF343A49.toInt(), 24)
            isClickable = true
            isFocusable = true
            setOnClickListener { stopSelf() }
        }
        header.addView(title, LinearLayout.LayoutParams(0, 48, 1f))
        header.addView(close, LinearLayout.LayoutParams(44, 44))
        val input = EditText(this).apply {
            hint = "الصق رابط TikTok"
            textSize = 14f
            setSingleLine(true)
            setTextColor(Color.WHITE)
            setHintTextColor(0xFFAAAAAA.toInt())
            setPadding(12, 8, 12, 8)
            background = rounded(0xFF252A36.toInt(), 12)
        }
        val check = TextView(this).apply {
            text = "بحث عن الرابط"
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setTextColor(0xFF101116.toInt())
            background = rounded(0xFFB7A6FF.toInt(), 14)
            isClickable = true
            isFocusable = true
            contentDescription = "بحث عن الرابط"
            setOnClickListener {
                val valid = LinkTools.isTikTokLink(input.text.toString())
                Toast.makeText(
                    this@FloatingWindowService,
                    if (valid) "الرابط صحيح مبدئياً" else "الرابط غير صحيح",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        root.addView(header)
        root.addView(input, LinearLayout.LayoutParams(-1, 54).apply { topMargin = 8 })
        root.addView(check, LinearLayout.LayoutParams(-1, 48).apply { topMargin = 8 })
        val params = WindowManager.LayoutParams(
            (resources.displayMetrics.widthPixels * 0.88f).toInt(),
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = 100
        }
        // Drag only from the title area so the close control always receives taps.\n        title.setOnTouchListener(object : android.view.View.OnTouchListener {
            private var startX = 0
            private var startY = 0
            private var touchX = 0f
            private var touchY = 0f
            override fun onTouch(v: android.view.View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        startX = params.x; startY = params.y
                        touchX = event.rawX; touchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = startX + (event.rawX - touchX).toInt()
                        params.y = (startY + (event.rawY - touchY).toInt()).coerceAtLeast(0)
                        windowManager?.updateViewLayout(root, params)
                        return true
                    }
                }
                return false
            }
        })
        panel = root
        windowManager?.addView(root, params)
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = radius.toFloat()
    }

    override fun onDestroy() {
        panel?.let { runCatching { windowManager?.removeView(it) } }
        panel = null
        super.onDestroy()
    }
}
