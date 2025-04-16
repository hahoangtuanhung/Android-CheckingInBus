package com.devapp.xgame.presentation.screen.main.ghibli.data

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.bumptech.glide.Glide
import com.devapp.xgame.presentation.screen.main.ghibli.api.GeminiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ResultViewModel(application: Application) : AndroidViewModel(application) {
    private val _generatedImage = MutableLiveData<Bitmap>()
    val generatedImage: LiveData<Bitmap> = _generatedImage

    private val _saveState = MutableLiveData<Boolean>()
    val saveState: LiveData<Boolean> = _saveState

    private val imageRepo = ImageRepository(application)

    fun generateImage(context: Context, originalUri: Uri, stylePath: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val originalBitmap = Glide.with(context).asBitmap().load(originalUri).submit().get()

            val resultBitmap = GeminiService.generateGhibliImage(originalBitmap, stylePath)
            _generatedImage.postValue(resultBitmap)

            imageRepo.saveImage(resultBitmap) // save into database
            _saveState.postValue(true)
        }
    }
}
