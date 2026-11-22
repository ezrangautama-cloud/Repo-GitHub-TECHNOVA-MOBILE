package com.technova.mobile.data.preference

import android.content.Context
import android.content.SharedPreferences
import com.technova.mobile.data.model.UserRole
import com.technova.mobile.data.model.UserSession

/**
 * pengelola sesi lokal menggunakan SharedPreferences.
 * mengatur persistensi login dengan opsi keep me signed in on this device.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREF_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREF_NAME = "technova_session_prefs"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_KEEP_SIGNED_IN = "keep_signed_in"
        private const val KEY_USER_UID = "user_uid"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_ROLE = "user_role"
    }

    /**
     * menyimpan data sesi setelah login sign up berhasil.
     */
    fun saveSession(uid: String, email: String, role: UserRole, keepSignedIn: Boolean) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putBoolean(KEY_KEEP_SIGNED_IN, keepSignedIn)
            putString(KEY_USER_UID, uid)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_USER_ROLE, role.value)
            apply()
        }
    }

    /**
     * membaca data sesi aktif saat ini. mengembalikan null jika belum ada sesi.
     */
    fun getUserSession(): UserSession? {
        if (!isLoggedIn()) return null

        val uid = prefs.getString(KEY_USER_UID, null) ?: return null
        val email = prefs.getString(KEY_USER_EMAIL, "") ?: ""
        val roleStr = prefs.getString(KEY_USER_ROLE, UserRole.USER.value)
        val role = UserRole.fromString(roleStr)
        val keepSignedIn = isKeepSignedIn()

        return UserSession(
            uid = uid,
            email = email,
            role = role,
            keepSignedIn = keepSignedIn
        )
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun isKeepSignedIn(): Boolean = prefs.getBoolean(KEY_KEEP_SIGNED_IN, false)

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    fun getUserUid(): String? = prefs.getString(KEY_USER_UID, null)

    fun getUserRole(): UserRole {
        val roleStr = prefs.getString(KEY_USER_ROLE, UserRole.USER.value)
        return UserRole.fromString(roleStr)
    }

    /**
     * memeriksa apakah aplikasi boleh langsung auto-login saat dibuka:
     * 1 status lokal isLoggedIn == true
     * 2 opsi "Keep me signed in" == true
     * 3 user Firebase di SDK lokal masih aktif / valid (firebaseUserExists == true)
     */
    fun shouldAutoLogin(firebaseUserExists: Boolean): Boolean {
        return isLoggedIn() && isKeepSignedIn() && firebaseUserExists
    }

    /**
     * menghapus data sesi lokal saat logout.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}
