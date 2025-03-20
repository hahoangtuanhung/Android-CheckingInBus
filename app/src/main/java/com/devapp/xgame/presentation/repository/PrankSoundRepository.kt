package com.devapp.xgame.presentation.repository

import com.devapp.xgame.network.APIDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class PrankSoundRepository @Inject constructor(private val apiDataSource: APIDataSource) {
    suspend fun getDataVoiceChanger(code: String) = flow {
        emit(apiDataSource.getDataVoiceChanger(code))
    }.flowOn(Dispatchers.IO)

    suspend fun getDataPrankSound() = flow {
        emit(apiDataSource.getDataPrankSound())
    }.flowOn(Dispatchers.IO)

    suspend fun getDataFakeCall() = flow {
        emit(apiDataSource.getDataFakeCall())
    }.flowOn(Dispatchers.IO)
}