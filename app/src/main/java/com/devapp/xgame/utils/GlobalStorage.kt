package com.devapp.xgame.utils

class GlobalStorage {

    companion object {
        @JvmStatic
        val default = GlobalStorage()
    }

    var isShowOpenAd: Boolean
        get() {
            return UserDefaults.standard.get("isShowOpenAd", true) as Boolean? ?: true
        }
        set(value) {
            UserDefaults.standard.set("isShowOpenAd", value)
        }

    var isShowFullAd: Boolean
        get() {
            return UserDefaults.standard.get("isShowFullAd", true) as Boolean? ?: true
        }
        set(value) {
            UserDefaults.standard.set("isShowFullAd", value)
        }

    var isShowRewardAd: Boolean
        get() {
            return UserDefaults.standard.get("isShowRewardAd", true) as Boolean? ?: true
        }
        set(value) {
            UserDefaults.standard.set("isShowRewardAd", value)
        }

    var isShowBannerAd: Boolean?
        get() {
            return UserDefaults.standard.get("isShowBannerAd", true) as Boolean?
        }
        set(value) {
            UserDefaults.standard.set("isShowBannerAd", value)
        }

    var isShowNativeAd: Boolean
        get() {
            return UserDefaults.standard.get("isShowNativeAd", false) as Boolean? ?: false
        }
        set(value) {
            UserDefaults.standard.set("isShowNativeAd", value)
        }

    var isCallBannerCollapseEnable: Boolean
        get() = UserDefaults.standard.get("isCallBannerCollapseEnable", false) as Boolean? ?: false
        set(value) = UserDefaults.standard.set("isCallBannerCollapseEnable", value)

    var timeDelayBannerCollapsibleAdmob: Long
        get() {
            return UserDefaults.standard.get("cfCollapsibleBannerTimeDelay", 5L) as Long? ?: 5L
        }
        set(value) {
            UserDefaults.standard.set("cfCollapsibleBannerTimeDelay", value)
        }

    var isReloadBannerAdsMyTarget: Boolean
        get() {
            return UserDefaults.standard.get("isReloadBannerAdsMyTarget", false) as Boolean? ?: false
        }
        set(value) {
            UserDefaults.standard.set("isReloadBannerAdsMyTarget", value)
        }

    var timeDelayReloadBannerMyTarget: Long
        get() {
            return UserDefaults.standard.get("timeDelayReloadBannerMyTarget", 30000L) as Long? ?: 30000L
        }
        set(value) {
            UserDefaults.standard.set("timeDelayReloadBannerMyTarget", value)
        }

    var itemClickCount: Int
        get() = UserDefaults.standard.get("itemClickCount", 0) as Int? ?: 0
        set(value) = UserDefaults.standard.set("itemClickCount", value)

    var numberClickToShowFull: Int
        get() = UserDefaults.standard.get("numberClickToShowFull", 5) as Int? ?: 5
        set(value) = UserDefaults.standard.set("numberClickToShowFull", value)

    var isImageQuizSaved: Boolean
        get() = UserDefaults.standard.get("isImageQuizListSaved", false) as Boolean? ?: false
        set(value) = UserDefaults.standard.set("isImageQuizListSaved", value)

    var idAdNative: String
        get() {
            return UserDefaults.standard.get("idAdNative", "") as String? ?: ""
        }
        set(value) {
            UserDefaults.standard.set("idAdNative", value)
        }

    var idAdNativeFull: String?
        get() {
            return UserDefaults.standard.get("idAdNativeFull", "") as String?
        }
        set(value) {
            UserDefaults.standard.set("idAdNativeFull", value)
        }
}