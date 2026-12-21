package com.kyniem.app

import android.annotation.SuppressLint
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            addJavascriptInterface(WidgetBridge(this@MainActivity), "AndroidWidget")
            webViewClient = WebViewClient()
            loadUrl("file:///android_asset/index.html")
        }

        setContentView(webView)
    }

    class WidgetBridge(private val context: Context) {
        @JavascriptInterface
        fun setPinnedEvent(title: String, dateStr: String, icon: String) {
            val prefs = context.getSharedPreferences("KyNiemWidgetPrefs", Context.MODE_PRIVATE)
            prefs.edit()
                .putString("widget_title", title)
                .putString("widget_date", dateStr)
                .putString("widget_icon", icon)
                .apply()

            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, KyNiemWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            for (id in ids) {
                KyNiemWidgetProvider.updateAppWidget(context, manager, id)
            }

            (context as? AppCompatActivity)?.runOnUiThread {
                Toast.makeText(context, "Đã cập nhật Widget: $title", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
