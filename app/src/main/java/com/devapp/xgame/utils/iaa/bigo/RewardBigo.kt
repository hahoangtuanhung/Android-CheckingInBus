package com.devapp.xgame.utils.iaa.bigo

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
import com.devapp.xgame.utils.iaa.ui.LoadingShowAds
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import sg.bigo.ads.api.AdError
import sg.bigo.ads.api.AdLoadListener
import sg.bigo.ads.api.RewardAdInteractionListener
import sg.bigo.ads.api.RewardVideoAd
import sg.bigo.ads.api.RewardVideoAdLoader
import sg.bigo.ads.api.RewardVideoAdRequest

class RewardBigo(placement: AdPlacement = AdPlacement()) : BaseAd<RewardVideoAd>() {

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

    override fun load(context: Context, onLoad: AdCallBack<RewardVideoAd>) {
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

            val rewardVideoAdAdRequest = RewardVideoAdRequest.Builder()
                .withSlotId(currentId)
                .build()
            val rewardVideoAdAdLoader = RewardVideoAdLoader.Builder()
                .withAdLoadListener(object : AdLoadListener<RewardVideoAd> {
                    override fun onError(p0: AdError) {
                        log("${AdState.AD_LOAD_FAIL} -- ERROR:${p0.message}")
                        tryLoad(context)
                    }

                    override fun onAdLoaded(p0: RewardVideoAd) {
                        log(AdState.AD_LOAD_OK.toString())
                        adLoading = false
                        adStack.add(p0)
                        cbLoad?.invoke(AdState.AD_LOAD_OK, p0)
                    }
                }).build()
            rewardVideoAdAdLoader.loadAd(rewardVideoAdAdRequest)
        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

    override fun show(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<RewardVideoAd>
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

        val delayTime: Long = if (placementAd.adAwaitTime != 0) {
            placementAd.adAwaitTime.toLong() * 1000
        } else {
            8000
        }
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
            it.setAdInteractionListener(object : RewardAdInteractionListener {
                override fun onAdError(p0: AdError) {
                    log(AdState.AD_SHOW_FAIL)
                    LoadingShowAds.dismiss()
                    ADSManager.instance.isFullShowing = false
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_SHOW_FAIL, it)
                }

                override fun onAdImpression() {
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_REWARD)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    log(AdState.AD_IMPRESSION)
                    LoadingShowAds.dismiss()
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_IMPRESSION, it)
                }

                override fun onAdClicked() {
                    log(AdState.AD_CLICK)
                    cbShow?.invoke(AdState.AD_CLICK, it)
                    App.instance.canShowResume = false
                }

                override fun onAdOpened() {
                    log(AdState.AD_SHOW)
                    ADSManager.instance.isFullShowing = true
                    cbShow?.invoke(AdState.AD_SHOW, it)
                }

                override fun onAdClosed() {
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

                override fun onAdRewarded() {
                    giftIsReward = true
                }
            })
            giftIsReward = false
            it.show(activity)
        }
    }
}