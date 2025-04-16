package com.devapp.xgame.presentation.screen.main.ghibli.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.bumptech.glide.request.RequestOptions
import com.devapp.xgame.R
import com.devapp.xgame.common.hide
import com.devapp.xgame.common.show
import com.devapp.xgame.databinding.ItemGalleryImageBinding

class GalleryAdapter(
    private val onImageClick: (Uri) -> Unit
) : ListAdapter<Uri, GalleryAdapter.ImageViewHolder>(DIFF_CALLBACK) {

    private var selectedUri: Uri? = null

    inner class ImageViewHolder(val binding: ItemGalleryImageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(uri: Uri) {
            with(binding) {
                Glide.with(imageView.context)
                    .load(uri)
                    .centerCrop()
                    .apply(RequestOptions.bitmapTransform(RoundedCorners(16))) // bo góc 16dp
                    .into(imageView)
                binding.checkIconSelect.hide()
                val isSelected = uri == selectedUri
                root.background = ContextCompat.getDrawable(
                    root.context,
                    if (isSelected) {
                        checkIconSelect.show()
                        checkIcon.hide()
                        R.drawable.bg_image_selected
                    } else R.drawable.bg_image_unselected
                )

                root.setOnClickListener {
                    selectedUri = if (isSelected) null else uri
                    notifyDataSetChanged()
                    onImageClick(uri)
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val binding =
            ItemGalleryImageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ImageViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object {
        private val DIFF_CALLBACK = object : DiffUtil.ItemCallback<Uri>() {
            override fun areItemsTheSame(oldItem: Uri, newItem: Uri) = oldItem == newItem
            override fun areContentsTheSame(oldItem: Uri, newItem: Uri) = oldItem == newItem
        }
    }
}
