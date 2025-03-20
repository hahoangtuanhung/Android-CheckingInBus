package com.devapp.xgame.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class Conversation(
    @Expose
    @SerializedName("id")
    var id: String,

    @Expose
    @SerializedName("name")
    var name: String,

    @Expose
    @SerializedName("image")
    var image: String,

    @Expose
    @SerializedName("notification_content")
    var notificationContent: String,

    @Expose
    @SerializedName("video")
    var video: String,

    @Expose
    @SerializedName("anim")
    var anim: String,

    @Expose
    @SerializedName("thumbnail")
    var thumbnail: String,

    @Expose
    @SerializedName("message_user")
    var userMessages: MutableList<Message>,

    @Expose
    @SerializedName("message_bot")
    var botMessages: MutableList<Message>,

    @Expose
    @SerializedName("is_reward")
    var isReward: Boolean? = null,
    val isFamous: Boolean = false

) : Serializable {
    companion object {
        const val SPEAKER_MAN = "speakerman"
        const val TOILET_BOSS = "toilet_boss"
        const val BAN_BAN = "banban"
        const val RONALDO = "ronaldo"
        const val JSOO = "jisoo_black_pink"
        const val TAYLOR_SWIFT = "taylor_swift"
    }
}
