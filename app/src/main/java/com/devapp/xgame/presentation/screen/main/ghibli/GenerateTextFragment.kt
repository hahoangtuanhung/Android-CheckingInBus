package com.devapp.xgame.presentation.screen.main.ghibli

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.airbnb.lottie.LottieDrawable
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.common.showToast
import com.devapp.xgame.databinding.FragmentGenerateTextBinding
import com.devapp.xgame.presentation.screen.main.ghibli.api.GeminiManager
import kotlinx.coroutines.launch

class GenerateTextFragment :
    BaseFragment<FragmentGenerateTextBinding>(FragmentGenerateTextBinding::inflate) {
    private var selectedAspectRatio: String = "1:1"
    private val sharedViewModel: SharedGhibliViewModel by activityViewModels()
    private var selectedImageUri: Uri? = null
    private var genDone = false
    private var resultImageBase64: String? = null
    private val promptSuggestions = listOf(
        "A flying castle in a sea of clouds",
        "A cozy forest village during sunset",
        "A giant cat bus in a magical city",
        "A peaceful tea house by a waterfall",
        "A futuristic train through a cherry blossom field",
        "A Ghibli-style floating island above the ocean",
        "A small girl and a spirit dragon flying together",
        "A magical bakery in the woods at night"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.getString("SELECTED_IMAGE")?.let {
            selectedImageUri = Uri.parse(it)
        }
    }

    override fun FragmentGenerateTextBinding.initView() {
        binding.root.setOnTouchListener { v, event ->
            binding.edt.clearFocus()
            binding.root.requestFocus()
            binding.hideKeyboard()
            false
        }
        when (sharedViewModel.style.value) {
            "TextToImage" -> {
                uploadImg.hide()
                icUpload.hide()
                tvUp.hide()
                tvProgress.hide()
                bgProgress.hide()
                progressBar.hide()
                queueInfoLayout.hide()
                animScanGhibli.hide()
                imgUserPhoto.hide()
            }

            "ImageToImage" -> {
                tvAiArt.text = "Image To Ghibli"
                frame11.hide()
                frame169.hide()
                frame916.hide()
                square.hide()
                ver.hide()
                hor.hide()
                tvProgress.hide()
                bgProgress.hide()
                progressBar.hide()
                queueInfoLayout.hide()
                animScanGhibli.hide()
                imgUserPhoto.hide()

                selectedImageUri?.let { uri ->
                    imgSelected.setImageURI(uri)
                    imgUserPhoto.setImageURI(uri)
                    imgSelected.show()
                    icUpload.hide()
                    tvUp.hide()
                }
            }
        }
    }

    override fun FragmentGenerateTextBinding.initListener() {
        when (sharedViewModel.style.value) {
            "ImageToImage" -> {
                uploadImg.setSingleClick {
                    // Mở lại GalleryFragment để chọn ảnh mới
                    navController.navigate(R.id.guideGhibliFragment)
                }
                binding.btnGenerate.setSingleClick {
                    shownHide()
                    uploadImg.hide()
                    binding.edt.clearFocus()
                    binding.root.requestFocus()
                    hideKeyboard()
                    genImgToImg()
                }
            }

            "TextToImage" -> {
                frame11.setOnClickListener { setSelectedFrame(R.id.frame_1_1) }
                frame916.setOnClickListener { setSelectedFrame(R.id.frame_9_16) }
                frame169.setOnClickListener { setSelectedFrame(R.id.frame_16_9) }
                binding.btnGenerate.setSingleClick {
                    // show and hide
                    shownHide()
                    binding.edt.clearFocus()
                    binding.root.requestFocus() // ép view khác nhận focus
                    binding.hideKeyboard()
                    genTextToImage()
                }
            }
        }

        icGhibliBack.setSingleClick {
            navController.popBackStack()
        }
        binding.icRandom.setSingleClick {
            val randomPrompt = promptSuggestions.random()
            binding.edt.setText(randomPrompt)
            binding.edt.setSelection(randomPrompt.length)
        }
    }

    override fun initObserver() {}

    private fun setSelectedFrame(selectedId: Int) {
        val unselectedBg = R.drawable.bg_ghibli_unselect
        val selectedBg = R.drawable.bg_ghibli_select

        binding.frame11.setImageResource(if (selectedId == R.id.frame_1_1) selectedBg else unselectedBg)
        binding.frame916.setImageResource(if (selectedId == R.id.frame_9_16) selectedBg else unselectedBg)
        binding.frame169.setImageResource(if (selectedId == R.id.frame_16_9) selectedBg else unselectedBg)

        selectedAspectRatio = when (selectedId) {
            R.id.frame_1_1 -> "1:1"
            R.id.frame_9_16 -> "9:16"
            R.id.frame_16_9 -> "16:9"
            else -> ""
        }
    }

    private fun buildPromptWithAspectRatio(prompt: String, aspectRatio: String): String {
        return when (aspectRatio) {
            "1:1" -> "$prompt (in square format)"
            "16:9" -> "$prompt (in wide landscape format)"
            "9:16" -> "$prompt (in vertical portrait format)"
            else -> prompt
        }
    }

    private fun formatTime(seconds: Int): String {
        val minutes = seconds / 60
        val remainingSeconds = seconds % 60
        return String.format("00:%02d:%02d", minutes, remainingSeconds)
    }

    private fun FragmentGenerateTextBinding.simulateProgress() {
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

    // Call API Image To Image
    private fun genImgToImg() {
        lifecycleScope.launch {
            try {
                val uri = selectedImageUri
                val prompt = binding.edt.text.toString().trim()

                if (uri == null) {
                    showToast("Vui lòng chọn ảnh trước.")
                    return@launch
                }

                if (prompt.isEmpty()) {
                    showToast("Vui lòng nhập mô tả.")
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

    // Call API Text To Image
    private fun genTextToImage() {
        val prompt = binding.edt.text.toString().trim()
        if (prompt.isEmpty()) {
            showToast("Vui lòng nhập mô tả.")
            return
        }
        // chon ti le
        val fullPrompt = buildPromptWithAspectRatio(prompt, selectedAspectRatio)
        lifecycleScope.launch {
            try {
                resultImageBase64 =
                    GeminiManager.generateTextToImageBase64(requireContext(), fullPrompt)
            } catch (e: Exception) {
                e.printStackTrace()
                showToast("Lỗi khi tạo ảnh: ${e.message}")
                resultImageBase64 = null
            }
        }
    }

    private fun FragmentGenerateTextBinding.shownHide() {
        tvProgress.show()
        bgProgress.show()
        progressBar.show()
        queueInfoLayout.show()
        animScanGhibli.show()
        imgUserPhoto.show()
        simulateProgress()
        tvAiArt.text = "Generate"
        imgSelected.hide()
        tvIdea.hide()
        edt.hide()
        frame11.hide()
        frame169.hide()
        frame916.hide()
        hor.hide()
        ver.hide()
        square.hide()
        icRandom.hide()
        btnGenerate.hide()
        animScanGhibli.apply {
            setAnimation(R.raw.anim_scan_ghibli)
            repeatCount = LottieDrawable.INFINITE
            playAnimation()
        }
    }

    fun FragmentGenerateTextBinding.hideKeyboard() {
        val inputMethodManager =
            requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        val currentFocusView = requireActivity().currentFocus ?: View(requireContext())
        inputMethodManager.hideSoftInputFromWindow(currentFocusView.windowToken, 0)
    }
}
