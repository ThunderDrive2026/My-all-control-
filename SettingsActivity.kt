
package com.allcontrol.launcher

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    private val prefs by lazy {
        getSharedPreferences("all_control_settings", MODE_PRIVATE)
    }

    private val themes = arrayOf(
        "Hyper Black",
        "Electric Blue",
        "Racing Red"
    )

    private val wallpaperRequest = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 32, 32, 32)
            setBackgroundColor(Color.rgb(12, 12, 16))
        }

        fun addButton(label: String, action: () -> Unit) {
            val button = Button(this).apply {
                text = label
                setOnClickListener { action() }
            }
            layout.addView(button)
        }

        val title = TextView(this).apply {
            text = "ALL CONTROL SETTINGS"
            textSize = 24f
            setTextColor(Color.WHITE)
            setPadding(0, 0, 0, 24)
        }
        layout.addView(title)

        addButton("THEME: ${prefs.getString("theme", "Hyper Black")}") {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Choose Theme")
                .setItems(themes) { _, which ->
                    prefs.edit()
                        .putString("theme", themes[which])
                        .apply()
                    recreate()
                }
                .show()
        }

        val darkMode = Switch(this).apply {
            text = "Display Dark Mode"
            setTextColor(Color.WHITE)
            isChecked = prefs.getBoolean("dark_mode", true)

            setOnCheckedChangeListener { _, checked ->
                prefs.edit()
                    .putBoolean("dark_mode", checked)
                    .apply()

                Toast.makeText(
                    this@SettingsActivity,
                    "Dark Mode saved",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        layout.addView(darkMode)

        addButton("CHANGE WALLPAPER") {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                type = "image/*"
                addCategory(Intent.CATEGORY_OPENABLE)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivityForResult(intent, wallpaperRequest)
        }

        addButton("BACK TO HOME") {
            finish()
        }

        setContentView(layout)
    }

    @Deprecated("Use Activity Result API")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == wallpaperRequest &&
            resultCode == Activity.RESULT_OK
        ) {
            val uri: Uri? = data?.data

            if (uri != null) {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )

                prefs.edit()
                    .putString("wallpaper_uri", uri.toString())
                    .apply()

                Toast.makeText(
                    this,
                    "Wallpaper saved",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
