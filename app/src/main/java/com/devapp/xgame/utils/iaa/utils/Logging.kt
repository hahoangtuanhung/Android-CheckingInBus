package com.devapp.xgame.utils.iaa.utils

import android.util.Log
import com.devapp.xgame.utils.iaa.BuildType.RELEASE
import com.devapp.xgame.utils.iaa.buildType

private const val BASE_TAG = "ADSManager"

object Logging {
    fun log(msg: String = "") {
//        if (buildType has RELEASE) return
        val callerName = getCallerName()
        Log.d(BASE_TAG, "$callerName: $msg")
    }

    private fun getCallerName(): String {
        val trace = try {
            Thread.currentThread().stackTrace[5]
        } catch (e: IndexOutOfBoundsException) {
            Thread.currentThread().stackTrace.last()
        }
        val caller =
            trace.className.substringAfterLast(".").substringBeforeLast("$").replace("$", ".")
        val method =
            trace.methodName.substringBeforeLast("$").replace("$", ".").replace("invoke", "lambda")
        val callerM = "${caller}.${method}".replace(".lambda", "")
        return "${callerM}[${trace.lineNumber}]"
    }
}