package com.devapp.xgame.model

import com.google.gson.annotations.SerializedName

data class VoiceChangerAudio(
    @SerializedName("id")
    val id: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("task_status")
    val taskStatus: String? = null,
    @SerializedName("target_file_url")
    val targetFileUrl: String? = null,
)