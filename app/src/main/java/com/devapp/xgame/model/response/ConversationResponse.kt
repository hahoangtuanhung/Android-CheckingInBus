package com.devapp.xgame.model.response

import com.devapp.xgame.model.Conversation
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName

data class ConversationResponse(
    @Expose
    @SerializedName("conversations")
    var conversationsList: List<Conversation>? = null
)
