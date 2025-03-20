package com.devapp.xgame.presentation.screen.main.fakecall

import android.app.Dialog
import android.net.Uri
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseDialogFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.setUrl
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentFakeCallWaitingBinding
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.MainViewModel
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallType
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import java.io.File

class FakeCallWaitingDialogFragment :
    BaseDialogFragment<FragmentFakeCallWaitingBinding, FakeCallViewModel>() {
    override val viewModel: FakeCallViewModel by activityViewModels()
    override val layoutId: Int = R.layout.fragment_fake_call_waiting
    private val fakeCallViewModel: FakeCallViewModel by activityViewModels()
    private val mainViewModel: MainViewModel by activityViewModels()

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        isCancelable = false
        dialog.window?.setWindowAnimations(R.style.FadeTransition)
        viewModel.contact.value?.let {
            activity?.let { activity ->
                if (it.anim?.contains(".json") == true) {
                    dialog.window?.statusBarColor =
                        ContextCompat.getColor(activity, R.color.color_1A1A1A)
                } else {
                    dialog.window?.statusBarColor =
                        ContextCompat.getColor(activity, R.color.color_492BA5)
                }
            }
        }
        return dialog
    }

    override fun FragmentFakeCallWaitingBinding.initComponents() {
        viewModel.contact.value?.let {
            contactName.text = it.name
            context?.let { context ->
                if (it.anim?.isEmpty() == true) {
                    loadImageFromAsset("fakecall/thumbcall/${it.thumbnail}.webp", thumbAnim)
                    bg.show()
                    val scaleAnimation = AnimationUtils.loadAnimation(context, R.anim.scale_view)
                    thumbAnim.startAnimation(scaleAnimation)
                } else if (it.anim?.contains(".json") == true) {
                    try {
                        anim.setAnimation("anim/${it.anim}")
                        anim.playAnimation()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    anim.show()
                    bgSprunke.show()
                } else {
                    val file =
                        File(
                            "${context.getExternalFilesDir(null)}/${Constants.FOLDER_GIF_CALL_WAITING}",
                            "${it.id}.gif"
                        )
                    val url = if (file.exists()) {
                        file.absolutePath
                    } else {
                        "https://dataresources.online/upload/project/AndroidSpanky/${it.anim}.gif"
                    }
                    bg.hide()
                    thumb.setUrl(url)
                    thumb.show()
                }
            }

        }
        val id = if (viewModel.fakeCallType.value == FakeCallType.TYPE_AUDIO) {
            txtIncoming.text = getString(R.string.txt_incoming_call)
            R.drawable.ic_call
        } else {
            txtIncoming.text = getString(R.string.txt_incoming)
            R.drawable.ic_face_time
        }
        imgAccept.setImageResource(id)
    }

    override fun FragmentFakeCallWaitingBinding.addEvents() {
        imgDecline.setSingleClick {
            if (viewModel.fakeCallType.value == FakeCallType.TYPE_AUDIO) {
                logEvent("call_decline_from_dialog")
            } else {
                logEvent("facetime_decline_from_dialog")
            }
            checkIfFragmentAttached {
                fakeCallViewModel.actionFromFakeCallDialog = false
                (activity as MainActivity?)?.let {
                    it.setStatusNeedDismissFakeCallDialog(false)
                    it.showNoticeFakeCall(mainViewModel.cfShowNoticeFakeCall.showDeltaTime * 1000L)
                    it.setStartTimeShowFakeCall()
                }
                dismiss()
            }
        }

        imgAccept.setSingleClick {
            if (viewModel.fakeCallType.value == FakeCallType.TYPE_AUDIO) {
                logEvent("call_accept_from_dialog")
            } else {
                logEvent("facetime_accept_from_dialog")
            }
            (activity as MainActivity?)?.let { mainActivity ->
                mainActivity.setStatusNeedDismissFakeCallDialog(true)
                navigateScreen()
            }
        }
    }

    private fun navigateScreen() {
        checkIfFragmentAttached {
            if (viewModel.fakeCallType.value == FakeCallType.TYPE_VIDEO) {
                navController.navigate(R.id.action_in_fake_call)
            } else {
                navController.navigate(R.id.action_in_fake_call)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        activity?.let {
            val rawUri = Uri.parse("android.resource://${it.packageName}/${R.raw.ringstone}")
            PlayerInstance.play(rawUri.toString())
            PlayerInstance.setLoop(true)
        }
        logEvent("dialog_fake_call_waiting_screen")
    }

    override fun onPause() {
        super.onPause()
        PlayerInstance.stop()
        PlayerInstance.setLoop(false)
    }
}