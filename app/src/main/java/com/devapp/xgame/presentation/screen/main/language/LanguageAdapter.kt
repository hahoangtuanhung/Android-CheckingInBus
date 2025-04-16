package com.devapp.xgame.presentation.screen.main.language

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.devapp.xgame.R
import com.devapp.xgame.databinding.ItemLanguageBinding
import com.devapp.xgame.model.LanguageModel

class LanguageAdapter(
    private val itemClicked: (LanguageModel) -> Unit
)
    : RecyclerView.Adapter<LanguageAdapter.ViewHolder>() {
    private lateinit var items: List<LanguageModel>
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding =
            ItemLanguageBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding, parent.context)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun updateLanguage(languages: List<LanguageModel>) {
        items = languages
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)

        holder.itemView.setOnClickListener {
            itemClicked.invoke(item)
            notifyDataSetChanged()
        }

    }

    override fun getItemCount(): Int {
        return items.size
    }

    inner class ViewHolder(
        private val binding: ItemLanguageBinding,
        private val context: Context
    ) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("UseCompatLoadingForDrawables")
        fun bind(language: LanguageModel) {
            binding.textView.text = language.name
            binding.image.setImageResource(language.image)
            if (language.isSelected) {
                binding.viewItem.background = context.getDrawable(R.drawable.bg_gradient_10)
                binding.textView.setTextColor(context.getColor(R.color.white))
            } else {
                binding.viewItem.background = context.getDrawable(R.drawable.bg_item_language_unselected)
                binding.textView.setTextColor(context.getColor(R.color.white))
            }
        }
    }
}