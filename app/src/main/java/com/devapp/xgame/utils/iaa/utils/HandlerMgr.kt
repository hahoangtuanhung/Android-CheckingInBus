package com.devapp.xgame.utils.iaa.utils

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleObserver
import androidx.lifecycle.LifecycleOwner

class HandlerMgr private constructor() : LifecycleObserver {
    private val handler = Handler(Looper.getMainLooper())
    private val runnableMap by lazy { HashMap<String, Runnable>() }


    fun post(
        delayMillis: Long = 0, runnable: Runnable, lifecycleOwner: LifecycleOwner? = null
    ): Runnable {
        handler.postDelayed(runnable, delayMillis)
        lifecycleOwner?.let {
            registerLifecycleOwner(lifecycleOwner, runnable)
        }
        return runnable
    }


    fun post(
        tag: String, delayMillis: Long = 0, runnable: Runnable
    ): Runnable {
        handler.postDelayed(runnable, delayMillis)
        runnableMap[tag] = runnable
        return runnable
    }


    fun removeCallbacks(runnable: Runnable) {
        handler.removeCallbacks(runnable)
    }


    fun removeCallbacks(tag: String) {
        runnableMap[tag]?.let {
            handler.removeCallbacks(it)
            runnableMap.remove(tag)
        }
    }


    private fun registerLifecycleOwner(lifecycleOwner: LifecycleOwner, runnable: Runnable) {
        lifecycleOwner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                removeCallbacks(runnable)
                owner.lifecycle.removeObserver(this)
            }
        })
    }

    companion object {
        val instance by lazy { HandlerMgr() }
    }
}