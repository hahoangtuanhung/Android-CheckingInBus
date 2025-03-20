package com.devapp.xgame.presentation.screen.main.fakecall

class PrankSoundState(
    val data: Any? = null,
    val stateStatus: Status? = null,
    val msg: String? = null
) {
    companion object {
        fun loadSuccess(data: Any, msg: String? = null) =
            PrankSoundState(data, Status.SUCCESS, msg)

        fun loading(msg: String? = null) = PrankSoundState(null, Status.LOADING, msg)

        fun loadFail(data: Any? = null, msg: String? = null) =
            PrankSoundState(data, Status.FAIL, msg)
    }

    enum class Status {
        SUCCESS,
        LOADING,
        FAIL,
    }
}