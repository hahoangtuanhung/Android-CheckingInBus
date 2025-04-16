package com.devapp.xgame.presentation.screen.main.ghibli.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.databinding.ItemGhibliBinding
import androidx.fragment.app.FragmentActivity
import com.devapp.xgame.common.loadImageFromAsset

class GhibliAdapter(
    private val imageNames: List<String>,
    private val category: String,
    private val onItemClick: (String) -> Unit
) : RecyclerView.Adapter<GhibliAdapter.GhibliViewHolder>() {

    class GhibliViewHolder(val binding: ItemGhibliBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GhibliViewHolder {
        val binding = ItemGhibliBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return GhibliViewHolder(binding)
    }

    override fun onBindViewHolder(holder: GhibliViewHolder, position: Int) {
        val fileName = imageNames[position]
        loadImageFromAsset("$category/$fileName", holder.binding.imgGhibli)

        holder.itemView.setOnClickListener {
            onItemClick(fileName)
        }
    }

    override fun getItemCount(): Int = imageNames.size
}


