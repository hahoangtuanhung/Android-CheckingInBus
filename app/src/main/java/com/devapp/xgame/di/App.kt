package com.devapp.xgame.di

import android.annotation.SuppressLint
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.app.LocaleManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.LocaleList
import android.os.Looper
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.appsflyer.AppsFlyerConversionListener
import com.devapp.xgame.common.Constants
import com.devapp.xgame.helper.Logs
import com.devapp.xgame.helper.PlayerInstance
import com.devapp.xgame.utils.UserDefaults
import com.devapp.xgame.utils.iaa.ADSManager
import com.devapp.xgame.utils.iaa.utils.Placement
import com.devapp.xgame.utils.iaa.utils.PreferenceHelper
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.firebase.FirebaseApp
import com.google.firebase.ktx.Firebase
import com.google.firebase.messaging.ktx.messaging
import dagger.hilt.android.HiltAndroidApp
import java.util.Locale

@HiltAndroidApp
class App : Application(), AppsFlyerConversionListener,
    Application.ActivityLifecycleCallbacks, LifecycleEventObserver {

    var canShowResume = false
    var isPassIntro = false

    companion object {
        @SuppressLint("StaticFieldLeak")
        @JvmStatic
        lateinit var instance: App
            private set
    }

    var currentActivity: Activity? = null

    override fun onCreate() {
        super.onCreate()
        if (!isMainProcess()) return
        instance = this
        PlayerInstance.initPlayer(this)
        PreferenceHelper.getInstance().init(this)
        updateLanguage()
        registerActivityLifecycleCallbacks(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        UserDefaults.standard.load(this)
        FirebaseApp.initializeApp(this)
        Firebase.messaging.isAutoInitEnabled = true
        var timeOpen = PreferenceHelper.getInstance().get(Constants.TIME_OPEN, 0)
        timeOpen += 1
        PreferenceHelper.getInstance().setValue(Constants.TIME_OPEN, timeOpen)


        //TODO: turn off debug
        ADSManager.instance.initialize(this, true)
        ADSManager.instance.removeAds()


    }

    private fun updateLanguage() {
        val languageCode =
            PreferenceHelper.getInstance().get(Constants.LANGUAGE_CODE, "")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getSystemService(LocaleManager::class.java)?.applicationLocales =
                LocaleList(Locale.forLanguageTag(languageCode))
        } else {
            val appLocale = LocaleListCompat.forLanguageTags(languageCode)
            AppCompatDelegate.setApplicationLocales(appLocale)
        }
    }

    private fun turnOnDeviceTest(isTurnOn: Boolean, deviceCode: String) {
        if (isTurnOn) {
            val testDeviceIds = listOf(deviceCode)
            val configuration =
                RequestConfiguration.Builder().setTestDeviceIds(testDeviceIds).build()
            MobileAds.setRequestConfiguration(configuration)
        }
    }

    private fun isMainProcess(): Boolean {
        return try {
            val processName = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                getProcessName()
            } else {
                val pid = android.os.Process.myPid()
                val manager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager?
                manager?.runningAppProcesses?.find { it.pid == pid }?.processName
            }
            processName == packageName
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        Log.d(javaClass.name, "onActivityCreated")
    }

    override fun onActivityStarted(activity: Activity) {
        Log.d(javaClass.name, "onActivityStarted")
        currentActivity = activity
    }

    override fun onActivityResumed(activity: Activity) {}

    override fun onActivityPaused(activity: Activity) {}

    override fun onActivityStopped(activity: Activity) {
        UserDefaults.standard.set(
            Constants.ADS.OPEN_DELTA_TIME,
            (System.currentTimeMillis() / 1000).toInt()
        )
    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}

    override fun onActivityDestroyed(activity: Activity) {

    }

    override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {}

    override fun onConversionDataFail(p0: String?) {}

    override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {}

    override fun onAttributionFailure(p0: String?) {}


    private val handler by lazy { Handler(Looper.getMainLooper()) }
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        if (event == Lifecycle.Event.ON_START) {
            try {
                currentActivity?.let { activity ->
                    Logs.b("ZZZ canShowResume $canShowResume - ${ADSManager.instance.isNativeFullShowing}")
                    if (canShowResume && !ADSManager.instance.isNativeFullShowing) {
                        handler.removeCallbacksAndMessages(null)
                        handler.postDelayed({
                            if (PreferenceHelper.getInstance()
                                    .get(Constants.ADS.IS_SHOW_INTER_RESUME, false)
                            ) {
                                ADSManager.instance.showInterResume(
                                    activity,
                                    Placement.ADS_RESUME.txt
                                )
                            } else {
                                ADSManager.instance.showFullAdsCircle(activity, Placement.ADS_RESUME.txt)
                            }
                        }, 750)
                    }
                    canShowResume = true
                }
            } catch (e: Exception) {
                Log.e("Error", "Error: $e")
            }
        }
    }

}