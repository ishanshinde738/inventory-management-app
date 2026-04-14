package com.example.inventoryapp.data.utils

import android.content.Context
import android.content.SharedPreferences
import com.example.inventoryapp.data.model.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("user_session", Context.MODE_PRIVATE)

    companion object {
        const val KEY_IS_LOGGED_IN = "is_logged_in"
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_DEPARTMENT = "department"
        const val KEY_USER_TYPE = "user_type"
        const val KEY_EMAIL = "email"
        const val KEY_MOBILE = "mobile"
    }

    fun saveUserSession(user: User) {
        val editor = prefs.edit()
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, user.id)
        editor.putString(KEY_USERNAME, user.username)
        editor.putString(KEY_FULL_NAME, user.fullName)
        editor.putString(KEY_DEPARTMENT, user.department)
        editor.putString(KEY_USER_TYPE, user.userType)
        editor.putString(KEY_EMAIL, user.email)
        editor.putString(KEY_MOBILE, user.mobileNumber)
        editor.apply()
    }

    fun getUserSession(): User? {
        if (!prefs.getBoolean(KEY_IS_LOGGED_IN, false)) return null

        return User(
            id = prefs.getInt(KEY_USER_ID, 0),
            username = prefs.getString(KEY_USERNAME, "") ?: "",
            password = "",
            fullName = prefs.getString(KEY_FULL_NAME, "") ?: "",
            department = prefs.getString(KEY_DEPARTMENT, "") ?: "",
            userType = prefs.getString(KEY_USER_TYPE, "") ?: "",
            email = prefs.getString(KEY_EMAIL, "") ?: "",
            mobileNumber = prefs.getString(KEY_MOBILE, "") ?: ""
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    }
}