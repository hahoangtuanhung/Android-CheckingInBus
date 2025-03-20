package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class VoiceChangerTask(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("model")
    val model: String? = null,
    @SerializedName("type")
    val type: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("max_retry")
    val maxRetry: Int = 0,
    @SerializedName("deadline")
    val deadline: String? = null,
    @SerializedName("task_id")
    val taskID: String? = null
)