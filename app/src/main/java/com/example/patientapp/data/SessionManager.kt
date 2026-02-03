package com.example.patientapp.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Single place that reads and writes the signed-in session. Keeps the same
 * preference keys the app already used, so existing sessions stay valid.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    val accessToken: String?
        get() = prefs.getString(KEY_ACCESS_TOKEN, null)?.takeIf { it.isNotBlank() }

    val userEmail: String?
        get() = prefs.getString(KEY_USER_EMAIL, null)

    /** A session only counts as signed in when a token is stored along with the flag. */
    val isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false) && accessToken != null

    fun saveLogin(email: String, token: String) {
        prefs.edit()
            .putBoolean(KEY_LOGGED_IN, true)
            .putString(KEY_USER_EMAIL, email)
            .putString(KEY_ACCESS_TOKEN, token)
            .apply()
    }

    fun clear() {
        prefs.edit().clear().apply()
    }

    companion object {
        const val PREFS_NAME = "UserSession"
        private const val KEY_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_EMAIL = "userEmail"
        private const val KEY_ACCESS_TOKEN = "access_token"
    }
}
