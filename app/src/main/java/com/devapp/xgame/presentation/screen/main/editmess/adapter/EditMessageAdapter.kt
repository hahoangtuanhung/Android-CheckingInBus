package com.devapp.xgame.presentation.screen.main.editmess.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.os.Build
import android.text.Editable
import android.text.Spannable
import android.text.SpannableString
import android.text.TextWatcher
import android.text.style.StyleSpan
import android.text.style.TypefaceSpan
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.EditText
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.recyclerview.widget.DiffUtil
import com.devapp.xgame.R
import com.devapp.xgame.base.BaseRecyclerListAdapter
import com.devapp.xgame.databinding.ItemEditMessageBinding
import com.devapp.xgame.model.EditMessage

class EditMessageAdapter(
    private val onEdit: (isQuestion: Boolean, position: Int, text: String) -> Unit,
    private val onFocusKeyboard: (isShow: Boolean) -> Unit
) : BaseRecyclerListAdapter<EditMessage>(object : DiffUtil.ItemCallback<EditMessage>() {
    override fun areItemsTheSame(oldItem: EditMessage, newItem: EditMessage): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: EditMessage, newItem: EditMessage): Boolean {
        return oldItem == newItem
    }

}) {
    private var context: Context? = null

    override fun createBinding(parent: ViewGroup, viewType: Int?): ViewDataBinding {
        context = parent.context
        return DataBindingUtil.inflate<ItemEditMessageBinding>(
            LayoutInflater.from(parent.context), R.layout.item_edit_message, parent, false
        )
    }

    override fun bind(binding: ViewDataBinding, item: EditMessage) {}

    @SuppressLint("SetTextI18n")
    override fun bindWithPosition(
        binding: ViewDataBinding, item: EditMessage, index: Int
    ) {
        if (binding is ItemEditMessageBinding) {
            try {
                binding.apply {
                    context?.let {
                        title.text = "${it.getString(R.string.sentence_)} ${(index + 1)}"
                    }
                    val protectedText = "Question:"
                    val protectedText2 = "Answer:"
                    tvQuestion.setBoldText(item.userMessage.messageContent, protectedText)
                    tvAnswer.setBoldText(item.botMessages.messageContent, protectedText2)
                    tvQuestion.setOnFocusChangeListener { _, hasFocus ->
                        onFocusKeyboard.invoke(hasFocus)
                    }
                    tvAnswer.setOnFocusChangeListener { _, hasFocus ->
                        onFocusKeyboard.invoke(hasFocus)
                    }

                    tvQuestion.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(
                            s: CharSequence?, start: Int, count: Int, after: Int
                        ) {

                        }

                        override fun onTextChanged(
                            s: CharSequence?, start: Int, before: Int, count: Int
                        ) {

                        }

                        @SuppressLint("SetTextI18n")
                        override fun afterTextChanged(s: Editable?) {
                            s?.let {
                                if (!it.startsWith(protectedText)) {
                                    // Nếu phần đầu bị thay đổi, khôi phục lại chuỗi gốc
                                    tvQuestion.setBoldText(
                                        "", protectedText
                                    )
                                    tvQuestion.setSelection(tvQuestion.text.length)  // Đặt lại con trỏ sau phần không bị khóa
                                } else {
                                    val substring = tvQuestion.text.substring(protectedText.length)
//                                    messages[position].userMessage.messageContent =  substring
                                    onEdit.invoke(true, index, substring)
                                }
                            }
                        }

                    })

                    tvAnswer.addTextChangedListener(object : TextWatcher {
                        override fun beforeTextChanged(
                            s: CharSequence?, start: Int, count: Int, after: Int
                        ) {

                        }

                        override fun onTextChanged(
                            s: CharSequence?, start: Int, before: Int, count: Int
                        ) {

                        }

                        @SuppressLint("SetTextI18n")
                        override fun afterTextChanged(s: Editable?) {
                            s?.let {
                                if (!it.startsWith(protectedText2)) {
                                    // Nếu phần đầu bị thay đổi, khôi phục lại chuỗi gốc
                                    tvAnswer.setBoldText(
                                        "", protectedText2
                                    )
                                    tvAnswer.setSelection(tvAnswer.text.length)  // Đặt lại con trỏ sau phần không bị khóa
                                } else {
                                    val substring = tvAnswer.text.substring(protectedText2.length)
//                                    messages[position].botMessages.messageContent =  substring
                                    onEdit.invoke(false, index, substring)
                                }
                            }
                        }

                    })

                }

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }


}

fun EditText.setBoldText(text: String, boldText: String) {
    val spannableString = SpannableString("$boldText$text")

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        context?.let {
            val typefaceBold = it.resources.getFont(R.font.grandstander_semi_bold)
            spannableString.setSpan(
                TypefaceSpan(typefaceBold), 0, boldText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        }
    } else {
        spannableString.setSpan(
            StyleSpan(Typeface.BOLD), 0, boldText.length, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }

    // Ngăn chặn vòng lặp vô hạn
    if (this.text.toString() != spannableString.toString()) {
        this.setText(spannableString)
        this.setSelection(spannableString.length)  // Giữ con trỏ ở cuối
    }
}