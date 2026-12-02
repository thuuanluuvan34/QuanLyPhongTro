
package com.example.quanlyphongtro

import android.content.Context

class SessionManager(context: Context) {

    private val preferences = context.getSharedPreferences(
        "smart_rental_session",
        Context.MODE_PRIVATE
    )

    fun saveSession(
        userId: Long,
        username: String,
        role: String
    ) {
        preferences.edit()
            .putLong("user_id", userId)
            .putString("username", username)
            .putString("role", role)
            .apply()
    }

    fun getUserId(): Long {
        return preferences.getLong("user_id", -1L)
    }

    fun getUsername(): String {
        return preferences.getString("username", "") ?: ""
    }

    fun getRole(): String {
        return preferences.getString("role", "") ?: ""
    }

    fun clearSession() {
        preferences.edit().clear().apply()
    }

    fun hasAccess(
        context: Context,
        requiredRole: String
    ): Boolean {
        val userId = getUserId()
        val role = getRole()

        if (userId <= 0L || role != requiredRole) {
            return false
        }

        return UserDatabaseHelper(context).use { db ->
            db.isActiveUser(userId, requiredRole)
        }
    }
}
