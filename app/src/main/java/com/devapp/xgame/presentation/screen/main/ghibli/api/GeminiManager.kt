package com.devapp.xgame.presentation.screen.main.ghibli.api

import Content
import GeminiRequest
import InlineData
import Part
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Base64
import com.devapp.xgame.BuildConfig
import com.devapp.xgame.presentation.screen.main.ghibli.FileUtils
import com.devapp.xgame.presentation.screen.main.ghibli.data.*
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.File

object GeminiManager {
    private const val API_KEY = "AIzaSyBuRQo5AwrDDR5iC-M_fmvI_22XqqIOLz8" // Bạn nên đưa vào local.properties

    suspend fun generateImageBase64(context: Context, imageUri: Uri, prompt: String): String {
        val imageFile = FileUtils.uriToFile(context, imageUri)
        val imageBytes = imageFile.readBytes()
        val base64Image = Base64.encodeToString(imageBytes, Base64.NO_WRAP)

        val request = GeminiRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData("image/jpeg", base64Image))
                    )
                )
            )
        )

        val response = GeminiRetrofitClient.api.generateImage(
            apiKey = BuildConfig.GEMINI_API_KEY,
            request = request
        )

        if (response.isSuccessful) {
            val body = response.body()
            val generatedBase64 = body
                ?.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.inlineData?.data

            return generatedBase64 ?: throw Exception("No image in response")

            // debug no img in response
//            val candidate = body?.candidates?.firstOrNull()
//            if (candidate == null) {
//                throw Exception("No candidate found in response")
//            }
//
//            val parts = candidate.content.parts
//            if (parts.isEmpty()) {
//                throw Exception("No parts in candidate content")
//            }
//
//            val imagePart = parts.firstOrNull { it.inlineData != null }
//            if (imagePart?.inlineData?.data == null) {
//                throw Exception("No inline image data found in parts")
//            }
//
//            val generatedBase64 = imagePart.inlineData.data
//            return generatedBase64
        } else {
            throw Exception("Gemini API failed: ${response.code()}")
        }
    }

// tao anh tu van ban
suspend fun generateTextToImageBase64(context: Context, prompt: String): String {
    val request = GeminiRequest(
        contents = listOf(
            Content(parts = listOf(Part(text = prompt)))
        )
    )

    val response = GeminiRetrofitClient.api.generateImage(
        apiKey = BuildConfig.GEMINI_API_KEY,
        request = request
    )

    if (response.isSuccessful) {
        return response.body()
            ?.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull { it.inlineData?.mimeType?.startsWith("image/") == true }
            ?.inlineData
            ?.data ?: throw Exception("Không có ảnh trả về từ Gemini.")
    } else {
        throw Exception("Lỗi API Gemini: ${response.code()}")
    }
}
}
