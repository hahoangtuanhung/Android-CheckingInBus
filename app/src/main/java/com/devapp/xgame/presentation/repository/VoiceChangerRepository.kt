package com.devapp.xgame.presentation.repository

import com.devapp.xgame.network.APIDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject

class VoiceChangerRepository @Inject constructor(private val apiDataSource: APIDataSource) {
    suspend fun createVoiceChangerTaskID(
        acToken: String,
        body: MultipartBody.Part,
        model: RequestBody,
        type: RequestBody,
        transpose: RequestBody,
        requestId: String
    ) = flow {
        emit(
            apiDataSource.createVoiceChangerTaskID(
                acToken,
                body,
                model,
                type,
                transpose,
                requestId
            )
        )
    }.flowOn(Dispatchers.IO)

    suspend fun getAudioChanger(
        acToken: String,
        path: String,
        requestId: String
    ) = flow {
        emit(apiDataSource.getAudioVoiceChanger(acToken, path, requestId))
    }.flowOn(Dispatchers.IO)

    suspend fun createTTSTaskID(
        acToken: String,
        speaker: RequestBody,
        prompt: RequestBody,
        model: RequestBody,
        type: RequestBody,
        transpose: RequestBody,
        requestId: String
    ) = flow {
        emit(
            apiDataSource.createTTSTaskID(
                acToken,
                speaker,
                prompt,
                model,
                type,
                transpose,
                requestId
            )
        )
    }.flowOn(Dispatchers.IO)

}