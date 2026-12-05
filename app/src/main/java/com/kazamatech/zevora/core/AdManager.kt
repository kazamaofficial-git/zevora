package com.kazamatech.zevora.core

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

/** Iklan reward untuk menambah Energi. Klaim Energi tetap divalidasi server (batas harian + cooldown). */
object AdManager {
    private var ad: RewardedAd? = null
    private var loading = false

    fun init(ctx: Context) {
        MobileAds.initialize(ctx) {}
        load(ctx)
    }

    val ready: Boolean get() = ad != null

    fun load(ctx: Context) {
        if (loading || ad != null) return
        loading = true
        RewardedAd.load(ctx, Config.REWARDED_AD_UNIT, AdRequest.Builder().build(), object : RewardedAdLoadCallback() {
            override fun onAdLoaded(loaded: RewardedAd) { ad = loaded; loading = false }
            override fun onAdFailedToLoad(e: LoadAdError) { ad = null; loading = false }
        })
    }

    /** @return false bila iklan belum siap. */
    fun show(activity: Activity, onReward: () -> Unit, onClosed: () -> Unit): Boolean {
        val current = ad ?: return false
        ad = null
        current.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() { onClosed(); load(activity.applicationContext) }
            override fun onAdFailedToShowFullScreenContent(e: AdError) { onClosed(); load(activity.applicationContext) }
        }
        current.show(activity) { onReward() }
        return true
    }
}
