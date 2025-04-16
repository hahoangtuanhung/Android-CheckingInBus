package com.devapp.xgame.presentation.screen.main.ghibli

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.OnBackPressedCallback
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentListGhibliBinding
import com.devapp.xgame.presentation.screen.dialog.LoadingDialog.Companion.dismiss
import com.devapp.xgame.presentation.screen.main.ghibli.adapter.BannerAdapter
import com.devapp.xgame.presentation.screen.main.ghibli.adapter.GhibliAdapter

class ListGhibliFragment : BaseFragment<FragmentListGhibliBinding>(FragmentListGhibliBinding::inflate) {

    private lateinit var bannerAdapter: BannerAdapter
    private val handler = Handler(Looper.getMainLooper())

    private val bannerImages = listOf(
        R.drawable.banner_ghibli_ghibli,
        R.drawable.banner_ghibli_disney,
        R.drawable.banner_ghibli_anime,
        R.drawable.banner_ghibli_cartoon
    )

    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            scrollToNext()
        }
    }

    private fun scrollToNext() {
        val next = (binding.bannerViewPager.currentItem + 1) % bannerImages.size
        binding.bannerViewPager.setCurrentItem(next, true)
    }
    private var category: String = "ghibli"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        category = arguments?.getString("CATEGORY") ?: "ghibli"
    }

    override fun FragmentListGhibliBinding.initView() {

        // banner
        bannerAdapter = BannerAdapter(bannerImages)
        bannerViewPager.adapter = bannerAdapter
        dotsIndicator.setDotCount(bannerImages.size)

        bannerViewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                dotsIndicator.setSelectedDot(position)
                handler.removeCallbacks(autoScrollRunnable)
                handler.postDelayed(autoScrollRunnable, 3000) // Reset timer sau mỗi lần scroll
            }
        })

        // rcv hien thi
        val imageNames = requireContext().assets.list(category)?.toList() ?: emptyList()

        val adapter = GhibliAdapter(imageNames, category) { fileName ->
            val dialog = ChooseStyleDialog("$category/$fileName")
            dialog.show(childFragmentManager, "ChooseStyleDialog")
        }
        rcvGhibliList.layoutManager = GridLayoutManager(requireContext(), 2)
        rcvGhibliList.adapter = adapter
    }

    override fun FragmentListGhibliBinding.initListener() {
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    navController.navigate(R.id.homeFragment)
                    dismiss()
                }
            }
        )
    }

    override fun initObserver() {
        binding.icGhibliBack.setSingleClick {
            navigateTo(R.id.homeFragment)
        }
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(autoScrollRunnable, 3000)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(autoScrollRunnable)
    }
}
