package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class Contact(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("name")
    val name: String? = null,
    @SerializedName("number")
    val number: String? = null,
    @SerializedName("icon")
    val icon: String? = null,
    @SerializedName("thumbnail")
    val thumbnail: String? = null,
    @SerializedName("video")
    val video: String? = null,
    @SerializedName("anim")
    val anim: String? = null,
    @SerializedName("is_reward")
    var isReward: Boolean? = null,
    @SerializedName("is_premium")
    val isPremium: Boolean? = null,
    val type: String = ""
)