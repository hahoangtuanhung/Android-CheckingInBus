package com.devapp.xgame.presentation.screen.dialog

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.os.Build
import com.devapp.xgame.R
import com.devapp.xgame.databinding.DialogLoadingBinding


class LoadingDialog {

    companion object {

        private var dialog: InnerLoadingDialog? = null

        fun show(context: Context, title: String = ""): Dialog {
            if (isShowing())
                dismiss()
            val inflater = (context as Activity).layoutInflater
            val binding = DialogLoadingBinding.inflate(inflater)
            dialog = InnerLoadingDialog(context)
            dialog?.setContentView(binding.root)
            run {
                dialog?.show()
            }
            return dialog!!
        }

        fun dismiss() {
            try {
                dialog?.dismiss()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            dialog = null
        }

        fun isShowing(): Boolean {
            return dialog?.isShowing == true
        }

        private fun setColorFilter(drawable: Drawable, color: Int) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                drawable.colorFilter = BlendModeColorFilter(color, BlendMode.SRC_ATOP)
            } else {
                @Suppress("DEPRECATION")
                drawable.setColorFilter(color, PorterDuff.Mode.SRC_ATOP)
            }
        }
    }


    class InnerLoadingDialog(context: Context) : Dialog(context, R.style.LoadingDialog) {
        init {
            window?.decorView?.rootView?.setBackgroundResource(android.R.color.transparent)
            window?.decorView?.setOnApplyWindowInsetsListener { _, insets ->
                insets.consumeSystemWindowInsets()
            }
            setCancelable(false)
        }
    }
}