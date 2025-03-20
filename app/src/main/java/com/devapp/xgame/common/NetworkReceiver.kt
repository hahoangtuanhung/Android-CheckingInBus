package com.devapp.xgame.common

import android.annotation.SuppressLint
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.util.Log
import com.devapp.xgame.R
import com.devapp.xgame.presentation.screen.dialog.LoadingDialog
import com.devapp.xgame.utils.iaa.ADSManager

class NetworkReceiver(private val activity: Activity) : BroadcastReceiver() {


    @SuppressLint("UnsafeProtectedBroadcastReceiver")
    override fun onReceive(context: Context?, intent: Intent?) {
        try {
            if (isNetworkAvailable(context)) {
//                ADSManager.instance.initADS(activity)
                LoadingDialog.dismiss()
            } else {
                LoadingDialog.show(activity, activity.getString(R.string.network_error))
            }
        } catch (e: Exception) {
            Log.e("Error", "Error: $e")
        }
    }

    private fun isNetworkAvailable(context: Context?): Boolean {
        val connectivityManager =
            context?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkCapabilities =
            connectivityManager.activeNetwork ?: return false
        val activeNetwork =
            connectivityManager.getNetworkCapabilities(networkCapabilities) ?: return false
        return activeNetwork.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }


}
