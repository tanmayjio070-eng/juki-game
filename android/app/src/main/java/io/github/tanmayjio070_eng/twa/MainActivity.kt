package io.github.tanmayjio070_eng.twa

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.LoadAdError

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var banner: AdView
    private var interstitial: InterstitialAd? = null
    private val bannerUnitId = "ca-app-pub-2059547898302816/4613869016"
    private val interstitialUnitId = "ca-app-pub-2059547898302816/7888412385"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {}
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            webViewClient = WebViewClient()
            addJavascriptInterface(AdBridge(), "JukiAds")
        }
        root.addView(webView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        banner = AdView(this).apply {
            adUnitId = bannerUnitId
            setAdSize(AdSize.BANNER)
        }
        root.addView(banner, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        setContentView(root)
        banner.loadAd(AdRequest.Builder().build())
        loadInterstitial()
        webView.loadUrl("https://tanmayjio070-eng.github.io/juki-game/")
    }

    private fun loadInterstitial() {
        InterstitialAd.load(this, interstitialUnitId, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitial = ad }
                override fun onAdFailedToLoad(error: LoadAdError) { interstitial = null }
            })
    }

    private inner class AdBridge {
        @JavascriptInterface
        fun showInterstitial() {
            runOnUiThread {
                val ad = interstitial
                if (ad != null) {
                    ad.show(this@MainActivity)
                    interstitial = null
                    loadInterstitial()
                }
            }
        }
    }

    override fun onPause() {
        banner.pause()
        webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        banner.resume()
        webView.onResume()
    }

    override fun onDestroy() {
        banner.destroy()
        webView.destroy()
        super.onDestroy()
    }
}
