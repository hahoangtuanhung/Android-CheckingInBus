package com.devapp.xgame.presentation.screen.main.editmess

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.devapp.xgame.model.Conversation
import com.devapp.xgame.model.Message
import javax.inject.Inject

class EditMessengerViewModel @Inject constructor() : ViewModel() {
    val conversationData = MutableLiveData<Conversation>()

    fun getAnswerFromMessage(userMessage: Message): Message? {
        val botMessageList: MutableList<Message>? = conversationData.value?.botMessages
        var botMessage: Message? = null
        if (botMessageList != null) {
            for (i in 0 until botMessageList.size) {
                if (botMessageList[i].messageId == userMessage.messageId) {
                    botMessage = botMessageList[i]
                }
            }
        }
        return botMessage
    }
}