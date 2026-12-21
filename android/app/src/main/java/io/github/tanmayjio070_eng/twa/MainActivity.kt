package io.github.tanmayjio070_eng.twa

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private lateinit var banner: AdView
    private var interstitial: InterstitialAd? = null

    // Google official test ad units: verify placement and SDK before enabling live ads.
    private val bannerUnitId = "ca-app-pub-3940256099942544/9214589741"
    private val interstitialUnitId = "ca-app-pub-3940256099942544/1033173712"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MobileAds.initialize(this) {
            Log.d("JUKI_ADS", "Mobile Ads SDK initialized")
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.BLACK)
        }

        banner = AdView(this).apply {
            adUnitId = bannerUnitId
            setAdSize(AdSize.BANNER)
            setBackgroundColor(android.graphics.Color.WHITE)
            adListener = object : AdListener() {
                override fun onAdLoaded() {
                    Log.d("JUKI_ADS", "Test banner loaded")
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    Log.e("JUKI_ADS", "Banner failed: ${error.code} ${error.message}")
                }
            }
        }
        root.addView(banner, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, AdSize.BANNER.getHeightInPixels(this)
        ))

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

        setContentView(root)
        banner.loadAd(AdRequest.Builder().build())
        loadInterstitial()
        webView.loadUrl("https://tanmayjio070-eng.github.io/juki-game/")
    }

    private fun loadInterstitial() {
        InterstitialAd.load(this, interstitialUnitId, AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    interstitial = ad
                    Log.d("JUKI_ADS", "Test interstitial loaded")
                }
                override fun onAdFailedToLoad(error: LoadAdError) {
                    interstitial = null
                    Log.e("JUKI_ADS", "Interstitial failed: ${error.code} ${error.message}")
                }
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
