package com.demo.huynhtanphat_k234111414_m01

import android.content.Context
import android.content.SharedPreferences

/**
 * SessionManager - SharedPreferences-backed login session.
 *
 * Stores: isLoggedIn, userId, email, role.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "MobileCommerceSession"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_ID = "userId"
        private const val KEY_EMAIL = "email"
        private const val KEY_ROLE = "role"
        private const val KEY_FULL_NAME = "fullName"
    }

    fun saveSession(userId: Int, email: String, role: String, fullName: String = "") {
        val editor = prefs.edit()
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_EMAIL, email)
        editor.putString(KEY_ROLE, role)
        editor.putString(KEY_FULL_NAME, fullName)
        editor.apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getCurrentUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getCurrentEmail(): String = prefs.getString(KEY_EMAIL, "") ?: ""

    fun getCurrentRole(): String = prefs.getString(KEY_ROLE, "") ?: ""

    fun getCurrentFullName(): String = prefs.getString(KEY_FULL_NAME, "") ?: ""
}