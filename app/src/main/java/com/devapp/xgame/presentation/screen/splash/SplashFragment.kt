package com.devapp.xgame.presentation.screen.splash

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.os.CountDownTimer
import android.util.Log
import android.view.View
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.databinding.FragmentSplashBinding
import com.devapp.xgame.di.App
import com.devapp.xgame.helper.Logs
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.utils.firebase.FirebaseRemoteConfigManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.GoogleMobileAdsConsentManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper

class SplashFragment : BaseFragment<FragmentSplashBinding>(FragmentSplashBinding::inflate) {
    companion object {
        private const val COUNTER_TIME = 10L
    }

    private var timer: CountDownTimer? = null
    private var secondsRemaining: Long = 0L
    private var maxWaitTime = 12L

    private var isLoadAds = false

    private lateinit var googleMobileAdsConsentManager: GoogleMobileAdsConsentManager
    private fun showConsent(complete: () -> Unit) {
        activity?.let { activity ->
            googleMobileAdsConsentManager = GoogleMobileAdsConsentManager.getInstance(activity)
            googleMobileAdsConsentManager.gatherConsent(activity) { error ->
                if (error != null) {
                    // Consent not obtained in current session.
                    Log.d(TAG, "${error.errorCode}: ${error.message}")
                }
                complete.invoke()
            }
        }
    }


    override fun FragmentSplashBinding.initView() {
        (activity as? MainActivity)?.hideNativeAd()
        PreferenceHelper.getInstance().setValue(Constants.OPEN_SPLASH_LOADED, false)
        PreferenceHelper.getInstance().setValue(Constants.NATIVE_INTRO_LOADED, false)
        PreferenceHelper.getInstance().setValue(Constants.NT_LANGUAGE_LOADED, false)
        animateZoomWithAlpha(binding.icon)
        showConsent {
            maxWaitTime = PreferenceHelper.getInstance().get(Constants.MAX_AWAIT_TIME, 8).toLong()
            splashProgressBar.max = maxWaitTime.toInt()
            createTimer(maxWaitTime)

            Logs.b("splash init")
            activity?.let { activity ->
                FirebaseRemoteConfigManager.instance.fetchRemoteConfig(activity) {
                    ADSManager.instance.initConfig()
                    ADSManager.instance.loadFullAdsCircle(activity, Placement.ADS_SPLASH.txt) {
                        if (it) {
                            Log.d("nnnnnnnnn", "open splash loaded")
                            PreferenceHelper.getInstance()
                                .setValue(Constants.OPEN_SPLASH_LOADED, true)
                            Logs.b(
                                "aaa ${
                                    PreferenceHelper.getInstance()
                                        .get(Constants.OPEN_SPLASH_LOADED, false)
                                }"
                            )
                        }
//                        ADSManager.instance.showSpaceAdsCircle(
//                            activity, binding.viewBanner, Placement.ADS_SPACE_SPLASH.txt
//                        ) { adState ->
//                            initAds()
//                        }
                    }
                }
            }
        }
    }

    private fun initAds() {
        context?.let { context ->
            if (PreferenceHelper.getInstance().get(Constants.IS_SKIP_LANGUAGE, false)) {
                PreferenceHelper.getInstance().setValue(Constants.NT_LANGUAGE_LOADED, true)
                if (PreferenceHelper.getInstance().get(Constants.IS_SKIP_INTRO, false)) {
                    App.instance.isPassIntro = true
                    //load inter all
                    ADSManager.instance.loadFullAdsCircle(
                        context, Placement.ADS_INTER_ALL.txt
                    ) {
                        //load inter all native double
                        ADSManager.instance.loadSpaceAdsCircle(
                            context, Placement.ADS_INTER_ALL_NATIVE.txt
                        ) {
                            //load resume
                            if (!PreferenceHelper.getInstance()
                                    .get(Constants.ADS.IS_SHOW_INTER_RESUME, false)
                            ) {
                                ADSManager.instance.loadFullAdsCircle(
                                    context, Placement.ADS_RESUME.txt
                                )
                            }
                        }
                    }
                } else {
                    val idIntro3 = if (PreferenceHelper.getInstance()
                            .get(Constants.ADS.IS_SHOW_INTRO_3, false)
                    ) {
                        Placement.ADS_NT_FULL_INTRO.txt
                    } else {
                        Placement.ADS_FULL_INTRO.txt
                    }

                    ADSManager.instance.loadFullAdsCircle(
                        context, idIntro3
                    ) { success ->
                        if (success) {
                            PreferenceHelper.getInstance()
                                .setValue(Constants.NATIVE_INTRO_LOADED, true)
                        }
                        //load native intro
                        ADSManager.instance.loadSpaceAdsCircle(
                            context, Placement.ADS_SPACE_INTRO.txt
                        )
                    }
                }
            } else {
                ADSManager.instance.loadSpaceAdsCircle(
                    context, Placement.ADS_SPACE_LANGUAGE.txt
                ) {
                    PreferenceHelper.getInstance().setValue(Constants.NT_LANGUAGE_LOADED, true)
                    //load native language 2
                    ADSManager.instance.loadSpaceAdsCircle(
                        context, Placement.ADS_SPACE_LANGUAGE_2.txt
                    ) {
                        //skip intro
                        if (PreferenceHelper.getInstance().get(Constants.IS_SKIP_INTRO, false)) {
                            App.instance.isPassIntro = true
                            //load inter all
                            ADSManager.instance.loadFullAdsCircle(
                                context, Placement.ADS_INTER_ALL.txt
                            ) {
                                //load inter all native double
                                ADSManager.instance.loadSpaceAdsCircle(
                                    context, Placement.ADS_INTER_ALL_NATIVE.txt
                                ) {
                                    //load resume
                                    if (!PreferenceHelper.getInstance()
                                            .get(Constants.ADS.IS_SHOW_INTER_RESUME, false)
                                    ) {
                                        ADSManager.instance.loadFullAdsCircle(
                                            context, Placement.ADS_RESUME.txt
                                        )
                                    }
                                }
                            }
                        } else {
                            val idIntro3 = if (PreferenceHelper.getInstance()
                                    .get(Constants.ADS.IS_SHOW_INTRO_3, false)
                            ) {
                                Placement.ADS_NT_FULL_INTRO.txt
                            } else {
                                Placement.ADS_FULL_INTRO.txt
                            }

                            ADSManager.instance.loadFullAdsCircle(
                                context, idIntro3
                            ) { success ->
                                if (success) {
                                    PreferenceHelper.getInstance()
                                        .setValue(Constants.NATIVE_INTRO_LOADED, true)
                                }
                                //load native intro
                                ADSManager.instance.loadSpaceAdsCircle(
                                    context, Placement.ADS_SPACE_INTRO.txt
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun animateZoomWithAlpha(view: View) {
        val scaleX = ObjectAnimator.ofFloat(view, View.SCALE_X, 0f, 1f)
        val scaleY = ObjectAnimator.ofFloat(view, View.SCALE_Y, 0f, 1f)
        val alpha = ObjectAnimator.ofFloat(view, View.ALPHA, 0f, 1f)
        val animatorSet = AnimatorSet()
        animatorSet.playTogether(scaleX, scaleY, alpha)
        animatorSet.duration = 2000
        animatorSet.start()
    }

    private fun createTimer(counterTime: Long) {
        Logs.b("createTimer")
        timer = object : CountDownTimer(counterTime * 1000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                try {
                    secondsRemaining = millisUntilFinished / 1000
                    binding.splashProgressBar.show()
                    binding.splashProgressBar.setProgress(
                        (maxWaitTime - secondsRemaining).toInt(), true
                    )
                    if (secondsRemaining < PreferenceHelper.getInstance()
                            .get(Constants.MIN_AWAIT_TIME, 6)
                    ) return
                    val isOpenLoaded =
                        PreferenceHelper.getInstance().get(Constants.OPEN_SPLASH_LOADED, false)
                    val isNTLanguageLoaded =
                        PreferenceHelper.getInstance().get(Constants.NT_LANGUAGE_LOADED, false)

//                    if (isNTLanguageLoaded && isOpenLoaded) {
//                        showOpenSplash()
//                    }
                    Logs.b("secondsRemaining - $secondsRemaining")

                } catch (e: Exception) {
                    Logs.b("secondsRemaining - ${e.message}")
                }
            }

            override fun onFinish() {
                activity?.let {
                    showOpenSplash()
                }
            }
        }
        timer?.start()
    }

    private fun showOpenSplash() {
        App.instance.canShowResume = false
        activity?.let { activity ->
            ADSManager.instance.showFullAdsCircle(
                activity, Placement.ADS_SPLASH.txt
            ) { adState ->
                timer?.cancel()
                if (adState == AdState.AD_CLOSE || adState == AdState.AD_SHOW_FAIL) {
                    navigateScreen()
                }
            }
        }
    }

    private var isNavigate = false
    private fun navigateScreen() {
        timer?.cancel()
        if (isNavigate) return
        isNavigate = true
//        val screenId = if (PreferenceHelper.getInstance()
//                .get(Constants.TIME_OPEN, 0) > 1 && PreferenceHelper.getInstance()
//                .get(Constants.IS_SKIP_LANGUAGE, false)
//        ) R.id.homeFakeCallFragment else R.id.languageFragment
        var screenId = R.id.homeFakeCallFragment
        if (PreferenceHelper.getInstance()
                .get(Constants.TIME_OPEN, 0) > 1 && PreferenceHelper.getInstance()
                .get(Constants.IS_SKIP_LANGUAGE, false)
        ) {
            if (PreferenceHelper.getInstance()
                    .get(Constants.TIME_OPEN, 0) > 1 && PreferenceHelper.getInstance()
                    .get(Constants.IS_SKIP_INTRO, false)
            ) {
                screenId = R.id.homeFakeCallFragment
            } else {
                screenId = R.id.introFragment
            }
        } else {
            screenId = R.id.languageFragment
        }


        checkIfFragmentAttached {
            findNavController().navigate(
                screenId,
                null,
                navOptions = NavOptions.Builder().setPopUpTo(R.id.splashFragment, true)
                    .setEnterAnim(R.anim.enter_from_right).setExitAnim(R.anim.exit_to_left)
                    .setPopEnterAnim(R.anim.enter_from_left).setPopExitAnim(R.anim.exit_to_right)
                    .build()
            )
        }
    }

    override fun FragmentSplashBinding.initListener() {
    }

    override fun initObserver() {

    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.SPLASH_SCREEN)
    }

    override fun onBack() {

    }

}