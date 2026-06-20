package com.example.venceconcapa

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.core.app.ActivityCompat

class WelcomeActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        NotificationHelper.createChannel(this)
        if (Build.VERSION.SDK_INT >= 33) ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.POST_NOTIFICATIONS), 20)
        setContentView(R.layout.activity_welcome)
        findViewById<android.view.View>(R.id.btnQr).setOnClickListener { openActivity<AccessActivity>("role" to "patient") }
    }
}
