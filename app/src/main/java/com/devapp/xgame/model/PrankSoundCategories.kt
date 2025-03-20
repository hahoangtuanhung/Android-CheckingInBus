package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class PrankSoundCategories(
    @SerializedName("id")
    var id: Int? = null,
    @SerializedName("name")
    var name: String? = null,
    @SerializedName("icon")
    var icon: String? = null,
    @SerializedName("is_reward")
    var isReward: Boolean? = false,
    @SerializedName("is_premium")
    var isPremium: Boolean? = false,
    @SerializedName("list_sound")
    var listSound: List<SoundModel> = ArrayList(),
    var type: Int = 1
)