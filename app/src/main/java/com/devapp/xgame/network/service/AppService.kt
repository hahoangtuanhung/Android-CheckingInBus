package com.devapp.xgame.network.service

import com.devapp.xgame.common.Constants
import com.devapp.xgame.model.Contact
import com.devapp.xgame.model.PrankSoundCategories
import com.devapp.xgame.model.VoiceChanger
import com.devapp.xgame.network.ApiResponseData
import com.devapp.xgame.network.Endpoint
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AppService {
    @GET(Endpoint.GET_PRANK_SOUND)
    suspend fun getPrankSound(): Response<ApiResponseData<List<PrankSoundCategories>>>

    @GET(Endpoint.GET_FAKE_CALL)
    suspend fun getFakeCall(): Response<ApiResponseData<List<Contact>>>

    @GET(Endpoint.GET_VOICE_CHANGER)
    suspend fun getVoiceChanger(@Query(Constants.PRANK_SOUND_CATEGORIES_KEY) code: String): Response<ApiResponseData<List<VoiceChanger>>>
}