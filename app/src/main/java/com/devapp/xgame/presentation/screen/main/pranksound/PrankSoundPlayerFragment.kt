package com.devapp.xgame.presentation.screen.main.pranksound

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.SeekBar
import android.widget.SeekBar.OnSeekBarChangeListener
import androidx.fragment.app.activityViewModels
import androidx.media3.common.Player
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadAnimShowMessage
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentPrankSoundPlayerBinding
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.MainViewModel
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.Placement
import java.io.File

class PrankSoundPlayerFragment :
    BaseFragment<FragmentPrankSoundPlayerBinding>(FragmentPrankSoundPlayerBinding::inflate) {
    private val viewmodel: PrankSoundViewModel by activityViewModels()
    private val mainViewmodel: MainViewModel by activityViewModels()
    private var scaleAnim: Animation? = null
    private val handler by lazy { Handler(Looper.getMainLooper()) }
    private var isMediaEnded = false
    private var isDestroyView = false
    private var audioManager: AudioManager? = null
    private var theFirstInit = true

    override fun FragmentPrankSoundPlayerBinding.initView() {
        (activity as? MainActivity)?.let {
            it.hideNativeAd()
            ADSManager.instance.showSpaceAdsCircle(
                it,
                binding.loNativeAd,
                Placement.ADS_SPACE_SOUND.txt
            )
        }

        context?.let { context ->
            scaleAnim = null
            isMediaEnded = false
            isDestroyView = false
            audioManager = null
            theFirstInit = true

            isPlaying = false
            title.text = viewmodel.prankSoundModel.value?.name
            switchLoop.setThumbResource(R.drawable.switch_custom_thumb)
            switchLoop.setTrackResource(R.drawable.switch_custom_track)
            loadImageFromAsset(
                "pranksound/icon/${viewmodel.prankSoundModel.value?.icon}.png",
                imgItem
            )
            viewmodel.prankSoundModel.value?.let {
                val file =
                    File(
                        "${context.getExternalFilesDir(null)}/${Constants.FOLDER_AUDIO_PRANK_SOUND}",
                        "${it.id}.${Constants.WAV_EXTENSION}"
                    )
                val url = if (file.exists()) {
                    file.absolutePath
                } else {
                    "file:///android_asset/pranksound/sound/${it.sound}.mp3"
                }
                Log.d("kkkkkkk", url)
                PlayerInstance.play(url)
            }
            scaleAnim = AnimationUtils.loadAnimation(context, R.anim.scale_up)
            switchLoop.isChecked = true
            PlayerInstance.setLoop(true)
            showLoading(true)
            audioManager = activity?.getSystemService(Context.AUDIO_SERVICE) as AudioManager?
            audioManager?.let {
                seekBar.max = it.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                seekBar.progress = it.getStreamVolume(AudioManager.STREAM_MUSIC)
            }
            imgTapToStart.loadAnimShowMessage(true)
            Handler(Looper.getMainLooper()).postDelayed({
                try {
                    if (isDestroyView) return@postDelayed
                    imgTapToStart.loadAnimShowMessage(false)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, 2000)
        }
    }


    @SuppressLint("ClickableViewAccessibility")
    override fun FragmentPrankSoundPlayerBinding.initListener() {
        dimScreen.setOnTouchListener { _, _ ->
            return@setOnTouchListener true
        }

        imgClose.setSingleClick {
            onBack()
        }

        PlayerInstance.player?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_IDLE -> {

                    }

                    Player.STATE_ENDED -> {
                        isMediaEnded = true
                        handler.removeCallbacksAndMessages(null)
                        if (isDestroyView) return
                        binding.isPlaying = false
                    }

                    Player.STATE_READY -> {
                        if (isDestroyView) return
                        binding.bgImgPlayer.startAnimation(scaleAnim)
                        animBgPlayer()
                        showLoading(false)
                        binding.isPlaying = true
                    }

                    Player.STATE_BUFFERING -> {

                    }
                }
            }
        })

        bgImgPlayer.setSingleClick {
            handlePlayPause()
        }

        imgPlayPause.setSingleClick {
            handlePlayPause()
        }

        switchLoop.setOnCheckedChangeListener { _, isChecked ->
            PlayerInstance.setLoop(isChecked)
        }

        imgVolumeUp.setOnClickListener {
            increaseVolume()
        }

        imgVolumeDown.setOnClickListener {
            decreaseVolume()
        }

        seekBar.setOnSeekBarChangeListener(object : OnSeekBarChangeListener {
            override fun onProgressChanged(
                seekBar: SeekBar?,
                progress: Int,
                fromUser: Boolean
            ) {
                audioManager?.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {

            }

            override fun onStopTrackingTouch(seekBar: SeekBar?) {

            }

        })
    }

    private fun increaseVolume() {
        audioManager?.let {
            val streamType = AudioManager.STREAM_MUSIC
            val currentVolume = it.getStreamVolume(streamType)
            val maxVolume = it.getStreamMaxVolume(streamType)
            if (currentVolume < maxVolume) {
                it.setStreamVolume(streamType, currentVolume + 1, 0)
                binding.seekBar.progress = currentVolume + 1
            }
        }
    }

    private fun showLoading(isShow: Boolean) {
        if (isShow) {
            binding.dotLoader.show()
            binding.dimScreen.show()
        } else {
            binding.dotLoader.hide()
            binding.dimScreen.hide()
        }
    }

    private fun decreaseVolume() {
        audioManager?.let {
            val streamType = AudioManager.STREAM_MUSIC
            val currentVolume = it.getStreamVolume(streamType)
            if (currentVolume > 0) {
                it.setStreamVolume(streamType, currentVolume - 1, 0)
                binding.seekBar.progress = currentVolume - 1
            }
        }
    }

    private fun handlePlayPause() {
        PlayerInstance.player?.isPlaying?.let {
            binding.isPlaying = !it
        }
        animBgPlayer()
        if (isMediaEnded) {
            isMediaEnded = false
            PlayerInstance.player?.seekTo(0)
            PlayerInstance.player?.playWhenReady = true
            return
        }
        PlayerInstance.player?.isPlaying?.let {
            if (it) {
                handler.removeCallbacksAndMessages(null)
            }
            PlayerInstance.player?.playWhenReady = !it
        }
    }

    override fun initObserver() {
        mainViewmodel.changeVolume.observe(viewLifecycleOwner) {
            if (!isDestroyView) {
                audioManager?.let { audioManager ->
                    binding.seekBar.progress =
                        audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                }
            }
        }
    }

    private fun animBgPlayer() {
        handler.postDelayed({
            scaleAnim?.let {
                if (!isDestroyView) {
                    binding.bgImgPlayer.startAnimation(scaleAnim)
                }
            }
            animBgPlayer()
        }, 320)
    }

    override fun onPause() {
        super.onPause()
        PlayerInstance.pause()
        binding.isPlaying = false
        handler.removeCallbacksAndMessages(null)
    }

    override fun onDestroyView() {
        isDestroyView = true
        handler.removeCallbacksAndMessages(null)
        super.onDestroyView()
        PlayerInstance.stop()
    }

    override fun onResume() {
        super.onResume()
        logEvent("prank_sound_player_screen")
        if (theFirstInit) {
            theFirstInit = false
        } else {
            PlayerInstance.player?.play()
            handlePlayPause()
        }
    }

    override fun onBack() {
        PlayerInstance.stop()
        (activity as? MainActivity)?.showNativeAdView()
        super.onBack()
    }

}