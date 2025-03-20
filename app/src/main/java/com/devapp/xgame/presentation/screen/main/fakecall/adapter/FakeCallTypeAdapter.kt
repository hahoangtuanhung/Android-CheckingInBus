package com.devapp.xgame.presentation.screen.main.fakecall.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseRecyclerListAdapter
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.ItemGameTypeBinding

class FakeCallTypeAdapter(private val onClickItem: (String) -> Unit) :
    BaseRecyclerListAdapter<String>(object :
        DiffUtil.ItemCallback<String>() {
        override fun areItemsTheSame(
            oldItem: String,
            newItem: String
        ): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(
            oldItem: String,
            newItem: String
        ): Boolean {
            return oldItem == newItem
        }

    }) {
    private var context: Context? = null
    private var selectedPosition = 0

    override fun createBinding(parent: ViewGroup, viewType: Int?): ViewDataBinding {
        context = parent.context
        return DataBindingUtil.inflate<ItemGameTypeBinding>(
            LayoutInflater.from(parent.context),
            R.layout.item_game_type,
            parent,
            false
        )
    }

    override fun bind(binding: ViewDataBinding, item: String) {}

    @SuppressLint("DiscouragedApi")
    override fun bindWithPosition(
        binding: ViewDataBinding,
        item: String,
        index: Int
    ) {
        if (binding is ItemGameTypeBinding) {
            context?.let { context ->
                try {
                    if (index == selectedPosition) {
                        binding.name.setBackgroundResource(R.drawable.bg_game_type_2)
                        binding.name.setTextColor(
                            ContextCompat.getColor(
                                context,
                                R.color.color_9C5AE2
                            )
                        )
                    } else {
                        binding.name.setBackgroundResource(R.drawable.bg_game_type_unselect)
                        binding.name.setTextColor(
                            ContextCompat.getColor(
                                context,
                                R.color.white
                            )
                        )
                    }
                    binding.name.text = item
                    binding.root.setSingleClick {
                        val previousPosition = selectedPosition
                        selectedPosition = index
                        notifyItemChanged(previousPosition)
                        notifyItemChanged(selectedPosition)
                        onClickItem.invoke(item)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun updateSelectedPosition(index: Int) {
        try {
            val previousPosition = selectedPosition
            selectedPosition = index
            notifyItemChanged(previousPosition)
            notifyItemChanged(selectedPosition)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}