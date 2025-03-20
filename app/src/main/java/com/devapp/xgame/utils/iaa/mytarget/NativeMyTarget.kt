//package com.devapp.xgame.utils.iaa.mytarget
//
//import android.annotation.SuppressLint
//import android.app.Activity
//import android.content.Context
//import android.view.LayoutInflater
//import android.widget.ImageView
//import android.widget.TextView
//import com.devapp.xgame.R
//import com.devapp.xgame.common.show
//import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
//import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
//import com.devapp.xgame.utils.iaa.AdPlacement
//import com.devapp.xgame.utils.iaa.BaseAd
//import com.devapp.xgame.utils.iaa.RequestAdParams
//import com.devapp.xgame.utils.iaa.utils.AdCallBack
//import com.devapp.xgame.utils.iaa.utils.AdState
//import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
//import com.my.target.common.models.IAdLoadingError
//import com.my.target.nativeads.NativeAd
//import com.my.target.nativeads.NativeAd.NativeAdListener
//import com.my.target.nativeads.banners.NativePromoBanner
//import com.my.target.nativeads.factories.NativeViewsFactory
//import com.my.target.nativeads.views.NativeAdContainer
//import com.my.target.nativeads.views.NativeAdView
//
//
//class NativeMyTarget(placement: AdPlacement = AdPlacement()) : BaseAd<NativeAd>() {
//
//    init {
//        placementAd = placement
//    }
//
//    val adStackPromoBanner by lazy { mutableListOf<NativePromoBanner>() }
//
//    enum class NativeType(val txt: String) {
//        MEDIUM("medium"),
////        SMALL("small"),
////        BANNER("banner"),
////        CUSTOM("custom"),
////        SWIPE("swipe"),
////        COLLAPSIBLE("collapsible"),
////        FULL("full")
//    }
//
//    override fun load(context: Context, onLoad: AdCallBack<NativeAd>) {
//        log()
//        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
//            onLoad(AdState.AD_LOAD_FAIL, null)
//            return
//        }
//        if (adStack.isNotEmpty()) {
//            onLoad(AdState.AD_LOAD_OK, adStack.first())
//            return
//        }
//        if (adLoading) {
//            log("adLoading")
//            return
//        }
//        tryLoad(context, onLoad)
//    }
//
//    private fun tryLoad(context: Context, onLoad: AdCallBack<NativeAd>) {
//        log("tryLoad - ${placementAd.adUnitId}")
//        val currentId = placementAd.adUnitId
//        val nativeAd = NativeAd(currentId.toInt(), context)
//        nativeAd.listener = object : NativeAdListener {
//            override fun onLoad(p0: NativePromoBanner, p1: NativeAd) {
//                log(AdState.AD_LOAD_OK)
//                adLoading = false
//                adStack.add(p1)
//                onLoad(AdState.AD_LOAD_OK, p1)
//                adStackPromoBanner.add(p0)
//            }
//
//            override fun onNoAd(p0: IAdLoadingError, p1: NativeAd) {
//                log("${AdState.AD_LOAD_FAIL} -- ERROR:${p0.message}")
//                adLoading = false
//                onLoad(AdState.AD_LOAD_FAIL, null)
//            }
//
//            override fun onClick(p0: NativeAd) {
//                log(AdState.AD_CLICK)
//                cbShow?.invoke(AdState.AD_CLICK, null)
//            }
//
//            override fun onShow(p0: NativeAd) {
//                log(AdState.AD_IMPRESSION)
//                FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_NATIVE)
//                FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
//                PreferenceHelper.getInstance()
//                    .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
//                cbShow?.invoke(AdState.AD_IMPRESSION, p0)
//               destroyAd()
//                adStackPromoBanner.removeFirst()
//                if (placementAd.isReload) {
//                    load(context) { _, _ -> }
//                }
//            }
//
//            override fun onVideoPlay(p0: NativeAd) {
//            }
//
//            override fun onVideoPause(p0: NativeAd) {
//            }
//
//            override fun onVideoComplete(p0: NativeAd) {
//            }
//
//        }
//        nativeAd.load()
//    }
//
//    override fun show(
//        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<NativeAd>
//    ) {
//        log()
//        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_NATIVE_CALL)
//        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)
//        this.cbShow = onShow
//
//        if (adShowing) {
//            log("adShowing")
//            return
//        }
//
//        adShowing = true
//
//        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
//            log(AdState.AD_SHOW_FAIL)
//            adShowing = false
//            onShow(AdState.AD_SHOW_FAIL, null)
//            return
//        }
//
//        val nativeShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0L)
//
//        if (((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
//            log(AdState.AD_SHOW_FAIL)
//            adShowing = false
//            onShow(AdState.AD_SHOW_FAIL, null)
//            return
//        }
//
//        if (adStack.isNotEmpty()) {
//            startShow(activity, showParams, onShow)
//        } else {
//            if (placementAd.isLoadNShow) {
//                load(activity) { state, _ ->
//                    if (state == AdState.AD_LOAD_OK) {
//                        startShow(activity, showParams, onShow)
//                    } else {
//                        log(AdState.AD_SHOW_FAIL)
//                        adShowing = false
//                        onShow(AdState.AD_SHOW_FAIL, null)
//                    }
//                }
//            } else {
//                if (placementAd.isForceShow) {
//                    load(activity) { state, _ ->
//                        if (state == AdState.AD_LOAD_OK) {
//                            startShow(activity, showParams, onShow)
//                        } else {
//                            log(AdState.AD_SHOW_FAIL)
//                            adShowing = false
//                            onShow(AdState.AD_SHOW_FAIL, null)
//                        }
//                    }
//                } else {
//                    log(AdState.AD_SHOW_FAIL)
//                    adShowing = false
//                    onShow(AdState.AD_SHOW_FAIL, null)
//                }
//            }
//        }
//    }
//
//    @SuppressLint("InflateParams")
//    private fun startShow(
//        activity: Activity, showParams: RequestAdParams, onShow: AdCallBack<NativeAd>
//    ) {
//        log("startShow - ${placementAd.adType}")
//        adShowing = false
//        if (adStack.isNotEmpty()) {
//            val nativeAd = adStack.first()
//            val promoBanner = adStackPromoBanner.first()
//            val nativeAdView = getNativeView(activity, promoBanner, nativeAd)
//            showParams.performAdView?.let { performView ->
//                performView.removeAllViews()
//                performView.addView(nativeAdView)
//            }
//
//        } else {
//            log(AdState.AD_SHOW_FAIL)
//            onShow(AdState.AD_SHOW_FAIL, null)
//        }
//    }
//
//
//
//    @SuppressLint("InflateParams")
//    private fun getNativeView(
//        activity: Activity,
//        promoBanner: NativePromoBanner,
//        nativeAd: NativeAd
//    ): NativeAdView {
//        val nativeAdView = LayoutInflater.from(activity)
//            .inflate(R.layout.layout_native_my_target, null) as NativeAdView
//
//        val title = promoBanner.title
//        val description = promoBanner.description
//        val icon = promoBanner.icon
//        val ctaText = promoBanner.ctaText
//
//        val titleTextView = nativeAdView.findViewById<TextView>(R.id.headline)
//        title?.let {
//            titleTextView.show()
//            titleTextView?.text = it
//            nativeAdView.titleTextView
//        }
//
//        val descriptionView = nativeAdView.findViewById<TextView>(R.id.body)
//        description?.let {
//            descriptionView.show()
//            descriptionView?.text = description
//        }
//
//        val callToAction = nativeAdView.findViewById<TextView>(R.id.cta)
//        ctaText?.let {
//            callToAction.show()
//            callToAction?.text = ctaText
//        }
//
//        val mediaView = NativeViewsFactory.getMediaAdView(activity)
//        mediaView.setId(R.id.media_view);
//
//        val iconView = nativeAdView.findViewById<ImageView>(R.id.icon)
//        icon?.let {
//            iconView?.show()
//            iconView?.setImageBitmap(it.bitmap)
//        }
//
//        // Create container
//        val nativeAdContainer = NativeAdContainer(activity)
//
//        // Register the view
//        nativeAd.registerView(nativeAdView)
//
//
//        return nativeAdView
//    }
//
//
//}
//
//
