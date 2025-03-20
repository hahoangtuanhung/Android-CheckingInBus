package com.devapp.xgame.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class EditMessage(
    @Expose
    @SerializedName("id")
    var id: String,

    @Expose
    @SerializedName("message_user")
    var userMessage: Message,

    @Expose
    @SerializedName("message_bot")
    var botMessages: Message
) : Serializable {
    companion object {
        const val SPEAKER_MAN = "speakerman"
        const val TOILET_BOSS = "toilet_boss"
        const val BAN_BAN = "banban"
        const val RONALDO = "ronaldo"
        const val JSOO = "jisoo_black_pink"
        const val TAYLOR_SWIFT = "taylor_swift"
        const val USER = "USER"
        const val BOT = "BOT"
    }
}
