package com.devapp.xgame.utils.firebase

import android.os.Bundle
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.analytics.analytics
import com.devapp.xgame.utils.iaa.BuildType.DEBUG
import com.devapp.xgame.utils.iaa.buildType
import com.devapp.xgame.utils.iaa.utils.has

private const val BASE_TAG = "FIREBASE"
class FirebaseAnalyticManager {

    companion object {
        val instance by lazy { FirebaseAnalyticManager() }
    }

    fun logEvent(name: String, bundle: Bundle) {
        Log.d(BASE_TAG, name)
        if (buildType has DEBUG) return
        Firebase.analytics.logEvent(name, bundle)
    }

    fun logEvent(name: String, params: HashMap<String, String> = HashMap()) {
//        Log.d(BASE_TAG, name)
        if (buildType has DEBUG) return
        val bundle = Bundle()
        for ((key, value) in params) {
            bundle.putString(key, value)
        }
        Firebase.analytics.logEvent(name, bundle)
    }



}