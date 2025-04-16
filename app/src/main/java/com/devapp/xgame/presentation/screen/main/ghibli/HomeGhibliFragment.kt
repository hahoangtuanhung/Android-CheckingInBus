package com.devapp.xgame.presentation.screen.main.ghibli

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentHomeGhibliBinding
import com.devapp.xgame.presentation.screen.dialog.LoadingDialog.Companion.dismiss

class HomeGhibliFragment : BaseFragment<FragmentHomeGhibliBinding>(FragmentHomeGhibliBinding::inflate) {

    private val sharedViewModel: SharedGhibliViewModel by activityViewModels()

    override fun FragmentHomeGhibliBinding.initView() {
    }

    override fun FragmentHomeGhibliBinding.initListener() {
        imgGhibli.setSingleClick {
            val bundle = Bundle().apply {
                putString("CATEGORY", "ghibli")
            }
            sharedViewModel.setPrompt("ghibli")
            sharedViewModel.setStyle("ImageStyle")
            navigateTo(R.id.listGhibliFragment, bundle = bundle)

        }
        imgAnime.setSingleClick {
            val bundle = Bundle().apply {
                putString("CATEGORY", "anime")
            }
            sharedViewModel.setPrompt("anime")
            sharedViewModel.setStyle("ImageStyle")
            navigateTo(R.id.listGhibliFragment, bundle = bundle)
        }
        imgCartoon.setSingleClick {
            val bundle = Bundle().apply {
                putString("CATEGORY", "cartoon")
            }
            sharedViewModel.setPrompt("cartoon")
            sharedViewModel.setStyle("ImageStyle")
            navigateTo(R.id.listGhibliFragment, bundle = bundle)
        }
        imgDisney.setSingleClick {
            val bundle = Bundle().apply {
                putString("CATEGORY", "disney")
            }
            sharedViewModel.setPrompt("disney")
            sharedViewModel.setStyle("ImageStyle")
            navigateTo(R.id.listGhibliFragment, bundle = bundle)
        }
        icGhibliSetting.setSingleClick {
            navigateTo(R.id.settingFragment)
        }
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    navController.navigate(R.id.homeFragment)
                    dismiss()
                }
            }
        )
    }

    override fun initObserver() {
    }
}

