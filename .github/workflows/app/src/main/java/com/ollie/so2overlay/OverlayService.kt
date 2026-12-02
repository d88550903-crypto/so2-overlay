package com.ollie.so2overlay

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.os.Build
import android.os.IBinder
import android.view.*
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.core.app.NotificationCompat

class OverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: OverlayView
    private lateinit var menuView: LinearLayout

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(77, createNotification())

        // Полноэкранный прозрачный слой для ESP
        overlayView = OverlayView(this)
        val overlayParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager.addView(overlayView, overlayParams)

        // Плавающее меню
        menuView = createMenu()
        val menuParams = WindowManager.LayoutParams(
            420,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        menuParams.gravity = Gravity.TOP or Gravity.START
        menuParams.x = 40
        menuParams.y = 180
        windowManager.addView(menuView, menuParams)
    }

    private fun createMenu(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#DD0D0D0D"))
            setPadding(28, 28, 28, 28)

            addView(TextView(context).apply {
                text = "SO2 OLLIE"
                setTextColor(Color.GREEN)
                textSize = 22f
                setPadding(0, 0, 0, 16)
            })

            addView(Switch(context).apply {
                text = "ESP Boxes"
                isChecked = true
                setTextColor(Color.WHITE)
                textSize = 16f
                setOnCheckedChangeListener { _, isChecked ->
                    overlayView.espEnabled = isChecked
                }
            })

            addView(Switch(context).apply {
                text = "Show Menu"
                isChecked = true
                setTextColor(Color.WHITE)
                textSize = 16f
                setOnCheckedChangeListener { _, isChecked ->
                    visibility = if (isChecked) View.VISIBLE else View.INVISIBLE
                }
            })
        }
    }

    private fun createNotification(): Notification {
        val channelId = "so2_overlay_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "SO2 Overlay",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("SO2 Overlay active")
            .setContentText("Меню поверх игры")
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        try {
            windowManager.removeView(overlayView)
            windowManager.removeView(menuView)
        } catch (_: Exception) {}
    }
}

class OverlayView(context: Context) : View(context) {
    var espEnabled = true

    private val boxPaint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }

    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 36f
        isAntiAlias = true
        typeface = Typeface.DEFAULT_BOLD
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!espEnabled) return

        // Пример боксов (заглушка). Позже можно заменить на реальные координаты
        val demoBoxes = listOf(
            RectF(280f, 380f, 480f, 720f),
            RectF(720f, 320f, 920f, 680f),
            RectF(480f, 500f, 620f, 780f)
        )

        demoBoxes.forEachIndexed { index, rect ->
            canvas.drawRect(rect, boxPaint)
            canvas.drawText("ENEMY", rect.left, rect.top - 12f, textPaint)
        }

        // Постоянная перерисовка
        postInvalidateOnAnimation()
    }
}
