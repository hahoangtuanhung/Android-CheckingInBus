package com.devapp.xgame.helper

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import com.devapp.xgame.presentation.MainActivity
import com.google.android.material.snackbar.Snackbar


@SuppressLint("StaticFieldLeak")
object DialogSnackBarUtils {
    private var activity: MainActivity? = null
    private var isShowSnackBar = false
    fun init(activity: MainActivity) {
        this.activity = activity
    }

    fun showDisconnectSnackBar(message: String? = null) {
        try {
            if (!isShowSnackBar) {
                isShowSnackBar = true
                activity?.binding?.root?.let {
                    Snackbar.make(
                        it,
                        message ?: "Không có kết nối mạng, vui lòng mở lại app để sử dụng",
                        Snackbar.LENGTH_LONG
                    ).show()
                }
                Handler(Looper.getMainLooper()).postDelayed({
                    isShowSnackBar = false
                }, 1000)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}