package com.devapp.xgame.presentation.screen.main.messenger

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devapp.xgame.model.Contact
import com.devapp.xgame.model.Conversation
import com.devapp.xgame.model.Message
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessengerViewModel @Inject constructor() : ViewModel() {
    val conversationData = MutableLiveData<Conversation>()
    val conversationDataEdited = MutableLiveData<Conversation>()

    private var contact: Contact? = null
    fun getAnswerFromMessageIsSent(userMessage: Message): Message? {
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

    fun getFirstMessageOfConversation(id: String): String {
        return when (id) {
            Conversation.SPEAKER_MAN -> {
                "Hello my dear friend!"
            }

            Conversation.TOILET_BOSS -> {
                "Hello my dear friend!"
            }

            Conversation.BAN_BAN -> {
                "Hello my dear friend!"
            }

            Conversation.RONALDO -> {
                "Hi, I'm Ronaldo. Nice to meet you!"
            }

            Conversation.JSOO -> {
                "Hi, I'm Jsoo from BlackPink Band"
            }

            Conversation.TAYLOR_SWIFT -> {
                "Hi, I'm Taylor Swift. Nice to meet you!"
            }

            else -> {
                "Hello, What's up"
            }
        }
    }

    fun getFirstAvtOfConversation(id: String): String {
        return when (id) {
            Conversation.SPEAKER_MAN -> {
                "skibidi_toliet_5"
            }

            Conversation.TOILET_BOSS -> {
                "skibidi_toliet_6"
            }

            Conversation.BAN_BAN -> {
                "ban_ban"
            }

            Conversation.RONALDO -> {
                "CristianoRonaldo"
            }

            Conversation.JSOO -> {
                "JisooBlackPink"
            }

            Conversation.TAYLOR_SWIFT -> {
                "TaylorSwift"
            }

            else -> {
                ""
            }
        }
    }

    fun setContact(conversation: Conversation) {
        viewModelScope.launch(Dispatchers.IO) {
            contact = Contact(
                id = conversation.id,
                icon = conversation.image,
                thumbnail = conversation.thumbnail,
                number = "123456789",
                name = conversation.name,
                video = conversation.video,
                anim = conversation.anim
            )
        }
    }

    fun getContact(): Contact? {
        return this.contact
    }
}