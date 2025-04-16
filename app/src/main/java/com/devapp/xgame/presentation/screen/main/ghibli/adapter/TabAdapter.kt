package com.devapp.xgame.presentation.screen.main.ghibli.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.R
import com.devapp.xgame.databinding.ItemTabBinding
import com.devapp.xgame.presentation.screen.main.ghibli.TabItem

class TabAdapter(
    private val items: List<TabItem>,
    private val onTabSelected: (Int) -> Unit
) : RecyclerView.Adapter<TabAdapter.TabViewHolder>() {

    private var selectedIndex = 0

    inner class TabViewHolder(val binding: ItemTabBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: TabItem, isSelected: Boolean) {
            binding.ivIcon.setImageResource(item.iconRes)
            binding.tvTitle.text = item.title

            val color = if (isSelected) R.color.purple_200 else R.color.white
            binding.ivIcon.setColorFilter(ContextCompat.getColor(binding.root.context, color))
            binding.tvTitle.setTextColor(ContextCompat.getColor(binding.root.context, color))

            binding.root.setOnClickListener {
                val old = selectedIndex
                selectedIndex = bindingAdapterPosition
                notifyItemChanged(old)
                notifyItemChanged(selectedIndex)
                onTabSelected(selectedIndex)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TabViewHolder {
        val binding = ItemTabBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TabViewHolder(binding)
    }

    override fun getItemCount() = items.size

    override fun onBindViewHolder(holder: TabViewHolder, position: Int) {
        holder.bind(items[position], position == selectedIndex)
    }

    fun setSelected(index: Int) {
        val old = selectedIndex
        selectedIndex = index
        notifyItemChanged(old)
        notifyItemChanged(index)
    }
}
