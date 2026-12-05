package com.example.floatinglauncher

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val pad = (24 * resources.displayMetrics.density).toInt()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(pad, pad * 2, pad, pad)
        }

        val title = TextView(this).apply {
            text = "Floating Launcher"
            textSize = 24f
        }
        status = TextView(this).apply {
            textSize = 14f
            setPadding(0, pad / 2, 0, pad)
        }
        val permBtn = Button(this).apply {
            text = "1. Izinkan tampil di atas aplikasi lain"
            setOnClickListener {
                startActivity(
                    Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                )
            }
        }
        val devBtn = Button(this).apply {
            text = "Aktifkan mode jendela mengambang"
            setOnClickListener {
                Toast.makeText(
                    this@MainActivity,
                    "Aktifkan 'Enable freeform windows' dan 'Force activities to be resizable', lalu restart HP",
                    Toast.LENGTH_LONG
                ).show()
                try {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                } catch (e: Exception) {
                    startActivity(Intent(Settings.ACTION_DEVICE_INFO_SETTINGS))
                }
            }
        }
        val startBtn = Button(this).apply {
            text = "2. Mulai bubble"
            setOnClickListener { startBubble() }
        }
        val stopBtn = Button(this).apply {
            text = "Matikan bubble"
            setOnClickListener {
                startService(
                    Intent(this@MainActivity, FloatingService::class.java)
                        .setAction(FloatingService.ACTION_STOP)
                )
            }
        }
        val note = TextView(this).apply {
            text = "Catatan: Android tidak menampilkan overlay di atas layar kunci " +
                "(PIN/pola/sidik jari). Bubble tampil lagi setelah HP dibuka. " +
                "Membuka aplikasi yang dikunci app-lock akan tetap meminta PIN/sidik jari aplikasi itu."
            textSize = 12f
            setPadding(0, pad, 0, 0)
        }

        listOf(title, status, permBtn, devBtn, startBtn, stopBtn, note).forEach { root.addView(it) }
        setContentView(root)

        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1)
        }
    }

    override fun onResume() {
        super.onResume()
        val overlay = if (Settings.canDrawOverlays(this)) {
            "Izin overlay: AKTIF"
        } else {
            "Izin overlay: belum diberikan"
        }
        val freeform = if (packageManager.hasSystemFeature(PackageManager.FEATURE_FREEFORM_WINDOW_MANAGEMENT)) {
            "Jendela mengambang: DIDUKUNG"
        } else {
            "Jendela mengambang: belum aktif (lihat tombol di bawah)"
        }
        status.text = "$overlay\n$freeform"
    }

    private fun startBubble() {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Berikan izin overlay dulu", Toast.LENGTH_SHORT).show()
            return
        }
        startForegroundService(Intent(this, FloatingService::class.java))
        moveTaskToBack(true)
    }
}
