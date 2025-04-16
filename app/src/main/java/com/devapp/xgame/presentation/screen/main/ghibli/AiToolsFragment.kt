package com.devapp.xgame.presentation.screen.main.ghibli

import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentAiToolsBinding

class AiToolsFragment : BaseFragment<FragmentAiToolsBinding>(FragmentAiToolsBinding::inflate) {
    private val sharedViewModel: SharedGhibliViewModel by activityViewModels()

    override fun FragmentAiToolsBinding.initView() {

    }

    override fun FragmentAiToolsBinding.initListener() {
        binding.imgText.setSingleClick {
            sharedViewModel.setStyle("TextToImage")
            navigateTo(R.id.generateTextFragment)
        }
        binding.imgImage.setSingleClick{
            sharedViewModel.setStyle("ImageToImage")
            navigateTo(R.id.generateTextFragment)
        }
    }

    override fun initObserver() {

    }
}