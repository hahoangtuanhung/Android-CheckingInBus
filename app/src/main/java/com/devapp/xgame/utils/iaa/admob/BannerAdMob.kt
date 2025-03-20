package com.devapp.xgame.utils.iaa.admob

import android.app.Activity
import android.content.Context
import android.os.Bundle
import android.view.ViewGroup
import android.widget.FrameLayout
import com.devapp.xgame.di.App
import com.google.ads.mediation.admob.AdMobAdapter
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnPaidEventListener
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.utils.ADRevenue
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.AdsRevenueType
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper

class BannerAdMob(placement: AdPlacement = AdPlacement()) : BaseAd<AdView>() {

    init {
        placementAd = placement
        try {
            adListFloor = splitListAdsId(placementAd.adUnitId).toMutableList()
//            log("banner adListFloor = ${adListFloor.count()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    enum class BannerType(val txt: String) {
        NORMAL("normal"),
        LARGE("large"),
        MEDIUM("medium"),
        FULL("full"),
        LEADERBOARD("leaderboard"),
        ADAPTIVE("adaptive"),
        COLLAPSIBLE("collapsible"),
        COLLAPSIBLE_TOP("collapsible"),
    }

    override fun load(context: Context, onLoad: AdCallBack<AdView>) {
        log()
        cbLoad = onLoad
        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
            onLoad(AdState.AD_LOAD_FAIL, null)
            return
        }
        if (adStack.isNotEmpty()) {
            onLoad(AdState.AD_LOAD_OK, adStack.first())
            return
        }
        if (adLoading) {
            log("adLoading")
            return
        }

        adIdxFloor = 0
        tryLoad(context)
    }

    private fun tryLoad(context: Context) {
        if (adIdxFloor < adListFloor.count()) {
            currentId = adListFloor[adIdxFloor]
            adIdxFloor += 1
            log("tryLoad - $currentId")
            adLoading = true
            val adView = AdView(context)
            val adRequest = AdRequest.Builder()
            adView.setAdSize(getAdSize(context))
            adView.adUnitId = currentId
            if (placementAd.adType == BannerType.COLLAPSIBLE.txt) {
                val extras = Bundle()
                extras.putString("collapsible", "bottom")
                adRequest.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            } else if (placementAd.adType == BannerType.COLLAPSIBLE_TOP.txt) {
                val extras = Bundle()
                extras.putString("collapsible", "top")
                adRequest.addNetworkExtrasBundle(AdMobAdapter::class.java, extras)
            }
            adView.adListener = object : AdListener() {

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${adError.message}")
                    tryLoad(context)
                }

                override fun onAdLoaded() {
                    log(AdState.AD_LOAD_OK)
                    adLoading = false
                    adStack.add(adView)
                    cbLoad?.invoke(AdState.AD_LOAD_OK, adView)
                }

                override fun onAdImpression() {
                    log(AdState.AD_IMPRESSION)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_BANNER)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    PreferenceHelper.getInstance()
                        .setValue(
                            "${placementAd.id}}_show_time",
                            System.currentTimeMillis()
                        )
                    adView.onPaidEventListener = OnPaidEventListener { value ->
                        ADRevenue.instance.logAdmob(
                            AdsRevenueType.BANNER,
                            currentId,
                            value.precisionType,
                            value.currencyCode,
                            value.valueMicros
                        )
                    }
                    cbShow?.invoke(AdState.AD_IMPRESSION, null)
                    destroyAd()
                    if (placementAd.isReload) {
                        load(context) { _, _ -> }
                    }
                }

                override fun onAdClicked() {
                    log(AdState.AD_CLICK)
                    App.instance.canShowResume = false
                }

                override fun onAdClosed() {
                    log(AdState.AD_CLOSE)
                    adShowing = false
                    cbShow?.invoke(AdState.AD_CLOSE, null)
                }

                override fun onAdOpened() {
                    log(AdState.AD_OPENED)
                }
            }
            adView.loadAd(adRequest.build())
        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

    override fun show(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<AdView>
    ) {
        log()
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_BANNER_CALL)
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
        cbShow = onShow

        if (adShowing) {
            log("adShowing")
            return
        }

        adShowing = true

        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
            log(AdState.AD_SHOW_FAIL)
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
            return
        }

        val bannerShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0L)

        if (((System.currentTimeMillis() - bannerShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log("${AdState.AD_SHOW_FAIL} - not match deltaTime")
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
            return
        }

        if (adStack.isNotEmpty()) {
            startShow(showParams, onShow)
        } else {
            if (placementAd.isLoadNShow) {
                load(activity) { state, _ ->
                    if (state == AdState.AD_LOAD_OK) {
                        startShow(showParams, onShow)
                    } else {
                        log(AdState.AD_SHOW_FAIL)
                        adShowing = false
                        onShow(AdState.AD_SHOW_FAIL, null)
                    }
                }
            } else {
                if (placementAd.isForceShow) {
                    load(activity) { state, _ ->
                        if (state == AdState.AD_LOAD_OK) {
                            startShow(showParams, onShow)
                        } else {
                            log(AdState.AD_SHOW_FAIL)
                            adShowing = false
                            onShow(AdState.AD_SHOW_FAIL, null)
                        }
                    }
                } else {
                    log(AdState.AD_SHOW_FAIL)
                    adShowing = false
                    onShow(AdState.AD_SHOW_FAIL, null)
                }
            }
        }
    }

    private fun startShow(
        showParams: RequestAdParams, onShow: AdCallBack<AdView>
    ) {
        log("startShow - ${placementAd.adType}")
        adShowing = false
        PreferenceHelper.getInstance()
            .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
        if (adStack.isNotEmpty()) {
            val adView = adStack.first()
//            if (adView.parent != null) {
//                destroyAd()
//                log("startShow fail has parent")
//                onShow(AdState.AD_SHOW_FAIL, null)
//                return
//            }
            showParams.performAdView?.let { performView ->
                adView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
                )
                (adView.parent as? ViewGroup)?.removeView(adView)
                performView.removeAllViews()
                performView.addView(adView)
            }
            onShow(AdState.AD_SHOW, adView)
        } else {
            onShow(AdState.AD_SHOW_FAIL, null)
        }
    }

    private fun getAdSize(context: Context): AdSize {
        when (placementAd.adType) {
            BannerType.NORMAL.txt -> {
                return AdSize.BANNER
            }

            BannerType.LARGE.txt -> {
                return AdSize.LARGE_BANNER
            }

            BannerType.MEDIUM.txt -> {
                return AdSize.MEDIUM_RECTANGLE
            }

            BannerType.FULL.txt -> {
                return AdSize.FULL_BANNER
            }

            BannerType.LEADERBOARD.txt -> {
                return AdSize.LEADERBOARD
            }

            BannerType.ADAPTIVE.txt, BannerType.COLLAPSIBLE.txt -> {
                val act = context as? Activity
                act?.let {
                    return AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(
                        it,
                        getScreenWidth(it)
                    )
                }
                return AdSize.BANNER
            }

            else -> {
                return AdSize.BANNER
            }
        }
    }

}