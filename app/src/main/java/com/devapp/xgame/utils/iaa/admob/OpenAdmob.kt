package com.devapp.xgame.utils.iaa.admob

import android.app.Activity
import android.content.Context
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
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnPaidEventListener
import com.google.android.gms.ads.appopen.AppOpenAd

class OpenAdmob(placement: AdPlacement = AdPlacement()) : BaseAd<AppOpenAd>() {

    init {
        placementAd = placement
        try {
            adListFloor = splitListAdsId(placementAd.adUnitId).toMutableList()
//            log("open adListFloor = ${adListFloor.count()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun load(context: Context, onLoad: AdCallBack<AppOpenAd>) {
        log()
        this.cbLoad = onLoad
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
            AppOpenAd.load(context,
                currentId,
                AdRequest.Builder().build(),
                object : AppOpenAd.AppOpenAdLoadCallback() {
                    override fun onAdLoaded(ad: AppOpenAd) {
                        log(AdState.AD_LOAD_OK)
                        adStack.add(ad)
                        adLoading = false
                        cbLoad?.invoke(AdState.AD_LOAD_OK, ad)
                    }

                    override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                        log("${AdState.AD_LOAD_FAIL} -- ERROR:${loadAdError.message}")
                        tryLoad(context)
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
        activity: Activity,
        showParams: RequestAdParams,
        onShow: AdCallBack<AppOpenAd>
    ) {
        log()
        log("ADSManager.instance.isFullShowing ${ADSManager.instance.isFullShowing}")
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_OPEN_CALL)
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
        this.cbShow = onShow

        if (adShowing) {
            log("adShowing")
            return
        }

        adShowing = true

        if (ADSManager.instance.isFullShowing) {
            log(AdState.AD_SHOW_FAIL)
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
            return
        }
        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
            log(AdState.AD_SHOW_FAIL)
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
            return
        }

        val openShowTime = PreferenceHelper.getInstance().get("ads_open_show_time", 0L)
        if (((System.currentTimeMillis() - openShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log(AdState.AD_SHOW_FAIL)
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
            log()
            return
        }

        if (adStack.isNotEmpty()) {
            startShow(activity)
        } else {
            if (placementAd.isLoadNShow) {
                load(activity) { state, _ ->
                    if (state == AdState.AD_LOAD_OK) {
                        startShow(activity)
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
                            startShow(activity)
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


    private fun startShow(activity: Activity) {
        log("startShow - ${placementAd.adType}")
        adShowing = false
        PreferenceHelper.getInstance()
            .setValue("ads_open_show_time", System.currentTimeMillis())
        adStack.first().let {
            it.fullScreenContentCallback = object : FullScreenContentCallback() {

                override fun onAdDismissedFullScreenContent() {
                    log(AdState.AD_CLOSE)
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    PreferenceHelper.getInstance()
                        .setValue("ads_open_show_time", System.currentTimeMillis())
                    cbShow?.invoke(AdState.AD_CLOSE, it)
                    adStack.remove(it)
                    if (placementAd.isReload) {
                        load(activity) { _, _ -> }
                    }
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    log(AdState.AD_SHOW_FAIL)
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    cbShow?.invoke(AdState.AD_SHOW_FAIL, it)
                }

                override fun onAdImpression() {
                    log(AdState.AD_IMPRESSION)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_OPEN)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    it.onPaidEventListener = OnPaidEventListener { value ->
                        ADRevenue.instance.logAdmob(
                            AdsRevenueType.OPEN,
                            currentId,
                            value.precisionType,
                            value.currencyCode,
                            value.valueMicros
                        )
                    }
                    adShowed = true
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