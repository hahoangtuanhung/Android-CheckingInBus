package com.devapp.xgame.presentation.screen.main.fakecall

import android.net.Uri
import android.view.animation.AnimationUtils
import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.setUrl
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentFakeCallWaitingBinding
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallType
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import java.io.File

class FakeCallWaitingFragment :
    BaseFragment<FragmentFakeCallWaitingBinding>(FragmentFakeCallWaitingBinding::inflate) {
    private val viewModel: FakeCallViewModel by activityViewModels()

    override fun FragmentFakeCallWaitingBinding.initView() {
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

    override fun FragmentFakeCallWaitingBinding.initListener() {
        imgDecline.setSingleClick {
            if (viewModel.fakeCallType.value == FakeCallType.TYPE_AUDIO) {
                logEvent("call_decline")
            } else {
                logEvent("facetime_decline")
            }
            onBack()
        }

        imgAccept.setSingleClick {
            if (viewModel.fakeCallType.value == FakeCallType.TYPE_AUDIO) {
                logEvent("call_accept")
            } else {
                logEvent("facetime_accept")
            }
            navigateScreen()
        }
    }

    private fun navigateScreen() {
        if (viewModel.fakeCallType.value == FakeCallType.TYPE_VIDEO) {
            navController.navigate(R.id.action_in_fake_call)
        } else {
            navController.navigate(R.id.action_in_fake_call)
        }
    }

    override fun initObserver() {

    }

    override fun onResume() {
        super.onResume()
        activity?.let {
            val rawUri = Uri.parse("android.resource://${it.packageName}/${R.raw.ringstone}")
            PlayerInstance.play(rawUri.toString())
            PlayerInstance.setLoop(true)
        }
        logEvent("fake_call_waiting_screen")
    }

    override fun onPause() {
        super.onPause()
        PlayerInstance.stop()
        PlayerInstance.setLoop(false)
    }

    override fun onBack() {
        (activity as MainActivity?)?.setStartTimeShowFakeCall()
        super.onBack()
    }
}