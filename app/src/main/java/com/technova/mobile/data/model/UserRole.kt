package com.technova.mobile.data.model

/**
 * role pengguna.
 * - user: mengakses produk digital, modul detail, konsultasi, kalkulator teknik.
 * - admin: mengakses seluruh fitur user ditambah hak kelola produk dan request konsultasi.
 */
enum class UserRole(val value: String) {
    USER("USER"),
    ADMIN("ADMIN");

    companion object {
        fun fromString(value: String?): UserRole {
            return entries.find { it.value.equals(value, ignoreCase = true) } ?: USER
        }
    }
}
