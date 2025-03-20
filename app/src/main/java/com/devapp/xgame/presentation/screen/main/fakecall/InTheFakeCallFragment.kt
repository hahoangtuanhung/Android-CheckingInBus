package com.devapp.xgame.presentation.screen.main.fakecall

import android.Manifest
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.Surface
import android.view.TextureView
import android.view.animation.AnimationUtils
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.media3.common.Player
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.setUrl
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentInTheFakeCallBinding
import com.devapp.xgame.helper.CountUpTimer
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallType
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import java.io.File

class InTheFakeCallFragment :
    BaseFragment<FragmentInTheFakeCallBinding>(FragmentInTheFakeCallBinding::inflate) {
    private val fakeCallViewmodel: FakeCallViewModel by activityViewModels()
    private var isFlip = false
    private var countUpTimer: CountUpTimer? = null
    private var isFirstInitPlayer = true
    private var isDestroyView = false
    private var isBack = false
    private val handler by lazy { Handler(Looper.getMainLooper()) }
    private var animType: AnimType = AnimType.NONE

    private val cameraPermission =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { cameraPermission ->
            if (cameraPermission.values.any { it }) {
                startCamera()
                binding.cardView.show()
            }
        }

    override fun FragmentInTheFakeCallBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()

        fakeCallViewmodel.contact.value?.let {
            it.name?.let { contactName ->
                name.text = contactName
                videoCallTopController.contactName.text = contactName
            }

            context?.let { context ->
                animType = if (it.anim?.isEmpty() == true) {
                    loadImageFromAsset("fakecall/thumbcall/${it.thumbnail}.webp", thumbAnim)
                    AnimType.NONE
                } else if (it.anim?.contains(".json") == true) {
                    try {
                        anim.setAnimation("anim/${it.anim}")
                        anim.playAnimation()
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                    AnimType.ANIM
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
                    thumb.setUrl(url)
                    AnimType.GIF
                }
            }
        }
        countUpTimer = object : CountUpTimer(1000000) {
            override fun onTick(totalSecond: Int) {
                val min = (totalSecond % 3600) / 60
                val second = totalSecond % 60
                val time = String.format("%02d:%02d", min, second)
                binding.timer.text = time
            }
        }
        countUpTimer?.start()
        initPlayer()
    }

    private fun initPlayer() {
        binding.dotLoader.show()
        binding.videoView.surfaceTextureListener = object : TextureView.SurfaceTextureListener {
            override fun onSurfaceTextureAvailable(
                surfaceTexture: android.graphics.SurfaceTexture,
                width: Int,
                height: Int
            ) {
                val surface = Surface(surfaceTexture)
                PlayerInstance.player?.setVideoSurface(surface)
                context?.let { context ->
                    fakeCallViewmodel.contact.value?.let {
                        val file =
                            File(
                                "${context.getExternalFilesDir(null)}/${Constants.FOLDER_VIDEO_FAKE_CALL}",
                                "${it.id}.${Constants.MP4_EXTENSION}"
                            )
                        val url = if (file.exists()) {
                            file.absolutePath
                        } else {
                            "${it.video}"
                        }
                        Log.d("kkkkkkkk", "url $url")
                        PlayerInstance.play(url)
                        PlayerInstance.setLoop(true)
                    }
                }
            }

            override fun onSurfaceTextureSizeChanged(
                surfaceTexture: android.graphics.SurfaceTexture,
                width: Int,
                height: Int
            ) {
            }

            override fun onSurfaceTextureDestroyed(surfaceTexture: android.graphics.SurfaceTexture): Boolean {
                PlayerInstance.player?.setVideoSurface(null)
                return true
            }

            override fun onSurfaceTextureUpdated(surfaceTexture: android.graphics.SurfaceTexture) {
            }
        }

        PlayerInstance.player?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_IDLE -> {

                    }

                    Player.STATE_ENDED -> {

                    }

                    Player.STATE_READY -> {
                        if (isDestroyView) return
                        binding.dotLoader.hide()
                    }

                    Player.STATE_BUFFERING -> {

                    }
                }
            }
        })
    }

    override fun FragmentInTheFakeCallBinding.initListener() {
        audioCallController.imgEndCall.setSingleClick {
            logEvent("in_call_audio_ended")
            handleBack()
        }

        videoCallController.imgVideoEnd.setSingleClick {
            logEvent("in_call_facetime_ended")
            handleBack()
        }

        binding.videoCallController.imgVideoCall.setSingleClick {
            logEvent("in_call_switch_audio")
            fakeCallViewmodel.fakeCallType.value = FakeCallType.TYPE_AUDIO
        }

        binding.audioCallController.imgVideoCall.setSingleClick {
            logEvent("in_call_switch_facetime")
            fakeCallViewmodel.fakeCallType.value = FakeCallType.TYPE_VIDEO
        }

        binding.videoCallController.imgCameraFlip.setSingleClick {
            logEvent("in_call_flip")
            isFlip = !isFlip
            startCamera()
        }
    }

    override fun initObserver() {
        fakeCallViewmodel.fakeCallType.observe(viewLifecycleOwner) {
            when (it) {
                FakeCallType.TYPE_VIDEO -> {
                    cameraPermission.launch(arrayOf(Manifest.permission.CAMERA))
                    binding.apply {
                        contactAudioInfo.hide()
                        audioCallController.root.hide()
                        videoCallController.root.show()
                        thumbAnim.clearAnimation()
                        thumbAnim.hide()
                        thumb.hide()
                        bg.hide()
                        bgBottom.hide()
                        bgTop.hide()
                        cardView.show()
                        bgSprunke.hide()
                        anim.hide()
                    }
                }

                FakeCallType.TYPE_AUDIO -> {
                    binding.apply {
                        dotLoader.hide()
                        contactAudioInfo.show()
                        audioCallController.root.show()
                        videoCallController.root.hide()
                        when (animType) {
                            AnimType.NONE -> {
                                val scaleAnimation = AnimationUtils.loadAnimation(context, R.anim.scale_view)
                                thumbAnim.startAnimation(scaleAnimation)
                                thumbAnim.show()
                                thumb.hide()
                                bg.show()
                                bgBottom.hide()
                                bgTop.hide()
                                bgSprunke.hide()
                                anim.hide()
                            }

                            AnimType.ANIM -> {
                                thumbAnim.clearAnimation()
                                thumbAnim.hide()
                                thumb.hide()
                                bg.hide()
                                bgTop.hide()
                                bgBottom.hide()
                                bgSprunke.show()
                                anim.show()
                            }

                            AnimType.GIF -> {
                                thumbAnim.clearAnimation()
                                thumbAnim.hide()
                                thumb.show()
                                bg.hide()
                                bgTop.show()
                                bgBottom.show()
                                bgSprunke.hide()
                                anim.hide()
                            }
                        }
                        cardView.hide()
                    }
                }
            }
        }
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(requireContext())

        cameraProviderFuture.addListener(Runnable {
            // Used to bind the lifecycle of cameras to the lifecycle owner
            val cameraProvider: ProcessCameraProvider = cameraProviderFuture.get()
            // Preview
            val preview = Preview.Builder()
                .build()
                .also {
                    it.setSurfaceProvider(binding.camera.surfaceProvider)
                }
            val imageCapture = ImageCapture.Builder().build()
            // Select back camera as a default
            val cameraSelector = if (isFlip) {
                CameraSelector.DEFAULT_BACK_CAMERA
            } else {
                CameraSelector.DEFAULT_FRONT_CAMERA
            }
            try {
                // Unbind use cases before rebinding
                cameraProvider.unbindAll()
                // Bind use cases to camera
                cameraProvider.bindToLifecycle(
                    this, cameraSelector, preview, imageCapture
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }, ContextCompat.getMainExecutor(requireContext()))
    }

    override fun onResume() {
        super.onResume()
        if (!isFirstInitPlayer && !isBack) {
            PlayerInstance.player?.play()
        }
        isFirstInitPlayer = false
        logEvent("in_call_screen")
    }

    override fun onPause() {
        super.onPause()
        PlayerInstance.pause()
    }

    override fun onBack() {
        handleBack()
    }

    private fun handleBack() {
        PlayerInstance.pause()
        isBack = true
        checkIfFragmentAttached {
            navigateNoAdsTo(R.id.fakeCallEndedFrm)
        }
    }

    override fun onDestroyView() {
        PlayerInstance.stop()
        countUpTimer?.cancel()
        isDestroyView = true
        handler.removeCallbacksAndMessages(null)
        super.onDestroyView()
    }
}

enum class AnimType {
    NONE,
    GIF,
    ANIM
}