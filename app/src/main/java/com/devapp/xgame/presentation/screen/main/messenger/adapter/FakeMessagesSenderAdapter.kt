package com.devapp.xgame.presentation.screen.main.messenger.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.databinding.ItemFakeMessageSenderBinding
import com.devapp.xgame.model.Message

class FakeMessagesSenderAdapter(
    private val callback: ISendMessageCallBack
) : RecyclerView.Adapter<FakeMessagesSenderAdapter.FakeMessagesSenderViewHolder>() {

    private var isTyping = false
    private val messages: MutableList<Message> = ArrayList()

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): FakeMessagesSenderViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemFakeMessageSenderBinding.inflate(inflater, parent, false)
        return FakeMessagesSenderViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FakeMessagesSenderViewHolder, position: Int) {
        holder.onBind(position)
    }

    override fun getItemCount(): Int = messages.size

    inner class FakeMessagesSenderViewHolder(
        private val binding: ItemFakeMessageSenderBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun onBind(position: Int) {
            val item = messages[position]
            binding.tvMessage.text = item.messageContent
            binding.root.setOnClickListener {
                try {
                    if (isTyping) return@setOnClickListener
                    messages.removeAt(position)
                    notifyItemRemoved(position)
                    notifyItemRangeChanged(position, messages.size - position)
                    callback.onSendMessage(item, isSendAllMessage = messages.isEmpty())
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addMessages(data: List<Message>) {
        messages.clear()
        messages.addAll(data)
        notifyDataSetChanged()
    }

    fun setTyping(isTyping: Boolean) {
        this.isTyping = isTyping
    }

    interface ISendMessageCallBack {
        fun onSendMessage(message: Message, isSendAllMessage: Boolean)
    }
}