package com.devapp.xgame.presentation.screen.main.fakecall.adapter

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.databinding.ItemCategoryPagerBinding
import com.devapp.xgame.model.Contact
import com.devapp.xgame.model.FakeCallCategoryPager
import com.devapp.xgame.presentation.MainActivity

class FakeCallPagerAdapter(
    val activity: Activity,
    val data: List<FakeCallCategoryPager>,
    private val itemClick: (Contact) -> Unit
) :
    RecyclerView.Adapter<FakeCallPagerAdapter.PagerViewHolder>() {

    var adapter: ContactAdapter? = null

    override fun getItemCount(): Int {
        return data.size
    }

    fun showNativeInsideList(adsView: FrameLayout?) {
        adapter?.showNativeInsideList(adsView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PagerViewHolder {
        val binding =
            ItemCategoryPagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PagerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PagerViewHolder, position: Int) {
        adapter = ContactAdapter(activity) {
            itemClick.invoke(it)
        }
        holder.binding.recyclerView.adapter = adapter
        holder.binding.recyclerView.layoutManager =
            GridLayoutManager(holder.binding.recyclerView.context, 2).apply {
//                spanSizeLookup = object : GridLayoutManager.SpanSizeLookup() {
//                    override fun getSpanSize(position: Int): Int {
//                        return if (position == 4) 2 else 1
//                    }
//                }
            }

        holder.binding.recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                (activity as? MainActivity)?.showNativeAd()

            }

            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
            }
        })
        adapter?.submitList(data[position].data)
    }

    class PagerViewHolder(val binding: ItemCategoryPagerBinding) :
        RecyclerView.ViewHolder(binding.root)
}