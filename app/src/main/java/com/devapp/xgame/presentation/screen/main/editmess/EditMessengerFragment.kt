package com.devapp.xgame.presentation.screen.main.editmess

import androidx.fragment.app.activityViewModels
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentEditMessageBinding
import com.devapp.xgame.helper.Logs
import com.devapp.xgame.helper.Utility
import com.devapp.xgame.model.EditMessage
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.editmess.adapter.EditMessageAdapter
import com.devapp.xgame.presentation.screen.main.messenger.MessengerViewModel

class EditMessengerFragment :
    BaseFragment<FragmentEditMessageBinding>(FragmentEditMessageBinding::inflate) {
    private val viewModel: MessengerViewModel by activityViewModels()

    private var messagesAdapter: EditMessageAdapter? = null

    override fun FragmentEditMessageBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
        messagesAdapter = EditMessageAdapter({ isQuestion, position, text ->
            viewModel.conversationDataEdited.value?.let { conversationDataEdited ->
                if (isQuestion) {
                    conversationDataEdited.userMessages[position].messageContent = text
                } else {
                    conversationDataEdited.botMessages[position].messageContent = text
                }
            }
        }){ isShow ->
            if (isShow) {
                screenView.show()
            }
            else{
                screenView.hide()
            }
        }

        rcvMessenger.adapter = messagesAdapter
        val editList = mutableListOf<EditMessage>()
        viewModel.conversationData.value?.let {
            viewModel.conversationDataEdited.value = it
            for (i in 0 until it.userMessages.size) {
                editList.add(
                    EditMessage(
                        it.userMessages[i].messageId,
                        it.userMessages[i],
                        it.botMessages[i]
                    )
                )
            }
        }

        messagesAdapter?.submitList(editList)

    }


    override fun FragmentEditMessageBinding.initListener() {
        btnSave.setSingleClick {
            viewModel.conversationData.value = viewModel.conversationDataEdited.value
            onBack()
        }

        imgClose.setOnClickListener {
            onBack()
        }

        screenView.setSingleClick {
            activity?.let {
                Utility.hideKeyboard(it)
                screenView.hide()
            }

        }
    }

    override fun initObserver() {
//            mainViewModel.dataFakeMessenger.observe(viewLifecycleOwner) {
//                val adapter = FakeMessengerAdapter { conversation ->
//                    logEvent("mess_${conversation.name.lowercase().trim().replace(" ", "_")}_click")
//                    viewModel.conversationData.value = conversation
//                    navigateTo(R.id.textingFrm)
//                }
//                binding.rcvMessenger.layoutManager =
//                    GridLayoutManager(context, 3, GridLayoutManager.VERTICAL, false)
//                binding.rcvMessenger.adapter = adapter
//                it?.let {
//                    adapter.submitList(it)
//                }
//            }
    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.FAKE_MESS_SCREEN)
    }

}