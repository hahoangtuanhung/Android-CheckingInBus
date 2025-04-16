package com.devapp.xgame.presentation.screen.main.ghibli

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedGhibliViewModel : ViewModel() {
    private val _category = MutableLiveData<String>()
    val category: LiveData<String> get() = _category

    fun setPrompt(value: String) {
        _category.value = value
    }
    fun getPrompt(): String {
        return when (_category.value) {
            "ghibli" -> "Convert this image into a Studio Ghibli-style illustration while preserving all original details including the subject’s identity, pose, proportions, facial features, clothing, background, and composition. Apply only the visual style—such as soft outlines, vibrant colors, and painterly textures—typical of Ghibli films, without changing the structure of the image."
            "anime" -> "Convert this image into a high-quality Japanese 2D anime-style illustration while preserving all original details including the subject’s identity, facial features, pose, proportions, clothing, background, lighting, and overall composition. Only apply the visual aesthetics of traditional anime—such as clean line art, cel shading, and expressive features—without altering the structure or realism of the original image."
            "disney" -> "Convert this image into a high-quality 3D Disney-style illustration while preserving all original details including the subject’s identity, facial features, pose, body proportions, clothing, background, lighting, and overall composition. Only apply the Disney visual style—such as soft and rounded forms, stylized textures, expressive facial features, and cinematic lighting—without altering the structure or realism of the original photo."
            "cartoon" -> "Convert this image into a high-quality 3D cartoon-style illustration while preserving all original elements, including the subject’s identity, facial features, pose, clothing, background, lighting, and composition. Only apply the visual style of 3D cartoons—such as smooth shading, stylized proportions, and soft lighting—without altering the structure, realism, or layout of the original photo."
            else -> "Convert this image into a Studio Ghibli-style illustration while preserving all original details including the subject’s identity, pose, proportions, facial features, clothing, background, and composition. Apply only the visual style—such as soft outlines, vibrant colors, and painterly textures—typical of Ghibli films, without changing the structure of the image."
        }
    }

    private val _style = MutableLiveData<String>()
    val style: LiveData<String> get() = _style

    fun setStyle(value: String){
        _style.value=value
    }

    private val _isSuccess = MutableLiveData<Boolean>()
    val isSuccess: LiveData<Boolean> get() = _isSuccess

    fun setIsSuccess(value: Boolean){
        _isSuccess.value= value
    }
}
