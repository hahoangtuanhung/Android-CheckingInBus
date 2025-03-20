package com.devapp.xgame.presentation.screen.main.fakecall.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.devapp.xgame.common.SingleLiveData
import com.devapp.xgame.model.Contact
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class FakeCallViewModel @Inject constructor() : ViewModel() {
    val contact = MutableLiveData<Contact>()
    val fakeCallType = SingleLiveData<FakeCallType>()
    var actionFromFakeCallDialog = false
}

enum class FakeCallType {
    TYPE_AUDIO,
    TYPE_VIDEO
}