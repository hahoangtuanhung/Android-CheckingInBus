package com.devapp.xgame.presentation.screen.main.messenger

import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.databinding.FragmentFakeMessengerBinding
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.messenger.adapter.FakeMessengerAdapter
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper

class FakeMessengerFragment :
    BaseFragment<FragmentFakeMessengerBinding>(FragmentFakeMessengerBinding::inflate) {
    private val viewModel: MessengerViewModel by activityViewModels()
    override fun FragmentFakeMessengerBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
    }

    override fun FragmentFakeMessengerBinding.initListener() {
        settingImage.setOnClickListener {
            navigateTo(R.id.settingFragment)
        }

        imgClose.setOnClickListener {
            onBack()
        }
    }

    var adapter: FakeMessengerAdapter? = null

    override fun initObserver() {
        adapter = FakeMessengerAdapter { conversation ->
            handleActionRewarded(conversation.name) {
                logEvent("mess_${conversation.name.lowercase().trim().replace(" ", "_")}_click")
                viewModel.conversationData.value = conversation
                navigateTo(R.id.textingFrm)
            }
        }
        binding.rcvMessenger.layoutManager =
            GridLayoutManager(context, 3, GridLayoutManager.VERTICAL, false)
        binding.rcvMessenger.adapter = adapter
        updateList()
    }

    private fun updateList() {
        val listRewardedShowed =
            PreferenceHelper.getInstance().get(Constants.LIST_REWARDED_SHOWED, "").lowercase()
        val listRewarded =
            PreferenceHelper.getInstance().get(Constants.CONFIG_CHARACTER_REWARDED, "").lowercase()
        mainViewModel.dataFakeMessenger.value?.let { dataList ->
            val data =
                if (PreferenceHelper.getInstance().get(Constants.IS_SHOW_CELEBRITY, false)) {
                    (activity as MainActivity?)?.getValidFakeMessData(dataList) ?: return
                } else {
                    (activity as MainActivity?)?.getValidFakeMessData(dataList)
                        ?.filter { !it.isFamous } ?: return
                }
            for (item in data) {
                item.name.let { name ->
                    item.isReward =
                        listRewarded.contains(name.lowercase()) && !listRewardedShowed.contains(name.lowercase())
                }
            }
            adapter?.submitList(data)
        }
    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.FAKE_MESS_SCREEN)
    }

}