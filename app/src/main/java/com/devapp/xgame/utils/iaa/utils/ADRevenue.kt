package com.devapp.xgame.utils.iaa.utils

import android.app.Application
import android.os.Bundle
import android.util.Log
import com.appsflyer.AppsFlyerConversionListener
import com.appsflyer.AppsFlyerLib
import com.appsflyer.adrevenue.AppsFlyerAdRevenue
import com.appsflyer.adrevenue.adnetworks.generic.MediationNetwork
import com.appsflyer.adrevenue.adnetworks.generic.Scheme
import com.appsflyer.attribution.AppsFlyerRequestListener
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.google.firebase.analytics.FirebaseAnalytics
import com.devapp.xgame.utils.iaa.BuildType.DEBUG
import com.devapp.xgame.utils.iaa.buildType
import com.devapp.xgame.utils.iaa.has
import java.util.Currency
import java.util.Locale

enum class AdsRevenueType {
    OPEN, FULL, BANNER, REWARD, NATIVE
}

/**
 * AppsFlyer log revenue and log user
 * @author ThaiAUM
 */
internal class ADRevenue : AppsFlyerConversionListener, AppsFlyerRequestListener {
    var devKey = "" // Key of AppsFlyer

    /**
     * First Init
     * NEED:: init with application context has been created
     * @author ThaiAUM
     */
    fun initialize(application: Application, devKey: String) {
        if (buildType has DEBUG) return
        this.devKey = devKey
        AppsFlyerLib.getInstance().init(devKey, this, application)
        try {
            AppsFlyerLib.getInstance().start(application, devKey, this)
            AppsFlyerAdRevenue.initialize(AppsFlyerAdRevenue.Builder(application).build())
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    internal fun logAdmob(
        type: AdsRevenueType,
        adId: String,
        adPrecisionType: Int,
        adCurrencyCode: String,
        adValue: Long
    ) {
        Log.d("logAdmob", "type: ${type.name} - adId: $adId - adValue: $adValue")
        val adFormat = when (type) {
            AdsRevenueType.BANNER -> {
                "banner"
            }

            AdsRevenueType.FULL -> {
                "interstitial"
            }

            AdsRevenueType.REWARD -> {
                "reward_video"
            }

            AdsRevenueType.OPEN -> {
                "app_open_ads"
            }

            AdsRevenueType.NATIVE -> {
                "native_ads"
            }
        }
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.AD_PLATFORM, "AppLovin")
        bundle.putString(FirebaseAnalytics.Param.AD_UNIT_NAME, adId)
        bundle.putString(FirebaseAnalytics.Param.AD_FORMAT, adFormat)
        bundle.putDouble(FirebaseAnalytics.Param.VALUE, adValue.toDouble() / 1000000.0)
        bundle.putString(FirebaseAnalytics.Param.CURRENCY, "USD")
        bundle.putString(FirebaseAnalytics.Param.AD_SOURCE, "admob")
        FirebaseAnalyticManager.instance.logEvent("ad_impression", bundle)
        val params = hashMapOf(Scheme.AD_UNIT to adId, Scheme.AD_TYPE to adFormat)
        AppsFlyerAdRevenue.logAdRevenue(
            "googleadmob",
            MediationNetwork.googleadmob,
            Currency.getInstance(Locale.US),
            adValue.toDouble() / 1000000.0,
            params
        )
    }


    internal fun logMax(
        type: AdsRevenueType,
        adId: String,
        adPrecisionType: String,
        adCurrencyCode: String,
        adValue: Double
    ) {
        val adFormat = when (type) {
            AdsRevenueType.BANNER -> {
                "banner"
            }

            AdsRevenueType.FULL -> {
                "interstitial"
            }

            AdsRevenueType.REWARD -> {
                "reward_video"
            }

            AdsRevenueType.OPEN -> {
                "app_open_ads"
            }

            AdsRevenueType.NATIVE -> {
                "native_ads"
            }
        }
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.AD_PLATFORM, "AppLovin")
        bundle.putString(FirebaseAnalytics.Param.AD_UNIT_NAME, adId)
        bundle.putString(FirebaseAnalytics.Param.AD_FORMAT, adFormat)
        bundle.putDouble(FirebaseAnalytics.Param.VALUE, adValue)
        bundle.putString(FirebaseAnalytics.Param.CURRENCY, "USD")
        bundle.putString(FirebaseAnalytics.Param.AD_SOURCE, "applovinmax")
        FirebaseAnalyticManager.instance.logEvent("ad_impression", bundle)
        val params = hashMapOf(Scheme.AD_UNIT to adId, Scheme.AD_TYPE to adFormat)
        AppsFlyerAdRevenue.logAdRevenue(
            "applovinmax",
            MediationNetwork.applovinmax,
            Currency.getInstance(Locale.US),
            adValue,
            params
        )
    }

    override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
        Log.d("AppFlyer", "onConversionDataSuccess")
    }

    override fun onConversionDataFail(p0: String?) {
        Log.d("AppFlyer", "onConversionDataFail $p0")
    }

    override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {
        Log.d("AppFlyer", "onAppOpenAttribution")
    }

    override fun onAttributionFailure(p0: String?) {
        Log.d("AppFlyer", "onAttributionFailure $p0")
    }

    override fun onSuccess() {
        Log.d("AppFlyer", "onSuccess")
    }

    override fun onError(p0: Int, p1: String) {
    }

    companion object {
        val instance by lazy { ADRevenue() }
    }

}