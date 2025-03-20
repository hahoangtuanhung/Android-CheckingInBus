package com.devapp.xgame.utils.firebase

import android.app.Activity
import android.util.Log
import com.devapp.xgame.common.Constants
import com.devapp.xgame.supports.helper.LogHelper
import com.devapp.xgame.utils.iaa.BuildType.RELEASE
import com.devapp.xgame.utils.iaa.buildType
import com.devapp.xgame.utils.iaa.has
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings

private const val BASE_TAG = "FIREBASE_REMOTE_CONFIG"

class FirebaseRemoteConfigManager {

    companion object {
        val instance by lazy { FirebaseRemoteConfigManager() }
    }

    private val remoteConfig by lazy {
        Firebase.remoteConfig.also {
            it.setConfigSettingsAsync(configSettings)
            if (buildType has RELEASE) {
//                it.setDefaultsAsync(R.xml.remote_config_defaults)
            }
        }
    }
    private val configSettings by lazy { // Settings for remoteConfig
        remoteConfigSettings { minimumFetchIntervalInSeconds = 1 }
    }

    fun fetchRemoteConfig(activity: Activity, onComplete: (isSuccess: Boolean) -> Unit) {
        Log.d(BASE_TAG, "start fetchRemoteConfig")
        try {
            val sT = System.currentTimeMillis()
            remoteConfig.fetchAndActivate().addOnCompleteListener(activity) { task ->

                if (task.isSuccessful) {
                    val adsPlacement = remoteConfig.getValue("ad_placement").asString()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.AD_PLACEMENT, adsPlacement)
                    LogHelper.d("adsPlacement $adsPlacement")

                    val adStepShow = remoteConfig.getValue("ad_step_show").asString()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.ADS_STEP_SHOW, adStepShow)
                    LogHelper.d("ad_step_show $adStepShow")

                    val isForceRelease = remoteConfig.getBoolean("is_force_release")
                    LogHelper.d("is_force_release $isForceRelease")
                    if (isForceRelease) {
                        buildType = RELEASE
                    }

                    val clickNativeFullRate =
                        remoteConfig.getDouble("nt_full_click_rate").toInt()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.NT_FULL_CLICK_RATE, clickNativeFullRate)


                    val closeNativeSize =
                        remoteConfig.getDouble("nt_full_close_btn_size").toFloat()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.NT_FULL_CLOSE_BTN_SIZE, closeNativeSize)

                    val closeNativeSplashSize =
                        remoteConfig.getDouble("nt_full_splash_close_btn_size").toFloat()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.NT_FULL_SPLASH_CLOSE_BTN_SIZE, closeNativeSplashSize)

                    val cfShowNoticeFakeCallJson =
                        remoteConfig.getString("cf_show_notice_fake_mess")
                    Log.d(BASE_TAG, "cf_show_notice_fake_mess $cfShowNoticeFakeCallJson")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.CF_NOTICE_FAKE_MESS, cfShowNoticeFakeCallJson)

                    val cfShowFacetimeCallJson =
                        remoteConfig.getString("cf_show_notice_fake_call")
                    Log.d(BASE_TAG, "cf_show_notice_fake_call $cfShowFacetimeCallJson")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.CF_NOTICE_FAKE_CALL, cfShowFacetimeCallJson)

                    val cfShowSprankeJson =
                        remoteConfig.getDouble("show_spranke_after_time")
                    Log.d(BASE_TAG, "show_spranke_after_time $cfShowSprankeJson")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.SHOW_SPRANKE_AFTER_TIME, cfShowSprankeJson.toInt())

                    val collapseSize =
                        remoteConfig.getDouble("nt_collapse_btn_size").toFloat()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.NT_COLLAPSE_BTN_SIZE, collapseSize)


                    val fullTrendingStepShow =
                        remoteConfig.getString("full_trending_step_show")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.FULL_TRENDING_STEP_SHOW, fullTrendingStepShow)


                    val ntOverRecord = remoteConfig.getBoolean("nt_cl_over_button_record")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.NT_CL_OVER_BUTTON_RECORD, ntOverRecord)


                    val btnCloseIntroSize =
                        remoteConfig.getDouble("btn_close_full_intro_size").toInt()
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.BTN_CLOSE_FULL_INTRO_SIZE, btnCloseIntroSize)


                    val minWaitTimeSplash =
                        remoteConfig.getDouble("min_wait_time_splash").toInt()
                    if (minWaitTimeSplash != 0) {
                        PreferenceHelper.getInstance()
                            .setValue(Constants.MIN_AWAIT_TIME, minWaitTimeSplash)
                    }


                    val maxWaitTimeSplash =
                        remoteConfig.getDouble("max_wait_time_splash").toInt()
                    if (maxWaitTimeSplash != 0) {
                        PreferenceHelper.getInstance()
                            .setValue(Constants.MAX_AWAIT_TIME, maxWaitTimeSplash)
                    }

                    val isConfigUINative =
                        remoteConfig.getBoolean("is_config_ui_native")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.IS_CONFIG_UI_NATIVE, isConfigUINative)

                    val nativeBackgroundColor =
                        remoteConfig.getString("native_background_color")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.NATIVE_BACKGROUND_COLOR, nativeBackgroundColor)

                    val isShowAdsBeforeConfig =
                        remoteConfig.getBoolean("is_show_ads_before_config")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.IS_SHOW_ADS_BEFORE_CONFIG, isShowAdsBeforeConfig)

                    val isShowCelebrity = remoteConfig.getBoolean("is_show_celebrity")
                    PreferenceHelper.getInstance().setValue(Constants.IS_SHOW_CELEBRITY, isShowCelebrity)

                    val isSkipIntro =
                        remoteConfig.getBoolean("is_skip_intro")
                    PreferenceHelper.getInstance().setValue(Constants.IS_SKIP_INTRO, isSkipIntro)
                    Log.d(BASE_TAG, "is_skip_intro $isSkipIntro")

                    val isSkipLanguage =
                        remoteConfig.getBoolean("is_skip_language")
                    PreferenceHelper.getInstance().setValue(Constants.IS_SKIP_LANGUAGE, isSkipLanguage)
                    Log.d(BASE_TAG, "is_skip_language $isSkipLanguage")

                    val isShowIntro3 =
                        remoteConfig.getBoolean("is_show_intro_3")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.IS_SHOW_INTRO_3, isShowIntro3)
                    Log.d(BASE_TAG, "is_show_intro_3 $isShowIntro3")

                    val showInterResume =
                        remoteConfig.getBoolean("is_show_inter_resume")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.ADS.IS_SHOW_INTER_RESUME, showInterResume)
                    Log.d(BASE_TAG, "is_show_inter_resume $showInterResume")

                    val configCharacterRewarded =
                        remoteConfig.getString("config_character_rewarded")
                    PreferenceHelper.getInstance()
                        .setValue(Constants.CONFIG_CHARACTER_REWARDED, configCharacterRewarded)
                    Log.d(BASE_TAG, "config_character_rewarded $configCharacterRewarded")
                }

                if (task.isSuccessful) {
                    val updated = task.result
                    Log.d(BASE_TAG, "Config params updated: $updated")
                    Log.d(BASE_TAG, "Delta time: ${System.currentTimeMillis() - sT}")
                } else {
                    Log.d(BASE_TAG, "Fetch failed")
                }
                onComplete(task.isSuccessful)
            }.addOnFailureListener {
                Log.d(BASE_TAG, "fetchRemoteConfig error")
                onComplete(false)
            }
        } catch (e: Exception) {
            Log.d(BASE_TAG, "fetchRemoteConfig error: $e")
            onComplete(false)
        }

    }

}