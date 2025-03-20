package com.devapp.xgame.utils.iaa.bigo

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.devapp.xgame.R
import com.devapp.xgame.common.show
import com.devapp.xgame.di.App
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.ui.NativeFullDialogFragment
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import sg.bigo.ads.api.AdError
import sg.bigo.ads.api.AdInteractionListener
import sg.bigo.ads.api.AdLoadListener
import sg.bigo.ads.api.AdOptionsView
import sg.bigo.ads.api.AdTag
import sg.bigo.ads.api.MediaView
import sg.bigo.ads.api.NativeAd
import sg.bigo.ads.api.NativeAdLoader
import sg.bigo.ads.api.NativeAdRequest
import sg.bigo.ads.api.NativeAdView


class NativeBigo(placement: AdPlacement = AdPlacement()) : BaseAd<NativeAd>() {

    init {
        placementAd = placement
        try {
            adListFloor = splitListAdsId(placementAd.adUnitId).toMutableList()
//            log("native adListFloor = ${adListFloor.count()}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    enum class NativeType(val txt: String) {
        MEDIUM("medium"), SMALL("small"), BANNER("banner"), CUSTOM("custom"), SWIPE("swipe"), COLLAPSIBLE(
            "collapsible"
        ),
        FULLSCREEN("fullscreen"), FULL("full")
    }

    override fun load(context: Context, onLoad: AdCallBack<NativeAd>) {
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
            val nativeAdRequest = NativeAdRequest.Builder().withSlotId(currentId).build()
            val nativeAdLoader =
                NativeAdLoader.Builder().withAdLoadListener(object : AdLoadListener<NativeAd> {
                    override fun onError(error: AdError) {
                        log("${AdState.AD_LOAD_FAIL} -- ERROR:${error.message}")
                        tryLoad(context)
                    }

                    override fun onAdLoaded(ad: NativeAd) {
                        log(AdState.AD_LOAD_OK)
                        adLoading = false
                        adStack.add(ad)
                        cbLoad?.invoke(AdState.AD_LOAD_OK, ad)
                    }
                }).build()
            nativeAdLoader.loadAd(nativeAdRequest);
        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

//    private fun initNativeAdOptions(): NativeAdOptions {
//        val adOptionsB = NativeAdOptions.Builder()
//            .setVideoOptions(VideoOptions.Builder().setStartMuted(true).build())
//        // Methods in the NativeAdOptions.Builder class can be
//        // used here to specify individual options settings.
//        if (placementAd.adType == NativeType.FULL.txt || placementAd.adType == NativeType.FULLSCREEN.txt || placementAd.adType == NativeType.SWIPE.txt) {
//            adOptionsB.setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_PORTRAIT)
//        }
////        else {
////            adOptionsB.setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE)
////        }
//
//        return adOptionsB.build()
//    }

    override fun show(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<NativeAd>
    ) {
        log()
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_NATIVE_CALL)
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

        val nativeShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0L)
        log("nativeShowTime $nativeShowTime")
        log("placementAd.adDeltaTime ${placementAd.adDeltaTime}")

        if (((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log(AdState.AD_SHOW_FAIL)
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

    @SuppressLint("InflateParams")
    private fun startShow(
        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<NativeAd>
    ) {
        PreferenceHelper.getInstance()
            .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
        log("startShow type ${placementAd.adType}}")
        adShowing = false
        if (adStack.isNotEmpty()) {
            val nativeAd = adStack.first()
            if (placementAd.adType == NativeType.FULL.txt) {
                startShowNativeFull(activity)
            } else {
                nativeAd.setAdInteractionListener(object : AdInteractionListener {
                    override fun onAdError(error: AdError) {
                        log("${AdState.AD_SHOW_FAIL}")
                        adShowed = false
                    }

                    override fun onAdImpression() {
                        log(AdState.AD_IMPRESSION)
                        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_BANNER)
                        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
                        PreferenceHelper.getInstance().setValue(
                                "${placementAd.id}}_show_time", System.currentTimeMillis()
                            )
                        cbShow?.invoke(AdState.AD_IMPRESSION, null)
                        adStack.remove(nativeAd)
                        if (placementAd.isReload) {
                            load(activity) { _, _ -> }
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

                val nativeAdView = getNativeView(activity)
                showParams.performAdView?.let { performView ->
                    performView.removeAllViews()
                    performView.addView(nativeAdView)
                }
                onShow(AdState.AD_SHOW, nativeAd)
            }
        } else {
            log(AdState.AD_SHOW_FAIL)
            onShow(AdState.AD_SHOW_FAIL, null)
        }
    }

    var ntFullFrm: NativeFullDialogFragment? = null
    private fun startShowNativeFull(
        activity: Activity
    ) {
        (activity as? AppCompatActivity)?.apply {
            val nativeAd = adStack.first()
            ntFullFrm = NativeFullDialogFragment.newInstance(nativeAd) {
                cbShow?.invoke(AdState.AD_CLOSE, nativeAd)
                ADSManager.instance.isFullShowing = false
            }
            ntFullFrm?.show(supportFragmentManager)
        }
    }

//    fun showNativeCustom(activity: Activity, onShow: (NativeAdView?) -> Unit) {
//        log()
//        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_NATIVE_CALL)
//        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
//
//        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
//            log(AdState.AD_SHOW_FAIL)
//            onShow(null)
//            return
//        }
//
//        val nativeShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0L)
//
//        if (((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
//            log(AdState.AD_SHOW_FAIL)
//            adShowing = false
//            onShow(null)
//            return
//        }
//
//        if (adStack.isNotEmpty()) {
//            val nativeAdView = getNativeView(activity)
//            log("start show $nativeAdView")
//            onShow.invoke(nativeAdView)
//            if (placementAd.adMaxNumber != 0) {
//                destroyAd()
//            }
//            PreferenceHelper.getInstance()
//                .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
//        } else {
//            if (placementAd.isLoadNShow) {
//                load(activity) { state, _ ->
//                    if (state == AdState.AD_LOAD_OK) {
//                        val nativeAdView = getNativeView(activity)
//                        onShow(nativeAdView)
//                        if (placementAd.adMaxNumber != 0) {
//                            destroyAd()
//                        }
//                        PreferenceHelper.getInstance()
//                            .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
//                    } else {
//                        log(AdState.AD_SHOW_FAIL)
//                        adShowing = false
//                        onShow(null)
//                    }
//                }
//            } else {
//                if (placementAd.isForceShow) {
//                    log("force show load call")
//                    load(activity) { state, _ ->
//                        log("force show load ok")
//                        if (state == AdState.AD_LOAD_OK) {
//                            log("force show start show")
//                            val nativeAdView = getNativeView(activity)
//                            onShow(nativeAdView)
//                            if (placementAd.adMaxNumber != 0) {
//                                destroyAd()
//                            }
//                            PreferenceHelper.getInstance()
//                                .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
//                        } else {
//                            log("force show show fail")
//                            log(AdState.AD_SHOW_FAIL)
//                            onShow(null)
//                        }
//                    }
//                } else {
//                    log("show fail")
//                    log(AdState.AD_SHOW_FAIL)
//                    onShow(null)
//                }
//            }
//        }
//    }

    private fun getNativeView(activity: Activity): View {
        val nativeAd = adStack.first()
        val nativeAdView: View?
        when (placementAd.adType) {
            NativeType.MEDIUM.txt -> {
                nativeAdView = populateNativeAdView(activity, nativeAd, R.layout.layout_native)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, 350.dp
                )
            }

//            NativeType.SMALL.txt -> {
//                nativeAdView =
//                    populateNativeAdView(activity, nativeAd, R.layout.layout_native_small)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
//                )
//            }
//
//            NativeType.CUSTOM.txt -> {
//                nativeAdView =
//                    populateNativeAdView(activity, nativeAd, R.layout.layout_native_custom)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
//                )
//            }
//
//            NativeType.BANNER.txt -> {
//                nativeAdView =
//                    populateNativeAdView(activity, nativeAd, R.layout.layout_native_banner)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
//                )
//            }
//
//            NativeType.COLLAPSIBLE.txt -> {
//                nativeAdView =
//                    populateNativeAdView(activity, nativeAd, R.layout.layout_native_collapse)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT,
//                    (getScreenHeight(activity) * 0.4).toInt().dp
//                )
//                log("getScreenHeight(activity) ${getScreenHeight(activity)}")
//            }
//
//            NativeType.SWIPE.txt -> {
//                nativeAdView =
//                    populateNativeAdView(activity, nativeAd, R.layout.layout_native_swipe)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
//                )
//            }
//
//            NativeType.FULL.txt -> {
//                nativeAdView = populateNativeAdView(activity, nativeAd, R.layout.layout_native_full)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
//                )
//            }
//
//            NativeType.FULLSCREEN.txt -> {
//                nativeAdView =
//                    populateNativeAdView(activity, nativeAd, R.layout.layout_native_fullscreen)
//                nativeAdView.layoutParams = FrameLayout.LayoutParams(
//                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
//                )
//            }

            else -> {
                nativeAdView = populateNativeAdView(activity, nativeAd)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, 350.dp
                )
            }
        }
        return nativeAdView
    }


    @SuppressLint("InflateParams")
    private fun populateNativeAdView(
        activity: Activity, nativeAd: NativeAd, layout: Int = R.layout.layout_native
    ): View {
        val nativeAdView = (LayoutInflater.from(activity).inflate(layout, null) as? NativeAdView)
            ?: (LayoutInflater.from(activity)
                .inflate(R.layout.layout_native_bigo, null) as NativeAdView)

        val title = nativeAd.title
        val description = nativeAd.description
        val callToAction = nativeAd.callToAction
        val warning = nativeAd.warning
        val advertiser = nativeAd.advertiser
//        val icon = nativeAd.icon
//        val media = nativeAd.mediaContent


        val titleView = nativeAdView.findViewById<TextView>(R.id.native_title)
        title?.let {
            titleView?.show()
            titleView?.tag = AdTag.TITLE
            titleView?.text = it
        }

        val descriptionView = nativeAdView.findViewById<TextView>(R.id.native_description)
        description?.let {
            descriptionView?.show()
            descriptionView?.tag = AdTag.DESCRIPTION
            descriptionView?.text = it
        }

        val callToActionView = nativeAdView.findViewById<TextView>(R.id.native_cta)
        callToAction?.let {
            callToActionView?.show()
            callToActionView.tag = AdTag.CALL_TO_ACTION;
            callToActionView?.text = it
        }

        val iconView = nativeAdView.findViewById<ImageView>(R.id.native_icon_view)

        val mediaView = nativeAdView.findViewById<MediaView>(R.id.native_media_view)

        val optionsView = nativeAdView.findViewById<AdOptionsView>(R.id.native_option_view)

//        val buttonCollapse = nativeAdView.findViewById<Button>(R.id.btn_collapse)
//        buttonCollapse?.let {
//            val size =
//                PreferenceHelper.getInstance().get(Constants.NT_COLLAPSE_BTN_SIZE, 18f).toInt()
//            it.setViewSize(size, size)
//            it.setSingleClick {
//                cbShow?.invoke(AdState.AD_CLOSE, null)
//                nativeAdView.visibility = View.GONE
//            }
//        }
//

        val warningView = nativeAdView.findViewById<TextView>(R.id.native_warning)
        warning?.let {
            warningView?.show()
            warningView.tag = AdTag.WARNING;
            warningView?.text = it
        }

        val advertiserView = nativeAdView.findViewById<TextView>(R.id.native_advertiser)
        advertiser?.let {
            advertiserView?.show()
            advertiserView?.text = it
        }

        val clickableViews = arrayOf<View>(titleView, descriptionView, callToActionView)

        // Register all views.
        nativeAd.registerViewForInteraction(
            nativeAdView, mediaView, iconView, optionsView, listOf(*clickableViews)
        )

        return nativeAdView
    }

}