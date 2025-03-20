package com.devapp.xgame.presentation.screen.main.setting.rateapp

import android.annotation.SuppressLint
import android.app.Dialog
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import com.devapp.xgame.R
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.sendMail
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.DialogRateBinding
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper


class DialogRate : DialogFragment() {
    private lateinit var binding: DialogRateBinding
    private var starRate = 5

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = DataBindingUtil.inflate(inflater, R.layout.dialog_rate, container, false)
        return binding.root
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        isCancelable = true
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setWindowAnimations(R.style.FadeTransition)
        context?.let {
            dialog.window?.statusBarColor = ContextCompat.getColor(it, R.color.black)
        }
        return dialog
    }

    override fun getTheme(): Int {
        return R.style.DialogFullScreen
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.executePendingBindings()
        addEvents()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun addEvents() {
        binding.checkedStar = 5
        binding.star1.setOnClickListener {
            binding.checkedStar = 1
            starRate = 1
        }
        binding.star2.setOnClickListener {
            binding.checkedStar = 2
            starRate = 2
        }
        binding.star3.setOnClickListener {
            binding.checkedStar = 3
            starRate = 3
        }
        binding.star4.setOnClickListener {
            binding.checkedStar = 4
            starRate = 4
        }
        binding.star5.setOnClickListener {
            binding.checkedStar = 5
            starRate = 5
        }

        binding.buttonLeft.setOnClickListener {
            dismiss()
        }

        binding.main.setSingleClick {
            dismiss()
        }

        binding.bg.setOnTouchListener { _, _ ->
            return@setOnTouchListener true
        }

        binding.buttonRight.setOnClickListener {
            if (starRate <= 3) {
                context?.sendMail()
            } else {
                PreferenceHelper.getInstance().setValue(Constants.ActionRate.GAVE_GOOD_RATED, true)
                val appPackageName = activity?.packageName ?: return@setOnClickListener
                try {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("market://details?id=$appPackageName")
                        )
                    )
                } catch (e: ActivityNotFoundException) {
                    startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse("https://play.google.com/store/apps/details?id=$appPackageName")
                        )
                    )
                }
            }
            dismiss()
        }
    }
}

@BindingAdapter("isActivated")
fun View.setValue(isActivated: Boolean) {
    this.isActivated = isActivated
}