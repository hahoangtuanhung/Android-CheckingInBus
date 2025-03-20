package com.devapp.xgame.base

import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.devapp.xgame.R
import com.devapp.xgame.common.NetworkReceiver
import com.devapp.xgame.common.isNetworkAvailable
import com.devapp.xgame.presentation.screen.dialog.LoadingDialog

abstract class BaseActivity : AppCompatActivity() {
    private val backHandler by lazy { Handler(Looper.getMainLooper()) }
    private var networkReceiver: NetworkReceiver? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        networkReceiver = NetworkReceiver(this)
        registerReceiver(networkReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onDestroy() {
        backHandler.removeCallbacksAndMessages(null)
        try {
            networkReceiver?.let {
                unregisterReceiver(it)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        super.onDestroy()
    }
}