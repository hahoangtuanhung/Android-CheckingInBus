package com.devapp.xgame.utils.iaa.mytarget

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.ui.LoadingShowAds
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.my.target.ads.InterstitialAd
import com.my.target.common.models.IAdLoadingError

class InterstitialMyTarget(placement: AdPlacement = AdPlacement()) : BaseAd<InterstitialAd>() {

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
            val interstitialAd: InterstitialAd = try {
                InterstitialAd(currentId.toInt(), context)
            } catch (e: Exception) {
                InterstitialAd(0, context)
            }
            interstitialAd.listener = object : InterstitialAd.InterstitialAdListener {
                override fun onLoad(p0: InterstitialAd) {
                    log(AdState.AD_LOAD_OK)
                    adLoading = false
                    adStack.add(p0)
                    cbLoad?.invoke(AdState.AD_LOAD_OK, p0)
                }

                override fun onNoAd(adError: IAdLoadingError, p1: InterstitialAd) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${adError.message}")
                    tryLoad(context)
                }

                override fun onClick(p0: InterstitialAd) {
                    log(AdState.AD_CLICK)
                    cbShow?.invoke(AdState.AD_CLICK, p0)
                }

                override fun onFailedToShow(p0: InterstitialAd) {
                    log(AdState.AD_SHOW_FAIL)
                    LoadingShowAds.dismiss()
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
                }

                override fun onDismiss(p0: InterstitialAd) {
                    log(AdState.AD_CLOSE)
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    isHaveAdsState = true
                    PreferenceHelper.getInstance()
                        .setValue("ads_inter_show_time", System.currentTimeMillis())
                    cbShow?.invoke(AdState.AD_CLOSE, p0)
                }

                override fun onVideoCompleted(p0: InterstitialAd) {

                }

                override fun onDisplay(p0: InterstitialAd) {
                    log(AdState.AD_IMPRESSION)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_FULL)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    LoadingShowAds.dismiss()
                    adShowed = true
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_IMPRESSION, p0)
                    adStack.remove(interstitialAd)
                    if (placementAd.isReload) {
                        load(context) { _, _ -> }
                    }
                }

            }
            interstitialAd.load()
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

        val nativeShowTime = PreferenceHelper.getInstance().get("ads_inter_show_time", 0L)

        if (((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log("${AdState.AD_SHOW_FAIL} - not match deltaTime ${placementAd.adDeltaTime}")
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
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
            log(AdState.AD_SHOW_FAIL)
            isTimeout = true
            adShowing = false
            LoadingShowAds.dismiss()
            if (isHaveAdsState) {
                isTimeout = false
                return@postDelayed
            }
            onShow(AdState.AD_SHOW_FAIL, null)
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
                        log(AdState.AD_SHOW_FAIL)

                        adShowing = false
                        LoadingShowAds.dismiss()
                        isHaveAdsState = true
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
                            LoadingShowAds.dismiss()
                            isHaveAdsState = true
                            onShow(AdState.AD_SHOW_FAIL, null)
                        }
                    }
                } else {
                    log(AdState.AD_SHOW_FAIL)
                    adShowing = false
                    LoadingShowAds.dismiss()
                    isHaveAdsState = true
                    onShow(AdState.AD_SHOW_FAIL, null)
                }
            }
        }
    }


    private fun startShow(activity: Activity) {
        log("startShow - ${placementAd.adType}")
        adShowing = false
        if (isTimeout) {
            log(AdState.AD_SHOW_FAIL)
            isTimeout = false
            ADSManager.instance.isFullShowing = false
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
            return
        }
        adStack.first().show(activity)
    }
}