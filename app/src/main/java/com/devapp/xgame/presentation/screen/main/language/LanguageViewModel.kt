package com.devapp.xgame.presentation.screen.main.language

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.devapp.xgame.R
import com.devapp.xgame.model.LanguageModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class LanguageViewModel @Inject constructor() : ViewModel() {
    var actionFromSetting = MutableLiveData<Boolean>().apply { value = false }
    val languageList = mutableListOf(
        LanguageModel(
            image = R.drawable.ic_language_usa,
            name = "English",
            "en",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_rusian,
            name = "Russian",
            "ru",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_japanese,
            name = "Japanese",
            "ja",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_india,
            name = "हिंदी",
            "hi",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_korea,
            name = "한국인",
            "ko",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_espana,
            name = "España",
            "es",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_portugues,
            name = "Português",
            "pt",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_indonesia,
            name = "Indonesia",
            "in",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_deutsch,
            name = "Deutsch",
            "de",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_chinese,
            name = "中国人",
            "zh",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_thailand,
            name = "Thai",
            "th",
            isSelected = false
        ),
        LanguageModel(
            image = R.drawable.ic_language_vietnamese,
            name = "Tiếng Việt",
            "vi",
            isSelected = false
        )
    )
}