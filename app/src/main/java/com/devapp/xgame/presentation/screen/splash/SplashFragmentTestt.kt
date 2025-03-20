package com.devapp.xgame.presentation.screen.splash

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.navigation.NavOptions
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.databinding.FragmentSplashBinding

class SplashFragmentTestt : BaseFragment<FragmentSplashBinding>(FragmentSplashBinding::inflate) {
    private val handler by lazy { Handler(Looper.getMainLooper()) }

    override fun FragmentSplashBinding.initView() {
        handler.postDelayed({
            checkIfFragmentAttached {
                navController.navigate(
                    R.id.action_home,
                    args = null,
                    navOptions = NavOptions.Builder()
                        .setPopUpTo(R.id.splashFragment, true)
                        .build()
                )
            }
        }, 1000)
    }

    override fun FragmentSplashBinding.initListener() {

    }

    override fun initObserver() {

    }

    override fun onDestroyView() {
        super.onDestroyView()
    }

    override fun onDestroy() {
        Log.d("okokokokok", "destroy")
        super.onDestroy()
    }
}