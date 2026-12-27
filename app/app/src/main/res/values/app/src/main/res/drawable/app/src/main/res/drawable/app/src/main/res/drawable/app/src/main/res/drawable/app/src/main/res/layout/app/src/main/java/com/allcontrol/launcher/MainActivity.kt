
package com.allcontrol.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.allcontrol.launcher.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val handler = Handler(Looper.getMainLooper())

    private val tick = object : Runnable {
        override fun run() {
            updateClock()
            handler.postDelayed(this, 1000)
        }
    }

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent ?: return

            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val temp = intent.getIntExtra(
                BatteryManager.EXTRA_TEMPERATURE, 0
            ) / 10

            val pct = if (level >= 0 && scale > 0) {
                level * 100 / scale
            } else {
                0
            }

            b.txtBattery.text = "$pct%"
            b.txtTemp.text = "${temp}°C"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.btnYoutube.setOnClickListener {
            openApp(
                "com.google.android.youtube",
                "https://www.youtube.com"
            )
        }

        b.btnMusic.setOnClickListener {
            openFirstOf(
                listOf(
                    "com.spotify.music",
                    "com.google.android.apps.youtube.music",
                    "com.android.music"
                )
            )
        }

        b.btnBrowser.setOnClickListener {
            openFirstOf(
                listOf(
                    "com.android.chrome",
                    "org.mozilla.firefox"
                ),
                "https://www.google.com"
            )
        }

        b.btnApps.setOnClickListener {
            startActivity(
                Intent(this, AppDrawerActivity::class.java)
            )
        }

        // Buka Settings khas ALL CONTROL
        b.btnSettings.setOnClickListener {
            startActivity(
                Intent(this, SettingsActivity::class.java)
            )
        }

        b.btnCarInfo.setOnClickListener {
            startActivity(
                Intent(Settings.ACTION_DEVICE_INFO_SETTINGS)
            )
        }
    }

    override fun onResume() {
        super.onResume()

        registerReceiver(
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )

        handler.post(tick)
    }

    override fun onPause() {
        super.onPause()

        unregisterReceiver(batteryReceiver)
        handler.removeCallbacks(tick)
    }

    private fun updateClock() {
        val now = Date()

        b.txtClock.text = SimpleDateFormat(
            "hh:mm", Locale.getDefault()
        ).format(now)

        b.txtAmPm.text = SimpleDateFormat(
            "a", Locale.getDefault()
        ).format(now)

        val date = SimpleDateFormat(
            "EEE, dd MMM yyyy", Locale.getDefault()
        ).format(now)

        b.txtDate.text = date
        b.txtDateTop.text = date
    }

    private fun openApp(pkg: String, fallbackUrl: String? = null) {
        val intent = packageManager.getLaunchIntentForPackage(pkg)

        if (intent != null) {
            startActivity(intent)
        } else if (fallbackUrl != null) {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl))
            )
        } else {
            Toast.makeText(
                this, "App belum dipasang", Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun openFirstOf(
        packages: List<String>,
        fallbackUrl: String? = null
    ) {
        for (p in packages) {
            val intent = packageManager.getLaunchIntentForPackage(p)

            if (intent != null) {
                startActivity(intent)
                return
            }
        }

        if (fallbackUrl != null) {
            startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl))
            )
        } else {
            Toast.makeText(
                this,
                "Tiada app sesuai dijumpai",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    @Deprecated("Launcher tidak patut keluar bila tekan back")
    override fun onBackPressed() {
        // Kekal di skrin utama
    }
}
