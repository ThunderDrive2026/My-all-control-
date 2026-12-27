
package com.allcontrol.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.BitmapDrawable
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

    private val prefs by lazy {
        getSharedPreferences("all_control_settings", MODE_PRIVATE)
    }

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

        applySavedAppearance()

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

        applySavedAppearance()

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

    private fun applySavedAppearance() {
        val theme = prefs.getString("theme", "Hyper Black")
        val darkMode = prefs.getBoolean("dark_mode", true)
        val wallpaper = prefs.getString("wallpaper_uri", null)

        val backgroundColor: Int
        val accentColor: Int
        val textColor: Int

        when (theme) {
            "Electric Blue" -> {
                backgroundColor = if (darkMode) {
                    Color.rgb(5, 12, 28)
                } else {
                    Color.rgb(225, 239, 255)
                }
                accentColor = Color.rgb(0, 145, 255)
            }

            "Racing Red" -> {
                backgroundColor = if (darkMode) {
                    Color.rgb(25, 5, 8)
                } else {
                    Color.rgb(255, 232, 232)
                }
                accentColor = Color.rgb(255, 45, 55)
            }

            else -> {
                backgroundColor = if (darkMode) {
                    Color.rgb(12, 12, 16)
                } else {
                    Color.rgb(240, 240, 240)
                }
                accentColor = Color.rgb(190, 190, 200)
            }
        }

        textColor = if (darkMode) Color.WHITE else Color.BLACK

        b.root.setBackgroundColor(backgroundColor)

        b.txtTitle.setTextColor(accentColor)
        b.txtClock.setTextColor(textColor)
        b.txtAmPm.setTextColor(textColor)
        b.txtDate.setTextColor(textColor)
        b.txtDateTop.setTextColor(textColor)
        b.txtBattery.setTextColor(textColor)
        b.txtTemp.setTextColor(textColor)

        if (!wallpaper.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(wallpaper)

                contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)

                    if (bitmap != null) {
                        b.root.background = BitmapDrawable(
                            resources,
                            bitmap
                        )
                    }
                }
            } catch (e: Exception) {
                b.root.setBackgroundColor(backgroundColor)
            }
        }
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
                this,
                "App belum dipasang",
                Toast.LENGTH_SHORT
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
