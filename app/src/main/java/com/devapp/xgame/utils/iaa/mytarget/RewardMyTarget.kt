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
import com.my.target.ads.Reward
import com.my.target.ads.RewardedAd
import com.my.target.ads.RewardedAd.RewardedAdListener
import com.my.target.common.models.IAdLoadingError


class RewardMyTarget(placement: AdPlacement = AdPlacement()) : BaseAd<RewardedAd>() {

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
            val rewardAd = RewardedAd(currentId.toInt(), context)
            rewardAd.listener = object : RewardedAdListener {

                override fun onLoad(p0: RewardedAd) {
                    log(AdState.AD_LOAD_OK)
                    adLoading = false
                    adStack.add(rewardAd)
                    cbLoad?.invoke(AdState.AD_LOAD_OK, p0)
                }

                override fun onNoAd(p0: IAdLoadingError, p1: RewardedAd) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${p0.message}")
                    tryLoad(context)
                }

                override fun onClick(p0: RewardedAd) {
                    log(AdState.AD_CLICK)
                    cbShow?.invoke(AdState.AD_CLICK, p0)
                }

                override fun onFailedToShow(p0: RewardedAd) {
                    log(AdState.AD_SHOW_FAIL)
                    LoadingShowAds.dismiss()
                    ADSManager.instance.isFullShowing = false
                    adShowed = false
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
                }

                override fun onDismiss(p0: RewardedAd) {
                    log(AdState.AD_CLOSE)
                    cbShow?.invoke(AdState.AD_CLOSE, p0)
                    ADSManager.instance.isFullShowing = false
                    isHaveAdsState = true
                    log(if (giftIsReward) AdState.AD_REWARD_OK else AdState.AD_REWARD_FAIL)
                    cbShow?.invoke(
                        if (giftIsReward) AdState.AD_REWARD_OK else AdState.AD_REWARD_FAIL,
                        null
                    )
                }

                override fun onReward(p0: Reward, p1: RewardedAd) {
                    log(AdState.AD_REWARDED)
                    cbShow?.invoke(AdState.AD_REWARDED, p1)
                    giftIsReward = true
                }

                override fun onDisplay(p0: RewardedAd) {
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_REWARD)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    log(AdState.AD_IMPRESSION)
                    LoadingShowAds.dismiss()
                    isHaveAdsState = true
                    cbShow?.invoke(AdState.AD_IMPRESSION, p0)
                    adStack.remove(p0)
                    if (placementAd.isReload) {
                        load(context) { _, _ -> }
                    }
                }
            }
            rewardAd.load()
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
        log()
        adShowing = false
        if (isTimeout) {
            log(AdState.AD_SHOW_FAIL)
            isTimeout = false
            ADSManager.instance.isFullShowing = false
            cbShow?.invoke(AdState.AD_SHOW_FAIL, null)
            return
        }
        adStack.first().let {
            giftIsReward = false
            it.show()
        }
    }
}