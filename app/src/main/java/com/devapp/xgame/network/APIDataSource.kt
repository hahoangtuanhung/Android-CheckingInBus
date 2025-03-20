package com.devapp.xgame.network

import android.content.Context
import com.devapp.xgame.network.service.AppService
import com.devapp.xgame.network.service.VoiceChangerService
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

class APIDataSource @Inject constructor(
    private val appService: AppService,
    private val voiceChangerService: VoiceChangerService,
    context: Context
) :
    BaseDataSource(context) {
    suspend fun getDataPrankSound() = safeApiCall { appService.getPrankSound() }

    suspend fun getDataVoiceChanger(code: String) = safeApiCall { appService.getVoiceChanger(code) }

    suspend fun getDataFakeCall() = safeApiCall { appService.getFakeCall() }

    suspend fun createVoiceChangerTaskID(
        acToken: String,
        body: MultipartBody.Part,
        model: RequestBody,
        type: RequestBody,
        transpose: RequestBody,
        requestId: String
    ) = safeApiCall {
        voiceChangerService.createTaskID(
            requestId,
            acToken,
            body,
            model,
            type,
            transpose
        )
    }

    suspend fun getAudioVoiceChanger(
        acToken: String,
        path: String,
        requestId: String
    ) = safeApiCall { voiceChangerService.getAudioChanger(requestId, acToken, path) }

    suspend fun createTTSTaskID(
        acToken: String,
        speaker: RequestBody,
        prompt: RequestBody,
        model: RequestBody,
        type: RequestBody,
        transpose: RequestBody,
        requestId: String
    ) = safeApiCall {
        voiceChangerService.createTTSTaskID(
            requestId,
            acToken,
            speaker,
            prompt,
            model,
            type,
            transpose
        )
    }
}
