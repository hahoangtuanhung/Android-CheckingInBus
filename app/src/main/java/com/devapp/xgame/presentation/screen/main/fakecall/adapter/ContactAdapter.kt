package com.devapp.xgame.presentation.screen.main.fakecall.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.appcompat.content.res.AppCompatResources
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseRecyclerListAdapter
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ItemContactBinding
import com.devapp.xgame.model.Contact

class ContactAdapter(private val context: Context, private val onClickItem: (Contact) -> Unit) :
    BaseRecyclerListAdapter<Contact>(object : DiffUtil.ItemCallback<Contact>() {
        override fun areItemsTheSame(oldItem: Contact, newItem: Contact): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Contact, newItem: Contact): Boolean {
            return oldItem.icon == newItem.icon
        }

    }) {
    private var arrayColors: Array<Int> = arrayOf(
        R.drawable.background_color1,
        R.drawable.background_color2,
        R.drawable.background_color3,
        R.drawable.background_color4,
        R.drawable.background_color5
    )
    private var colorsShuffled = arrayColors.toMutableList().shuffled()

    override fun createBinding(parent: ViewGroup, viewType: Int?): ViewDataBinding {
        return DataBindingUtil.inflate<ItemContactBinding?>(
            LayoutInflater.from(parent.context), R.layout.item_contact, parent, false
        )
    }

    override fun bind(binding: ViewDataBinding, item: Contact) {

    }

    private var adViewInside: FrameLayout? = null

    fun showNativeInsideList(adsView: FrameLayout?) {
        val lp = FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        )
        adsView?.layoutParams = lp
        adViewInside = adsView
//        notifyItemChanged(adPosition)
    }

    override fun bindWithPosition(binding: ViewDataBinding, item: Contact, index: Int) {
        if (binding is ItemContactBinding) {
            item.name?.let {
                binding.layoutItem.show()
                binding.layoutAds.hide()
                binding.contact = item
                binding.name.isSelected = true

                loadImageFromAsset(
                    "fakecall/thumb/${item.thumbnail}.webp",
                    binding.icon
                )

                if (item.isReward == true) {
                    binding.icReward.show()
                } else {
                    binding.icReward.hide()
                }

                binding.bgItem.background = AppCompatResources.getDrawable(
                    context, colorsShuffled[index % arrayColors.size]
                )
                binding.root.setSingleClick {
                    onClickItem.invoke(item)
                }
            } ?: kotlin.run {
                binding.icReward.hide()
                binding.layoutItem.hide()
                binding.layoutAds.show()
                adViewInside?.let {
                    (it.parent as? ViewGroup)?.removeAllViews()
                    binding.viewAds.removeAllViews()
                    binding.viewAds.addView(it)
                }
            }
        }
    }


}