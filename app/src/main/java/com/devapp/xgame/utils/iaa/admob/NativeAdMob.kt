package com.devapp.xgame.utils.iaa.admob

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.devapp.xgame.R
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.di.App
import com.devapp.xgame.supports.setViewSize
import com.devapp.xgame.utils.firebase.FirebaseAnalyticEvent
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.RequestAdParams
import com.devapp.xgame.utils.iaa.ui.NativeFullDialogFragment
import com.devapp.xgame.utils.iaa.utils.ADRevenue
import com.devapp.xgame.utils.iaa.utils.AdCallBack
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.AdsRevenueType
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.devapp.xgame.utils.iaa.utils.and
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeAdView
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur


class NativeAdMob(placement: AdPlacement = AdPlacement()) : BaseAd<NativeAd>() {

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
        MEDIUM("medium"),
        SMALL("small"),
        BANNER("banner"),
        CUSTOM("custom"),
        SWIPE("swipe"),
        COLLAPSIBLE("collapsible"),
        FULLSCREEN("fullscreen"),
        FULL("full"),
        BORDERLESS("borderless"),
        FULL_SPLASH("full_splash")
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
        log()
        if (adIdxFloor < adListFloor.count()) {
            currentId = adListFloor[adIdxFloor]
            adIdxFloor += 1
            log("tryLoad - $currentId")
            adLoading = true
            var loadedAd: NativeAd? = null
            val adLoader = AdLoader.Builder(context, currentId).forNativeAd { ad: NativeAd ->
                log(AdState.AD_LOAD_OK)
                adLoading = false
                adStack.add(ad)
                loadedAd = ad
                cbLoad?.invoke(AdState.AD_LOAD_OK, ad)
                loadedAd?.setOnPaidEventListener { adValue ->
                    ADRevenue.instance.logAdmob(
                        AdsRevenueType.NATIVE,
                        currentId,
                        adValue.precisionType,
                        adValue.currencyCode,
                        adValue.valueMicros
                    )
                }
            }.withAdListener(object : AdListener() {
                override fun onAdImpression() {
                    log(AdState.AD_IMPRESSION)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_NATIVE)
                    FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL)
//                    (cbShow and { state, adView ->
//                        if (state == AdState.AD_IMPRESSION) {
//                            adView?.setOnPaidEventListener { adValue ->
//                                ADRevenue.instance.logAdmob(
//                                    AdsRevenueType.NATIVE,
//                                    currentId,
//                                    adValue.precisionType,
//                                    adValue.currencyCode,
//                                    adValue.valueMicros
//                                )
//                            }
//                        }
//                    }).invoke(AdState.AD_IMPRESSION, loadedAd)

                    cbShow?.invoke(AdState.AD_IMPRESSION, null)
                    if (placementAd.adMaxNumber == 0) {
                        destroyAd()
                    }
                    if (placementAd.isReload) {
                        load(context) { _, _ -> }
                    }
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    log("${AdState.AD_LOAD_FAIL} -- ERROR:${adError.message}")
                    tryLoad(context)
                }

                override fun onAdClicked() {
                    log(AdState.AD_CLICK)
                    ntFullFrm?.isClicked = true
                    App.instance.canShowResume = false
                    cbShow?.invoke(AdState.AD_CLICK, null)
                }

                override fun onAdClosed() {
                    log(AdState.AD_CLOSE)
                    cbShow?.invoke(AdState.AD_CLICK, null)
                    adShowing = false
                }
            }).withNativeAdOptions(initNativeAdOptions()).build()

            if (placementAd.adMaxNumber != 0) {
                adLoader.loadAds(AdRequest.Builder().build(), placementAd.adMaxNumber)
            } else {
                adLoader.loadAd(AdRequest.Builder().build())
            }
        } else {
            log("${AdState.AD_LOAD_FAIL} - end of listFloor - ${adListFloor.count()}")
            adLoading = false
            cbLoad?.invoke(AdState.AD_LOAD_FAIL, null)
            return
        }
    }

    private fun initNativeAdOptions(): NativeAdOptions {
        val adOptionsB = NativeAdOptions.Builder()
            .setVideoOptions(VideoOptions.Builder().setStartMuted(true).build())
        // Methods in the NativeAdOptions.Builder class can be
        // used here to specify individual options settings.
        if (placementAd.adType == NativeType.FULL.txt || placementAd.adType == NativeType.FULL_SPLASH.txt ||placementAd.adType == NativeType.FULLSCREEN.txt || placementAd.adType == NativeType.SWIPE.txt) {
            adOptionsB.setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_PORTRAIT)
        }
        else {
            adOptionsB.setMediaAspectRatio(NativeAdOptions.NATIVE_MEDIA_ASPECT_RATIO_LANDSCAPE)
        }

        return adOptionsB.build()
    }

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

        if (((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log("${AdState.AD_SHOW_FAIL} - not match delta time")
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
        log("startShow type ${placementAd.adType}")
        adShowing = false
        if (adStack.isNotEmpty()) {
            val nativeAd = adStack.first()
            if (placementAd.adType == NativeType.FULL.txt || placementAd.adType == NativeType.FULL_SPLASH.txt) {
                startShowNativeFull(activity)
            } else {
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
            ADSManager.instance.isFullShowing = true
            val nativeAd = adStack.first()
            ntFullFrm = NativeFullDialogFragment.newInstance(nativeAd, placementAd.adType == NativeType.FULL_SPLASH.txt) {
                cbShow?.invoke(AdState.AD_CLOSE, nativeAd)
                ADSManager.instance.isFullShowing = false
            }
            ntFullFrm?.show(supportFragmentManager)
        }
    }

    fun showNativeCustom(activity: Activity, onShow: (NativeAdView?) -> Unit) {
        log()
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_NATIVE_CALL)
        FirebaseAnalyticManager.instance.logEvent(FirebaseAnalyticEvent.SHOW_ADS_TOTAL_CALL)

        if (placementAd.adUnitId.isEmpty() || placementAd.adClose) {
            log(AdState.AD_SHOW_FAIL)
            onShow(null)
            return
        }

        val nativeShowTime = PreferenceHelper.getInstance().get("${placementAd.id}_show_time", 0L)

        if (((System.currentTimeMillis() - nativeShowTime) / 1000L < placementAd.adDeltaTime.toLong()) && placementAd.adDeltaTime != 0) {
            log(AdState.AD_SHOW_FAIL)
            adShowing = false
            onShow(null)
            return
        }

        if (adStack.isNotEmpty()) {
            val nativeAdView = getNativeView(activity)
            log("start show $nativeAdView")
            onShow.invoke(nativeAdView)
            if (placementAd.adMaxNumber != 0) {
                destroyAd()
            }
            PreferenceHelper.getInstance()
                .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
        } else {
            if (placementAd.isLoadNShow) {
                load(activity) { state, _ ->
                    if (state == AdState.AD_LOAD_OK) {
                        val nativeAdView = getNativeView(activity)
                        onShow(nativeAdView)
                        if (placementAd.adMaxNumber != 0) {
                            destroyAd()
                        }
                        PreferenceHelper.getInstance()
                            .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
                    } else {
                        log(AdState.AD_SHOW_FAIL)
                        adShowing = false
                        onShow(null)
                    }
                }
            } else {
                if (placementAd.isForceShow) {
                    log("force show load call")
                    load(activity) { state, _ ->
                        log("force show load ok")
                        if (state == AdState.AD_LOAD_OK) {
                            log("force show start show")
                            val nativeAdView = getNativeView(activity)
                            onShow(nativeAdView)
                            if (placementAd.adMaxNumber != 0) {
                                destroyAd()
                            }
                            PreferenceHelper.getInstance()
                                .setValue("${placementAd.id}_show_time", System.currentTimeMillis())
                        } else {
                            log("force show show fail")
                            log(AdState.AD_SHOW_FAIL)
                            onShow(null)
                        }
                    }
                } else {
                    log("show fail")
                    log(AdState.AD_SHOW_FAIL)
                    onShow(null)
                }
            }
        }
    }

    private fun getNativeView(activity: Activity): NativeAdView {
        val nativeAd = adStack.first()
        val nativeAdView: NativeAdView?
        when (placementAd.adType) {
            NativeType.MEDIUM.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, 350.dp
                )
            }

            NativeType.BORDERLESS.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_borderless)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, 350.dp
                )
            }

            NativeType.SMALL.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_small)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                )
            }

            NativeType.CUSTOM.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_custom)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                )
            }

            NativeType.BANNER.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_banner)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT
                )
            }

            NativeType.COLLAPSIBLE.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_collapse)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, (getScreenHeight(activity) * 0.4).toInt().dp
                )
            }

            NativeType.SWIPE.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_swipe)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                )
            }

            NativeType.FULLSCREEN.txt -> {
                nativeAdView = populateNativeAdView(activity,nativeAd, R.layout.layout_native_fullscreen)
                nativeAdView.layoutParams = FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                )
            }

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
    private fun populateNativeAdView(activity: Activity, nativeAd: NativeAd, layout: Int = R.layout.layout_native): NativeAdView {
        val nativeAdView = (LayoutInflater.from(activity).inflate(layout, null) as? NativeAdView)
            ?: (LayoutInflater.from(activity).inflate(R.layout.layout_native, null) as NativeAdView)
        val headline = nativeAd.headline
        val body = nativeAd.body
        val callToAction = nativeAd.callToAction
        val icon = nativeAd.icon
        val media = nativeAd.mediaContent


        val headlineView = nativeAdView.findViewById<TextView>(R.id.headline)
        headline?.let {
            headlineView?.isSelected = true
            headlineView?.show()
            headlineView?.text = it
            nativeAdView.headlineView = headlineView
        }

        val bodyView = nativeAdView.findViewById<TextView>(R.id.body)
        body?.let {
            bodyView?.show()
            bodyView?.text = it
            nativeAdView.bodyView = bodyView
        }

        val callToActionView = nativeAdView.findViewById<TextView>(R.id.cta)
        callToAction?.let {
            callToActionView?.show()
            callToActionView?.text = it
            nativeAdView.callToActionView = callToActionView
        }

        val iconView = nativeAdView.findViewById<ImageView>(R.id.icon)
        icon?.let {
            iconView?.show()
            iconView?.setImageDrawable(it.drawable)
            nativeAdView.iconView = iconView
        }

        val mediaView = nativeAdView.findViewById<MediaView>(R.id.media_view)
        media?.let {
            mediaView?.show()
            nativeAdView.mediaView = mediaView
        }

        val buttonCollapse = nativeAdView.findViewById<Button>(R.id.btn_collapse)
        buttonCollapse?.let {
            val size = PreferenceHelper.getInstance().get(Constants.NT_COLLAPSE_BTN_SIZE, 18f).toInt()
            it.setViewSize(size, size)
            it.setSingleClick {
                cbShow?.invoke(AdState.AD_CLOSE, null)
                nativeAdView.visibility = View.GONE
            }
        }

        try {
            if (PreferenceHelper.getInstance().get(Constants.ADS.IS_CONFIG_UI_NATIVE, false)){
                val backgroundView = nativeAdView.findViewById<CardView>(R.id.backgroundView)
                val backgroundColorView = nativeAdView.findViewById<FrameLayout>(R.id.backgroundColorView)
                backgroundView?.let { background->
                    background.background = ContextCompat.getDrawable(activity, R.drawable.bg_native_ads)
                    val lp = FrameLayout.LayoutParams(background.layoutParams.width,  background.layoutParams.height)
                    lp.setMargins(12, 12, 12, 12)
                    background.layoutParams = lp
                }
                callToActionView?.background = ContextCompat.getDrawable(activity, R.drawable.bg_call_to_action_ad_default)
                backgroundColorView?.setBackgroundColor(Color.parseColor(PreferenceHelper.getInstance().get(Constants.ADS.NATIVE_BACKGROUND_COLOR,"#00000000")))
            }
        }
        catch (e: Exception){
            Log.e("NativeAdmob", "Error: $e")
        }

        try {
            nativeAd.mediaContent?.videoController?.mute(true)
            val blurImageView = nativeAdView.findViewById<ImageView>(R.id.imageBlur)
            val blurView = nativeAdView.findViewById<BlurView>(R.id.blurView)
            if (nativeAd.images.isNotEmpty()){
                val image = nativeAd.images.first()
                image.drawable?.let {
                    val bitmap = scaleDrawableToScreen(activity, it)
                    bitmap.width
                    blurImageView?.setImageBitmap(bitmap)
                    blurImageView?.scaleType = ImageView.ScaleType.FIT_XY
                }

                blurView?.setupWith(nativeAdView, RenderScriptBlur(activity))
                    ?.setBlurRadius(25f)
            }
        }
        catch (e: Exception){
            Log.e("NativeAdmob", "Error: $e")
        }

        // Assign the NativeAd object to the NativeAdView.
        nativeAdView.setNativeAd(nativeAd)
        return nativeAdView
    }

    private fun scaleDrawableToScreen(activity: Activity, drawable: Drawable): Bitmap {
        val targetWidth = getScreenWidth(activity)
        val targetHeight = getScreenHeight(activity)
        val bitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)

        val canvas = Canvas(bitmap)

        drawable.setBounds(0, 0, targetWidth, targetHeight)

        // Vẽ drawable lên canvas
        drawable.draw(canvas)
        return bitmap
    }

}


