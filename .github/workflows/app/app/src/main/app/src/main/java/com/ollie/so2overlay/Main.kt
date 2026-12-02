package com.ollie.so2overlay

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.provider.Settings
import android.view.*
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val btn = Button(this).apply {
            text = "START SO2 OVERLAY"
            textSize = 18f
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
                    Toast.makeText(this@MainActivity, "Дай разрешение Поверх других приложений", Toast.LENGTH_LONG).show()
                } else {
                    startForegroundService(Intent(this@MainActivity, OverlayService::class.java))
                    Toast.makeText(this@MainActivity, "Оверлей запущен", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
        setContentView(btn)
    }
}

class OverlayService : Service() {
    private lateinit var windowManager: WindowManager
    private lateinit var overlayView: OverlayView
    private lateinit var menuView: LinearLayout

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        startForeground(77, createNotification())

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

        menuView = createMenu()
        val menuParams = WindowManager.LayoutParams(
            400, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        menuParams.gravity = Gravity.TOP or Gravity.START
        menuParams.x = 30
        menuParams.y = 150
        windowManager.addView(menuView, menuParams)
    }

    private fun createMenu(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#DD111111"))
            setPadding(24, 24, 24, 24)

            addView(TextView(context).apply {
                text = "SO2 OLLIE"
                setTextColor(Color.GREEN)
                textSize = 20f
            })

            addView(Switch(context).apply {
                text = "ESP"
                isChecked = true
                setTextColor(Color.WHITE)
                setOnCheckedChangeListener { _, checked -> overlayView.espEnabled = checked }
            })

            addView(Switch(context).apply {
                text = "Hide Menu"
                setTextColor(Color.WHITE)
                setOnCheckedChangeListener { _, checked ->
                    visibility = if (checked) View.INVISIBLE else View.VISIBLE
                }
            })
        }
    }

    private fun createNotification(): Notification {
        val id = "so2"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(NotificationChannel(id, "SO2", NotificationManager.IMPORTANCE_LOW))
        }
        return NotificationCompat.Builder(this, id)
            .setContentTitle("SO2 Overlay")
            .setContentText("Running")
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
    private val paint = Paint().apply {
        color = Color.GREEN
        style = Paint.Style.STROKE
        strokeWidth = 4f
        isAntiAlias = true
    }
    private val textPaint = Paint().apply {
        color = Color.WHITE
        textSize = 34f
        isAntiAlias = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (!espEnabled) return

        val boxes = listOf(
            RectF(260f, 360f, 460f, 700f),
            RectF(700f, 300f, 900f, 660f)
        )
        boxes.forEach {
            canvas.drawRect(it, paint)
            canvas.drawText("ENEMY", it.left, it.top - 10f, textPaint)
        }
        postInvalidateOnAnimation()
    }
}
