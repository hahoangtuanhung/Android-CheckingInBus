package com.devapp.xgame.presentation.screen.main.setting

import android.content.Intent
import androidx.fragment.app.activityViewModels
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.sendMail
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentSettingBinding
import com.devapp.xgame.presentation.screen.main.language.LanguageViewModel
import com.devapp.xgame.presentation.screen.main.setting.rateapp.DialogRate

class SettingFragment : BaseFragment<FragmentSettingBinding>(FragmentSettingBinding::inflate) {
    private val languageViewModel: LanguageViewModel by activityViewModels()

    override fun FragmentSettingBinding.initView() {
        languageViewModel.actionFromSetting.value = true

    }

    override fun FragmentSettingBinding.initListener() {
//        backImage.setSingleClick {
//            checkIfFragmentAttached {
//                navController.navigateUp()
//            }
//        }

        bgRateUs.setSingleClick {
            val dialog = DialogRate()
            dialog.show(childFragmentManager, "rate_dialog")
        }

        bgFeedback.setSingleClick {
            context?.sendMail()
        }

        bgLanguage.setSingleClick {
            navigateTo(R.id.languageFragment)
        }

        bgShare.setSingleClick {
            val appPackageName = activity?.packageName ?: return@setSingleClick
            val shareIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Check out this amazing app: https://play.google.com/store/apps/details?id=$appPackageName"
                )
                type = "text/plain"
            }
            startActivity(Intent.createChooser(shareIntent, "Share app via"))
        }

        bgTermCondition.setSingleClick {
            navController.navigate(R.id.action_web_view)
        }

        bgPrivacy.setSingleClick {
            navController.navigate(R.id.action_web_view)
        }
    }

    override fun initObserver() {

    }
}