package com.devapp.xgame.utils.iaa.utils

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class CommonUtils private constructor() {
    fun splitListString(listString: String): List<String> {
        try {
            return listString.split(";").map { it }
        } catch (e: Exception) {
            e.printStackTrace()
            return listOf()
        }
    }

    val TAG = javaClass.name
    var context: Context? = null
    var prefs: SharedPreferences? = null

    fun initPref(context: Context, prefDir: String = "UserDefaults") {
        prefs = context.getSharedPreferences(prefDir, Context.MODE_PRIVATE)
    }

    /**
     * Save data to Shared Preferences
     * @param key: key data
     * @param value: value to store
     * @author ThaiAUM
     * @company XGame Studio
     */
    fun savePref(key: String, value: Any?) {
        value ?: return
        prefs ?: return
        prefs!!.edit().putString(key, value.toString()).apply()
    }

    /**
     * Save data to Shared Preferences
     * @param key: key data
     * @param value: value to store
     * @author ThaiAUM
     * @company XGame Studio
     */
    inline fun <reified T> savePrefs(key: String, value: T?) {
        value ?: return
        prefs ?: return
        when (T::class) {
            Boolean::class -> prefs!!.edit().putBoolean(key, value as Boolean).apply()
            Int::class -> prefs!!.edit().putInt(key, value as Int).apply()
            Long::class -> prefs!!.edit().putLong(key, value as Long).apply()
            Float::class -> prefs!!.edit().putFloat(key, value as Float).apply()
            else -> prefs!!.edit().putString(key, value.toString()).apply()
        }
    }

    /**
     * Get data from Shared Preferences
     * @param key: key data
     * @author ThaiAUM
     * @company XGame Studio
     */
    inline fun <reified T> getPrefs(key: String): T? {
        prefs ?: return null
        return when (T::class) {
            Boolean::class -> prefs!!.getBoolean(key, false) as? T
            Int::class -> prefs!!.getInt(key, 0) as? T
            Long::class -> prefs!!.getLong(key, 0L) as? T
            Float::class -> prefs!!.getFloat(key, 0F) as? T
            String::class -> prefs!!.getString(key, null) as? T
            else -> null
        }
    }

    /**
     * Get data from Shared Preferences
     * @param key: key data
     * @param defaultValue: value if not contain key
     * @author ThaiAUM
     * @company XGame Studio
     */
    inline fun <reified T> getPrefs(key: String, defaultValue: T): T? {
        prefs ?: return defaultValue
        return when (T::class) {
            Boolean::class -> {
                prefs!!.getBoolean(key, defaultValue as Boolean) as? T
            }

            Int::class -> prefs!!.getInt(key, defaultValue as Int) as? T
            Long::class -> prefs!!.getLong(key, defaultValue as Long) as? T
            Float::class -> prefs!!.getFloat(key, defaultValue as Float) as? T
            String::class -> prefs!!.getString(key, defaultValue as? String) as? T
            else -> null
        }
    }

    /**
     * Delete data from Shared Preferences
     * @param key: key data
     * @author ThaiAUM
     * @company XGame Studio
     */
    fun deletePref(key: String) {
        prefs?.edit()?.remove(key)?.apply()
    }

    /**
     * Default value by type (Class)
     * @author ThaiAUM
     * @company XGame Studio
     */
    inline fun <reified T> getDefaultValue(): T? {
        return when (T::class) {
            Boolean::class -> false as? T
            Int::class -> 0 as? T
            Long::class -> 0L as? T
            Float::class -> 0F as? T
            Double::class -> 0 as? T
            Char::class -> 0 as? T
            MutableList::class -> ArrayList<Any>() as T?
            else -> null
        }
    }

    /**
     * Check passed onboarding
     * @return true if has done onboarding
     * @author ThaiAUM
     * @company XGame Studio
     */
    fun hadPassedOnBoarding(): Boolean {
//        log(getPrefs<Boolean>(HAS_PASS_ONBOARDING, false).toString())
        return getPrefs<Boolean>(HAS_PASS_ONBOARDING, false) ?: false
    }

    val local = Locale.getDefault()

    companion object {
        @JvmStatic
        val instance by lazy { CommonUtils() }
        const val HAS_PASS_ONBOARDING = "HAS_PASS_ONBOARDING"
    }

    /**
     * Count day to now
     * @param sinceTimeMillis: start time as Long
     * @author ThaiAUM
     * @company XGame Studio
     */
    fun calcDayToNow(sinceTimeMillis: Long): Long {
        var rs = 0L
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val purchaseDateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(sinceTimeMillis), ZoneId.systemDefault()
            )
            rs = ChronoUnit.DAYS.between(purchaseDateTime, LocalDateTime.now())
        } else {
            val now = Calendar.getInstance()
            val since = Calendar.getInstance().apply {
                timeInMillis = sinceTimeMillis
            }
            val diffInMillis = now.timeInMillis - since.timeInMillis
            rs = TimeUnit.MILLISECONDS.toDays(diffInMillis)
        }
        return rs
    }

    inline fun <reified T> isCollectionType(clazz: Class<*>): Boolean {
        return clazz == T::class.java
    }
}