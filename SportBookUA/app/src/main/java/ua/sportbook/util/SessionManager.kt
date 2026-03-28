package ua.sportbook.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext private val ctx: Context
) {
    private val masterKey = MasterKey.Builder(ctx)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        ctx, "session_prefs", masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveSession(userId: Long, token: String) {
        prefs.edit()
            .putLong(KEY_USER_ID, userId)
            .putString(KEY_TOKEN, token)
            .apply()
    }

    fun getUserId(): Long  = prefs.getLong(KEY_USER_ID, -1L)
    fun getToken(): String = prefs.getString(KEY_TOKEN, "") ?: ""
    fun isLoggedIn(): Boolean = getUserId() != -1L

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val KEY_USER_ID = "uid"
        private const val KEY_TOKEN   = "token"
    }
}
