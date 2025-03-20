package com.devapp.xgame.presentation.screen.main.language

import android.app.LocaleManager
import android.os.Build
import android.os.Handler
import android.os.LocaleList
import android.os.Looper
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.content.ContextCompat
import androidx.core.os.LocaleListCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentLanguageBinding
import com.devapp.xgame.di.App
import com.devapp.xgame.helper.Logs
import com.devapp.xgame.model.LanguageModel
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.utils.GlobalStorage
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale


class LanguageFragment :
    BaseFragment<FragmentLanguageBinding>(FragmentLanguageBinding::inflate) {
    private val viewModel: LanguageViewModel by activityViewModels()
    private var hasLanguage: Boolean = false

    override fun FragmentLanguageBinding.initView() {
        lifecycleScope.launch {
            delay(1000)
            App.instance.canShowResume = true
        }

        (activity as? MainActivity)?.let { activity ->
            activity.binding.main.setBackgroundColor(
                ContextCompat.getColor(
                    activity,
                    R.color.white
                )
            )
            activity.hideNativeAd()
            if ((PreferenceHelper.getInstance()
                    .get(Constants.TIME_OPEN, 0) < 2 || !PreferenceHelper.getInstance().get(
                    Constants.IS_SKIP_INTRO,
                    false
                )) && viewModel.actionFromSetting.value == false
            ) {
                ADSManager.instance.loadFullAdsCircle(activity, Placement.ADS_INTER_ALL.txt) {
                    if (!PreferenceHelper.getInstance()
                            .get(Constants.ADS.IS_SHOW_INTER_RESUME, false)
                    ) {
                        ADSManager.instance.loadFullAdsCircle(activity, Placement.ADS_RESUME.txt)
                    }
                }
            }
        }
        if (viewModel.actionFromSetting.value == false) {
            for (languageModel in viewModel.languageList) {
                languageModel.isSelected = false
            }
            topViewRightIcon.hide()
        } else {
            val currentLanguageCode =
                PreferenceHelper.getInstance().get(Constants.LANGUAGE_CODE, "")
            for (languageModel in viewModel.languageList) {
                languageModel.isSelected = currentLanguageCode == languageModel.languageCode
            }
        }
        setUpRCVLanguage()
        showNativeAd(Placement.ADS_SPACE_LANGUAGE.txt)
    }

    override fun FragmentLanguageBinding.initListener() {
        topViewRightIcon.setSingleClick {
            logEvent(Constants.Event.BTN_APPLY)
            val languageCode =
                PreferenceHelper.getInstance().get(Constants.LANGUAGE_CODE, "")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                activity?.getSystemService(LocaleManager::class.java)?.applicationLocales =
                    LocaleList(
                        Locale.forLanguageTag(languageCode)
                    )
            } else {
                val appLocale = LocaleListCompat.forLanguageTags(languageCode)
                AppCompatDelegate.setApplicationLocales(appLocale)
            }
            Handler(Looper.getMainLooper()).postDelayed({
            if (viewModel.actionFromSetting.value == true) {
                navigateNoAdsTo(R.id.homeFakeCallFragment)
                return@postDelayed
            }
            activity?.let {
                ADSManager.instance.showFullAdsCircle(
                    it,
                    Placement.ADS_FULL_LANGUAGE.txt
                ) { adState ->
                    if (adState == AdState.AD_CLOSE || adState == AdState.AD_SHOW_FAIL) {
                        navigateScreen()
                    }
                }
            }
            }, 200)
        }
    }

    private fun navigateScreen() {
        val screenId = if (PreferenceHelper.getInstance()
                .get(Constants.TIME_OPEN, 0) > 1 && PreferenceHelper.getInstance()
                .get(Constants.IS_SKIP_INTRO, false)
        ) R.id.homeFakeCallFragment else R.id.introFragment
        navigateNoAdsTo(screenId)
    }


    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.LANGUAGE_SCREEN)
    }

    override fun initObserver() {

    }

    private fun setUpRCVLanguage() {
        val adapter = LanguageAdapter(::itemClick)
        binding.rcvLanguage.adapter = adapter
        val gridLayoutManager = context?.let { GridLayoutManager(it, 1) } ?: return
        binding.rcvLanguage.layoutManager = gridLayoutManager
        adapter.updateLanguage(viewModel.languageList)
    }

    private fun itemClick(model: LanguageModel) {
        if (!hasLanguage && viewModel.actionFromSetting.value == false) {
            hasLanguage = true
            showNativeAd(Placement.ADS_SPACE_LANGUAGE_2.txt)
            PreferenceHelper.getInstance().setValue(Constants.LANGUAGE_CODE, model.languageCode)
            PreferenceHelper.getInstance().setValue(Constants.LANGUAGE_NAME, model.name)
            for (languageModel in viewModel.languageList) {
                languageModel.isSelected = false
            }
            model.isSelected = true
        } else {
            val currentLanguageCode =
                PreferenceHelper.getInstance().get(Constants.LANGUAGE_CODE, "en")
            if (currentLanguageCode != model.languageCode) {
                PreferenceHelper.getInstance().setValue(Constants.LANGUAGE_CODE, model.languageCode)
                PreferenceHelper.getInstance().setValue(Constants.LANGUAGE_NAME, model.name)
                for (languageModel in viewModel.languageList) {
                    languageModel.isSelected = false
                }
                model.isSelected = true
            }
        }
        binding.topViewRightIcon.show()
    }

    private fun showNativeAd(
        placement: String
    ) {
        activity?.let {
            ADSManager.instance.showSpaceAdsCircle(it, binding.nativeAds, placement)
        }
    }

    override fun onBack() {
        if (viewModel.actionFromSetting.value == true) {
            super.onBack()
        }
    }

}