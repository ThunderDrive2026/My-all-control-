package com.allcontrol.launcher

import android.content.Intent
import android.content.pm.ResolveInfo
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.allcontrol.launcher.databinding.ActivityDrawerBinding

class AppDrawerActivity : AppCompatActivity() {

    private lateinit var b: ActivityDrawerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityDrawerBinding.inflate(layoutInflater)
        setContentView(b.root)

        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val apps: List<ResolveInfo> = packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }

        b.recycler.layoutManager = GridLayoutManager(this, 6)
        b.recycler.adapter = AppAdapter(apps, packageManager) { info ->
            val launch = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
            if (launch != null) startActivity(launch)
        }

        b.btnClose.setOnClickListener { finish() }
    }
}
