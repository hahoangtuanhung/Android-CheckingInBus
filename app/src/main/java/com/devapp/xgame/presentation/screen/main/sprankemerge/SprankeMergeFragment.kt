package com.devapp.xgame.presentation.screen.main.sprankemerge

import android.animation.Animator
import android.animation.ObjectAnimator
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import androidx.lifecycle.lifecycleScope
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentSprankeMergeBinding
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.model.PairCharacter
import com.devapp.xgame.presentation.MainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SprankeMergeFragment :
    BaseFragment<FragmentSprankeMergeBinding>(FragmentSprankeMergeBinding::inflate) {
    private var isDestroyView = false
    private var listAllCharacters = listOf<String>()
    private var isStopRandom = false
    private var delayRandomTime = 80L

    override fun FragmentSprankeMergeBinding.initView() {
        (activity as? MainActivity)?.showNativeAd()
        delayRandomTime = 80L
        isDestroyView = false
        isStopRandom = false
        btnStart.isEnabled = true
        listAllCharacters = getThumbsFromAssets()
        randomCharacters()
    }

    override fun FragmentSprankeMergeBinding.initListener() {
        btnStart.setSingleClick {
            lifecycleScope.launch {
                activity?.let {
                    val rawUri =
                        Uri.parse("android.resource://${it.packageName}/${R.raw.spranke_merge}")
                    PlayerInstance.play(rawUri.toString())
                    PlayerInstance.setLoop(false)
                }
                btnStart.isEnabled = false
                btnStart.setImageResource(R.drawable.ic_start_disable)
                delayRandomTime = 50
                delay(1500)
                delayRandomTime = 205
                delay(800)
                delayRandomTime = 375
                delay(700)
                delayRandomTime = 400
                delay(500)
                isStopRandom = true
                delay(500)
                val pairCharacter = getPairCharacter()
                loadImageFromAsset(
                    "sprankemerge/thumb/${pairCharacter?.mainCharacter?.thumb}.webp",
                    binding.mainCharacterBg
                )
                loadImageFromAsset(
                    "sprankemerge/thumb/${pairCharacter?.mergeCharacter?.thumb}.webp",
                    binding.mergeCharacterBg
                )
                mainViewModel.urlSprankeMerge = pairCharacter?.mergeCharacter?.video ?: ""

                btnStart.hide()
                fadeView(bgBeforeMerge, false)
                animResult.setAnimation(R.raw.anim_merge)
                animResult.playAnimation()
                fadeView(animResult, true)
                btnResult.show()
                context?.let {
                    vibrateDevice(it)
                }
                animResult.addAnimatorListener(object : Animator.AnimatorListener {
                    override fun onAnimationStart(animation: Animator) {

                    }

                    override fun onAnimationEnd(animation: Animator) {
                        if (isDestroyView) return
                        fadeView(animResultEnd, true, 50f, 300L)
                    }

                    override fun onAnimationCancel(animation: Animator) {

                    }

                    override fun onAnimationRepeat(animation: Animator) {

                    }

                })
            }
        }

        btnResult.setSingleClick {
            navigateTo(R.id.sprankeMergeResultFrm)
        }

        imgClose.setSingleClick {
            onBack()
        }
    }

    private fun vibrateDevice(context: Context, duration: Long = 2000) {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(VibratorManager::class.java)
            vibratorManager.defaultVibrator
        } else {
            context.getSystemService(Vibrator::class.java)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val vibrationEffect =
                VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
            vibrator.vibrate(vibrationEffect)
        } else {
            vibrator.vibrate(duration)
        }
    }

    private fun fadeView(view: View, isShow: Boolean, alpha: Float = 0f, duration: Long = 1000L) {
        try {
            if (isShow) {
                if (isDestroyView) return
                view.visibility = View.VISIBLE
                ObjectAnimator.ofFloat(view, "alpha", alpha, 1f).apply {
                    this.duration = duration
                    start()
                }
            } else {
                ObjectAnimator.ofFloat(view, "alpha", 1f, alpha).apply {
                    this.duration = duration
                    start()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    override fun initObserver() {

    }

    private fun randomCharacters() {
        if (listAllCharacters.isEmpty()) {
            return
        }
        lifecycleScope.launch {
            delay(delayRandomTime)
            if (isStopRandom) return@launch
            loadImageFromAsset(
                "sprankemerge/thumb/${listAllCharacters.random()}",
                binding.mainCharacterBg
            )
            loadImageFromAsset(
                "sprankemerge/thumb/${listAllCharacters.random()}",
                binding.mergeCharacterBg
            )
            randomCharacters()
        }
    }

    private fun getPairCharacter(): PairCharacter? {
        if (mainViewModel.listCharactersRandom.isEmpty()) {
            return null
        }
        return mainViewModel.getCharacterRandom()
    }

    private fun getThumbsFromAssets(): List<String> {
        return try {
            context?.assets?.list("sprankemerge/thumb")?.toList() ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.SPRANKE_MERGE_SCREEN)
    }

    override fun onPause() {
        super.onPause()
        PlayerInstance.pause()
    }

    override fun onDestroyView() {
        isDestroyView = true
        super.onDestroyView()
    }

}
