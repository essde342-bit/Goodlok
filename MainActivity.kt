package com.yourname.locker

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val OVERLAY_PERMISSION_REQ_CODE = 101

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Простой программный интерфейс, чтобы не возиться с XML
        val layout = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setPadding(50, 50, 50, 50)
        }

        val btnPermission = Button(this).apply {
            text = "Для работы чита"
            textSize = 18f
            setOnClickListener { requestOverlayPermission() }
        }

        val btnStart = Button(this).apply {
            text = "Запуск"
            textSize = 18f
            setOnClickListener { startLocker() }
        }

        layout.addView(btnPermission)
        layout.addView(btnStart)
        setContentView(layout)
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivityForResult(intent, OVERLAY_PERMISSION_REQ_CODE)
        } else {
            Toast.makeText(this, "Уже есть", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startLocker() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Сначала дай разрешение", Toast.LENGTH_LONG).show()
            return
        }
        val intent = Intent(this, LockerService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
        finish() // Закрываем основное окно, чтобы остался только локер
    }
}
