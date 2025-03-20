package com.devapp.xgame.network.service

import com.devapp.xgame.model.VoiceChangerAudio
import com.devapp.xgame.model.VoiceChangerTask
import com.devapp.xgame.network.ApiResponseVoiceChangerData
import com.devapp.xgame.network.Endpoint
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface VoiceChangerService {

    @Multipart
    @Headers("accept: application/json")
    @POST(Endpoint.CREATE_VOICE_CHANGER_TASK_ID)
    suspend fun createTaskID(
        @Header("X-Request-ID") requestId: String,
        @Header("Authorization") authHeader: String,
        @Part file: MultipartBody.Part,
        @Part("model") model: RequestBody,
        @Part("type") type: RequestBody,
        @Part("transpose") transpose: RequestBody,
    ): Response<ApiResponseVoiceChangerData<VoiceChangerTask>>

    @Multipart
    @Headers("accept: application/json")
    @POST(Endpoint.CREATE_VOICE_CHANGER_TASK_ID)
    suspend fun createTTSTaskID(
        @Header("X-Request-ID") requestId: String,
        @Header("Authorization") authHeader: String,
        @Part("speaker") speaker: RequestBody,
        @Part("prompt") prompt: RequestBody,
        @Part("model") model: RequestBody,
        @Part("type") type: RequestBody,
        @Part("transpose") transpose: RequestBody
    ): Response<ApiResponseVoiceChangerData<VoiceChangerTask>>

    @Headers("accept: application/json")
    @GET("${Endpoint.CREATE_VOICE_CHANGER_TASK_ID}/{path}")
    suspend fun getAudioChanger(
        @Header("X-Request-ID") requestId: String,
        @Header("Authorization") authHeader: String,
        @Path("path") path: String
    ): Response<ApiResponseVoiceChangerData<VoiceChangerAudio>>
}