package com.devapp.xgame.utils.iaa.utils

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import com.devapp.xgame.common.Constants

class PreferenceHelper {

    var preferences: SharedPreferences? = null
    fun init(context: Context) {
        preferences = context.getSharedPreferences(Constants.PREFERENCE_NAME, Context.MODE_PRIVATE)

    }

    companion object {
        fun getInstance(): PreferenceHelper = PreferenceHolder.preferenceHelper
    }

    private object PreferenceHolder {
        val preferenceHelper = PreferenceHelper()
    }


    private inline fun SharedPreferences.edit(operation: (SharedPreferences.Editor) -> Unit) {
        val editor = this.edit()
        operation(editor)
        editor.apply()
    }

    fun SharedPreferences.clean() {
        val editor = this.edit()
        editor.clear()
        editor.apply()
    }


    fun setValue(key: String, value: Any?) {
        try {
            preferences?.apply {
                when (value) {
                    is String -> edit { it.putString(key, value) }
                    is Int -> edit { it.putInt(key, value) }
                    is Boolean -> edit { it.putBoolean(key, value) }
                    is Float -> edit { it.putFloat(key, value) }
                    is Long -> edit { it.putLong(key, value) }
                    else -> Log.e("PreferenceHelper", "Not yet implemented")
                }
            }
        } catch (e: Exception) {
            Log.e("PreferenceHelper", "Error: $e")
        }
    }

    fun remove(key: String) {
        try {
            preferences?.apply {
                edit { it.remove(key) }
            }
        } catch (e: Exception) {
            Log.e("PreferenceHelper", "Error: $e")
        }
    }

    inline fun <reified T : Any> get(key: String, defaultValue: T): T {
        try {
            preferences?.apply {
                when (T::class) {
                    String::class -> return getString(key, defaultValue as String) as T
                    Int::class -> return getInt(key, defaultValue as Int) as T
                    Boolean::class -> return getBoolean(key, defaultValue as Boolean) as T
                    Float::class -> return getFloat(key, defaultValue as Float) as T
                    Long::class -> return getLong(key, defaultValue as Long) as T
                    else -> Log.e("PreferenceHelper", "Not yet implemented")
                }
            }
        } catch (e: Exception) {
            Log.e("PreferenceHelper", "Error: $e")
        }
        return defaultValue
    }

}