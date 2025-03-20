package com.devapp.xgame.presentation.screen.main.pranksound

import androidx.fragment.app.activityViewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.databinding.FragmentPrankSoundBinding
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.pranksound.adapter.PrankSoundAdapter
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper

class PrankSoundFragment :
    BaseFragment<FragmentPrankSoundBinding>(FragmentPrankSoundBinding::inflate) {
    private val prankSoundViewModel: PrankSoundViewModel by activityViewModels()
    private var adapter: PrankSoundAdapter? = null
    override fun FragmentPrankSoundBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
        adapter = PrankSoundAdapter { prankSound ->
            handleActionRewarded(prankSound.name) {
                logEvent(
                    "pranksound_${
                        prankSound.name?.lowercase()?.trim()?.replace(" ", "_")
                    }_click"
                )

                prankSoundViewModel.prankSoundModel.value = prankSound
                navController.navigate(R.id.prankPlayerFrm)
            }
        }
        binding.rcvMessenger.layoutManager =
            GridLayoutManager(context, 3, GridLayoutManager.VERTICAL, false)
        binding.rcvMessenger.adapter = adapter
        updateList()
    }

    override fun FragmentPrankSoundBinding.initListener() {
        settingImage.setOnClickListener {
            navigateTo(R.id.settingFragment)
        }

        imgClose.setOnClickListener {
            onBack()
        }
    }

    override fun initObserver() {

    }

    private fun updateList() {
        val listRewardedShowed =
            PreferenceHelper.getInstance().get(Constants.LIST_REWARDED_SHOWED, "").lowercase()
        val listRewarded =
            PreferenceHelper.getInstance().get(Constants.CONFIG_CHARACTER_REWARDED, "").lowercase()
        mainViewModel.prankSoundData.value?.let { data ->
            val prankSounds = (activity as MainActivity?)?.getValidPrankSoundData(data) ?: return
            for (item in prankSounds) {
                item.name?.let { name ->
                    item.isReward =
                        listRewarded.contains(name.lowercase()) && !listRewardedShowed.contains(name.lowercase())
                }
            }
            adapter?.submitList(prankSounds)
        }
    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.PRANK_SOUND_SCREEN)
    }
}