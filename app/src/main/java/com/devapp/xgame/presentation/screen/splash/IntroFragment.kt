package com.devapp.xgame.presentation.screen.splash

import android.annotation.SuppressLint
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import androidx.viewpager2.widget.ViewPager2
import androidx.viewpager2.widget.ViewPager2.SCROLL_STATE_IDLE
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.dp
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.FragmentIntroBinding
import com.devapp.xgame.di.App
import com.devapp.xgame.model.IntroPager
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper


class IntroFragment :
    BaseFragment<FragmentIntroBinding>(FragmentIntroBinding::inflate) {
    private var step = 1
    private var onboardShowPos = arrayListOf(1, 2, 3, 4)
    private var isAdClicked = false
    private var adLoadFail = false
    private var isNavigate = false
    private var readyForSwipe = false
    var pagerAdapter: IntroPagerAdapter? = null

    override fun onBack() {
    }

    private var itemList = arrayListOf(
        IntroPager(
            name = R.string.title_intro_1,
            des = R.string.title_intro_1,
            image = R.drawable.intro_ghibli1
        ),
        IntroPager(
            name = R.string.title_intro_1,
            des = R.string.title_intro_1,
            image = R.drawable.intro_ghibli2
        ),
        IntroPager(
            name = R.string.title_intro_1,
            des = R.string.title_intro_1,
            image = R.drawable.intro_ghibli3
        )
    )

    override fun FragmentIntroBinding.initView() {
        (activity as? MainActivity)?.let {
            ADSManager.instance.loadSpaceAdsCircle(it, Placement.ADS_SPACE_HOME.txt)
        }
        showNativeAd()
        setUpPager()
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                val isLastPage = position == binding.viewPager.adapter?.itemCount?.minus(1)
                val nextButtonText = if (isLastPage == true) "Start" else "Next"

                binding.tvNext.text = nextButtonText
            }
        })
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun FragmentIntroBinding.initListener() {
        btnNext.setOnClickListener {
            if (viewPager.currentItem != itemList.size - 1) {
                step++
                dotIndicator.setSelectedDot(step)
                viewPager.currentItem = step
            } else {
                navigateScreen()
            }
        }

        icCloseAd.setOnTouchListener { _, _ ->
            false
        }

        btnClose.setSingleClick {
            viewPager.currentItem = itemList.size - 1
        }

        btnClose.setViewSize(
            mainViewModel.btnCloseFullIntroSize.dp,
            mainViewModel.btnCloseFullIntroSize.dp
        )
    }

    private fun View.setViewSize(width: Int, height: Int) {
        val widthInPx = (width * resources.displayMetrics.density).toInt()
        val heightInPx = (height * resources.displayMetrics.density).toInt()
        val params = this.layoutParams
        params.width = widthInPx
        params.height = heightInPx
        this.layoutParams = params
    }

    override fun onResume() {
        super.onResume()
        if (isAdClicked) {
            binding.viewPager.currentItem = itemList.size - 1
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        App.instance.isPassIntro = true
    }

    override fun initObserver() {

    }

    private fun showNativeAd() {
        activity?.let {
            ADSManager.instance.showSpaceAdsCircle(
                it,
                binding.nativeAds,
                Placement.ADS_SPACE_INTRO.txt
            )
        }
    }

    private fun hideNativeAd() {
        binding.nativeAds.visibility = View.GONE
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setUpPager() {
        activity?.let {
            pagerAdapter = IntroPagerAdapter(it, {
                isAdClicked = true
            }, {
                adLoadFail = true
            })

            // Đảm bảo không bị thay đổi itemList
            binding.dotIndicator.setDotCount(itemList.size)
            pagerAdapter?.updateList(itemList)

            binding.viewPager.adapter = pagerAdapter
            binding.viewPager.registerOnPageChangeCallback(onPageChangeListener)

            binding.viewPager.setOnTouchListener { _, motionEvent ->
                if (motionEvent.action == MotionEvent.ACTION_MOVE) {
                    Log.d("ViewPager", "Action Move")
                }
                false
            }
        }
    }

    private fun navigateScreen() {
        isNavigate = true
        App.instance.isPassIntro = true
        if (!PreferenceHelper.getInstance().get(Constants.ADS.IS_SHOW_INTRO_3, false)) {
            activity?.let {
                ADSManager.instance.showFullAdsCircle(it, Placement.ADS_FULL_INTRO.txt) { adState ->
                    if (adState == AdState.AD_CLOSE || adState == AdState.AD_SHOW_FAIL) {
                        navigateNoAdsTo(R.id.homeFragment)
                    }
                }
            }

        } else {
            navigateNoAdsTo(R.id.homeFragment)
        }
    }

    private val onPageChangeListener = object : ViewPager2.OnPageChangeCallback() {
        @SuppressLint("NotifyDataSetChanged")
        override fun onPageScrollStateChanged(state: Int) {
            super.onPageScrollStateChanged(state)
            if (readyForSwipe && !isNavigate && state != SCROLL_STATE_IDLE) {
                navigateScreen()
            }
        }

        override fun onPageSelected(position: Int) {
            try {
                if (!PreferenceHelper.getInstance().get(Constants.ADS.IS_SHOW_INTRO_3, false)) {
                    logEvent("intro${position + 1}_screen")
                    step = position
                    binding.dotIndicator.setSelectedDot(position)
                    binding.loading.hide()
                    binding.icCloseAd.hide()

                    if (position == itemList.size - 1) {
                        readyForSwipe = true
                    }
                } else {
                    if (itemList.size == 3) {
                        logEvent("intro${position + 1}_screen")
                    } else if (itemList.size == 4) {
                        when (position) {
                            0 -> {
                                logEvent(Constants.Event.INTRO1_SCREEN)
                            }

                            1 -> {
                                logEvent(Constants.Event.INTRO2_SCREEN)
                            }

                            3 -> {
                                logEvent(Constants.Event.INTRO3_SCREEN)
                            }
                        }
                    }

                    if (position == 1) {
                        binding.loading.show()
                    } else {
                        binding.loading.hide()
                    }

                    if (position == 2 && PreferenceHelper.getInstance()
                            .get(Constants.NATIVE_INTRO_LOADED, false)
                    ) {
                        if (!adLoadFail) {
                            binding.icCloseAd.show()
                        }
                    } else {
                        binding.icCloseAd.hide()
                    }
                    step = position
                    binding.dotIndicator.setSelectedDot(position)
                    if (position == 2 && !adLoadFail && PreferenceHelper.getInstance()
                            .get(Constants.NATIVE_INTRO_LOADED, false)
                    ) {
                        binding.loIntro.visibility = View.GONE
                    } else {
                        binding.loIntro.visibility = View.VISIBLE
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}