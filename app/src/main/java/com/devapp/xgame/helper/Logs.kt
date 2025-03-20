package com.devapp.xgame.helper

import android.util.Log
import com.devapp.xgame.utils.iaa.BuildType
import com.devapp.xgame.utils.iaa.buildType


fun log(msg: String) {
    if (buildType has BuildType.DEBUG)
        Log.i(BASE_TAG, "$callerName4LogHelper: $msg")
}

fun logd(msg: String) {
    Log.d(BASE_TAG, "$callerName4LogHelper: $msg")
}

fun log(msg: Enum<*>) {
    if (buildType has BuildType.DEBUG)
        Log.i(BASE_TAG, "$callerName4LogHelper: $msg")
}

fun log() {
    if (buildType has BuildType.DEBUG)
        Log.i(BASE_TAG, callerName4LogHelper)
}

private val callerName4LogHelper: String
    get() = getCallerName(5)

val callerName: String
    get() = getCallerName(4)

private fun getCallerName(traceIndex: Int): String {
    if (!(buildType has BuildType.DEBUG)) return "BuildType.RELEASE"
    val trace = try {
        Thread.currentThread().stackTrace[traceIndex]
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

const val BASE_TAG = "AAA"
const val LF_TAG = "LIFE_CIRCLE_AUM"

object Logs {
    private var traceIndex: Int = 5

    fun b(s: String = "") {
        val callerName = getCallerName(traceIndex)
        Log.d("BBB", "$callerName: $s")

    }

    fun d(s: String = "") {
        if (buildType has BuildType.DEBUG) {
            val callerName = getCallerName(traceIndex)
            Log.d(BASE_TAG, "$callerName: $s")
        }
    }


    fun i() {
        if (buildType has BuildType.DEBUG) {
            val callerName = getCallerName(traceIndex)
            Log.i(BASE_TAG, callerName)
        }
    }

    fun i(msg: String) {
        try {
            if (buildType has BuildType.DEBUG) {
                val callerName = getCallerName(traceIndex)
                Log.i(BASE_TAG, "$callerName: $msg")
            }
        } catch (e: IndexOutOfBoundsException) {
            Log.i(BASE_TAG, "IndexOut: $msg")
        }
    }

    fun lifeCircle(msg: String) {
        if (buildType has BuildType.DEBUG) {
            val callerName = getCallerName(traceIndex)
            Log.i(LF_TAG, "$callerName: $msg")
        }
    }

    fun i(placement: String, msg: String) {
        if (buildType has BuildType.DEBUG) {
            val callerName = getCallerName(traceIndex)
            Log.i(BASE_TAG, "[$placement] $callerName: $msg")
        }
    }

    val caller: Logs
        get() {
            traceIndex = 6
            return this
        }

    fun caller(level: Int = 1): Logs {
        traceIndex = 5 + level
        return this
    }
}

infix fun Int.has(that: Int): Boolean = this and that == that