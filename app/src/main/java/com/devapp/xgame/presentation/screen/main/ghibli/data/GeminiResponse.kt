package com.devapp.xgame.presentation.screen.main.ghibli.data

import com.google.gson.annotations.SerializedName

data class GeminiResponse(
    val candidates: List<Candidate>
)

data class Candidate(
    val content: ContentData
)

data class ContentData(
    val parts: List<Part>
)

data class Part(
    val text: String? = null,
    @SerializedName("inlineData")
    val inlineData: InlineData? = null
)

data class InlineData(
    @SerializedName("mimeType") val mimeType: String,
    @SerializedName("data") val data: String
)
