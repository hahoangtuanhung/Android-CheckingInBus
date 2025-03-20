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
import kotlin.text.get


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
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setWindowAnimations(R.style.FadeTransition)
        return dialog
    }

    override fun getTheme(): Int {
        return R.style.DialogModal
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.executePendingBindings()
        addEvents()
    }

    private fun addEvents() {
        binding.checkedStar = 5
        binding.star1.setOnClickListener {
            binding.checkedStar = 1
            starRate = 1
            binding.imageIllu.setImageResource(R.drawable.ic_rate_1_star)
        }
        binding.star2.setOnClickListener {
            binding.checkedStar = 2
            starRate = 2
            binding.imageIllu.setImageResource(R.drawable.ic_rate_2_star)
        }
        binding.star3.setOnClickListener {
            binding.checkedStar = 3
            starRate = 3
            binding.imageIllu.setImageResource(R.drawable.ic_rate_3_star)
        }
        binding.star4.setOnClickListener {
            binding.checkedStar = 4
            starRate = 4
            binding.imageIllu.setImageResource(R.drawable.ic_rate_4_star)
        }
        binding.star5.setOnClickListener {
            binding.checkedStar = 5
            starRate = 5
            binding.imageIllu.setImageResource(R.drawable.ic_rate_5_star)
        }

        binding.buttonLeft.setOnClickListener {
            try {
                if (!isAdded || context == null) return@setOnClickListener
                dismiss()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        binding.buttonRight.setOnClickListener {
            if (starRate <= 3) {
                context?.sendMail()
            } else {
                val count =
                    PreferenceHelper.getInstance().get(Constants.GAVE_GOOD_RATED, 0)
                PreferenceHelper.getInstance().setValue(Constants.GAVE_GOOD_RATED, count + 1)
                val countGoodRate =
                    PreferenceHelper.getInstance().get(Constants.GAVE_GOOD_RATED, 0)
                if (countGoodRate < 2) {
                    dismiss()
                    return@setOnClickListener
                } else {
                    PreferenceHelper.getInstance().setValue(Constants.RATE_ENABLE, false)
                }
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