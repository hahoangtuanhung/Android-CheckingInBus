package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class VoiceChanger(
    val id: Int? = null,
    val name: String? = null,
    @SerializedName("model_id")
    val modelId: String? = null,
    val speaker: String? = null,
    @SerializedName("image_url")
    val imageUrl: String? = null,
    var isPremium: Boolean = false,
    var isReward: Boolean = false
)