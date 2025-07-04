package com.devapp.xgame.presentation.screen.main.ghibli

import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.FragmentHomeBinding
import com.devapp.xgame.presentation.screen.main.ghibli.adapter.HomePagerAdapter
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement

class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {
    override fun FragmentHomeBinding.initView() {
        // Load banner ads
        ADSManager.instance.loadSpaceAdsCircle(requireContext(), Placement.ADS_BN_HOME.txt) { success ->
            if (success) {
                // Show banner ads when loaded successfully
                showBannerAds()
            }
        }
    }

    private fun showBannerAds() {
        activity?.let { activity ->
            ADSManager.instance.showSpaceAdsCircle(
                activity,
                binding.bannerContainer,
                Placement.ADS_BN_HOME.txt
            ) { adState ->
                when (adState) {
                    AdState.AD_SHOW -> {
                        binding.bannerContainer.visibility = android.view.View.VISIBLE
                    }
                    AdState.AD_SHOW_FAIL -> {
                        binding.bannerContainer.visibility = android.view.View.GONE
                    }
                    AdState.AD_CLOSE -> {
                        binding.bannerContainer.visibility = android.view.View.GONE
                    }
                }
            }
        }
    }

    override fun FragmentHomeBinding.initListener() {
        binding.viewPager.adapter = HomePagerAdapter(this@HomeFragment)
        binding.viewPager.isUserInputEnabled = true
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                binding.icAi.setSingleClick {
                    binding.viewPager.currentItem = 0
                }
                binding.icAiTool.setSingleClick {
                    binding.viewPager.currentItem = 1
                }
                binding.icCollection.setSingleClick {
                    binding.viewPager.currentItem = 2
                }
                if (position == 0) {
                    binding.icAi.setImageResource(R.drawable.ic_ghibli_ai_select)
                    binding.tvAi.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

                    binding.icAiTool.setImageResource(R.drawable.ic_ghibli_hub)
                    binding.tvTool.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_ghibli_unselect))

                    binding.icCollection.setImageResource(R.drawable.ic_ghibli_collection)
                    binding.tvCollection.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_ghibli_unselect))
                } else if (position == 1) {
                    binding.icAiTool.setImageResource(R.drawable.ic_ghibli_hub_select)
                    binding.tvTool.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

                    binding.icAi.setImageResource(R.drawable.ic_ghibli_ai)
                    binding.tvAi.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_ghibli_unselect))

                    binding.icCollection.setImageResource(R.drawable.ic_ghibli_collection)
                    binding.tvCollection.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_ghibli_unselect))
                } else {
                    binding.icCollection.setImageResource(R.drawable.ic_ghibli_collection_select)
                    binding.tvCollection.setTextColor(ContextCompat.getColor(requireContext(), R.color.white))

                    binding.icAi.setImageResource(R.drawable.ic_ghibli_ai)
                    binding.tvAi.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_ghibli_unselect))

                    binding.icAiTool.setImageResource(R.drawable.ic_ghibli_hub)
                    binding.tvTool.setTextColor(ContextCompat.getColor(requireContext(), R.color.color_ghibli_unselect))
                }
            }
        })
    }

    override fun initObserver() {
    }

    override fun onResume() {
        super.onResume()
        // Reload banner ads when fragment resumes
        showBannerAds()
    }
}

data class TabItem(
    val iconRes: Int,
    val title: String
)