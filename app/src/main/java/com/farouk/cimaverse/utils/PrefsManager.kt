package com.farouk.cimaverse.utils

import android.content.Context
import android.content.SharedPreferences
import com.farouk.cimaverse.utils.Constants.KEY_DARK_MODE
import com.farouk.cimaverse.utils.Constants.KEY_IS_LOGGED_IN
import com.farouk.cimaverse.utils.Constants.KEY_USERNAME
import com.farouk.cimaverse.utils.Constants.KEY_USER_ID
import com.farouk.cimaverse.utils.Constants.PREFS_NAME

class PrefsManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var userId: Int
        get() = prefs.getInt(KEY_USER_ID, -1)
        set(value) = prefs.edit().putInt(KEY_USER_ID, value).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_LOGGED_IN, value).apply()

    var username: String?
        get() = prefs.getString(KEY_USERNAME, null)
        set(value) = prefs.edit().putString(KEY_USERNAME, value).apply()

    var isDarkMode: Boolean
        get() = prefs.getBoolean(KEY_DARK_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DARK_MODE, value).apply()

    fun logout() {
        prefs.edit().clear().apply()
    }
}