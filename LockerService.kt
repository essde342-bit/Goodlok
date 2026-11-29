package com.yourname.locker

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import android.widget.*

class LockerService : Service() {

    private lateinit var windowManager: WindowManager
    private lateinit var lockView: LinearLayout

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        // Создаем уведомление, чтобы Android не убил сервис
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("locker_channel", "Locker", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
            val notification = Notification.Builder(this, "locker_channel").setContentTitle("Работаем...").build()
            startForeground(1, notification)
        }

        createOverlay()
    }

    private fun createOverlay() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or 
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_SECURE, // Запрещает скриншоты
            PixelFormat.TRANSLUCENT
        )

        lockView = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.BLACK)
            setPadding(50, 50, 50, 50)
        }

        val title = TextView(this).apply {
            text = "Ваш телефон был заблокирован"
            setTextColor(Color.RED)
            textSize = 24f
            gravity = Gravity.CENTER
        }

        val input = EditText(this).apply {
            hint = "Введите код"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
            setTextColor(Color.WHITE)
            textSize = 20f
        }

        val btnUnlock = Button(this).apply {
            text = "Разблокировать"
            setOnClickListener {
                if (input.text.toString() == "1337") {
                    stopSelf() // Убиваем сервис и убираем оверлей
                } else {
                    Toast.makeText(this@LockerService, "Неверный код", Toast.LENGTH_SHORT).show()
                    input.text.clear()
                }
            }
        }

        lockView.addView(title)
        lockView.addView(input)
        lockView.addView(btnUnlock)

        windowManager.addView(lockView, params)
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::lockView.isInitialized) {
            windowManager.removeView(lockView)
        }
    }
}
