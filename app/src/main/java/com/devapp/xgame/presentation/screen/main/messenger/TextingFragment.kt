package com.devapp.xgame.presentation.screen.main.messenger

import android.content.Context
import android.net.Uri
import android.view.View
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentTextingBinding
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.model.Message
import com.devapp.xgame.model.Message.Companion.BOT
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallType
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import com.devapp.xgame.presentation.screen.main.messenger.adapter.FakeMessagesAdapter
import com.devapp.xgame.presentation.screen.main.messenger.adapter.FakeMessagesSenderAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TextingFragment : BaseFragment<FragmentTextingBinding>(FragmentTextingBinding::inflate),
    FakeMessagesSenderAdapter.ISendMessageCallBack {
    private val messengerViewModel: MessengerViewModel by activityViewModels()
    private val fakeCallViewModel: FakeCallViewModel by activityViewModels()

    private var messagesAdapter: FakeMessagesAdapter? = null
    private var messagesSenderAdapter: FakeMessagesSenderAdapter? = null
    private var isTyping = false

    override fun FragmentTextingBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
        title.text = messengerViewModel.conversationData.value?.name
        binding.resetMessages.hide()
        messagesAdapter = FakeMessagesAdapter()
        messagesSenderAdapter = FakeMessagesSenderAdapter(this@TextingFragment)
        context?.let {
            binding.rcvMessages.layoutManager =
                SafeLinearLayoutManager(it, LinearLayoutManager.VERTICAL)
            binding.rcvSender.layoutManager =
                SafeLinearLayoutManager(it, LinearLayoutManager.VERTICAL)
        }
        binding.rcvMessages.adapter = messagesAdapter
        binding.rcvSender.adapter = messagesSenderAdapter
        binding.rcvSender.isMotionEventSplittingEnabled = false

        messengerViewModel.conversationData.value?.let {
            messagesAdapter?.loadMessage(
                Message(
                    messageId = "first_message",
                    botAvatar = it.image,
                    messageContent = messengerViewModel.getFirstMessageOfConversation(it.id),
                    photoMessage = null,
                    sentBy = BOT
                )
            )
            messagesSenderAdapter?.addMessages(it.userMessages)
            messengerViewModel.setContact(it)
        }
    }

    override fun FragmentTextingBinding.initListener() {
        ivEdit.setSingleClick {
            navigateTo(R.id.editMessengerFragment)
        }

        imgClose.setSingleClick {
            onBack()
        }
        icCall.setSingleClick {
            fakeCallViewModel.contact.value = messengerViewModel.getContact()
            fakeCallViewModel.fakeCallType.value = FakeCallType.TYPE_VIDEO
            navController.navigate(R.id.action_fake_call_wait)
        }

        resetMessages.setSingleClick {
            if (isTyping) {
                return@setSingleClick
            }
            binding.resetMessages.hide()
            binding.layoutSender.show()
            messengerViewModel.conversationData.value?.let {
                messagesAdapter?.removeAllMessage()
                messagesAdapter?.loadMessage(
                    Message(
                        messageId = "first_message",
                        botAvatar = it.image,
                        messageContent = messengerViewModel.getFirstMessageOfConversation(it.id),
                        photoMessage = null,
                        sentBy = BOT
                    )
                )
                messagesSenderAdapter?.addMessages(it.userMessages)
            }
        }
    }

    override fun initObserver() {

    }

    override fun onPause() {
        super.onPause()
        PlayerInstance.pause()
    }

    override fun onSendMessage(message: Message, isSendAllMessage: Boolean) {
        if (isSendAllMessage) {
            binding.resetMessages.visibility = View.VISIBLE
            binding.layoutSender.hide()
        }
        else{
            binding.layoutSender.show()
        }
        if (isTyping) return
        isTyping = true
        messagesSenderAdapter?.setTyping(true)
        activity?.runOnUiThread {
            messagesAdapter?.loadMessage(message)
            messagesAdapter?.itemCount?.let { binding.rcvMessages.smoothScrollToPosition(it) }
        }
        val answerReplyBySkibidi = messengerViewModel.getAnswerFromMessageIsSent(message)
        messagesAdapter?.loadMessage(
            Message(
                messageId = "typing",
                messageContent = "Typing...",
                botAvatar = message.botAvatar,
                sentBy = BOT
            )
        )
        activity?.let {
            val rawUri = Uri.parse("android.resource://${it.packageName}/${R.raw.typing}")
            PlayerInstance.play(rawUri.toString())
        }
        lifecycleScope.launch(Dispatchers.Main) {
            delay(2000)
            PlayerInstance.pause()
            messagesAdapter?.removeMessage()
            lifecycleScope.launch(Dispatchers.Main) {
                if (answerReplyBySkibidi != null) {
                    try {
                        messagesAdapter?.loadMessage(answerReplyBySkibidi)
                        messagesAdapter?.itemCount?.let {
                            binding.rcvMessages.smoothScrollToPosition(
                                it
                            )
                        }
                        isTyping = false
                        messagesSenderAdapter?.setTyping(false)
                    } catch (e: Exception) {
                        e.message
                    }
                }
            }
        }
    }

    inner class SafeLinearLayoutManager(context: Context, orientation: Int) :
        LinearLayoutManager(context, orientation, false) {

        override fun scrollToPosition(position: Int) {
            try {
                super.scrollToPosition(position)
            } catch (e: IndexOutOfBoundsException) {
                e.printStackTrace()
            }
        }

        override fun onLayoutChildren(
            recycler: RecyclerView.Recycler?,
            state: RecyclerView.State?
        ) {
            try {
                super.onLayoutChildren(recycler, state)
            } catch (e: IndexOutOfBoundsException) {
                e.printStackTrace()
            }
        }

        override fun smoothScrollToPosition(
            recyclerView: RecyclerView?, state: RecyclerView.State?,
            position: Int
        ) {
            try {
                super.smoothScrollToPosition(recyclerView, state, position)
            } catch (e: IndexOutOfBoundsException) {
                e.printStackTrace()
            }
        }
    }

}