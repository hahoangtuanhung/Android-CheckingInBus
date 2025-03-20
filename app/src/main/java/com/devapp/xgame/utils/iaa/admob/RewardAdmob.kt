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
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.OnPaidEventListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class RewardAdmob(placement: AdPlacement = AdPlacement()) : BaseAd<RewardedAd>() {

    private var isTimeout: Boolean = false
    private var isHaveAdsState: Boolean = false

    init {
        placementAd = placement
        try {
            adListFloor = splitListAdsId(placementAd.adUnitId).toMutableList()
//            log("reward adListFloor = ${adListFloor.count()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    enum class RewardType(val txt: String) {
        NORMAL("normal"),
        DOUBLE("double"),
    }

    override fun load(context: Context, onLoad: AdCallBack<RewardedAd>) {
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
            val adRequest = AdRequest.Builder().build()
            RewardedAd.load(context, currentId, adRequest, object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${adError.message}")
                    tryLoad(context)
                }

                override fun onAdLoaded(rewardAd: RewardedAd) {
                    log(AdState.AD_LOAD_OK.toString())
                    adLoading = false
                    adStack.add(rewardAd)
                    cbLoad?.invoke(AdState.AD_LOAD_OK, rewardAd)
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
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<RewardedAd>
    ) {
        log()
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_REWARD_CALL)
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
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

        isTimeout = false
        isHaveAdsState = false

        if (placementAd.adAwaitTime != 0) {
            val delayTime: Long = placementAd.adAwaitTime.toLong() * 1000
            val timeoutHandler by lazy { Handler(Looper.getMainLooper()) }
            timeoutHandler.removeCallbacksAndMessages(null)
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
        }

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


    var giftIsReward = false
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
        adStack.first().let {
            it.fullScreenContentCallback = object : FullScreenContentCallback() {

                override fun onAdDismissedFullScreenContent() {
                    log(AdState.AD_CLOSE)
                    cbShow?.invoke(AdState.AD_CLOSE, it)
                    ADSManager.instance.isFullShowing = false
                    isHaveAdsState = true
                    log(if (giftIsReward) AdState.AD_REWARD_OK else AdState.AD_REWARD_FAIL)
                    cbShow?.invoke(
                        if (giftIsReward) AdState.AD_REWARD_OK else AdState.AD_REWARD_FAIL,
                        null
                    )
                    adStack.remove(it)
                    if (placementAd.isReload) {
                        load(activity) { _, _ -> }
                    }
                }

                override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                    log(AdState.AD_SHOW_FAIL)
                    LoadingShowAds.dismiss()
                    ADSManager.instance.isFullShowing = false
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_SHOW_FAIL, it)
                }

                override fun onAdImpression() {
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_REWARD)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    it.onPaidEventListener = OnPaidEventListener { value ->
                        ADRevenue.instance.logAdmob(
                            AdsRevenueType.REWARD,
                            currentId,
                            value.precisionType,
                            value.currencyCode,
                            value.valueMicros
                        )
                    }
                    log(AdState.AD_IMPRESSION)
                    LoadingShowAds.dismiss()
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
            giftIsReward = false
            it.show(activity) {
                giftIsReward = true
            }
        }
    }
}