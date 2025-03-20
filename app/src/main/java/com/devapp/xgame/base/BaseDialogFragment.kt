package com.devapp.xgame.base

import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.OnBackPressedCallback
import androidx.annotation.LayoutRes
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModel
import androidx.navigation.fragment.findNavController
import com.devapp.xgame.R
import com.devapp.xgame.common.checkIfFragmentAttached
import com.devapp.xgame.common.getVersionName
import com.devapp.xgame.utils.firebase.FirebaseAnalyticManager
import com.google.firebase.analytics.FirebaseAnalytics


abstract class BaseDialogFragment<DialogBinding : ViewDataBinding, V : ViewModel> :
    DialogFragment() {

    abstract val viewModel: V

    @get:LayoutRes
    abstract val layoutId: Int

    protected lateinit var binding: DialogBinding
    protected val navController by lazy { findNavController() }
    protected open val isFullscreen: Boolean = true

    protected open val backPressedCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            // Do nothing to disable back press
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = DataBindingUtil.inflate(inflater, layoutId, container, false)
        activity?.onBackPressedDispatcher?.addCallback(viewLifecycleOwner, backPressedCallback)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.apply {
            executePendingBindings()
            lifecycleOwner = viewLifecycleOwner
            binding.initComponents()
            binding.addEvents()
        }
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        isCancelable = false
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.window?.setWindowAnimations(R.style.FadeTransition)
        return dialog
    }

    override fun getTheme(): Int {
        return if (isFullscreen) R.style.DialogFullScreen else R.style.DialogModal
    }

    fun disableBackPress(isBackPress: Boolean) {
        isCancelable = !isBackPress
    }

    protected open fun DialogBinding.initComponents() {}
    protected open fun DialogBinding.addEvents() {}

    open fun onBackPressed() {
        checkIfFragmentAttached {
            navController.navigateUp()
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

    override fun onResume() {
        super.onResume()
        logScreenOn(this::class.java.simpleName)
    }
}