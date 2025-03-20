package com.devapp.xgame.presentation.screen.main.messenger.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseRecyclerListAdapter
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.loadImageFromAsset
import com.devapp.xgame.common.setSingleClick
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ItemVoiceChangerBinding
import com.devapp.xgame.model.Conversation

class FakeMessengerAdapter(private val onClickItem: (Conversation) -> Unit) :
    BaseRecyclerListAdapter<Conversation>(object : DiffUtil.ItemCallback<Conversation>() {
        override fun areItemsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Conversation, newItem: Conversation): Boolean {
            return oldItem.name == newItem.name
        }

    }) {
    private var context: Context? = null

    override fun createBinding(parent: ViewGroup, viewType: Int?): ViewDataBinding {
        context = parent.context
        return DataBindingUtil.inflate<ItemVoiceChangerBinding?>(
            LayoutInflater.from(parent.context),
            R.layout.item_voice_changer,
            parent,
            false
        )
    }

    override fun bind(binding: ViewDataBinding, item: Conversation) {

    }

    override fun bindWithPosition(binding: ViewDataBinding, item: Conversation, index: Int) {
        if (binding is ItemVoiceChangerBinding) {
            loadImageFromAsset(
                "messenger/icon/${item.image}.png",
                binding.icon
            )
            item.name.let { binding.name.text = it }

            if (item.isReward == true){
                binding.icReward.show()
            }
            else{
                binding.icReward.hide()
            }

            binding.root.setSingleClick {
                onClickItem.invoke(item)
            }
        }
    }

}