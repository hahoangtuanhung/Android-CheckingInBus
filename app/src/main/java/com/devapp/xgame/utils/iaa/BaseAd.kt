package com.devapp.xgame.utils.iaa

import android.app.Activity
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.util.DisplayMetrics
import android.util.Log
import android.widget.FrameLayout
import androidx.annotation.RequiresApi
import com.devapp.xgame.utils.iaa.utils.AdCallBack

private const val BASE_TAG = "ADSManager"

abstract class BaseAd<V> {
    var placementAd: AdPlacement = AdPlacement()
    var cbLoad: AdCallBack<V>? = null // Event callback load
    var cbShow: AdCallBack<V>? = null // Event callback show
    val adStack by lazy { mutableListOf<V>() }  // Ad stack

    var adLoaded: Boolean = false
    var adLoading: Boolean = false
    var adShowed: Boolean = false
    var adShowing: Boolean = false

    var adListFloor: MutableList<String> = mutableListOf()
    var adIdxFloor: Int = 0
    var currentId: String = ""

    protected fun splitListAdsId(unitId: String): List<String> {
        val listCircle = unitId.split(";")
        return listCircle
    }


    protected fun log(msg: String = "", stackTrace: Int = 5) {
//        if (buildType has RELEASE) return
        val callerName = getCallerName(stackTrace)
        Log.d(BASE_TAG, "[${placementAd.id}] $callerName: $msg")
    }

    protected fun log(msg: Enum<*>, stackTrace: Int = 5) {
//        if (buildType has RELEASE) return
        val callerName = getCallerName(stackTrace)
        Log.d(BASE_TAG, "[${placementAd.id}] $callerName:: $msg")
    }

    private fun getCallerName(stackTrace: Int = 5): String {
        val trace = try {
            Thread.currentThread().stackTrace[stackTrace]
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

    open fun load(context: Context, onLoad: AdCallBack<V>) {}
    open fun show(
        activity: Activity,
        showParams: RequestAdParams = RequestAdParams(),
        onShow: AdCallBack<V>
    ) {
    }

    open fun destroyAd() {
        if (adStack.isNotEmpty()) adStack.removeFirst()
    }

    protected val Long.int: Int get() = (this % Int.MAX_VALUE).toInt()
    protected val Int.dp: Int get() = (this * Resources.getSystem().displayMetrics.density + 0.5f).toInt()

    @RequiresApi(Build.VERSION_CODES.R)
    private fun getWidthR(activity: Activity): Int {
        val windowMetrics = activity.windowManager.currentWindowMetrics
        val bounds = windowMetrics.bounds
        val screenWidthPixels = bounds.width().toFloat()
        val density = activity.resources.displayMetrics.density
        val screenWidth = (screenWidthPixels / density).toInt()
        return screenWidth
    }

    private fun getWidthRLower(activity: Activity): Int {
        val display = activity.windowManager.defaultDisplay
        val outMetrics = DisplayMetrics()
        display?.getMetrics(outMetrics)
        val screenWidthPixels = outMetrics.widthPixels.toFloat()
        val density = activity.resources.displayMetrics.density
        val screenWidth = (screenWidthPixels / density).toInt()
        return screenWidth
    }

    @RequiresApi(Build.VERSION_CODES.R)
    private fun getHeightR(activity: Activity): Int {
        val windowMetrics = activity.windowManager.currentWindowMetrics
        val bounds = windowMetrics.bounds
        val screenHeightPixels = bounds.height().toFloat()
        val density = activity.resources.displayMetrics.density
        val screenHeight = (screenHeightPixels / density).toInt()
        return screenHeight
    }

    private fun getHeightRLower(activity: Activity): Int {
        val display = activity.windowManager.defaultDisplay
        val outMetrics = DisplayMetrics()
        display?.getMetrics(outMetrics)
        val screenHeightPixels = outMetrics.heightPixels.toFloat()
        val density = activity.resources.displayMetrics.density
        val screenHeight = (screenHeightPixels / density).toInt()
        return screenHeight
    }

    protected fun getScreenWidth(activity: Activity): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) getWidthR(activity)
        else getWidthRLower(activity)
    }

    protected fun getScreenHeight(activity: Activity): Int {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) getHeightR(activity)
        else getHeightRLower(activity)
    }
}

class RequestAdParams(var performAdView: FrameLayout? = null) {
}