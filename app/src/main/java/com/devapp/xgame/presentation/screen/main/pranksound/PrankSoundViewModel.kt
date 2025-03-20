package com.devapp.xgame.presentation.screen.main.pranksound

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.devapp.xgame.model.PrankSound
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PrankSoundViewModel @Inject constructor() : ViewModel() {
    val prankSoundModel = MutableLiveData<PrankSound>()
}