package com.devapp.xgame.utils.iaa.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowManager
import android.widget.TextView
import com.devapp.xgame.databinding.DialogLoadAdsBinding

class LoadingShowAds {
    companion object {

        private var dialog: InnerLoadingDialog? = null

        fun show(activity: Activity): Dialog {
            if (isShowing())
                dismiss()
            dialog = InnerLoadingDialog(activity)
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

    }


    class InnerLoadingDialog(context: Context) : Dialog(context) {
        private val handler = Handler(Looper.getMainLooper())
        private var dotCount = 0

        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            val binding = DialogLoadAdsBinding.inflate(layoutInflater)
            setContentView(binding.root)
            window?.apply {
                setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
                )
            }
            setCancelable(false)
            startLoadingDots(binding.textAdsBreak)
        }

        private fun startLoadingDots(textView: TextView) {
            try {
                val runnable = object : Runnable {
                    @SuppressLint("SetTextI18n")
                    override fun run() {
                        dotCount = (dotCount + 1) % 3
                        val dots = ".".repeat(dotCount)
                        textView.text = "AD Break.$dots"
                        handler.postDelayed(this, 250)
                    }
                }
                handler.post(runnable)
            } catch (e: Exception) {
                e.printStackTrace()
            }

        }

        override fun onDetachedFromWindow() {
            handler.removeCallbacksAndMessages(null)
            super.onDetachedFromWindow()
        }
    }
}