package com.devapp.xgame.presentation.screen.splash

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.VideoView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.BuildConfig
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ItemIntroPagerBinding
import com.devapp.xgame.model.IntroPager
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.AdState
import com.devapp.xgame.utils.iaa.utils.Placement

class IntroPagerAdapter(
    private val act: Activity,
    private val onClickAd: () -> Unit,
    private val onLoadFail: () -> Unit
) : RecyclerView.Adapter<IntroPagerAdapter.PagerViewHolder>() {
    private var context: Context? = null
    private var data: List<IntroPager> = listOf()

    override fun getItemCount(): Int {
        return data.size
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateList(list: List<IntroPager>) {
        data = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PagerViewHolder {
        context = parent.context
        val binding =
            ItemIntroPagerBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PagerViewHolder(binding)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onBindViewHolder(holder: PagerViewHolder, position: Int) {
        holder.binding.apply {
            try {
                val item = data[position]
                if (position == 0) {
                    loNativeAd.hide()
                    ivIntro.setImageResource(data[position].image)
                    tvIntro.text = context?.let { ContextCompat.getString(it, data[position].name) }
                    tvIntroBack.text = context?.let { ContextCompat.getString(it, data[position].name) }
                    tvDes.text = context?.let { ContextCompat.getString(it, data[position].des) }

                } else if (position == data.size - 1) {
                    ivIntro.setImageResource(data[position].image)
                    tvIntro.text = context?.let { ContextCompat.getString(it, data[position].name) }
                    tvIntroBack.text = context?.let { ContextCompat.getString(it, data[position].name) }
                    tvDes.text = context?.let { ContextCompat.getString(it, data[position].des) }
                    loNativeAd.hide()
                } else {
                    if (item.name != 0) {
                        ivIntro.setImageResource(data[position].image)
                        tvIntro.text =
                            context?.let { ContextCompat.getString(it, data[position].name) }
                        tvIntroBack.text =
                            context?.let { ContextCompat.getString(it, data[position].name) }
                        tvDes.text =
                            context?.let { ContextCompat.getString(it, data[position].des) }
                        loNativeAd.hide()
                        loIntro.show()
                    } else {
                        ADSManager.instance.showSpaceAdsCircle(
                            act,
                            loNativeAd,
                            Placement.ADS_NT_FULL_INTRO.txt
                        ) {
                            if (it == AdState.AD_SHOW) {
                                loNativeAd.show()
                                loIntro.hide()
                                viewAd.setOnTouchListener { _, _ ->
                                    onClickAd.invoke()
                                    false
                                }
                            } else if (it == AdState.AD_SHOW_FAIL) {
                                onLoadFail.invoke()
                                loNativeAd.hide()
                                loIntro.show()
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showVideo(video: Int, videoView: VideoView, isLoop: Boolean = true) {
        try {
            val videoPath = "android.resource://" + BuildConfig.APPLICATION_ID + "/" + video
            videoView.setVideoURI(Uri.parse(videoPath))
            videoView.setOnPreparedListener { mp ->
                mp?.isLooping = isLoop
                mp.setVolume(0f, 0f)
            }
            videoView.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    class PagerViewHolder(val binding: ItemIntroPagerBinding) :
        RecyclerView.ViewHolder(binding.root)
}