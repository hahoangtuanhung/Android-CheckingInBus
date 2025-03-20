package com.devapp.xgame.utils.iaa.utils

enum class Placement(val txt: String) {
    ADS_SPLASH("ads_splash"),
    ADS_RESUME("ads_resume"),
    ADS_SPACE_SPLASH("ads_space_splash"),
    ADS_SPACE_LANGUAGE("ads_space_language"),
    ADS_SPACE_LANGUAGE_2("ads_space_language_2"),
    ADS_FULL_LANGUAGE("ads_full_language"),
    ADS_SPACE_HOME("ads_space_home"),
    ADS_SPACE_SOUND("ads_space_sound"),
    ADS_BN_HOME("ads_bn_home"),
    ADS_SPACE_INTRO("ads_space_intro"),
    ADS_ITEM_ICON("ads_item_icon"),
    ADS_NT_FULL_INTRO("ads_nt_full_intro"),
    ADS_FULL_INTRO("ads_full_intro"),
    ADS_INTER_ALL("ads_inter_all"),
    ADS_INTER_ALL_NATIVE("ads_inter_all_native"),
    ADS_REWARD_NATIVE("ads_reward_native"),
    ADS_REWARD("ads_reward")
}

typealias AdCallBack<T> = (state: AdState, adView: T?) -> Unit

object AdNetwork {
    val ADMOB = 15
    val MYTARGET = 12
    val BIGO = 13
}

enum class AdState {
    AD_NONE,
    AD_LOAD_FAIL,
    AD_LOAD_OK,
    AD_SHOW_FAIL,
    AD_SHOW,
    AD_REWARD_FAIL,
    AD_REWARD_OK,
    AD_CLOSE,
    AD_NATIVE_FULL_CLOSE,
    AD_IMPRESSION,
    AD_CLICK,
    AD_OPENED,
    AD_REWARDED,
    AD_SWIPE_GESTURE_CLICK,
    AD_RETURNED_TO_APP,
    AD_LEFT_APP,
    AD_NATIVE_COLLAPSE
}


enum class AdFormat(val txt: String) {
    BANNER("banner"), INTERSTITIAL("banner"), REWARDED("banner"), NATIVE("banner"), OPEN("banner")
}