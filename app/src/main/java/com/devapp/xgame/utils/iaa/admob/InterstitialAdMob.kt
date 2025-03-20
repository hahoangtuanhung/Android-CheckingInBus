package com.devapp.xgame.utils.iaa.admob

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.devapp.xgame.di.App
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.utils.ADRevenue
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.AdsRevenueType
import com.devapp.xgame.utils.iaa.ui.LoadingShowAds
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnPaidEventListener
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class InterstitialAdMob(placement: AdPlacement = AdPlacement()) : BaseAd<InterstitialAd>() {

    private var isTimeout: Boolean = false
    private var isHaveAdsState: Boolean = false
    private val timeoutHandler by lazy { Handler(Looper.getMainLooper()) }

    init {
        placementAd = placement
        try {
            adListFloor = splitListAdsId(placementAd.adUnitId).toMutableList()
//            log("inter adListFloor = ${adListFloor.count()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    enum class InterType(val txt: String) {
        NORMAL("normal"),
        DOUBLE("double"),
    }

    override fun load(context: Context, onLoad: AdCallBack<InterstitialAd>) {
        log()
        cbLoad = onLoad
        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
            log(AdState.AD_LOAD_FAIL)
            onLoad(AdState.AD_LOAD_FAIL, null)
            return
        }
        if (adStack.isNotEmpty()) {
            log(AdState.AD_LOAD_OK)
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
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                context,
                currentId,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdFailedToLoad(adError: LoadAdError) {
                        log("${AdState.AD_LOAD_FAIL} -- ERROR:${adError.message}")
                        tryLoad(context)
                    }

                    override fun onAdLoaded(interstitialAd: InterstitialAd) {
                        log(AdState.AD_LOAD_OK)
                        adLoading = false
                        adStack.add(interstitialAd)
                        cbLoad?.invoke(AdState.AD_LOAD_OK, interstitialAd)
                    }
                })
        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

    override fun show(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<InterstitialAd>
    ) {
        log()
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_FULL_CALL)
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
        timeoutHandler.removeCallbacksAndMessages(null)
        cbShow = onShow
        if (adShowing) {
            log("adShowing")
            return
        }

        adShowing = true

        if (ADSManager.instance.isFullShowing) {
            log("${AdState.AD_SHOW_FAIL} - isFullShowing")
            adShowing = false
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
            return
        }

        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
            log("${AdState.AD_SHOW_FAIL} - ad empty")
            adShowing = false
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
            return
        }

        val nativeShowTime = PreferenceHelper.getInstance().get("ads_inter_show_time", 0L)

        if (!ADSManager.instance.isSkipFullDeltaTime && ((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log("${AdState.AD_SHOW_FAIL} not match deltaTime ${System.currentTimeMillis() - nativeShowTime}/${placementAd.adDeltaTime}")
            adShowing = false
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
            return
        }
        isTimeout = false
        isHaveAdsState = false

        val delayTime: Long = if (placementAd.adAwaitTime != 0) {
            placementAd.adAwaitTime.toLong() * 1000
        } else {
            8000
        }

        timeoutHandler.postDelayed({
            isTimeout = true
            adShowing = false
            LoadingShowAds.dismiss()
            if (isHaveAdsState) {
                isTimeout = false
                return@postDelayed
            }
            log("${AdState.AD_SHOW_FAIL} - timeout")
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
        }, delayTime)

        if (placementAd.isAwaitShow) {
            LoadingShowAds.show(activity)
        }

        if (adStack.isNotEmpty()) {
            startShow(activity)
        } else {
            if (placementAd.isLoadNShow) {
                load(activity) { state, _ ->
                    if (state == AdState.AD_LOAD_OK) {
                        startShow(activity)
                    } else {
                        log("${AdState.AD_SHOW_FAIL}")
                        adShowing = false
                        LoadingShowAds.dismiss()
                        isHaveAdsState = true
                        cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
                    }
                }
            } else {
                if (placementAd.isForceShow) {
                    load(activity) { state, _ ->
                        if (state == AdState.AD_LOAD_OK) {
                            startShow(activity)
                        } else {
                            log("${AdState.AD_SHOW_FAIL}")
                            adShowing = false
                            LoadingShowAds.dismiss()
                            isHaveAdsState = true
                            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
                        }
                    }
                } else {
                    log("${AdState.AD_SHOW_FAIL}")
                    adShowing = false
                    LoadingShowAds.dismiss()
                    isHaveAdsState = true
                    when (placementAd.adType) {
                        InterType.DOUBLE.txt -> {
                            cbShow?.invoke(AdState.AD_IMPRESSION, null)
                        }

                        else -> {
                            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
                        }
                    }
                }
            }
        }
    }

    private fun startShow(activity: Activity) {
        log("startShow - ${placementAd.adType}")
        adShowing = false
        if (!ADSManager.instance.isSkipFullDeltaTime){
            PreferenceHelper.getInstance()
                .setValue("ads_inter_show_time", System.currentTimeMillis())
        }

        if (isTimeout) {
            log("${AdState.AD_SHOW_FAIL}")
            isTimeout = false
            ADSManager.instance.isFullShowing = false
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
            return
        }
        adStack.first().let {
            it.fullScreenContentCallback = object : FullScreenContentCallback() {

                override fun onAdDismissedFullScreenContent() {
                    log(AdState.AD_CLOSE)
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    isHaveAdsState = true
                    if (!ADSManager.instance.isSkipFullDeltaTime){
                        PreferenceHelper.getInstance()
                            .setValue("ads_inter_show_time", System.currentTimeMillis())
                    }
                    cbShow?.invoke(AdState.AD_CLOSE, it)
                    adStack.remove(it)
                    if (placementAd.isReload) {
                        load(activity) { _, _ -> }
                    }
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    log("${AdState.AD_SHOW_FAIL}")
                    LoadingShowAds.dismiss()
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    isHaveAdsState = true
                    when (placementAd.adType) {
                        InterType.DOUBLE.txt -> {
                            cbShow?.invoke(AdState.AD_IMPRESSION, null)
                        }

                        else -> {
                            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
                        }
                    }
                }

                override fun onAdImpression() {
                    ADSManager.instance.isFullShowing = true
                    log(AdState.AD_IMPRESSION)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_FULL)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    it.onPaidEventListener =
                        OnPaidEventListener { adValue ->
                            ADRevenue.instance.logAdmob(
                                AdsRevenueType.FULL,
                                currentId,
                                adValue.precisionType,
                                adValue.currencyCode,
                                adValue.valueMicros
                            )
                        }
                    LoadingShowAds.dismiss()
                    adShowed = true
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_IMPRESSION, it)
                }

                override fun onAdShowedFullScreenContent() {
                    log(AdState.AD_SHOW)
                    ADSManager.instance.isFullShowing = true
                    cbShow?.invoke(AdState.AD_SHOW, it)
                }

                override fun onAdClicked() {
                    log(AdState.AD_CLICK)
                    cbShow?.invoke(AdState.AD_CLICK, it)
                    App.instance.canShowResume = false
                }
            }
            it.show(activity)
        }
    }
}