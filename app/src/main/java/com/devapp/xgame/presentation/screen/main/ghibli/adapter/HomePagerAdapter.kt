package com.devapp.xgame.presentation.screen.main.ghibli.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.devapp.xgame.presentation.screen.main.ghibli.AiToolsFragment
import com.devapp.xgame.presentation.screen.main.ghibli.CollectionFragment
import com.devapp.xgame.presentation.screen.main.ghibli.HomeGhibliFragment

class HomePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 3
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> HomeGhibliFragment()
            1 -> AiToolsFragment()
            2 -> CollectionFragment()
            else -> CollectionFragment()
        }
    }
}