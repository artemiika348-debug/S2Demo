package com.counterhofes

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.view.View
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient

class MainActivity : Activity() {

    private inner class DisplayBridge {
        @android.webkit.JavascriptInterface
        fun setPreferredRefreshRate(rate: Int) {
            runOnUiThread {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    val modes = windowManager.defaultDisplay.supportedModes
                    val target = if (rate >= 120) 120f else 60f
                    val chosen = modes.minByOrNull { kotlin.math.abs(it.refreshRate - target) }
                    if (chosen != null) {
                        val params = window.attributes
                        params.preferredDisplayModeId = chosen.modeId
                        window.attributes = params
                    }
                }
            }
        }
    }

    private lateinit var gameView: WebView

    @Suppress("DEPRECATION")
    private fun enterImmersiveMode() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        enterImmersiveMode()

        gameView = WebView(this).apply {
            setBackgroundColor(android.graphics.Color.rgb(10, 14, 18))
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = true
            settings.allowContentAccess = true
            addJavascriptInterface(DisplayBridge(), "CounterHofesDisplay")
            webChromeClient = WebChromeClient()
            webViewClient = WebViewClient()
        }
        setContentView(gameView)
        gameView.loadUrl("file:///android_asset/game/index.html")
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }

    override fun onBackPressed() {
        gameView.evaluateJavascript("window.showMainMenu && window.showMainMenu()", null)
    }

    override fun onDestroy() {
        gameView.destroy()
        super.onDestroy()
    }
}
