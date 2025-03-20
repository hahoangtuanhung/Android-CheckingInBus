package com.devapp.xgame.model

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class MainCharacter(
    @Expose
    @SerializedName("id")
    val id: String? = null,

    @Expose
    @SerializedName("thumb")
    val thumb: String? = null,

    @Expose
    @SerializedName("name")
    val name: String? = null,

    @Expose
    @SerializedName("anim")
    val anim: String? = null,

    @Expose
    @SerializedName("merge_character")
    val mergeCharacters: List<MergeCharacter>? = null

) : Serializable {

}
