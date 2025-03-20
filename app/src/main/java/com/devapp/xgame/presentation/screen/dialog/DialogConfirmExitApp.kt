package com.devapp.xgame.presentation.screen.dialog

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.WindowManager
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.DialogExitAppBinding

class DialogConfirmExitApp(private val context: Activity, private val onclickExit: () -> Unit) :
    Dialog(context) {
    private lateinit var binding: DialogExitAppBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DialogExitAppBinding.inflate(layoutInflater)
        setContentView(binding.root)
        window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.WRAP_CONTENT
            )
        }
        setCancelable(true)

        binding.btnCancel.setSingleClick {
            dismiss()
        }
        binding.btnExit.setSingleClick {
            dismiss()
            onclickExit.invoke()
        }
    }

}