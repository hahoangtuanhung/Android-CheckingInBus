package com.devapp.xgame.presentation.screen.main.pranksound.adapter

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
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ItemFakePranksoundBinding
import com.devapp.xgame.model.PrankSound

class PrankSoundAdapter(private val onClickItem: (PrankSound) -> Unit) :
    BaseRecyclerListAdapter<PrankSound>(object : DiffUtil.ItemCallback<PrankSound>() {
        override fun areItemsTheSame(oldItem: PrankSound, newItem: PrankSound): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: PrankSound, newItem: PrankSound): Boolean {
            return oldItem.name == newItem.name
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
        return DataBindingUtil.inflate<ItemFakePranksoundBinding?>(
            LayoutInflater.from(parent.context),
            R.layout.item_fake_pranksound,
            parent,
            false
        )
    }

    override fun bind(binding: ViewDataBinding, item: PrankSound) {

    }

    override fun bindWithPosition(binding: ViewDataBinding, item: PrankSound, index: Int) {
        if (binding is ItemFakePranksoundBinding) {
            loadImageFromAsset(
                "pranksound/icon/${item.icon}.png",
                binding.icon
            )

            binding.viewBg.background =
                context?.let {
                    AppCompatResources.getDrawable(
                        it,
                        colorsShuffled[index % arrayColors.size]
                    )
                }

            if (item.isReward == true) {
                binding.icReward.show()
            }

            item.name.let { binding.name.text = it }

            binding.root.setSingleClick {
                onClickItem.invoke(item)
            }
        }
    }

}