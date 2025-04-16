package com.devapp.xgame.common

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import android.util.DisplayMetrics
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.view.WindowManager
import android.view.animation.AnimationUtils
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import android.widget.Toast
import androidx.annotation.FloatRange
import androidx.core.content.ContextCompat
import androidx.core.view.doOnLayout
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SnapHelper
import com.bumptech.glide.Glide
import com.devapp.xgame.R
import com.devapp.xgame.common.Constants.ActionSendMail.INTENT_TITLE
import com.devapp.xgame.common.Constants.ActionSendMail.MAIL_TO
import com.devapp.xgame.common.Constants.ActionSendMail.RECIPIENT_EMAIL
import com.devapp.xgame.di.App
import com.devapp.xgame.helper.recyclerview.OnSnapPositionChangeListener
import com.devapp.xgame.helper.recyclerview.SnapScrollListener
import java.io.IOException
import java.nio.charset.StandardCharsets

fun View?.show() {
    this?.visibility = View.VISIBLE
}

fun View?.hide() {
    this?.visibility = View.GONE
}

fun View?.invisible() {
    this?.visibility = View.INVISIBLE
}

fun Context.getVersionName(): String? {
    return try {
        val pManager = packageManager
        val versionName =
            packageName?.let { pManager?.getPackageInfo(it, 0)?.versionName }
        val parts = versionName?.split(".")
        if (parts.isNullOrEmpty()) {
            null
        } else "v" + parts.joinToString("")
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

fun Context.isNetworkAvailable(): Boolean {
    val connectivityManager =
        getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?
    val nw = connectivityManager?.activeNetwork ?: return false
    val actNw = connectivityManager.getNetworkCapabilities(nw) ?: return false
    return when {
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
        //for other device how are able to connect with Ethernet
        actNw.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
        //for check internet over Bluetooth
//        actNw.hasTransport(NetworkCapabilities.TRANSPORT_BLUETOOTH) -> true
        else -> false
    }

}

fun Fragment.checkIfFragmentAttached(operation: Context.() -> Unit) {
    if (isAdded && context != null) {
        operation(requireContext())
    }
}

fun loadImageFromAsset(directory: String, intoView: ImageView) {
    Glide.with(App.instance.applicationContext).load(
        "file:///android_asset/$directory"
    ).into(intoView)
}

fun Context.sendMail(
    withMessage: Boolean = true
) {
    val osName = Build.VERSION.RELEASE
    val locale = this.resources.configuration.locales[0] ?: ""
    val manager = this.packageManager
    val info = manager.getPackageInfo(
        this.packageName, 0
    )
    val version = info.versionName

    val message = getString(
        R.string.message_email, osName, locale, version
    )

    val selectorIntent = Intent(Intent.ACTION_SENDTO)
    selectorIntent.data = Uri.parse(MAIL_TO)
    val emailIntent = Intent(Intent.ACTION_SEND)
    emailIntent.putExtra(Intent.EXTRA_EMAIL, arrayOf(RECIPIENT_EMAIL))
    emailIntent.putExtra(
        Intent.EXTRA_SUBJECT,
        getString(R.string.subject_feedback)
    )
    if (withMessage)
        emailIntent.putExtra(Intent.EXTRA_TEXT, message)
    emailIntent.selector = selectorIntent
    this.startActivity(Intent.createChooser(emailIntent, INTENT_TITLE))
}

fun RecyclerView.attachSnapHelperWithListener(
    snapHelper: SnapHelper,
    behavior: SnapScrollListener.Behavior = SnapScrollListener.Behavior.NOTIFY_ON_SCROLL,
    onSnapPositionChangeListener: OnSnapPositionChangeListener
) {
    snapHelper.attachToRecyclerView(this)
    val snapOnScrollListener =
        SnapScrollListener(snapHelper, behavior, onSnapPositionChangeListener)
    addOnScrollListener(snapOnScrollListener)
}

fun RecyclerView.scrollToCentered(
    newPosition: Int,
    @FloatRange(from = 1.0) speed: Float = 200F
) {
    val smoothScroller = object : LinearSmoothScroller(context) {

        override fun calculateDxToMakeVisible(view: View?, snapPref: Int): Int {
            val dxToStart = super.calculateDxToMakeVisible(view, SNAP_TO_START)
            val dxToEnd = super.calculateDxToMakeVisible(view, SNAP_TO_END)
            return (dxToStart + dxToEnd) / 2
        }

        override fun calculateSpeedPerPixel(displayMetrics: DisplayMetrics?): Float {
            val destiny = displayMetrics?.densityDpi
            return if (destiny == null) super.calculateSpeedPerPixel(displayMetrics) else (speed / destiny)
        }
    }
    doOnLayout {
        smoothScroller.targetPosition = newPosition
        layoutManager?.startSmoothScroll(smoothScroller)
    }
}

fun SnapHelper.getSnapPosition(recyclerView: RecyclerView): Int {
    val layoutManager = recyclerView.layoutManager ?: return RecyclerView.NO_POSITION
    val snapView = findSnapView(layoutManager) ?: return RecyclerView.NO_POSITION
    return layoutManager.getPosition(snapView)
}

fun getJsonFromAssets(context: Context, filename: String): String? {
    var jsonString: String? = null
    try {
        val inputStream = context.assets.open(filename)
        val size = inputStream.available()
        val buffer = ByteArray(size)
        inputStream.read(buffer)
        inputStream.close()
        jsonString = String(buffer, StandardCharsets.UTF_8)
    } catch (e: IOException) {
        e.printStackTrace()
    }
    return jsonString
}

fun ImageView.setUrl(
    url: String
) {
    Glide.with(context.applicationContext)
        .load(url)
        .centerCrop()
        .into(this)
}

fun View.setSingleClick(
    clickSpendTime: Long = 500L,
    execution: () -> Unit
) {
    setOnClickListener(object : View.OnClickListener {
        var lastClickTime: Long = 0
        override fun onClick(p0: View?) {
            if (SystemClock.elapsedRealtime() - lastClickTime < clickSpendTime) {
                return
            }
            lastClickTime = SystemClock.elapsedRealtime()
            execution.invoke()
        }
    })
}


var statusBarColor: Int? = 0
var isUnLimitBG = false
fun Activity.setStatusBarExt(color: Int? = null, isFloat: Boolean = false) {
    color?.let {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.apply {
//                systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                setSystemBarsAppearance(
//                   if (color == Color.TRANSPARENT) 0 else WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS,
                    WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                )
//                window.setDecorFitsSystemWindows(color != Color.TRANSPARENT)
//                window.setDecorFitsSystemWindows(true)
                show(WindowInsets.Type.statusBars())
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (color == Color.TRANSPARENT) window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
            else window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        }
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR or
                    if (color == Color.TRANSPARENT || isFloat) View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN else View.SYSTEM_UI_FLAG_VISIBLE

        window.statusBarColor = color
        statusBarColor = color
        isUnLimitBG = color == Color.TRANSPARENT || isFloat
    }
}

fun Activity.setFullScreen(fullscreen: Boolean = true, isNoLimit: Boolean = true) {
//    if (fullscreen)
//        window.setFlags(LayoutParams.FLAG_LAYOUT_NO_LIMITS, LayoutParams.FLAG_LAYOUT_NO_LIMITS)
//    else window.setFlags(LayoutParams.FLAG_LAYOUT_IN_SCREEN, LayoutParams.FLAG_LAYOUT_NO_LIMITS)

    if (fullscreen) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.apply {
//                setSystemBarsAppearance(0, WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS)
                hide(WindowInsets.Type.statusBars())
            }
        } else {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN
            )
        }
    } else {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.insetsController?.show(WindowInsets.Type.statusBars())
        } else {
            window.clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN)
        }
    }
}

fun View.isVisible() = this.visibility == View.VISIBLE

fun View.loadAnimShowMessage(isShow: Boolean) {
    if (isShow) {
        val anim =
            AnimationUtils.loadAnimation(context, R.anim.cast_message_show)
        this.startAnimation(anim)
        this.show()
    } else if (this.isVisible()) {
        val anim =
            AnimationUtils.loadAnimation(context, R.anim.cast_message_hide)
        this.startAnimation(anim)
        this.hide()
    }
}

fun View.loadAnimShowMessageFromTop(isShow: Boolean) {
    if (isShow) {
        val anim =
            AnimationUtils.loadAnimation(context, R.anim.message_show_from_top)
        this.startAnimation(anim)
        this.show()
    } else if (this.isVisible()) {
        val anim =
            AnimationUtils.loadAnimation(context, R.anim.message_hide_from_bottom)
        this.startAnimation(anim)
        this.hide()
    }
}

val Long.toTime: String
    get() {
        val second = this / 1000 % 60
        val minute = this / (1000 * 60) % 60
        val hour = this / (1000 * 60 * 60) % 24
        return if (hour > 0) {
            String.format("%02d:%02d:%02d", hour, minute, second)
        } else {
            String.format("%02d:%02d", minute, second)
        }
    }

val listFilter = arrayListOf<List<Int>>().apply {
    add(listOf(R.color.start_ft_1, R.color.end_ft_1, R.color.solid_ft_1))
    add(listOf(R.color.start_ft_2, R.color.end_ft_2, R.color.solid_ft_2))
    add(listOf(R.color.start_ft_3, R.color.end_ft_3, R.color.solid_ft_3))
    add(listOf(R.color.start_ft_4, R.color.end_ft_4, R.color.solid_ft_4))
    add(listOf(R.color.start_ft_5, R.color.end_ft_5, R.color.solid_ft_5))
    add(listOf(R.color.start_ft_6, R.color.end_ft_6, R.color.solid_ft_6))
    add(listOf(R.color.start_ft_7, R.color.end_ft_7, R.color.solid_ft_7))
    add(listOf(R.color.start_ft_8, R.color.end_ft_8, R.color.solid_ft_8))
    add(listOf(R.color.start_ft_9, R.color.end_ft_9, R.color.solid_ft_9))
}

fun Context.setRandomItemBackground(view: View, drawable: Int, index: Int) {
    val listRandom = listFilter[index]
    if (listRandom.size != 3) return
    val layerDrawable =
        ContextCompat.getDrawable(this, drawable) as LayerDrawable?

    if (layerDrawable != null) {
        for (i in 0 until layerDrawable.numberOfLayers) {
            when (val dr = layerDrawable.getDrawable(i)) {
                is GradientDrawable -> {
                    dr.colors = if (i == 0) {
                        intArrayOf(
                            ContextCompat.getColor(this, listRandom[2]),
                            ContextCompat.getColor(this, listRandom[2])
                        )
                    } else {
                        intArrayOf(
                            ContextCompat.getColor(this, listRandom[1]),
                            ContextCompat.getColor(this, listRandom[0])
                        )
                    }
                }
            }
        }
    }

    view.background = layerDrawable
}

val Int.dp: Int
    get() = (this * Resources.getSystem().displayMetrics.density + 0.5f).toInt()

fun Fragment.showToast(msg: String) {
    Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
}
