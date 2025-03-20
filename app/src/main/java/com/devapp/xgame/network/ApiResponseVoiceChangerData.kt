package com.devapp.xgame.network

import com.devapp.xgame.model.MetaData

data class ApiResponseVoiceChangerData<T>(
    var meta: MetaData,
    var data: T
)