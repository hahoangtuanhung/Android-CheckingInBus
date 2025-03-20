package com.devapp.xgame.utils.iaa.bigo

import android.app.Activity
import android.content.Context
import android.widget.FrameLayout
import com.devapp.xgame.di.App
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import org.json.JSONObject
import sg.bigo.ads.ad.banner.BigoAdView
import sg.bigo.ads.api.AdError
import sg.bigo.ads.api.AdInteractionListener
import sg.bigo.ads.api.AdLoadListener
import sg.bigo.ads.api.AdSize
import sg.bigo.ads.api.BannerAdRequest


class BannerBigo(placement: AdPlacement = AdPlacement()) : BaseAd<BigoAdView>() {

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
        LEADERBOARD("leaderboard"),
        ADAPTIVE("adaptive"),
        COLLAPSIBLE("collapsible"),
    }

    override fun load(context: Context, onLoad: AdCallBack<BigoAdView>) {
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

            val extJSON = JSONObject()
            extJSON.putOpt("mediationName", "admob") // max, admob, level play
            extJSON.putOpt("mediationVersion", "23.4.0>") // 12.1.0
            extJSON.putOpt("adapterVersion", "5.1.0.0") // 12.1.0.0
            val extString = extJSON.toString()

            val bigoAdView = BigoAdView(context)
            val bannerAdRequest = BannerAdRequest.Builder()
                .withSlotId(currentId)
                .withAdSizes(getAdSize(context))
                .build()
            val adLoadListener: AdLoadListener<BigoAdView> = object : AdLoadListener<BigoAdView> {
                override fun onError(error: AdError) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${error.message}")
                    tryLoad(context)
                }

                override fun onAdLoaded(ad: BigoAdView) {
                    log(AdState.AD_LOAD_OK)
                    adLoading = false
                    adStack.add(ad)
                    cbLoad?.invoke(AdState.AD_LOAD_OK, ad)
                }
            }

            bigoAdView.setAdLoadListener(adLoadListener)
            bigoAdView.loadAd(bannerAdRequest, extString)

        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

    override fun show(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<BigoAdView>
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

        val bannerShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0L)

        if (((System.currentTimeMillis() - bannerShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log("${AdState.AD_SHOW_FAIL} - not match deltaTime")
            adShowing = false
            onShow(AdState.AD_SHOW_FAIL, null)
            return
        }

        if (adStack.isNotEmpty()) {
            startShow(activity, showParams, onShow)
        } else {
            if (placementAd.isLoadNShow) {
                load(activity) { state, _ ->
                    if (state == AdState.AD_LOAD_OK) {
                        startShow(activity, showParams, onShow)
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
                            startShow(activity, showParams, onShow)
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
        context: Context,
        showParams: RequestAdParams, onShow: AdCallBack<BigoAdView>
    ) {
        log("startShow - ${placementAd.adType}")
        adShowing = false
        PreferenceHelper.getInstance()
            .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
        if (adStack.isNotEmpty()) {
            val adView = adStack.first()
            adView.setAdInteractionListener(object : AdInteractionListener {
                override fun onAdError(error: AdError) {
                    log("${AdState.AD_SHOW_FAIL}")
                    adShowed = false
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
                    cbShow?.invoke(AdState.AD_IMPRESSION, null)
                    adStack.remove(adView)
                    if (placementAd.isReload) {
                        load(context) { _, _ -> }
                    }
                }

                override fun onAdClicked() {
                    log(AdState.AD_CLICK)
                    App.instance.canShowResume = false
                }

                override fun onAdOpened() {
                    log(AdState.AD_OPENED)
                }

                override fun onAdClosed() {
                    log(AdState.AD_CLOSE)
                    adShowing = false
                    cbShow?.invoke(AdState.AD_CLOSE, null)
                }
            })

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
                return AdSize.BANNER
            }

            BannerType.LARGE.txt -> {
                return AdSize.LARGE_BANNER
            }

            BannerType.MEDIUM.txt -> {
                return AdSize.MEDIUM_RECTANGLE
            }

            BannerType.LEADERBOARD.txt -> {
                return AdSize.LEADERBOARD
            }

            BannerType.ADAPTIVE.txt, BannerType.COLLAPSIBLE.txt -> {
                val act = context as? Activity
                act?.let {
                    return AdSize.getAdaptiveAdSize(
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