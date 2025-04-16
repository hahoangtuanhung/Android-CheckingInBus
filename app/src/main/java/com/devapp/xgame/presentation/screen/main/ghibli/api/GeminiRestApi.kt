package com.devapp.xgame.presentation.screen.main.ghibli.api

import GeminiRequest
import com.devapp.xgame.presentation.screen.main.ghibli.data.GeminiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface GeminiRestApi {
    @POST("v1beta/models/gemini-2.0-flash-exp-image-generation:generateContent")
    @Headers("Content-Type: application/json")
    suspend fun generateImage(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): Response<GeminiResponse>
}