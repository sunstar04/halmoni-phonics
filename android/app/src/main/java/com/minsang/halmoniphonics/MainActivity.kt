package com.minsang.halmoniphonics

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Intent
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.util.Locale

/**
 * 할머니 영어 첫걸음 — fullscreen WebView wrapper for the bundled index.html.
 *
 * The web app calls `window.AndroidTTS.speak(text, rate)` for pronunciation.
 * We force Locale.US on Android's built-in TextToSpeech engine so English words
 * are read with a proper English voice even on Korean-locale devices, offline.
 */
class MainActivity : Activity() {

    private lateinit var webView: WebView

    @Volatile
    private var tts: TextToSpeech? = null

    @Volatile
    private var ttsReady: Boolean = false

    @Volatile
    private var pendingText: String? = null

    @Volatile
    private var pendingRate: Float = 0.95f

    private val mainHandler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initTts()

        webView = WebView(this).apply {
            setBackgroundColor(0xFFFFFDF7.toInt()) // matches --bg of the web app
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                allowFileAccess = false // assets (file:///android_asset) stay accessible
                allowContentAccess = false
                cacheMode = WebSettings.LOAD_DEFAULT
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                builtInZoomControls = false
                displayZoomControls = false
                setSupportZoom(false)
            }
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val uri: Uri = request.url
                    if (uri.scheme == "file") return false // keep bundled assets in-app
                    // Open external links (if any) in the device browser
                    return try {
                        startActivity(Intent(Intent.ACTION_VIEW, uri))
                        true
                    } catch (e: Exception) {
                        true
                    }
                }
            }
            webChromeClient = WebChromeClient()
            addJavascriptInterface(TtsBridge(), "AndroidTTS")
        }

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")

        enterFullscreen()
    }

    // ---------------------------------------------------------------- TTS ---

    private fun initTts() {
        // Post the init result to the main queue so it never runs before the
        // `tts` field assignment below has completed.
        val listener = TextToSpeech.OnInitListener { status ->
            mainHandler.post { onTtsInit(status) }
        }
        tts = TextToSpeech(applicationContext, listener)
    }

    private fun onTtsInit(status: Int) {
        val engine = tts ?: return
        if (status != TextToSpeech.SUCCESS) return

        engine.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )

        // Force US English so Korean devices don't pronounce English in Konglish.
        val usResult = engine.setLanguage(Locale.US)
        if (usResult == TextToSpeech.LANG_MISSING_DATA || usResult == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
        }
        engine.setPitch(1.0f)
        ttsReady = true

        // Flush a word that was tapped while the engine was still starting up.
        pendingText?.let { text ->
            engine.setSpeechRate(pendingRate)
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
            pendingText = null
        }
    }

    private inner class TtsBridge {
        @JavascriptInterface
        fun speak(text: String?, rate: Double) {
            val clean = text?.trim().orEmpty()
            if (clean.isEmpty()) return
            val safeRate = if (rate.isNaN() || rate <= 0.0) 0.95f else rate.toFloat().coerceIn(0.1f, 2.0f)

            mainHandler.post {
                val engine = tts
                if (engine != null && ttsReady) {
                    engine.setSpeechRate(safeRate)
                    engine.speak(clean, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
                } else {
                    pendingText = clean
                    pendingRate = safeRate
                }
            }
        }

        @JavascriptInterface
        fun stop() {
            mainHandler.post { tts?.stop() }
        }
    }

    // ----------------------------------------------------------- Fullscreen ---

    private fun enterFullscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.let { controller ->
                controller.hide(WindowInsets.Type.systemBars())
                controller.systemBarsBehavior =
                    WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            }
        } else {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                )
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterFullscreen()
    }

    // --------------------------------------------------------------- Alerts ---

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ttsReady = false
        if (::webView.isInitialized) {
            webView.removeJavascriptInterface("AndroidTTS")
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val UTTERANCE_ID = "halmoni-phonics-tts"
    }
}
