package com.devapp.xgame.utils.iaa.mytarget

import android.app.Activity
import android.content.Context
import android.widget.FrameLayout
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.my.target.ads.MyTargetView
import com.my.target.ads.MyTargetView.AdSize
import com.my.target.ads.MyTargetView.MyTargetViewListener
import com.my.target.common.models.IAdLoadingError

class BannerMyTarget(placement: AdPlacement = AdPlacement()) : BaseAd<MyTargetView>() {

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
        ADAPTIVE("adaptive")
    }

    override fun load(context: Context, onLoad: AdCallBack<MyTargetView>) {
        log()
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
            val adView = MyTargetView(context)
            adView.setAdSize(getAdSize(context))
            adView.setSlotId(currentId.toInt())
            adView.listener = object : MyTargetViewListener {
                override fun onLoad(p0: MyTargetView) {
                    log(AdState.AD_LOAD_OK)
                    adLoading = false
                    adStack.add(p0)
                    cbLoad?.invoke(AdState.AD_LOAD_OK, p0)
                }

                override fun onNoAd(p0: IAdLoadingError, p1: MyTargetView) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${p0.message}")
                    tryLoad(context)
                }

                override fun onShow(p0: MyTargetView) {
                    log(AdState.AD_IMPRESSION)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_BANNER)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                    PreferenceHelper.getInstance()
                        .setValue(
                            "${placementAd.id}}_show_time",
                            System.currentTimeMillis().toInt()
                        )
                    cbShow?.invoke(AdState.AD_IMPRESSION, null)
                    adStack.remove(adView)
                    if (placementAd.isReload) {
                        load(context) { _, _ -> }
                    }
                }

                override fun onClick(p0: MyTargetView) {
                    log(AdState.AD_CLICK)
                    cbShow?.invoke(AdState.AD_CLICK, null)
                }
            }
            adView.load()
        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

    override fun show(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<MyTargetView>
    ) {
        log()
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_BANNER_CALL)
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
        this.cbShow = onShow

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

        val bannerShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0)

        if (((System.currentTimeMillis() - bannerShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log(AdState.AD_SHOW_FAIL)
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
        showParams: RequestAdParams, onShow: AdCallBack<MyTargetView>
    ) {
        log("startShow - ${placementAd.adType}")
        adShowing = false
        PreferenceHelper.getInstance()
            .setValue(
                "${placementAd.id}}_show_time",
                System.currentTimeMillis().toInt()
            )
        if (adStack.isNotEmpty()) {
            val adView = adStack.first()
            if (adView.parent != null) {
                destroyAd()
                log("startShow fail has parent")
                onShow(AdState.AD_SHOW_FAIL, null)
                return
            }
            showParams.performAdView?.let { performView ->
                adView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
                )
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
                return AdSize.ADSIZE_320x50
            }

            BannerType.LARGE.txt -> {
                return AdSize.ADSIZE_728x90
            }

            BannerType.MEDIUM.txt -> {
                return AdSize.ADSIZE_300x250
            }

            BannerType.ADAPTIVE.txt -> {
                val act = context as? Activity
                act?.let {
                    return AdSize.getAdSizeForCurrentOrientation(getScreenWidth(it), it)
                }
                return AdSize.ADSIZE_320x50
            }

            else -> {
                return AdSize.ADSIZE_320x50
            }
        }
    }

}