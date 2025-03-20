package com.devapp.xgame.utils.iaa.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.Log
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.lifecycleScope
import com.devapp.xgame.R
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.DialogNativeAdFullBinding
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.supports.setViewSize
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class NativeFullDialogFragment : DialogFragment(), View.OnClickListener {
    private val TAG = javaClass.name

    private lateinit var mContext: Context
    private lateinit var mBinding: DialogNativeAdFullBinding

    private var isBackPress = true

    private var isCounting: Boolean = false
    private var isSplash: Boolean = false
    private var nativeAd: Any? = null
    private var onClose: (() -> Unit)? = null
    var isClicked = false


    override fun onClick(v: View) {
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.DialogFullScreen)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = DialogNativeAdFullBinding.inflate(layoutInflater, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        dialog?.setCanceledOnTouchOutside(false)
        customBackPress()
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setWindowAnimations(R.style.FadeTransition)
        activity?.let {
            dialog?.window?.statusBarColor = ContextCompat.getColor(
                it, R.color.black
            )
        }
    }

    private fun customBackPress() {
        // Custom the back button while the dialog is showing
        // Call on onResume in previous version
        dialog?.setOnKeyListener { _: DialogInterface?, keyCode: Int, _: KeyEvent? ->
            // Handle the back button press as needed: dismiss or perform some other action
            if (isBackPress) dismiss()
            keyCode == KeyEvent.KEYCODE_BACK
        }
    }

    fun initView() {
        activity?.let {
            (nativeAd as? NativeAd)?.let { native ->
                val nativeAdView = populateNativeAdViewFull(it, native)
                mBinding.viewAds.apply {
                    nativeAdView.layoutParams = FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
                    )
                    removeAllViews()
                    addView(nativeAdView)
                }
            }
        }
        disableBackPress()
        mBinding.ivClose.visibility = View.GONE
        mBinding.btnClose.visibility = View.GONE


    }

    override fun onResume() {
        super.onResume()
        if (!isCounting) startCountdown()
        if (isClicked) {
            PreferenceHelper.getInstance().setValue(Constants.THE_FIRST_SHOW_NT_FULL, false)
            val count = PreferenceHelper.getInstance().get(Constants.COUNT_SHOW_NT_FULL, 0)
            PreferenceHelper.getInstance().setValue(Constants.COUNT_SHOW_NT_FULL, count + 1)
            dismiss()
            (nativeAd as? NativeAd)?.destroy()
            onClose?.invoke()
        }
        (activity as MainActivity?)?.setStatusNeedDismissFakeCallDialog(true)
    }

    private fun disableBackPress() {
        isBackPress = false
    }

    private val startTimeInMillis: Long = 4000 // 10 seconds

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    private fun startCountdown() {
        if (isSplash) {
            setupButtonClose()
            mBinding.tvCount.hide()
            mBinding.ivClose.show()
            mBinding.btnClose.show()
            clickAble()
            return
        }
        isCounting = true
        coroutineScope.launch {
            var timeRemainingInMillis = startTimeInMillis
            while (timeRemainingInMillis >= 0) {
                val secondsRemaining = timeRemainingInMillis / 1000
                mBinding.tvCount.text = secondsRemaining.toString()
                delay(1000)
                timeRemainingInMillis -= 1000
            }

            setupButtonClose()
            mBinding.tvCount.text = "0"

            lifecycleScope.launch {
                delay(500)
                mBinding.tvCount.hide()

                delay(1500)
                mBinding.ivClose.show()
                mBinding.btnClose.show()
                clickAble()
            }
        }
    }

    private fun randomRate(): Boolean {
        val randomValue = (0..99).random()
        return randomValue < PreferenceHelper.getInstance().get(Constants.NT_FULL_CLICK_RATE, 35)
    }

    private fun setupButtonClose() {
        try {
            if (isSplash) {
                val sizeSplash =
                    PreferenceHelper.getInstance().get(Constants.NT_FULL_SPLASH_CLOSE_BTN_SIZE, 18f)
                        .toInt()
                mBinding.btnClose.setViewSize(sizeSplash, sizeSplash)
                return
            }
            val size =
                PreferenceHelper.getInstance().get(Constants.NT_FULL_CLOSE_BTN_SIZE, 18f).toInt()
            if (PreferenceHelper.getInstance().get(Constants.THE_FIRST_SHOW_NT_FULL, true)) {
                mBinding.btnClose.setViewSize(size, size)
            } else {
                val countShowNativeFull =
                    PreferenceHelper.getInstance().get(Constants.COUNT_SHOW_NT_FULL, 0)
                if (countShowNativeFull < 5) {
                    mBinding.btnClose.setViewSize(40, 40)
                } else if (countShowNativeFull == 5) {
                    mBinding.btnClose.setViewSize(22, 22)
                } else if (countShowNativeFull == 6) {
                    mBinding.btnClose.setViewSize(18, 18)
                } else {
                    if (randomRate()) {
                        mBinding.btnClose.setViewSize(40, 40)
                    } else {
                        mBinding.btnClose.setViewSize(14, 14)
                    }
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error: $e")
        }
    }

    private fun clickAble() {
        mBinding.btnClose.setOnClickListener {
            PreferenceHelper.getInstance().setValue(Constants.THE_FIRST_SHOW_NT_FULL, false)
            val count = PreferenceHelper.getInstance().get(Constants.COUNT_SHOW_NT_FULL, 0)
            PreferenceHelper.getInstance().setValue(Constants.COUNT_SHOW_NT_FULL, count + 1)
            dismiss()
            (nativeAd as? NativeAd)?.destroy()
            onClose?.invoke()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        coroutineScope.cancel()
        (activity as MainActivity?)?.setStatusNeedDismissFakeCallDialog(false)
    }

    fun show(manager: FragmentManager) {
        manager.beginTransaction()
            .add(this, TAG)
            .commitAllowingStateLoss()
    }

    companion object {
        fun newInstance(
            nativeAd: Any,
            isSplash: Boolean = false,
            onComplete: () -> Unit
        ): NativeFullDialogFragment {
            val fragment = NativeFullDialogFragment()
            fragment.nativeAd = nativeAd
            fragment.isSplash = isSplash
            fragment.onClose = onComplete
            return fragment
        }
    }

    @SuppressLint("InflateParams", "UseGetLayoutInflater")
    private fun populateNativeAdViewFull(activity: Activity, nativeAd: NativeAd): NativeAdView {
        val nativeAdView = LayoutInflater.from(activity)
            .inflate(R.layout.layout_native_full, null) as NativeAdView
        val headline = nativeAd.headline
        val body = nativeAd.body
        val callToAction = nativeAd.callToAction
        val icon = nativeAd.icon
        val media = nativeAd.mediaContent


        val headlineView = nativeAdView.findViewById<TextView>(R.id.headline)
        headline?.let {
            headlineView?.show()
            headlineView?.text = it
            nativeAdView.headlineView = headlineView
        }

        val bodyView = nativeAdView.findViewById<TextView>(R.id.body)
        body?.let {
            bodyView?.show()
            bodyView?.text = it
            nativeAdView.bodyView = bodyView
        }

        val callToActionView = nativeAdView.findViewById<TextView>(R.id.cta)
        callToAction?.let {
            callToActionView?.show()
            callToActionView?.text = it
            nativeAdView.callToActionView = callToActionView
        }

        val iconView = nativeAdView.findViewById<ImageView>(R.id.icon)
        icon?.let {
            iconView?.show()
            iconView?.setImageDrawable(it.drawable)
            nativeAdView.iconView = iconView
        }

        val mediaView = nativeAdView.findViewById<MediaView>(R.id.media_view)
        media?.let {
            mediaView?.show()
            nativeAdView.mediaView = mediaView
        }

        // Assign the NativeAd object to the NativeAdView.
        nativeAdView.setNativeAd(nativeAd)

        return nativeAdView
    }
}