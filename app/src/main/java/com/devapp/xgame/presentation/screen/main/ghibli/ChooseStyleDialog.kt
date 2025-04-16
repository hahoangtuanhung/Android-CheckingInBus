package com.devapp.xgame.presentation.screen.main.ghibli

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.findNavController
import com.devapp.xgame.R
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.databinding.FragmentChooseStyleDialogBinding

class ChooseStyleDialog(private val imagePath: String) : DialogFragment() {

    private var _binding: FragmentChooseStyleDialogBinding? = null
    private val binding get() = _binding!!

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = Dialog(requireContext(), R.style.RoundedDialog)
        _binding = FragmentChooseStyleDialogBinding.inflate(LayoutInflater.from(context))
        dialog.setContentView(binding.root)

        binding.btnClose.setOnClickListener { dismiss() }
        loadImageFromAsset(imagePath, binding.imgPreview)

        binding.btnChoose.setOnClickListener {
            // chuyen anh dc chon qua fragment tiep theo
            val bundle = Bundle().apply {
                putString("YOUR_STYLE", imagePath)
            }
            findNavController().navigate(R.id.guideGhibliFragment, bundle)
            dismiss()
        }
        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.7).toInt(),  // 70% chiều rộng
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
