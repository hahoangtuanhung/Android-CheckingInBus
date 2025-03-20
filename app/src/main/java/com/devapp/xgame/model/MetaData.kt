package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class MetaData(
    @SerializedName("code")
    val code: Int = 0,
    @SerializedName("message")
    val message: String? = null
)