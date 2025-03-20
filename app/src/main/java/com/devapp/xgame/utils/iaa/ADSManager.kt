package com.devapp.xgame.utils.iaa

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Build
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.widget.FrameLayout
import com.devapp.xgame.common.Constants
import com.devapp.xgame.di.App
import com.devapp.xgame.helper.Logs
import com.devapp.xgame.utils.iaa.BuildType.DEBUG
import com.devapp.xgame.utils.iaa.BuildType.RELEASE
import com.devapp.xgame.utils.iaa.admob.InterstitialAdMob
import com.devapp.xgame.utils.iaa.admob.NativeAdMob
import com.devapp.xgame.utils.iaa.admob.RewardAdmob
import com.devapp.xgame.utils.iaa.utils.ADRevenue
import com.devapp.xgame.utils.iaa.utils.ADSIds
import com.devapp.xgame.utils.iaa.utils.ADSUtils
import com.devapp.xgame.utils.iaa.utils.AdDispatcher
import com.devapp.xgame.utils.iaa.utils.AdFormat
import com.devapp.xgame.utils.iaa.utils.AdNetwork
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Logging.log
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.nativead.NativeAdView
import com.my.target.common.MyTargetConfig
import com.my.target.common.MyTargetManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import org.json.JSONArray
import org.json.JSONObject
import sg.bigo.ads.BigoAdSdk
import sg.bigo.ads.api.AdConfig
import kotlin.coroutines.resume


private const val DEV_KEY_APPSFLYER = "77WUriwKKa8x5MbZHfxHi7"
var buildType: Int = RELEASE
infix fun Int.has(that: Int): Boolean = this and that == that

object BuildType {
    const val DEBUG = 1 shl 0
    const val RELEASE = 1 shl 1
}

class ADSManager {
    private val TAG = "ADSManager"
    var isFullShowing: Boolean = false
    var isNativeFullShowing: Boolean = false
    var isSkipFullDeltaTime: Boolean = false
    private var removeAds = false
    private var stepShows = listOf<Int>()


    companion object {
        val instance by lazy { ADSManager() }
    }

    fun removeAds() {
        if (buildType has DEBUG) {
            removeAds = true
        }
    }

    private val openPlacementAds by lazy { HashMap<String, BaseAd<*>>() }
    private val interPlacementAds by lazy { HashMap<String, BaseAd<*>>() }
    private val bannerPlacementAds by lazy { HashMap<String, BaseAd<*>>() }
    private val nativePlacementAds by lazy { HashMap<String, BaseAd<*>>() }
    private val rewardPlacementAds by lazy { HashMap<String, BaseAd<*>>() }


    fun initialize(application: Application, isDebug: Boolean) {
        if (isDebug) buildType = buildType or DEBUG
        stepShows = ADSUtils.splitList(
            PreferenceHelper.getInstance().get(Constants.ADS.ADS_STEP_SHOW, "15")
        )
        CoroutineScope(Dispatchers.Main).launch {
            for (step in stepShows) {
                initializeAdSDK(application, step)
            }
        }
        ADRevenue.instance.initialize(application, DEV_KEY_APPSFLYER)
    }

    private fun initializeAdSDK(application: Application, network: Int) {
        try {
            when (network) {
                AdNetwork.ADMOB -> {
                    CoroutineScope(Dispatchers.IO).launch {
                        MobileAds.initialize(application) {
                            log("MobileAds init success")
                        }
                    }
                }

                AdNetwork.MYTARGET -> {
                    CoroutineScope(Dispatchers.IO).launch {
                        MyTargetManager.initSdk(application)
                        log("MyTargetManager init success")
                    }
                }

                AdNetwork.BIGO -> {
                    CoroutineScope(Dispatchers.IO).launch {
                        val appId = PreferenceHelper.getInstance()
                            .get(Constants.ADS.BIGO_APP_ID, ADSIds.BIGO.BIGO_APP_ID)
                        val config = AdConfig.Builder().setDebug(buildType has DEBUG)
                            .setAppId(appId).build()
                        BigoAdSdk.initialize(application, config) {
                            log("BigoAdSdk init success")
                        }
                    }
                }
            }
//            turnOnDeviceTest((buildType has DEBUG), network)
        } catch (e: Exception) {
            Log.e(TAG, "Error: $e")
        }
    }

//    fun initADS(activity: Activity) {
//        Logs.b("ZZZ initADS $isInitAds")
//        if (isInitAds) {
//            return
//        }
//        isInitAds = true
//        //load native language 1
//        Logs.b("ZZZ 1")
//        loadSpaceAdsCircle(
//            activity,
//            Placement.ADS_SPACE_LANGUAGE.txt
//        ) {
//            PreferenceHelper.getInstance().setValue(Constants.NT_LANGUAGE_LOADED, true)
//            //load native language 2
//            Logs.b("ZZZ 2")
//            loadSpaceAdsCircle(
//                activity,
//                Placement.ADS_SPACE_LANGUAGE_2.txt
//            ) {
//                //skip intro
//                if (PreferenceHelper.getInstance()
//                        .get(Constants.TIME_OPEN, 0) > 1 && PreferenceHelper.getInstance()
//                        .get(Constants.IS_SKIP_INTRO, false)
//                ) {
//                    App.instance.isPassIntro = true
//                    //load native collapse home
//                    Logs.b("ZZZ 3")
//                    loadSpaceAdsCircle(
//                        activity,
//                        Placement.ADS_SPACE_HOME.txt
//                    ) {
//                        //load inter all
//                        Logs.b("ZZZ 4")
//                        loadFullAdsCircle(
//                            activity,
//                            Placement.ADS_INTER_ALL.txt
//                        ) {
//                            //load inter all native double
//                            Logs.b("ZZZ 5")
//                            loadSpaceAdsCircle(
//                                activity, Placement.ADS_INTER_ALL_NATIVE.txt
//                            ) {
//                                //load resume
//                                if (!PreferenceHelper.getInstance()
//                                        .get(Constants.ADS.IS_SHOW_INTER_RESUME, false)
//                                ) {
//                                    Logs.b("ZZZ 6")
//                                    loadFullAdsCircle(
//                                        activity,
//                                        Placement.ADS_RESUME.txt
//                                    )
//                                }
//                            }
//                        }
//                    }
//                } else {
//                    val placementIntro = if (PreferenceHelper.getInstance()
//                            .get(Constants.ADS.IS_SHOW_INTRO_3, false)
//                    ) {
//                        Placement.ADS_NT_FULL_INTRO.txt
//                    } else {
//                        Placement.ADS_FULL_INTRO.txt
//                    }
//                    Logs.b("ZZZ 3")
//                    loadSpaceAdsCircle(
//                        activity, placementIntro
//                    ) { success ->
//                        PreferenceHelper.getInstance()
//                            .setValue(Constants.NATIVE_INTRO_LOADED, success)
//                        Logs.b("ZZZ 4")
//                        loadSpaceAdsCircle(
//                            activity,
//                            Placement.ADS_SPACE_INTRO.txt
//                        )
//                    }
//                }
//            }
//        }
//    }

    fun initConfig() {
        stepShows = ADSUtils.splitList(
            PreferenceHelper.getInstance().get(Constants.ADS.ADS_STEP_SHOW, "15")
        )
        parseConfigAd()
        CoroutineScope(Dispatchers.Main).launch {
            for (step in stepShows) {
                initializeAdSDK(App.instance, step)
            }
        }
        PreferenceHelper.getInstance().setValue("ads_open_show_time", 0L)
        PreferenceHelper.getInstance().setValue("ads_inter_show_time", 0L)
    }

    private fun turnOnDeviceTest(isTurnOn: Boolean, network: Int) {
        try {
            if (isTurnOn) {
                when (network) {
                    AdNetwork.ADMOB -> {
                        val testDeviceIds = listOf(ADSIds.ADMOB.TEST_ID_ADMOB)
                        Log.d("ZZZ", "testDeviceIds - $testDeviceIds")
                        val configuration =
                            RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build()
                        MobileAds.setRequestConfiguration(configuration)
                    }

                    AdNetwork.MYTARGET -> {
                        MyTargetManager.setDebugMode(true)
                        val myTargetConfig = MyTargetConfig.Builder()
                            .withTestDevices(ADSIds.MYTARGET.TEST_ID_MYTARGET).build()
                        MyTargetManager.setSdkConfig(myTargetConfig)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("Error", "Error: $e")
        }

    }

    private fun parseConfigAd() {
        try {
            val adPlacement = PreferenceHelper.getInstance().get(Constants.ADS.AD_PLACEMENT, "")
            log("adsPlacement: $adPlacement")
            if (adPlacement.isNotEmpty()) {
                val placementObject = JSONObject(adPlacement)
                (placementObject["ads_placement"] as? JSONArray)?.let { adsPlacement ->
                    log("ads_placement ${adsPlacement.length()}")
                    for (i2 in 0 until adsPlacement.length()) {
                        val jsonObject = adsPlacement.getJSONObject(i2)
                        var adsNetwork: Int = AdNetwork.ADMOB
                        try {
                            (jsonObject["network"] as? Int)?.let { network ->
                                adsNetwork = network
                                PreferenceHelper.getInstance()
                                    .setValue(Constants.ADS.ADS_NETWORK, adsNetwork)
//                                initializeAdSDK(App.instance, adsNetwork)
                                log("network $network")
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }

                        try {
                            (jsonObject["app_id"] as? String)?.let { appId ->
                                when (adsNetwork) {
                                    AdNetwork.BIGO -> {
                                        PreferenceHelper.getInstance()
                                            .setValue(Constants.ADS.BIGO_APP_ID, appId)
                                    }

                                    else -> {}
                                }
                                log("app id $appId")
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }

                        try {
                            (jsonObject["open"] as? JSONArray)?.let { jsonArray ->
                                log("open $adsNetwork - ${jsonArray.length()}")
                                for (i in 0 until jsonArray.length()) {
                                    val placement = AdPlacement(jsonArray.getJSONObject(i))
                                    AdDispatcher.instance.setAd(
                                        adsNetwork, AdFormat.OPEN, placement
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }

                        try {
                            (jsonObject["native"] as? JSONArray)?.let { jsonArray ->
                                log("native $adsNetwork - ${jsonArray.length()}")
                                for (i in 0 until jsonArray.length()) {
                                    val placement = AdPlacement(jsonArray.getJSONObject(i))
                                    AdDispatcher.instance.setAd(
                                        adsNetwork, AdFormat.NATIVE, placement
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }

                        try {
                            (jsonObject["interstitial"] as? JSONArray)?.let { jsonArray ->
                                log("interstitial $adsNetwork - ${jsonArray.length()}")
                                for (i in 0 until jsonArray.length()) {
                                    val placement = AdPlacement(jsonArray.getJSONObject(i))
                                    AdDispatcher.instance.setAd(
                                        adsNetwork, AdFormat.INTERSTITIAL, placement
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }

                        try {
                            (jsonObject["banner"] as? JSONArray)?.let { jsonArray ->
                                log("banner $adsNetwork - ${jsonArray.length()}")
                                for (i in 0 until jsonArray.length()) {
                                    val placement = AdPlacement(jsonArray.getJSONObject(i))
                                    AdDispatcher.instance.setAd(
                                        adsNetwork, AdFormat.BANNER, placement
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }

                        try {
                            (jsonObject["reward"] as? JSONArray)?.let { jsonArray ->
                                log("reward $adsNetwork - ${jsonArray.length()}")
                                for (i in 0 until jsonArray.length()) {
                                    val placement = AdPlacement(jsonArray.getJSONObject(i))
                                    AdDispatcher.instance.setAd(
                                        adsNetwork, AdFormat.REWARDED, placement
                                    )
                                }
                            }
                        } catch (e: Exception) {
                            log("$TAG Error while parse ads config: ${e.message}")
                        }
                    }
                }
            }
        } catch (e: Exception) {
            log("$TAG Error while parse ads config: ${e.message}")
        }
    }

    fun showNativeCustom(
        activity: Activity, placement: String, onShow: (NativeAdView?) -> Unit = {}
    ) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(null)
            return
        }

        if (stepShows.isEmpty()) {
            onShow.invoke(null)
            Log.d(TAG, "stepShow empty")
            return
        }

        if (stepShows.contains(AdNetwork.ADMOB)) {
            (AdDispatcher.instance.getAd(
                AdNetwork.ADMOB, placement
            ) as? NativeAdMob)?.showNativeCustom(activity, onShow) ?: onShow.invoke(null)
        } else {
            onShow.invoke(null)
        }
    }

    fun showInterResume(
        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
    ) {
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(AdState.AD_CLOSE)
            return
        }

        if (stepShows.contains(AdNetwork.ADMOB) && placement == Placement.ADS_RESUME.txt) {
            AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPLASH.txt)
                ?.let { splashAd ->
                    if (splashAd.adStack.isNotEmpty()) {
                        AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                            splashAd.placementAd.makeCopyOf(it.placementAd)
                            splashAd.placementAd.adType = "full"
                            showFullAdsCircle(
                                activity, Placement.ADS_SPLASH.txt, onShow
                            )
                            return
                        }
                    }
                }
        }
        isSkipFullDeltaTime = true
        CoroutineScope(Dispatchers.Main).launch {
            var isAdAShowed = false
            for (stepShow in stepShows) {
                val adShowed = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, Placement.ADS_INTER_ALL.txt)
                        ?.show(activity) { adState, _ ->
                            when (adState) {
                                AdState.AD_SHOW -> {
                                    if (continuation.isActive) {
                                        continuation.resume(true)
                                    }
                                }

                                AdState.AD_SHOW_FAIL -> {
                                    if (continuation.isActive) {
                                        continuation.resume(false)
                                    }
                                }

                                else -> {
                                    onShow.invoke(adState)
                                }
                            }
                        } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adShowed) {
                    isSkipFullDeltaTime = false
                    isAdAShowed = true
                    onShow.invoke(AdState.AD_SHOW)
                    break
                }
            }

            if (!isAdAShowed) {
                isSkipFullDeltaTime = false
                onShow.invoke(AdState.AD_SHOW_FAIL)
            }
        }

    }


    fun loadFullAdsCircle(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onLoad.invoke(false)
            return
        }

        if (stepShows.isEmpty()) {
            onLoad.invoke(false)
            Log.d(TAG, "stepShow empty")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            var isAdLoaded = false
            for (stepShow in stepShows) {
                val adLoaded = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, placement)?.load(context) { adState, _ ->
                        if (adState == AdState.AD_LOAD_OK) {
                            if (continuation.isActive) {
                                continuation.resume(true)
                            }
                        } else if (adState == AdState.AD_LOAD_FAIL) {
                            if (continuation.isActive) {
                                continuation.resume(false)
                            }
                        }
                    } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adLoaded) {
                    isAdLoaded = true
                    onLoad.invoke(true)
                    break
                }
            }

            if (!isAdLoaded) {
                onLoad.invoke(false)
            }
        }

    }

    fun showFullAdsCircle(
        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
    ) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(AdState.AD_CLOSE)
            return
        }

        if (stepShows.isEmpty()) {
            onShow.invoke(AdState.AD_CLOSE)
            Log.d(TAG, "stepShow empty")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            var isAdAShowed = false
            for (stepShow in stepShows) {
                val adShowed = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, placement)?.let { fullAd ->
                        val isDoubleAd =
                            fullAd.placementAd.adType == InterstitialAdMob.InterType.DOUBLE.txt
                        fullAd.show(activity) { adState, _ ->
                            when (adState) {
                                AdState.AD_SHOW -> {
                                    if (continuation.isActive) {
                                        continuation.resume(true)
                                    }
                                }

                                AdState.AD_SHOW_FAIL -> {
                                    if (continuation.isActive) {
                                        continuation.resume(false)
                                    }
                                }

                                AdState.AD_IMPRESSION -> {
                                    if (isDoubleAd) {
                                        showSpaceAdsCircle(
                                            activity, null, Placement.ADS_INTER_ALL_NATIVE.txt
                                        ) { nativeAdState ->
                                            log("nativeAdState $nativeAdState")
                                            onShow.invoke(nativeAdState)
                                            if (nativeAdState == AdState.AD_CLOSE) {
                                                PreferenceHelper.getInstance().setValue(
                                                    "ads_inter_show_time",
                                                    System.currentTimeMillis()
                                                )
                                            }
                                        }
                                    }
                                }

                                AdState.AD_CLOSE -> {
                                    if (!isDoubleAd) {
                                        onShow.invoke(AdState.AD_CLOSE)
                                    }
                                }

                                else -> {
                                    onShow.invoke(adState)
                                }
                            }
                        }
                    } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adShowed) {
                    isAdAShowed = true
                    onShow.invoke(AdState.AD_SHOW)
                    break
                }
            }

            if (!isAdAShowed) {
                onShow.invoke(AdState.AD_SHOW_FAIL)
            }
        }
    }

    fun loadRewardAdsCircle(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        log(placement)
//        if (removeAds) {
//            Log.d(TAG, "removeAds")
//            onLoad.invoke(false)
//            return
//        }

        if (stepShows.isEmpty()) {
            onLoad.invoke(false)
            Log.d(TAG, "stepShow empty")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            var isAdLoaded = false
            for (stepShow in stepShows) {
                val adLoaded = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, placement)?.load(context) { adState, _ ->
                        if (adState == AdState.AD_LOAD_OK) {
                            if (continuation.isActive) {
                                continuation.resume(true)
                            }
                        } else if (adState == AdState.AD_LOAD_FAIL) {
                            if (continuation.isActive) {
                                continuation.resume(false)
                            }
                        }
                    } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adLoaded) {
                    isAdLoaded = true
                    onLoad.invoke(true)
                    break
                }
            }

            if (!isAdLoaded) {
                onLoad.invoke(false)
            }
        }

    }

    fun showRewardAdsCircle(
        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
    ) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(AdState.AD_CLOSE)
            return
        }

        if (stepShows.isEmpty()) {
            onShow.invoke(AdState.AD_CLOSE)
            Log.d(TAG, "stepShow empty")
            return
        }

        CoroutineScope(Dispatchers.Main).launch {
            var isAdAShowed = false
            for (stepShow in stepShows) {
                val adShowed = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, placement)?.let { rewardAd ->
                        val isDoubleAd =
                            rewardAd.placementAd.adType == RewardAdmob.RewardType.DOUBLE.txt
                        rewardAd.show(activity) { adState, _ ->
                            when (adState) {
                                AdState.AD_SHOW -> {
                                    if (continuation.isActive) {
                                        continuation.resume(true)
                                    }
                                }

                                AdState.AD_SHOW_FAIL -> {
                                    if (continuation.isActive) {
                                        continuation.resume(false)
                                    }
                                }

                                AdState.AD_IMPRESSION -> {
                                    if (isDoubleAd) {
                                        showSpaceAdsCircle(
                                            activity, null, Placement.ADS_REWARD_NATIVE.txt
                                        ) { nativeAdState ->
                                            log("nativeAdState $nativeAdState")
                                            onShow.invoke(nativeAdState)
                                            if (nativeAdState == AdState.AD_CLOSE) {
//                                                PreferenceHelper.getInstance().setValue(
//                                                    "ads_inter_show_time",
//                                                    System.currentTimeMillis()
//                                                )
                                            }
                                        }
                                    }
                                }

                                AdState.AD_CLOSE -> {
                                    if (!isDoubleAd) {
                                        onShow.invoke(AdState.AD_CLOSE)
                                    }
                                }

                                else -> {
                                    onShow.invoke(adState)
                                }
                            }
                        }
                    } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adShowed) {
                    isAdAShowed = true
                    onShow.invoke(AdState.AD_SHOW)
                    break
                }
            }

            if (!isAdAShowed) {
                onShow.invoke(AdState.AD_SHOW_FAIL)
            }
        }
    }


    fun loadSpaceAdsCircle(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onLoad.invoke(false)
            return
        }

        if (stepShows.isEmpty()) {
            onLoad.invoke(false)
            Log.d(TAG, "stepShow empty")
            return
        }

        if (stepShows.contains(AdNetwork.ADMOB) && placement == Placement.ADS_SPACE_HOME.txt) {
            AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPACE_LANGUAGE.txt)
                ?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        onLoad(true)
                        return
                    }
                }

            AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPACE_LANGUAGE_2.txt)
                ?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        onLoad(true)
                        return
                    }
                }

            if (App.instance.isPassIntro) {
                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPLASH.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty() && nativeAd.placementAd.adFormat == AdFormat.NATIVE.txt) {
                            onLoad(true)
                            return
                        }
                    }

                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPACE_INTRO.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty()) {
                            onLoad(true)
                            return
                        }
                    }

                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_NT_FULL_INTRO.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty()) {
                            onLoad(true)
                            return
                        }
                    }

                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_FULL_INTRO.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty() && nativeAd.placementAd.adFormat == AdFormat.NATIVE.txt) {
                            onLoad(true)
                            return
                        }
                    }
            }

        }

        CoroutineScope(Dispatchers.Main).launch {
            var isAdLoaded = false
            for (stepShow in stepShows) {
                val adLoaded = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, placement)?.load(context) { adState, _ ->
                        if (adState == AdState.AD_LOAD_OK) {
                            if (continuation.isActive) {
                                continuation.resume(true)
                            }
                        } else if (adState == AdState.AD_LOAD_FAIL) {
                            if (continuation.isActive) {
                                continuation.resume(false)
                            }
                        }
                    } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adLoaded) {
                    isAdLoaded = true
                    onLoad.invoke(true)
                    break
                }
            }

            if (!isAdLoaded) {
                onLoad.invoke(false)
            }
        }

    }

    fun showSpaceAdsCircle(
        activity: Activity,
        performView: FrameLayout? = null,
        placement: String,
        onShow: (AdState) -> Unit = {}
    ) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(AdState.AD_CLOSE)
            return
        }

        if (stepShows.isEmpty()) {
            onShow.invoke(AdState.AD_CLOSE)
            Log.d(TAG, "stepShow empty")
            return
        }

        if (stepShows.contains(AdNetwork.ADMOB) && placement == Placement.ADS_SPACE_HOME.txt) {
            AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPACE_LANGUAGE.txt)
                ?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                            nativeAd.placementAd.makeCopyOf(it.placementAd)
                            showSpaceAdsCircle(
                                activity, performView, Placement.ADS_SPACE_LANGUAGE.txt, onShow
                            )
                            return
                        }
                    }
                }

            AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPACE_LANGUAGE_2.txt)
                ?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                            nativeAd.placementAd.makeCopyOf(it.placementAd)
                            showSpaceAdsCircle(
                                activity, performView, Placement.ADS_SPACE_LANGUAGE_2.txt, onShow
                            )
                            return
                        }
                    }
                }

            if (App.instance.isPassIntro) {
                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPLASH.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty() && nativeAd.placementAd.adFormat == AdFormat.NATIVE.txt) {
                            AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                                nativeAd.placementAd.makeCopyOf(it.placementAd)
                                showSpaceAdsCircle(
                                    activity, performView, Placement.ADS_SPLASH.txt, onShow
                                )
                                return
                            }
                        }
                    }

                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_SPACE_INTRO.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty()) {
                            AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                                nativeAd.placementAd.makeCopyOf(it.placementAd)
                                showSpaceAdsCircle(
                                    activity, performView, Placement.ADS_SPACE_INTRO.txt, onShow
                                )
                                return
                            }
                        }
                    }

                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_NT_FULL_INTRO.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty()) {
                            AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                                nativeAd.placementAd.makeCopyOf(it.placementAd)
                                showSpaceAdsCircle(
                                    activity, performView, Placement.ADS_NT_FULL_INTRO.txt, onShow
                                )
                                return
                            }
                        }
                    }

                AdDispatcher.instance.getAd(AdNetwork.ADMOB, Placement.ADS_FULL_INTRO.txt)
                    ?.let { nativeAd ->
                        if (nativeAd.adStack.isNotEmpty() && nativeAd.placementAd.adFormat == AdFormat.NATIVE.txt) {
                            AdDispatcher.instance.getAd(AdNetwork.ADMOB, placement)?.let {
                                nativeAd.placementAd.makeCopyOf(it.placementAd)
                                showSpaceAdsCircle(
                                    activity, performView, Placement.ADS_FULL_INTRO.txt, onShow
                                )
                                return
                            }
                        }
                    }
            }
        }

        CoroutineScope(Dispatchers.Main).launch {
            var isAdAShowed = false
            for (stepShow in stepShows) {
                val adShowed = suspendCancellableCoroutine { continuation ->
                    AdDispatcher.instance.getAd(stepShow, placement)
                        ?.show(activity, RequestAdParams(performView)) { adState, _ ->
                            when (adState) {
                                AdState.AD_SHOW -> {
                                    if (continuation.isActive) {
                                        continuation.resume(true)
                                    }
                                }

                                AdState.AD_SHOW_FAIL -> {
                                    if (continuation.isActive) {
                                        continuation.resume(false)
                                    }
                                }

                                else -> {
                                    onShow.invoke(adState)
                                }
                            }
                        } ?: run {
                        if (continuation.isActive) {
                            continuation.resume(false)
                        }
                    }
                }

                if (adShowed) {
                    isAdAShowed = true
                    performView?.visibility = View.VISIBLE
                    onShow.invoke(AdState.AD_SHOW)
                    break
                }
            }

            if (!isAdAShowed) {
                onShow.invoke(AdState.AD_SHOW_FAIL)
            }
        }
    }

    //not use =============================================


    fun loadAds(context: Context) {
        nativePlacementAds.forEach { (key, nativeAd) ->
            try {
                if (!nativeAd.placementAd.isLoadNShow) {
                    nativeAd.load(context) { _, _ -> }
                }
            } catch (e: Exception) {
                log("$TAG Error loading ad for key $key: ${e.message}")
            }
        }

        openPlacementAds.forEach { (key, openAd) ->
            try {
                if (!openAd.placementAd.isLoadNShow) {
                    openAd.load(context) { _, _ -> }
                }
            } catch (e: Exception) {
                log("$TAG Error loading ad for key $key: ${e.message}")
            }
        }

        interPlacementAds.forEach { (key, interAd) ->
            try {
                if (!interAd.placementAd.isLoadNShow) {
                    interAd.load(context) { _, _ -> }
                }
            } catch (e: Exception) {
                log("$TAG Error loading ad for key $key: ${e.message}")
            }
        }

        bannerPlacementAds.forEach { (key, bannerAd) ->
            try {
                if (!bannerAd.placementAd.isLoadNShow) {
                    bannerAd.load(context) { _, _ -> }
                }
            } catch (e: Exception) {
                log("$TAG Error loading ad for key $key: ${e.message}")
            }
        }
    }

    fun loadSpaceAds(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onLoad.invoke(false)
            return
        }
        if (bannerPlacementAds[placement] != null) {
            loadBanner(context, placement, onLoad)
        } else if (nativePlacementAds[placement] != null) {
            loadNative(context, placement, onLoad)
        } else {
            onLoad.invoke(false)
        }
    }

    fun showSpaceAds(
        activity: Activity,
        performView: FrameLayout? = null,
        placement: String,
        onShow: (AdState) -> Unit = {}
    ) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(AdState.AD_CLOSE)
            return
        }
        if (bannerPlacementAds[placement] != null) {
            showBanner(activity, performView, placement, onShow)
        } else if (nativePlacementAds[placement] != null) {
            showNative(activity, performView, placement, onShow)
        } else {
            onShow.invoke(AdState.AD_SHOW_FAIL)
        }
    }

    private fun mobileAdsInitialize(context: Context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val process = Application.getProcessName()
                if (context.packageName != process) WebView.setDataDirectorySuffix(process)
            }
            MobileAds.initialize(context) { initializationStatus ->
                val statusMap = initializationStatus.adapterStatusMap
                for (adapterClass in statusMap.keys) {
                    val status = statusMap[adapterClass]
                    Log.d(
                        "ADSManager", String.format(
                            "Adapter name: %s, Description: %s, Latency: %d",
                            adapterClass,
                            status!!.description,
                            status.latency
                        )
                    )
                }
                // Should loading ads after init completely
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun showFullAds(
        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
    ) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onShow.invoke(AdState.AD_CLOSE)
            return
        }

        if (placement == Placement.ADS_RESUME.txt) {
            (mapAd(Placement.ADS_SPLASH.txt))?.let { splashAd ->
                if (splashAd.adStack.isNotEmpty()) {
                    mapAd(placement)?.let {
                        splashAd.placementAd.makeCopyOf(it.placementAd)
                        splashAd.placementAd.adType = "full"
                        showFullAdsCircle(activity, Placement.ADS_SPLASH.txt)
                        return
                    }
                }
            }
        }

        if (openPlacementAds[placement] != null) {
            showOpen(activity, placement, onShow)
        } else if (interPlacementAds[placement] != null) {
            showInterstitial(activity, placement, onShow)
        } else if (nativePlacementAds[placement] != null) {
            showNative(activity, null, placement, onShow)
        } else {
            onShow.invoke(AdState.AD_SHOW_FAIL)
        }
    }

    private fun mapAd(placement: String): BaseAd<*>? {
        return openPlacementAds[placement] ?: interPlacementAds[placement]
        ?: bannerPlacementAds[placement] ?: bannerPlacementAds[placement]
        ?: nativePlacementAds[placement] ?: rewardPlacementAds[placement]
    }

    private fun loadNative(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {

        //recycle native ads
        if (placement == Placement.ADS_SPACE_HOME.txt) {
            (nativePlacementAds[Placement.ADS_SPACE_LANGUAGE.txt])?.let { nativeAd ->
                if (nativeAd.adStack.isNotEmpty()) {
                    onLoad(true)
                    return
                }
            }

            (nativePlacementAds[Placement.ADS_SPACE_LANGUAGE_2.txt])?.let { nativeAd ->
                if (nativeAd.adStack.isNotEmpty()) {
                    onLoad(true)
                    return
                }
            }

            if (App.instance.isPassIntro) {
                (nativePlacementAds[Placement.ADS_SPACE_INTRO.txt])?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        onLoad(true)
                        return
                    }
                }

                (nativePlacementAds[Placement.ADS_NT_FULL_INTRO.txt])?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        onLoad(true)
                        return
                    }
                }
            }
        }

        if (nativePlacementAds[placement] != null) {
            nativePlacementAds[placement]?.load(context) { adState, _ ->
                if (adState == AdState.AD_LOAD_OK) {
                    onLoad(true)
                } else if (adState == AdState.AD_LOAD_FAIL) {
                    onLoad(false)
                }
            }
        } else {
            onLoad(false)
        }

    }


    fun showNative(
        activity: Activity,
        performView: FrameLayout? = null,
        placement: String,
        onShow: (AdState) -> Unit = {}
    ) {

        //recycle native ads
        if (placement == Placement.ADS_SPACE_HOME.txt) {

            (nativePlacementAds[Placement.ADS_SPACE_LANGUAGE.txt])?.let { nativeAd ->
                if (nativeAd.adStack.isNotEmpty()) {
                    nativePlacementAds[placement]?.let {
                        nativeAd.placementAd.makeCopyOf(it.placementAd)
                        showNative(activity, performView, Placement.ADS_SPACE_LANGUAGE.txt, onShow)
                        return
                    }
                }
            }

            (nativePlacementAds[Placement.ADS_SPACE_LANGUAGE_2.txt])?.let { nativeAd ->
                if (nativeAd.adStack.isNotEmpty()) {
                    nativePlacementAds[placement]?.let {
                        nativeAd.placementAd.makeCopyOf(it.placementAd)
                        showNative(
                            activity, performView, Placement.ADS_SPACE_LANGUAGE_2.txt, onShow
                        )
                        return
                    }
                }
            }

            if (App.instance.isPassIntro) {
                (nativePlacementAds[Placement.ADS_SPACE_INTRO.txt])?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        nativePlacementAds[placement]?.let {
                            nativeAd.placementAd.makeCopyOf(it.placementAd)
                            showNative(activity, performView, Placement.ADS_SPACE_INTRO.txt, onShow)
                            return
                        }
                    }
                }

                (nativePlacementAds[Placement.ADS_NT_FULL_INTRO.txt])?.let { nativeAd ->
                    if (nativeAd.adStack.isNotEmpty()) {
                        nativePlacementAds[placement]?.let {
                            nativeAd.placementAd.makeCopyOf(it.placementAd)
                            showNative(
                                activity, performView, Placement.ADS_NT_FULL_INTRO.txt, onShow
                            )
                            return
                        }
                    }
                }
            }
        }

        if (nativePlacementAds[placement] != null) {
            nativePlacementAds[placement]?.show(
                activity, RequestAdParams(performView)
            ) { adState, _ ->
                val isNativeFull =
                    nativePlacementAds[placement]?.placementAd?.adType == NativeAdMob.NativeType.FULL.txt || nativePlacementAds[placement]?.placementAd?.adType == NativeAdMob.NativeType.FULL_SPLASH.txt
                when (adState) {
                    AdState.AD_SHOW -> {
                        performView?.visibility = View.VISIBLE
                        onShow(AdState.AD_SHOW)
                        if (isNativeFull) {
                            isNativeFullShowing = true
                        }
                    }

                    AdState.AD_CLOSE -> {
                        if (isNativeFull) {
                            onShow(AdState.AD_CLOSE)
                            isNativeFullShowing = false
                        }
                    }

                    AdState.AD_SHOW_FAIL -> {
                        if (isNativeFull) {
                            isNativeFullShowing = false
                        }
                        onShow(AdState.AD_SHOW_FAIL)
                    }

                    AdState.AD_CLICK -> {
                        onShow.invoke(AdState.AD_CLICK)
                    }

                    else -> {}
                }
            }
        } else {
            onShow.invoke(AdState.AD_SHOW_FAIL)
        }
    }

//    fun loadReward(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
//        if (rewardPlacementAds[placement] != null) {
//            rewardPlacementAds[placement]?.load(context) { adState, _ ->
//                log("loadReward onLoad $adState")
//                if (adState == AdState.AD_LOAD_OK) {
//                    onLoad(true)
//                } else if (adState == AdState.AD_LOAD_FAIL) {
//                    onLoad(false)
//                }
//            }
//        }
//    }
//
//    fun showReward(
//        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
//    ) {
//        if (rewardPlacementAds[placement] != null) {
//            rewardPlacementAds[placement]?.show(activity) { adState, _ ->
//                onShow.invoke(adState)
//            }
//        } else {
//            onShow.invoke(AdState.AD_SHOW_FAIL)
//        }
//
//    }

    private fun loadOpen(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        //recycle resume ads
        if (openPlacementAds[placement] != null) {
            openPlacementAds[placement]?.load(context) { adState, _ ->
                log("loadOpen onLoad $adState")
                if (adState == AdState.AD_LOAD_OK) {
                    onLoad.invoke(true)
                } else if (adState == AdState.AD_LOAD_FAIL) {
                    onLoad.invoke(false)
                }
            }
        } else {
            onLoad.invoke(false)
        }
    }

    private fun showOpen(
        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
    ) {
        if (openPlacementAds[placement] != null) {
            openPlacementAds[placement]?.show(activity) { adState, _ ->
                onShow.invoke(adState)
            }
        } else {
            onShow.invoke(AdState.AD_SHOW_FAIL)
        }
    }


    private fun loadInterstitial(
        context: Context, placement: String, onLoad: (Boolean) -> Unit = {}
    ) {
        if (interPlacementAds[placement] != null) {
            interPlacementAds[placement]?.load(context) { adState, _ ->
                if (adState == AdState.AD_LOAD_OK) {
                    onLoad.invoke(true)
                } else if (adState == AdState.AD_LOAD_FAIL) {
                    onLoad.invoke(false)
                }
            }
        } else {
            onLoad.invoke(false)
        }
    }

    private fun showInterstitial(
        activity: Activity, placement: String, onShow: (AdState) -> Unit = {}
    ) {

        //recycle splash ads
        if (placement == Placement.ADS_INTER_ALL.txt) {
            (interPlacementAds[Placement.ADS_SPLASH.txt])?.let { interAd ->
                if (interAd.adStack.isNotEmpty()) {
                    interPlacementAds[placement]?.let {
                        interAd.placementAd.makeCopyOf(it.placementAd)
                        showInterstitial(activity, Placement.ADS_SPLASH.txt, onShow)
                        return
                    }
                }
            }
        }

        if (interPlacementAds[placement] != null) {
            interPlacementAds[placement]?.show(activity) { adState, _ ->
                val isDoubleAd =
                    interPlacementAds[placement]?.placementAd?.adType == InterstitialAdMob.InterType.DOUBLE.txt
                when (adState) {
                    AdState.AD_SHOW_FAIL -> {
                        onShow.invoke(AdState.AD_SHOW_FAIL)
                    }

                    AdState.AD_IMPRESSION -> {
                        if (isDoubleAd) {
                            showNative(
                                activity, null, Placement.ADS_INTER_ALL_NATIVE.txt
                            ) { nativeAdState ->
                                log("nativeAdState $nativeAdState")
                                onShow.invoke(nativeAdState)
                            }
                        }
                    }

                    AdState.AD_CLOSE -> {
                        if (!isDoubleAd) {
                            PreferenceHelper.getInstance()
                                .setValue("ads_inter_show_time", System.currentTimeMillis())
                            onShow.invoke(AdState.AD_CLOSE)
                        }
                    }

                    else -> {}
                }
            }
        } else {
            onShow.invoke(AdState.AD_SHOW_FAIL)
        }
    }

    private fun loadBanner(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        if (bannerPlacementAds[placement] != null) {
            bannerPlacementAds[placement]?.load(context) { adState, _ ->
                if (adState == AdState.AD_LOAD_OK) {
                    onLoad(true)
                } else if (adState == AdState.AD_LOAD_FAIL) {
                    onLoad(false)
                }
            }
        } else {
            onLoad(false)
        }
    }

    private fun showBanner(
        activity: Activity,
        performView: FrameLayout? = null,
        placement: String,
        onShow: (AdState) -> Unit = {}
    ) {
        if (bannerPlacementAds[placement] != null) {
            bannerPlacementAds[placement]?.show(
                activity, RequestAdParams(performView)
            ) { status, _ ->
                if (status == AdState.AD_SHOW) {
                    performView?.visibility = View.VISIBLE
                    onShow.invoke(AdState.AD_SHOW)
                } else if (status == AdState.AD_SHOW_FAIL) {
                    onShow.invoke(AdState.AD_SHOW_FAIL)
                }

            }
        } else {
            onShow.invoke(AdState.AD_SHOW_FAIL)
        }
    }

    fun loadFullAds(context: Context, placement: String, onLoad: (Boolean) -> Unit = {}) {
        log(placement)
        if (removeAds) {
            Log.d(TAG, "removeAds")
            onLoad.invoke(false)
            return
        }

        if (openPlacementAds[placement] != null) {
            loadOpen(context, placement, onLoad)
        } else if (interPlacementAds[placement] != null) {
            loadInterstitial(context, placement, onLoad)
        } else if (nativePlacementAds[placement] != null) {
            loadNative(context, placement, onLoad)
        } else {
            onLoad.invoke(false)
        }
    }
}

