package com.example.venceconcapa

import android.os.Bundle
import android.webkit.WebView

class MapWebActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_web)
        val mode = intent.getStringExtra("mode") ?: "capa"
        val web = findViewById<WebView>(R.id.webMap)
        web.settings.javaScriptEnabled = true
        val q = if (mode == "places") "parks and libraries near Zapopan Jalisco" else "CAPA Zapopan II"
        web.loadUrl("https://www.openstreetmap.org/search?query=" + java.net.URLEncoder.encode(q, "UTF-8"))
    }
}
