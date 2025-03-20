package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class SoundModel(
    @SerializedName("id")
    val id: Int? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("category_id")
    val categoryId: Int? = null,
    @SerializedName("icon")
    val icon: String? = null,
    @SerializedName("sound")
    val sound: String? = null,
    @SerializedName("is_reward")
    var isReward: Boolean? = null,
    @SerializedName("is_premium")
    val isPremium: Boolean? = null
)