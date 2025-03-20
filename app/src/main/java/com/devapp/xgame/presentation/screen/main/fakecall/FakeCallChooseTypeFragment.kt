package com.devapp.xgame.presentation.screen.main.fakecall

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseDialogFragment
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentFakeCallChooseTypeBinding
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallType
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel

class FakeCallChooseTypeFragment :
    BaseDialogFragment<FragmentFakeCallChooseTypeBinding, FakeCallViewModel>() {
    override val viewModel: FakeCallViewModel by activityViewModels()
    override val layoutId: Int = R.layout.fragment_fake_call_choose_type

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        context?.let {
            dialog.window?.statusBarColor = it.getColor(R.color.status_bar)
            dialog.window?.navigationBarColor = it.getColor(R.color.status_bar)
        }
        return dialog
    }

    override fun FragmentFakeCallChooseTypeBinding.initComponents() {
        viewModel.contact.value?.let {
            loadImageFromAsset(
                "messenger/icon/${it.icon}.png",
                imgContact
            )
            it.name?.let { name -> contactName.text = name }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun FragmentFakeCallChooseTypeBinding.addEvents() {
        imgBack.setSingleClick {
            logEvent("popup_cancel_click")
            checkIfFragmentAttached {
                dismiss()
            }
        }

        imgCall.setSingleClick {
            logEvent("popup_call_click")
            viewModel.fakeCallType.value = FakeCallType.TYPE_AUDIO
            navController.navigate(R.id.action_fake_call_wait)
        }

        imgFaceTime.setSingleClick {
            logEvent("popup_facetime_click")
            viewModel.fakeCallType.value = FakeCallType.TYPE_VIDEO
            navController.navigate(R.id.action_fake_call_wait)
        }

        main.setSingleClick {
            dismiss()
        }

        bg.setOnTouchListener { _, _ ->
            return@setOnTouchListener true
        }
    }

    override fun onResume() {
        super.onResume()
        logEvent("popup_type_call_screen")
    }

}