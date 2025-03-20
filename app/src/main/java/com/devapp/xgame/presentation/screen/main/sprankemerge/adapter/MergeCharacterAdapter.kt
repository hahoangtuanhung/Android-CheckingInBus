package com.devapp.xgame.presentation.screen.main.sprankemerge.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseRecyclerListAdapter
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.databinding.ItemSprankeMergeBinding
import com.devapp.xgame.model.MergeCharacter

class MergeCharacterAdapter(private val onClickItem: (MergeCharacter) -> Unit) :
    BaseRecyclerListAdapter<MergeCharacter>(object : DiffUtil.ItemCallback<MergeCharacter>() {
        override fun areItemsTheSame(oldItem: MergeCharacter, newItem: MergeCharacter): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: MergeCharacter, newItem: MergeCharacter): Boolean {
            return oldItem == newItem
        }

    }) {
    private var context: Context? = null
    private var arrayColors: Array<Int> = arrayOf(
        R.drawable.bg_item_prank_1,
        R.drawable.bg_item_prank_2,
        R.drawable.bg_item_prank_3,
        R.drawable.bg_item_prank_4,
        R.drawable.bg_item_prank_5,
        R.drawable.bg_item_prank_6
    )
    private var colorsShuffled = arrayColors.toMutableList().shuffled()

    override fun createBinding(parent: ViewGroup, viewType: Int?): ViewDataBinding {
        context = parent.context
        return DataBindingUtil.inflate<ItemSprankeMergeBinding?>(
            LayoutInflater.from(parent.context),
            R.layout.item_spranke_merge,
            parent,
            false
        )
    }

    override fun bind(binding: ViewDataBinding, item: MergeCharacter) {

    }

    override fun bindWithPosition(binding: ViewDataBinding, item: MergeCharacter, index: Int) {
        if (binding is ItemSprankeMergeBinding) {
            loadImageFromAsset(
                "fakecall/thumb/${item.thumb}.webp",
                binding.icon
            )

            binding.viewBg.background =
                context?.let {
                    AppCompatResources.getDrawable(
                        it,
                        colorsShuffled[index % arrayColors.size]
                    )
                }

            item.name.let { binding.name.text = it }

            binding.root.setSingleClick {
                onClickItem.invoke(item)
            }
        }
    }

}