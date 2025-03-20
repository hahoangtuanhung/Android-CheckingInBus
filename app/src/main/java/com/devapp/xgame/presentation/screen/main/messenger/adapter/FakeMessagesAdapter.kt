package com.devapp.xgame.presentation.screen.main.messenger.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.Surface
import android.view.TextureView
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ItemFakeMessageBinding
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.model.Message

class FakeMessagesAdapter : RecyclerView.Adapter<FakeMessagesAdapter.FakeMessagesViewHolder>() {

    private val messages: MutableList<Message> = ArrayList()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FakeMessagesViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemFakeMessageBinding.inflate(inflater, parent, false)
        return FakeMessagesViewHolder(binding)
    }

    override fun onBindViewHolder(holder: FakeMessagesViewHolder, position: Int) {
        holder.onBind(position)
    }

    override fun getItemCount(): Int {
        return messages.size
    }

    inner class FakeMessagesViewHolder(
        private val binding: ItemFakeMessageBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun onBind(position: Int) {
            try {
                val message = messages[position]
                if (message.sentBy == Message.USER) {
                    binding.llSentMessage.visibility = View.VISIBLE
                    binding.rlReceivedMessage.visibility = View.GONE
                    binding.llSentMessage.text = message.messageContent
                } else {
                    binding.logoBotBg.show()
                    if (message.botAvatar.isNullOrEmpty()) {
                        binding.logoBotBg.hide()
                    } else {
                        binding.logoBotBg.show()
                    }
                    Glide.with(itemView.context)
                        .load("file:///android_asset/messenger/icon/${message.botAvatar}.png")
                        .into(binding.logoBot)
                    if (message.messageContent == "Typing...") {
                        Glide.with(itemView.context)
                            .load(Uri.parse("file:///android_asset/messenger/aichatTyping.gif"))
                            .into(binding.imvTyping)
                        binding.imvTyping.visibility = View.VISIBLE
                        binding.tvReceivedMessage.visibility = View.GONE
                    } else {
                        binding.imvTyping.visibility = View.GONE
                        binding.tvReceivedMessage.visibility = View.VISIBLE
                    }
                    if (message.photoMessage != null) {
                        binding.llSentMessage.visibility = View.GONE
                        binding.rlReceivedMessage.visibility = View.VISIBLE
                        binding.tvReceivedMessage.text = message.messageContent
                        binding.cardView.visibility = View.VISIBLE
                        binding.videoView.surfaceTextureListener =
                            object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    surfaceTexture: android.graphics.SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    try {
                                        PlayerInstance.player?.setVideoSurface(Surface(binding.videoView.surfaceTexture))
                                        PlayerInstance.play(message.photoMessage.toString())
                                        PlayerInstance.setLoop(true)
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                    }
                                }

                                override fun onSurfaceTextureSizeChanged(
                                    surfaceTexture: android.graphics.SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                }

                                override fun onSurfaceTextureDestroyed(surfaceTexture: android.graphics.SurfaceTexture): Boolean {
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(surfaceTexture: android.graphics.SurfaceTexture) {
                                }
                            }

                    } else {
                        binding.llSentMessage.visibility = View.GONE
                        binding.rlReceivedMessage.visibility = View.VISIBLE
                        binding.cardView.visibility = View.GONE
                        binding.tvReceivedMessage.text = message.messageContent
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadMessage(message: Message) {
        messages.add(message)
        notifyItemChanged((messages.size - 1))
    }

    fun removeMessage() {
        messages.removeAt((messages.size - 1))
    }

    fun removeAllMessage() {
        val itemCount = messages.size
        if (itemCount > 0) {
            messages.clear()
            notifyItemRangeRemoved(0, itemCount) // Notify the adapter about the range removed
        }
    }

}