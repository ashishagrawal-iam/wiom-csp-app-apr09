package com.wiom.csp.core.data.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val context: Context,
) : CspProfileSource {
    private val prefs = context.getSharedPreferences("session", Context.MODE_PRIVATE)

    var authToken: String?
        get() = prefs.getString("auth_token", null)
        set(value) = prefs.edit().putString("auth_token", value).apply()

    var accountId: Long
        get() = prefs.getLong("account_id", 0L)
        set(value) = prefs.edit().putLong("account_id", value).apply()

    override var cspName: String?
        get() = prefs.getString("csp_name", null)
        set(value) = prefs.edit().putString("csp_name", value).apply()

    override var roleLabel: String?
        get() = prefs.getString("role_label", null)
        set(value) = prefs.edit().putString("role_label", value).apply()

    override var cspId: String?
        get() = prefs.getString("csp_id", null)
        set(value) = prefs.edit().putString("csp_id", value).apply()

    fun clearSession() = prefs.edit().clear().apply()
}
