package com.devapp.xgame.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Message(
    @Expose
    @SerializedName("message_id")
    var messageId: String,

    @Expose
    @SerializedName("photo_message")
    var photoMessage: String? = null,

    @Expose
    @SerializedName("message_content")
    var messageContent: String,

    @Expose
    @SerializedName("bot_avatar")
    var botAvatar: String? = null,

    @Expose
    @SerializedName("sent_by")
    var sentBy: String
) : Serializable {
    companion object {
        const val USER = "USER"
        const val BOT = "BOT"
    }
}