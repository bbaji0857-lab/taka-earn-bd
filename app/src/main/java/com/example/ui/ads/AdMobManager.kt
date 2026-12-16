package com.example.ui.ads

import android.app.Activity
import android.content.Context
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.EarningConstants
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class AdMobManager(private val appContext: Context) {
    private var interstitialAd: InterstitialAd? = null
    private var rewardedAd: RewardedAd? = null
    private var isInitialized = false

    fun initialize() {
        if (isInitialized) return
        isInitialized = true
        try {
            MobileAds.initialize(appContext) {
                loadInterstitial()
                loadRewarded()
            }
        } catch (_: Throwable) {
            // Gracefully handle devices/emulators without Google Play Services
        }
    }

    fun loadInterstitial() {
        try {
            val request = AdRequest.Builder().build()
            InterstitialAd.load(
                appContext,
                // PUT YOUR REAL ADMOB ID HERE
                EarningConstants.ADMOB_INTERSTITIAL_AD_UNIT_ID,
                request,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                    }
                }
            )
        } catch (_: Throwable) {
            interstitialAd = null
        }
    }

    fun loadRewarded() {
        try {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                // PUT YOUR REAL ADMOB ID HERE
                EarningConstants.ADMOB_REWARDED_AD_UNIT_ID,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        rewardedAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                    }
                }
            )
        } catch (_: Throwable) {
            rewardedAd = null
        }
    }

    fun showInterstitial(activity: Activity?, onFinished: () -> Unit = {}) {
        val currentAd = interstitialAd
        if (activity == null || currentAd == null) {
            loadInterstitial()
            onFinished()
            return
        }
        currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                interstitialAd = null
                loadInterstitial()
                onFinished()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                interstitialAd = null
                loadInterstitial()
                onFinished()
            }
        }
        try {
            currentAd.show(activity)
        } catch (_: Throwable) {
            interstitialAd = null
            onFinished()
        }
    }

    fun showRewarded(
        activity: Activity?,
        onUserEarnedReward: () -> Unit,
        onAdUnavailable: () -> Unit
    ) {
        val currentAd = rewardedAd
        if (activity != null && currentAd != null) {
            var rewarded = false
            currentAd.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    rewardedAd = null
                    loadRewarded()
                    if (rewarded) {
                        onUserEarnedReward()
                    }
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    rewardedAd = null
                    loadRewarded()
                    onAdUnavailable()
                }
            }
            try {
                currentAd.show(activity) {
                    rewarded = true
                }
                return
            } catch (_: Throwable) {
                rewardedAd = null
            }
        }

        // Try fresh load on demand; if offline/Play Services missing, invoke fallback
        if (activity == null) {
            onAdUnavailable()
            return
        }
        try {
            val request = AdRequest.Builder().build()
            RewardedAd.load(
                appContext,
                // PUT YOUR REAL ADMOB ID HERE
                EarningConstants.ADMOB_REWARDED_AD_UNIT_ID,
                request,
                object : RewardedAdLoadCallback() {
                    override fun onAdLoaded(ad: RewardedAd) {
                        var earned = false
                        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
                            override fun onAdDismissedFullScreenContent() {
                                loadRewarded()
                                if (earned) onUserEarnedReward()
                            }

                            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                                loadRewarded()
                                onAdUnavailable()
                            }
                        }
                        ad.show(activity) {
                            earned = true
                        }
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        rewardedAd = null
                        onAdUnavailable()
                    }
                }
            )
        } catch (_: Throwable) {
            onAdUnavailable()
        }
    }
}

@Composable
fun AdMobBannerBar(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "AdMob Banner (Test Mode)",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = 16.dp)
        )
        AndroidView(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            factory = { ctx ->
                val container = FrameLayout(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    )
                }
                try {
                    val adView = AdView(ctx).apply {
                        setAdSize(AdSize.BANNER)
                        // PUT YOUR REAL ADMOB ID HERE
                        adUnitId = EarningConstants.ADMOB_BANNER_AD_UNIT_ID
                        loadAd(AdRequest.Builder().build())
                    }
                    container.addView(adView)
                } catch (_: Throwable) {
                    // Fallback label remains visible if Play Services unavailable
                }
                container
            }
        )
    }
}
