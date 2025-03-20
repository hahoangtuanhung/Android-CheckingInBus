package com.devapp.xgame.helper

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.graphics.Insets
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.DisplayMetrics
import android.view.View
import android.view.WindowInsets
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.LayoutManager
import java.text.DateFormat
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.regex.Pattern

object Utility {
    //hide keyboard
    fun hideKeyboard(activity: Activity) {
        val imm: InputMethodManager? =
            activity.getSystemService(Activity.INPUT_METHOD_SERVICE) as InputMethodManager?
        //Find the currently focused view, so we can grab the correct window token from it.
        var view: View? = activity.currentFocus
        //If no view currently has focus, create a new one, just so we can grab a window token from it
        if (view == null) {
            view = View(activity)
        }
        imm?.hideSoftInputFromWindow(view.windowToken, 0)
    }


    fun openBrowser(url: String, context: Context?) {
        try {
            context?.let {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                it.startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getAndroidApiLevel(): Int {
        return when (Build.VERSION.SDK_INT) {
            24 -> 7 // Android 7 Nougat
            26 -> 8 // Android 8 Oreo
            28 -> 9 // Android 9 Pie
            29 -> 19 // Android 10 Q
            30 -> 11 // Android 11 R
            31 -> 12 // Android 12 S
            32 -> 12 // Android 12L
            33 -> 13 // Android 13 Tiramisu
            34 -> 14 // Android 14 Upside Down Cake
            else -> 0
        }
    }

    fun getAppVersionName(context: Context): String {
        return try {
            val packageInfo: PackageInfo =
                context.packageManager.getPackageInfo(context.packageName, 0)
            packageInfo.versionName
        } catch (e: PackageManager.NameNotFoundException) {
            e.printStackTrace()
            ""
        }
    }

     fun getWidthScreen(activity: Activity): Int {
        return if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) {
            val displayMetrics = DisplayMetrics()
           activity.windowManager.defaultDisplay.getMetrics(displayMetrics)
            displayMetrics.widthPixels
        } else {
            val windowMetrics = activity.windowManager.currentWindowMetrics
            val insets: Insets =
                windowMetrics.windowInsets.getInsetsIgnoringVisibility(WindowInsets.Type.systemBars())
            windowMetrics.bounds.width() - insets.left - insets.right
        }
    }

    @SuppressLint("HardwareIds")
    fun getDeviceId(context: Context?): String {
        return Settings.Secure.getString(context?.contentResolver, Settings.Secure.ANDROID_ID)
    }

    fun convertDateTimeToDateTime(date: String?, old_format: Int, new_format: Int): String? {
        var dateTimeReturn = ""
        var oldFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        when (old_format) {
            1 -> {
                oldFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            }

            2 -> {
                oldFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            }

            3 -> {
                oldFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ssZ")
            }

            4 -> {
                oldFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ")
            }

            5 -> {
                oldFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            }

            6 -> {
                oldFormat = SimpleDateFormat("HH:mm:ss.SS")
            }

            else -> {}
        }
        var newFormat: DateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        when (new_format) {
            1 -> {
                newFormat = SimpleDateFormat("hh:mm a")
            }

            2 -> {
                newFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            }

            3 -> {
                newFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ssZ")
            }

            4 -> {
                newFormat = SimpleDateFormat("dd/MM/yyyy KK:mm a")
            }

            5 -> {
                newFormat = SimpleDateFormat("dd/MM/yyyy")
            }

            6 -> {
                newFormat = SimpleDateFormat("dd.MM.yyyy")
            }

            7 -> {
                newFormat = SimpleDateFormat("HH:mm:ss")
            }

            8 -> {
                newFormat = SimpleDateFormat("HH:mm dd/MM/yyyy")
            }

            else -> {}
        }
        try {
            val time = newFormat.format(oldFormat.parse(date))
            dateTimeReturn = time.toString()
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return dateTimeReturn
    }

    fun convertDateTimeToTimeStamp(date: String?, type_format: Int): Long {
        var dateTimeReturn: Long = 0
        var format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
        when (type_format) {
            1 -> {
                format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss")
            }

            2 -> {
                format = SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
            }

            3 -> {
                format = SimpleDateFormat("yyyy-MM-dd HH:mm:ssZ")
            }

            4 -> {
                format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'")
            }

            else -> {}
        }
        try {
            val past = format.parse(date)
            dateTimeReturn = past.time
        } catch (e: ParseException) {
            e.printStackTrace()
        }
        return dateTimeReturn
    }

    fun convertCountNumberToString(number: Int, suffix: String): String? {
        var countCounverted = ""
        countCounverted = if (number < 1000) {
            number.toString() + ""
        } else if (number < 1000000) {
            (number / 1000).toString() + "," + number % 1000 / 100 + "K"
        } else if (number < 1000000000) {
            (number / 1000000).toString() + "," + number % 1000000 / 1000 + "Tr"
        } else {
            (number / 1000000000).toString() + "Tỉ"
        }
        if (!suffix.isEmpty()) countCounverted += " $suffix"
        return countCounverted
    }

    fun setLayoutManager(
        context: Context, rcv: RecyclerView, orientation: Int, type: String, span: Int = 0
    ) {
        var layoutManager: LayoutManager? = null
        when (type) {
            "Grid" -> {
                layoutManager = GridLayoutManager(context, span, orientation, false)
            }

            "Linear" -> {
                layoutManager = LinearLayoutManager(context, orientation, false)
            }
        }
        rcv.layoutManager = layoutManager
    }


    fun getVNDayName(day: String): String {
        return when (day) {
            "Mon" -> "Thứ Hai"
            "Tue" -> "Thứ Ba"
            "Wed" -> "Thứ Tư"
            "Thu" -> "Thứ Năm"
            "Fri" -> "Thứ Sáu"
            "Sat" -> "Thứ Bảy"
            "Sun" -> "Chủ Nhật"
            else -> ""
        }
    }

    fun isValidEmail(email: String?): Boolean {
        return if (email != null && email.isNotEmpty()) {
            val ePattern =
                "^[a-zA-Z0-9.!#$%&'*+/=?^_`{|}~-]+@((\\[[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\.[0-9]{1,3}\\])|(([a-zA-Z\\-0-9]+\\.)+[a-zA-Z]{2,}))$"
            val p = Pattern.compile(ePattern)
            val m = p.matcher(email)
            m.matches()
        } else false
    }

    fun isValidPassword(password: String?): Boolean {
        val ePattern = "^(?=.*[0-9])(?=.*[a-zA-Z]).{6,}$"
        val p = Pattern.compile(ePattern)
        val m = p.matcher(password)
        return m.matches()
    }

    fun copyTextToClipboard(context: Context, text: String?) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("text", text)
        clipboard.setPrimaryClip(clip)
        Toast.makeText(context, "Đã lưu vào bộ nhớ.", Toast.LENGTH_SHORT).show()
    }


    fun getScreenWidth(context: Activity): Int {
        val displayMetrics = DisplayMetrics()
        context.windowManager.defaultDisplay.getMetrics(displayMetrics)
        return displayMetrics.widthPixels
    }


}