package com.devapp.xgame.model

data class HomeData(
    val categories: List<PrankSoundCategories> = arrayListOf(),
    val type: Int = 1
)
