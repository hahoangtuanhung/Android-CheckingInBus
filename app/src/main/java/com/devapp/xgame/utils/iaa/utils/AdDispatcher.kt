package com.devapp.xgame.utils.iaa.utils

import com.devapp.xgame.helper.Logs
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.mytarget.InterstitialMyTarget
import com.devapp.xgame.utils.iaa.AdPlacement
import com.devapp.xgame.utils.iaa.BaseAd
import com.devapp.xgame.utils.iaa.admob.BannerAdMob
import com.devapp.xgame.utils.iaa.admob.InterstitialAdMob
import com.devapp.xgame.utils.iaa.admob.NativeAdMob
import com.devapp.xgame.utils.iaa.admob.OpenAdmob
import com.devapp.xgame.utils.iaa.admob.RewardAdmob
import com.devapp.xgame.utils.iaa.bigo.BannerBigo
import com.devapp.xgame.utils.iaa.bigo.InterstitialBigo
import com.devapp.xgame.utils.iaa.bigo.NativeBigo
import com.devapp.xgame.utils.iaa.bigo.OpenBigo
import com.devapp.xgame.utils.iaa.bigo.RewardBigo
import com.devapp.xgame.utils.iaa.mytarget.BannerMyTarget

class AdDispatcher {
    private val admobPlacementAds by lazy { HashMap<String, BaseAd<*>>() }
    private val myTargetPlacementAds by lazy { HashMap<String, BaseAd<*>>() }
    private val bigoPlacementAds by lazy { HashMap<String, BaseAd<*>>() }

    companion object {
        val instance by lazy { AdDispatcher() }
    }

    fun getAdMobPlacementAds(): HashMap<String, BaseAd<*>>{
        return admobPlacementAds
    }

    fun getAd(adNetwork: Int, placement: String): BaseAd<*>? {
        return when (adNetwork) {
            AdNetwork.ADMOB -> {
                return admobPlacementAds[placement]
            }

            AdNetwork.MYTARGET -> {
                return myTargetPlacementAds[placement]
            }

            AdNetwork.BIGO -> {
                return bigoPlacementAds[placement]
            }

            else -> null

        }
    }

    fun setAd(adNetwork: Int, adFormat: AdFormat, placement: AdPlacement) {
        val ad = mapAd(adNetwork, adFormat, placement) ?: return
        ad.placementAd.adFormat = adFormat.txt
        when (adNetwork) {
            AdNetwork.ADMOB -> {
                admobPlacementAds[placement.id] = ad
            }

            AdNetwork.MYTARGET -> {
                myTargetPlacementAds[placement.id] = ad
            }

            AdNetwork.BIGO -> {
                bigoPlacementAds[placement.id] = ad
            }
        }
    }

    private fun mapAd(adNetwork: Int, adFormat: AdFormat, placement: AdPlacement): BaseAd<*>? {
        return when (adNetwork to adFormat) {
            AdNetwork.ADMOB to AdFormat.OPEN -> OpenAdmob(placement)
            AdNetwork.ADMOB to AdFormat.INTERSTITIAL -> InterstitialAdMob(placement)
            AdNetwork.ADMOB to AdFormat.BANNER -> BannerAdMob(placement)
            AdNetwork.ADMOB to AdFormat.NATIVE -> NativeAdMob(placement)
            AdNetwork.ADMOB to AdFormat.REWARDED -> RewardAdmob(placement)

            AdNetwork.BIGO to AdFormat.OPEN -> OpenBigo(placement)
            AdNetwork.BIGO to AdFormat.INTERSTITIAL -> InterstitialBigo(placement)
            AdNetwork.BIGO to AdFormat.BANNER -> BannerBigo(placement)
            AdNetwork.BIGO to AdFormat.NATIVE -> NativeBigo(placement)
            AdNetwork.BIGO to AdFormat.REWARDED -> RewardBigo(placement)

            AdNetwork.MYTARGET to AdFormat.INTERSTITIAL -> InterstitialMyTarget(placement)
            AdNetwork.MYTARGET to AdFormat.BANNER -> BannerMyTarget(placement)

            else -> null

        }
    }
}