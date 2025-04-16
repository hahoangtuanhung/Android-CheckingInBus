package com.devapp.xgame.presentation.screen.main.ghibli.api

import android.graphics.Bitmap
import kotlinx.coroutines.delay

object GeminiService {
    suspend fun generateGhibliImage(original: Bitmap, stylePath: String): Bitmap {
        delay(3000) // Giả lập call API
        return original
    }
}