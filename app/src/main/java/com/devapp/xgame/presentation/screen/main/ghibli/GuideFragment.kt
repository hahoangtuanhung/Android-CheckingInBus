package com.devapp.xgame.presentation.screen.main.ghibli

import android.os.Bundle
import androidx.navigation.fragment.findNavController
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentGuideBinding

class GuideFragment : BaseFragment<FragmentGuideBinding>(FragmentGuideBinding::inflate){
    override fun FragmentGuideBinding.initView() {
    }

    override fun FragmentGuideBinding.initListener() {
        btnContinue.setSingleClick {

            val yourStyle = arguments?.getString("YOUR_STYLE")
            val bundle = Bundle().apply {
                putString("YOUR_STYLE", yourStyle)
            }
            findNavController().navigate(R.id.permissionFragment, bundle)
        }
    }

    override fun initObserver() {
    }

}