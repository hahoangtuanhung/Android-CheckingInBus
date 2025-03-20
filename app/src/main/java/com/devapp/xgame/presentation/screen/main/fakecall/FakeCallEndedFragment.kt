package com.devapp.xgame.presentation.screen.main.fakecall

import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentFakeCallEndedBinding
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import com.devapp.xgame.presentation.screen.main.setting.rateapp.DialogRate
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper

class FakeCallEndedFragment :
    BaseFragment<FragmentFakeCallEndedBinding>(FragmentFakeCallEndedBinding::inflate) {
    private val activityViewModel: FakeCallViewModel by activityViewModels()
    override fun FragmentFakeCallEndedBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
        val showRateEnable = PreferenceHelper.getInstance().get(Constants.SHOW_RATE_ENABLE, true)
        if (showRateEnable) {
            val dialog = DialogRate()
            dialog.show(childFragmentManager, "rate_dialog")
            PreferenceHelper.getInstance().setValue(Constants.SHOW_RATE_ENABLE, false)
        }
        activityViewModel.contact.value?.let {
            loadImageFromAsset(
                "messenger/icon/${it.icon}.png",
                imgContact
            )
            it.name?.let { name -> contactName.text = name }
        }

        val countShowFakeCall =
            PreferenceHelper.getInstance().get(Constants.COUNT_SHOW_FAKE_CALL, 0)
        PreferenceHelper.getInstance()
            .setValue(Constants.COUNT_SHOW_FAKE_CALL, countShowFakeCall + 1)
    }

    override fun FragmentFakeCallEndedBinding.initListener() {
        imgBack.setSingleClick {
            logEvent("close_call_ended")
            onBack()
        }
    }

    override fun initObserver() {

    }

    override fun onResume() {
        super.onResume()
        logEvent("call_ended_screen")
    }

    override fun onBack() {
        handleActionAds {
            checkIfFragmentAttached {
                (activity as MainActivity?)?.setStartTimeShowFakeCall()
                if (activityViewModel.actionFromFakeCallDialog) {
                    activityViewModel.actionFromFakeCallDialog = false
                    popToPreviousFragment(R.id.inFakeCallFrm)
                    return@checkIfFragmentAttached
                }
                popToPreviousFragment(R.id.fakeCallWaitFrm)
            }
        }
    }
}