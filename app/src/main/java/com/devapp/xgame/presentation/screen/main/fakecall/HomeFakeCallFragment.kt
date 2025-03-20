package com.devapp.xgame.presentation.screen.main.fakecall

import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentHomeFakeCallBinding
import com.devapp.xgame.di.App
import com.devapp.xgame.model.CFShowNoticeFakeCall
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.firebase.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import com.google.firebase.remoteconfig.remoteConfig
import com.google.gson.Gson

class HomeFakeCallFragment :
    BaseFragment<FragmentHomeFakeCallBinding>(FragmentHomeFakeCallBinding::inflate) {

    override fun FragmentHomeFakeCallBinding.initView() {
        App.instance.canShowResume = true
        (activity as? MainActivity)?.let { activity ->
            mainViewModel.getUniqueCharacterPairs(activity)
            activity.showNativeAd()
            ADSManager.instance.loadSpaceAdsCircle(activity, Placement.ADS_ITEM_ICON.txt)
            loadRewardAd()
            if (!mainViewModel.isInitShowNotice) {
                mainViewModel.isInitShowNotice = true
                val cfShowNoticeFakeCallJson =
                    PreferenceHelper.getInstance().get(Constants.CF_NOTICE_FAKE_MESS, "")
                val gson = Gson()
                val cfShowNoticeFakeCall =
                    gson.fromJson(cfShowNoticeFakeCallJson, CFShowNoticeFakeCall::class.java)
                if (cfShowNoticeFakeCall != null) {
                    mainViewModel.cfShowNoticeFakeMess = cfShowNoticeFakeCall
                }
                activity.setStartTimeShowFakeMessDialog(System.currentTimeMillis())
                activity.showNoticeFakeMess(mainViewModel.cfShowNoticeFakeMess.showDeltaTime * 1000L)


                val cfShowFacetimeCallJson =
                    PreferenceHelper.getInstance().get(Constants.CF_NOTICE_FAKE_CALL, "")
                val cfShowFacetimeCall =
                    gson.fromJson(cfShowFacetimeCallJson, CFShowNoticeFakeCall::class.java)
                if (cfShowFacetimeCall != null) {
                    mainViewModel.cfShowNoticeFakeCall = cfShowFacetimeCall
                }
                activity.setStartTimeShowFakeCallDialog(System.currentTimeMillis())
                activity.showNoticeFakeCall(mainViewModel.cfShowNoticeFakeCall.showDeltaTime * 1000L)
            }

            val remoteConfig = Firebase.remoteConfig
            val configSettings = remoteConfigSettings {
                minimumFetchIntervalInSeconds = 1
            }
            remoteConfig.setConfigSettingsAsync(configSettings)
            remoteConfig.fetchAndActivate().addOnCompleteListener(activity) {
                if (it.isSuccessful) {
                    try {
                        val cf = remoteConfig.getBoolean("is_show_celebrity")
                        PreferenceHelper.getInstance().setValue(Constants.IS_SHOW_CELEBRITY, cf)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    private fun loadRewardAd() {
        activity?.let { activity ->
//            ADSManager.instance.loadRewardAdsCircle(activity, Placement.ADS_REWARD.txt){
            ADSManager.instance.loadSpaceAdsCircle(activity, Placement.ADS_REWARD_NATIVE.txt)
//            }
        }
    }

    override fun FragmentHomeFakeCallBinding.initListener() {
        imgFakeCall.setSingleClick {
            logEvent(Constants.Event.HOME_FAKE_CALL_CLICK)
            navigateTo(R.id.fakeCallFrm)
        }

        imgFakeMessage.setSingleClick {
            logEvent(Constants.Event.HOME_FAKE_MESS_CLICK)
            navigateTo(R.id.fakeMessengerFrm)
        }

        imgPrankSound.setSingleClick {
            logEvent(Constants.Event.HOME_PRANK_SOUND_CLICK)
            navigateTo(R.id.prankSoundFrm)
        }

        imgMerge.setSingleClick {
            logEvent(Constants.Event.HOME_SPRANKE_MERGE_CLICK)
            navigateTo(R.id.sprankeMergeFrm)
        }

        settingImage.setSingleClick {
            navigateTo(R.id.settingFragment)
        }

    }

    override fun initObserver() {

    }

    override fun onBack() {

    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.HOME_SCREEN)
    }

}