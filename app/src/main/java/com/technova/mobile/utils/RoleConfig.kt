package com.technova.mobile.utils

import com.technova.mobile.data.model.UserRole

/**
 * konfigurasi penentuan Role pengguna.
 */
object RoleConfig {

    // daftar email yang memiliki hak akses sebagai ADMIN
    private val ADMIN_EMAILS: Set<String> = setOf(
        "admin@technova.id",
        "admin@technova.com",
        "ezra.admin@technova.id",
        "nabila.admin@technova.id"
    )

    // domain khusus yang otomatis diidentifikasi sebagai admin
    private const val ADMIN_DOMAIN_SUFFIX = "@admin.technova.id"

    /**
     * menentukan UserRole berdasarkan alamat email pengguna.
     */
    fun determineRole(email: String?): UserRole {
        if (email.isNullOrBlank()) return UserRole.USER

        val normalizedEmail = email.trim().lowercase()

        return if (ADMIN_EMAILS.contains(normalizedEmail) || normalizedEmail.endsWith(ADMIN_DOMAIN_SUFFIX)) {
            UserRole.ADMIN
        } else {
            UserRole.USER
        }
    }

    /**
     * menambahkan email admin tambahan pada runtime jika diperlukan.
     */
    fun isAdmin(email: String?): Boolean {
        return determineRole(email) == UserRole.ADMIN
    }
}
