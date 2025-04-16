package com.devapp.xgame.base

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.viewbinding.ViewBinding
import com.devapp.xgame.R
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.getVersionName
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.MainViewModel
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.firebase.analytics.FirebaseAnalytics

abstract class BaseFragment<T : ViewBinding>(private val bindingInflater: (LayoutInflater, ViewGroup?, Boolean) -> T) :
    Fragment() {
    val TAG = javaClass.name
    protected lateinit var binding: T
        private set
    protected val navController by lazy { findNavController() }
    val mainViewModel: MainViewModel by activityViewModels()
    private val navOptions =
        NavOptions.Builder().setEnterAnim(R.anim.enter_from_right).setExitAnim(R.anim.exit_to_left)
            .setPopEnterAnim(R.anim.enter_from_left).setPopExitAnim(R.anim.exit_to_right).build()

    protected open val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            onBack()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        binding = bindingInflater.invoke(inflater, container, false)
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, backPressedCallback)
        binding.initView()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.initListener()
        initObserver()
    }

    abstract fun T.initView()

    abstract fun T.initListener()

    abstract fun initObserver()

    open fun onBack() {
        handleActionAds {
            checkIfFragmentAttached {
                findNavController().navigateUp()
            }
        }
    }

    protected fun navigateTo(
        id: Int,
        destinationId: Int = 0,
        inclusive: Boolean = false,
        bundle: Bundle? = null,
        complete: () -> Unit = {}
    ) {
        handleActionAds {
            checkIfFragmentAttached {
                complete.invoke()
                try {
                    val navOptions = if (inclusive) {
                        NavOptions.Builder()
                            .setPopUpTo(destinationId, true)
                            .setEnterAnim(R.anim.enter_from_right)
                            .setExitAnim(R.anim.exit_to_left)
                            .setPopEnterAnim(R.anim.enter_from_left)
                            .setPopExitAnim(R.anim.exit_to_right)
                            .build()
                    } else {
                        NavOptions.Builder()
                            .setEnterAnim(R.anim.enter_from_right)
                            .setExitAnim(R.anim.exit_to_left)
                            .setPopEnterAnim(R.anim.enter_from_left)
                            .setPopExitAnim(R.anim.exit_to_right)
                            .build()
                    }
                    findNavController().navigate(id, bundle, navOptions)
                } catch (e: Exception) {
                    Log.e("Error", "Error: $e")
                    findNavController().navigate(id, bundle, navOptions)
                }
            }
        }
    }

    protected fun navigateInclusiveTo(id: Int, inclusive: Boolean, complete: () -> Unit = {}) {
        handleActionAds {
            checkIfFragmentAttached {
                complete.invoke()
                findNavController().navigate(id, null, navOptions)
            }
        }
    }

    protected fun navigateNoAdsTo(resId: Int) {
        checkIfFragmentAttached {
            findNavController().navigate(resId, null, navOptions)
        }
    }

    protected fun popToPreviousFragment(resID: Int) {
        checkIfFragmentAttached {
            findNavController().popBackStack(resID, true)
        }
    }

    fun handleActionRewarded(name: String?, callback: () -> Unit) {
        activity?.let { activity ->
            name?.also { name ->
                val listRewardedShowed =
                    PreferenceHelper.getInstance().get(Constants.LIST_REWARDED_SHOWED, "")
                        .lowercase()
                val listRewarded =
                    PreferenceHelper.getInstance().get(Constants.CONFIG_CHARACTER_REWARDED, "")
                        .lowercase()

                if (listRewarded.contains(name.lowercase()) && !listRewardedShowed.contains(name.lowercase())) {
                    ADSManager.instance.showRewardAdsCircle(
                        activity, Placement.ADS_REWARD.txt
                    ) { adState ->
                        if (adState == AdState.AD_SHOW_FAIL) {
//                            callback.invoke()
                            activity?.let {
                                Toast.makeText(it, "No ads to show", Toast.LENGTH_SHORT).show()
                            }
                        } else if (adState == AdState.AD_CLOSE) {
                            callback.invoke()
                        } else if (adState == AdState.AD_REWARD_OK) {
                            val listReward = "$listRewardedShowed;${name.lowercase()}"
                            PreferenceHelper.getInstance()
                                .setValue(Constants.LIST_REWARDED_SHOWED, listReward)
                        }
                    }
                    return
                }
            }
            callback.invoke()
        }
    }

    fun handleActionAds(callback: () -> Unit) {
        activity?.let { activity ->
            ADSManager.instance.showFullAdsCircle(
                activity, Placement.ADS_INTER_ALL.txt
            ) { adState ->
                if (adState == AdState.AD_CLOSE || adState == AdState.AD_SHOW_FAIL) {
                    callback()
                }
                if (adState == AdState.AD_IMPRESSION) {
                    (activity as MainActivity?)?.setStatusNeedDismissFakeCallDialog(true)
                }
            }
        }
    }

    fun logEvent(event: String) {
        try {
            val ev = if (context?.getVersionName().isNullOrEmpty()) {
                event
            } else {
                "${event}_${context?.getVersionName()}"
            }
            Log.d("event_", ev)
            FirebaseAnalyticManager.instance.logEvent(ev)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun logScreenOn(screenName: String) {
        context?.let {
            val bundle = Bundle()
            bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
            bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenName)
            FirebaseAnalytics.getInstance(it)
                .logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        }
    }

    fun shouldShowSpranke(): Boolean {
        val preferenceHelper = PreferenceHelper.getInstance()
        val showSprankeAfterTime =
            preferenceHelper.get(Constants.SHOW_SPRANKE_AFTER_TIME, 100000000)
        val countShowFakeCall = preferenceHelper.get(Constants.COUNT_SHOW_FAKE_CALL, 0)
        return countShowFakeCall >= showSprankeAfterTime
    }

    override fun onResume() {
        super.onResume()
        logScreenOn(this::class.java.simpleName)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        backPressedCallback.remove()
    }

}