package com.alzena.p11.data.session

import android.content.Context

class SessionManager(context: Context) {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    val username: String? get() = prefs.getString("username", null)

    fun login(name: String) = prefs.edit().putString("username", name).apply()

    fun logout() = prefs.edit().clear().apply()
}
