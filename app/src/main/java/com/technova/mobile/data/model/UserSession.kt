package com.technova.mobile.data.model

/**
 * data class yang memuat informasi sesi pengguna yang aktif.
 */
data class UserSession(
    val uid: String,
    val email: String,
    val role: UserRole,
    val keepSignedIn: Boolean
) {
    val isAdmin: Boolean
        get() = role == UserRole.ADMIN
}
