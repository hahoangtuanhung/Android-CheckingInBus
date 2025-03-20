package com.devapp.xgame.utils.iaa

import com.ironsource.pl
import org.json.JSONObject

class AdPlacement() {
    var id: String = ""
    var adType: String = ""
    var adFormat: String = ""
    var adUnitId: String = ""
    var adDeltaTime: Int = 0
    var adShowAt: Int = 0
    var adAwaitTime: Int = 0
    var adMaxNumber: Int = 0
    var isReload: Boolean = false
    var isLoadNShow: Boolean = true
    var isAwaitShow: Boolean = false
    var isForceShow: Boolean = false
    var adClose: Boolean = false

    constructor(placement: JSONObject) : this() {
        id = placement.optString("id", "")
        adUnitId = placement.optString("ad_unit_id", "")
        adDeltaTime = placement.optInt("ad_delta_time", 0)
        adAwaitTime = placement.optInt("ad_await_time", 0)
        adShowAt = placement.optInt("ad_show_at", 0)
        isReload = placement.optBoolean("is_reload", false)
        adType = placement.optString("ad_type", "")
        isLoadNShow = placement.optBoolean("is_load_n_show", false)
        isAwaitShow = placement.optBoolean("is_await_show", false)
        isForceShow = placement.optBoolean("is_force_show", false)
        adClose = placement.optBoolean("ad_close", false)
        adMaxNumber = placement.optInt("ad_max_number", 0)
    }

    fun makeCopyOf(placement: AdPlacement){
//        adDeltaTime = placement.adDeltaTime
        adAwaitTime = placement.adAwaitTime
        adShowAt = placement.adShowAt
        adMaxNumber = placement.adMaxNumber
        adType = placement.adType
        isAwaitShow = placement.isAwaitShow
        isReload = false
        isLoadNShow = false
        isForceShow = false
    }

    fun setDefaultAds(id: String, adType: String, adUnitId: String) {
        this.id = id
        this.adType = adType
        this.adUnitId = adUnitId
    }

}
