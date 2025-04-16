package com.devapp.xgame.presentation.screen.main.ghibli

import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieDrawable
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.common.showToast
import com.devapp.xgame.databinding.FragmentGenerateBinding
import com.devapp.xgame.presentation.screen.main.ghibli.api.GeminiManager
import kotlinx.coroutines.launch

class FragmentGenerate : BaseFragment<FragmentGenerateBinding>(FragmentGenerateBinding::inflate) {
    private val sharedViewModel: SharedGhibliViewModel by activityViewModels()
    private var userPhotoUri: Uri? = null
    private var yourStyleAsset: String? = null
    private var genDone = false
    private var resultImageBase64: String? = null

    override fun FragmentGenerateBinding.initView() {
        userPhotoUri = arguments?.getString("SELECTED_IMAGE")?.let { Uri.parse(it) }
        yourStyleAsset = arguments?.getString("YOUR_STYLE")

        userPhotoUri?.let {
            Glide.with(requireContext())
                .load(userPhotoUri)
                .transform(RoundedCorners(24)) // Bo góc 24 pixel
                .into(binding.imgUserPhoto)
        }

        yourStyleAsset?.let {
            imgYourStyle.loadImageFromAsset(it)
        }

        tvProgress.hide()
        bgProgress.hide()
        progressBar.hide()
        queueInfoLayout.hide()
        animScanGhibli.hide()
    }

    override fun FragmentGenerateBinding.initListener() {
        btnBack.setSingleClick {
            findNavController().navigateUp()
        }

        btnGenerate.setSingleClick {
            tvYourStyle.hide()
            imgYourStyle.hide()
            btnGenerate.hide()

            tvProgress.show()
            bgProgress.show()
            progressBar.show()
            queueInfoLayout.show()
            animScanGhibli.show()

            simulateProgress()
            generateWithGemini()
            binding.animScanGhibli.apply {
                setAnimation(R.raw.anim_scan_ghibli)
                repeatCount = LottieDrawable.INFINITE
                playAnimation()
            }
        }
    }

    override fun initObserver() {}

    private fun FragmentGenerateBinding.simulateProgress() {
        var progress = 0
        val totalSeconds = 30
        var secondsLeft = totalSeconds
        val queueStart = 68
        var queue = queueStart

        progressBar.setProgressCompat(progress, true)
        tvProgress.text = "$progress%"
        tvQueue.text = queue.toString()
        tvTimeRemaining.text = formatTime(secondsLeft)

        val handler = android.os.Handler()
        handler.postDelayed(object : Runnable {
            override fun run() {
                val percent = ((totalSeconds - secondsLeft) * 100) / totalSeconds
                secondsLeft--
                queue--

                if (secondsLeft >= 0) {

                    progressBar.setProgressCompat(percent, true)
                    tvProgress.text = "$percent%"
                    tvQueue.text = queue.coerceAtLeast(0).toString()
                    tvTimeRemaining.text = formatTime(secondsLeft)
                    handler.postDelayed(this, 1000)
                } else {
                    genDone = true
                    tvProgress.text = "100%"

                    val bundle = Bundle().apply {
                        resultImageBase64?.let {
                            putString("RESULT_IMAGE", it)
                        }
                    }
                    findNavController().navigate(R.id.resultFragment, bundle)
                }
            }
        }, 1000)
    }

    //    private fun generateWithGemini() {
//        lifecycleScope.launch {
//            try {
//                val prompt = sharedViewModel.getPrompt()
//                val resultImage = GeminiManager.generateTextToImageBase64(requireContext(), prompt)
//                Handler(Looper.getMainLooper()).postDelayed({
//                    val bundle = Bundle().apply {
//                        putString("RESULT_IMAGE", resultImage)
//                    }
//                    sharedViewModel.setIsSuccess(true)
//                    navController.navigate(R.id.resultFragment, bundle)
//                }, 20000)
//            } catch (e: Exception) {
//                sharedViewModel.setIsSuccess(false)
//                e.printStackTrace()
//                showToast("Lỗi khi tạo ảnh: ${e.message}")
//                findNavController().navigate(R.id.resultFragment)
//            }
//        }
//    }
    private fun generateWithGemini() {

        lifecycleScope.launch {
            try {
                var uri = userPhotoUri
                val prompt = sharedViewModel.getPrompt()
                if (uri == null) {
                    showToast("Vui lòng chọn ảnh trước khi tạo.")
                    sharedViewModel.setIsSuccess(false)
                    return@launch
                }
                resultImageBase64 =
                    GeminiManager.generateImageBase64(requireContext(),uri , prompt)
                sharedViewModel.setIsSuccess(true)
            } catch (e: Exception) {
                sharedViewModel.setIsSuccess(false)
                e.printStackTrace()
                showToast("Lỗi khi tạo ảnh: ${e.message}")
                resultImageBase64 = null
            }
        }
    }

    private fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("00:%02d:%02d", minutes, remainingSeconds)
    }

    fun ImageView.loadImageFromAsset(assetPath: String) {
        val uri = "file:///android_asset/$assetPath"
        Glide.with(this.context).load(uri).into(this)
    }
}
