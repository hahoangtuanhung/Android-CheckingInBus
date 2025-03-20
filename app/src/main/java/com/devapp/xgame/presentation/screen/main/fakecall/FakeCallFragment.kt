package com.devapp.xgame.presentation.screen.main.fakecall

import android.annotation.SuppressLint
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseFragment
import com.devapp.xgame.common.Constants
import com.devapp.xgame.common.scrollToCentered
import com.devapp.xgame.databinding.FragmentFakeCallBinding
import com.devapp.xgame.model.Contact
import com.devapp.xgame.model.FakeCallCategoryPager
import com.devapp.xgame.presentation.MainActivity
import com.devapp.xgame.presentation.screen.main.fakecall.adapter.FakeCallPagerAdapter
import com.devapp.xgame.presentation.screen.main.fakecall.adapter.FakeCallTypeAdapter
import com.devapp.xgame.presentation.screen.main.fakecall.viewmodel.FakeCallViewModel
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper

class FakeCallFragment : BaseFragment<FragmentFakeCallBinding>(FragmentFakeCallBinding::inflate) {
    private val fakeCallViewModel: FakeCallViewModel by activityViewModels()
    private var categories = mutableListOf(
        "All"
    )
    private var fakeCallTypeAdapter: FakeCallTypeAdapter? = null
    private var categoryAdapter: FakeCallPagerAdapter? = null

    override fun FragmentFakeCallBinding.initView() {
        (activity as? MainActivity)?.let { activity ->
            categories.clear()
            categories.add("All")
            if (PreferenceHelper.getInstance().get(Constants.IS_SHOW_CELEBRITY, false)) {
                categories.add("Squid Game")
                categories.add("Celebrity")
            }
            categories.add("Monster")
            fakeCallTypeAdapter = FakeCallTypeAdapter {
                val index = categories.indexOf(it)
                rcvCategories.smoothScrollToPosition(index)
                categoryPager.currentItem = categories.indexOf(it)
                activity.showNativeAd()
            }
            rcvCategories.layoutManager =
                LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            rcvCategories.adapter = fakeCallTypeAdapter

            fakeCallTypeAdapter?.submitList(categories)
        }
    }

    private val onPageChangeListener = object : ViewPager2.OnPageChangeCallback() {
        @SuppressLint("NotifyDataSetChanged")
        override fun onPageSelected(position: Int) {
            try {
                fakeCallTypeAdapter?.updateSelectedPosition(position)
                binding.rcvCategories.scrollToCentered(position)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setupPager() {
        val listPager = arrayListOf<FakeCallCategoryPager>()
        val listAll = arrayListOf<Contact>()
        val listSquidGame = arrayListOf<Contact>()
        val listMonster = arrayListOf<Contact>()
        val listSpranke = arrayListOf<Contact>()
        val listCeleb = arrayListOf<Contact>()

        val listRewardedShowed =
            PreferenceHelper.getInstance().get(Constants.LIST_REWARDED_SHOWED, "").lowercase()
        val listRewarded =
            PreferenceHelper.getInstance().get(Constants.CONFIG_CHARACTER_REWARDED, "").lowercase()

        mainViewModel.dataFakeCall.value?.let { contacts ->
            if (contacts.isNotEmpty()) {
                val data = if (shouldShowSpranke()) {
                    contacts.toMutableList()
                } else {
                    contacts.filter { it.type != Constants.FakeCallType.SPRANKE }.toMutableList()
                }
                for (item in data) {
                    item.name?.let { name ->
                        item.isReward =
                            listRewarded.contains(name.lowercase()) && !listRewardedShowed.contains(
                                name.lowercase()
                            )
                    }
                    listAll.add(item)
                    when (item.type) {
                        Constants.FakeCallType.SPRANKE -> {
                            listSpranke.add(item)
                        }

                        Constants.FakeCallType.MONSTER -> {
                            listMonster.add(item)
                        }

                        Constants.FakeCallType.SQUID_GAME -> {
                            listSquidGame.add(item)
                        }

                        Constants.FakeCallType.CELEBRITY -> {
                            listCeleb.add(item)
                        }
                    }
                }
                if (!PreferenceHelper.getInstance().get(Constants.IS_SHOW_CELEBRITY, false)) {
                    try {
                        listAll.removeAll(listCeleb.toSet())
                        listAll.removeAll(listSquidGame.toSet())
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                listPager.add(FakeCallCategoryPager("", listAll))
                if (PreferenceHelper.getInstance().get(Constants.IS_SHOW_CELEBRITY, false)) {
                    listPager.add(FakeCallCategoryPager("", listSquidGame))
                    listPager.add(FakeCallCategoryPager("", listCeleb))
                }
                val dataMonster = if (shouldShowSpranke()) {
                    listSpranke + listMonster
                } else listMonster
                listPager.add(FakeCallCategoryPager("", dataMonster))
                activity?.let { activity ->
                    categoryAdapter = FakeCallPagerAdapter(activity, listPager) {
                        onContactClick(it)
                    }
                }
            }
        }
        binding.categoryPager.adapter = categoryAdapter
        binding.categoryPager.registerOnPageChangeCallback(onPageChangeListener)
    }

    private fun onContactClick(contact: Contact) {
        handleActionRewarded(contact.name) {
            val currentDestinationId = findNavController().currentDestination?.id
            if (currentDestinationId != R.id.fakeCallChooseTypeFrm) {
                logEvent(
                    "fakecall_item_${
                        contact.name?.lowercase()?.trim()?.replace(" ", "_")
                    }_click"
                )
                fakeCallViewModel.contact.value = contact
                navController.navigate(R.id.fakeCallChooseTypeFrm)
            }
        }
    }

    override fun FragmentFakeCallBinding.initListener() {
        settingImage.setOnClickListener {
            navigateTo(R.id.settingFragment)
        }

        imgClose.setOnClickListener {
            onBack()
        }
    }

    override fun initObserver() {

    }

    override fun onResume() {
        super.onResume()
        logEvent(Constants.Event.FAKE_CALL_SCREEN)
        setupPager()
    }

}