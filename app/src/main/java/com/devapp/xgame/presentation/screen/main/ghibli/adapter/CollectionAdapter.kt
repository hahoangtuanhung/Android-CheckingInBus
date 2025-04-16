package com.devapp.xgame.presentation.screen.main.ghibli.adapter

import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.databinding.ItemCollectionBinding
import com.devapp.xgame.presentation.screen.main.ghibli.data.ImageEntity
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CollectionAdapter(
    private val items: MutableList<ImageEntity>,
    private val onDeleteClick: (ImageEntity, Int) -> Unit,
    private val onItemClick: (ImageEntity) -> Unit
) : RecyclerView.Adapter<CollectionAdapter.ImageViewHolder>() {

    inner class ImageViewHolder(val binding: ItemCollectionBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: ImageEntity, position: Int) {
            binding.tvTime.text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                .format(Date(item.timestamp))
            binding.tvName.text = File(item.filePath).name
            binding.imgItem.setImageURI(Uri.fromFile(File(item.filePath)))

            binding.btnDelete.setOnClickListener {
                onDeleteClick(item, position)
            }

            binding.root.setOnClickListener {
                onItemClick(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ImageViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        val binding = ItemCollectionBinding.inflate(inflater, parent, false)
        return ImageViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ImageViewHolder, position: Int) {
        holder.bind(items[position], position)
    }

    fun removeItem(position: Int) {
        if (position in items.indices) {
            items.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}
