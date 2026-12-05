package com.technova.mobile.utils

import android.util.Patterns

/**
 * utility untuk validasi input autentikasi sebelum dikirim ke Firebase Authentication.
 */
object ValidationUtils {

    const val MIN_PASSWORD_LENGTH = 6

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    )

    /**
     * validasi format email.
     */
    fun validateEmail(email: String?): ValidationResult {
        val trimmed = email?.trim().orEmpty()
        return when {
            trimmed.isEmpty() -> {
                ValidationResult(false, "Email tidak boleh kosong.")
            }
            !Patterns.EMAIL_ADDRESS.matcher(trimmed).matches() -> {
                ValidationResult(false, "Format email tidak valid (contoh: user@example.com).")
            }
            else -> {
                ValidationResult(true)
            }
        }
    }

    /**
     * validasi password. tidak kosong dan minimal 6 karakter.
     */
    fun validatePassword(password: String?): ValidationResult {
        val trimmed = password?.trim().orEmpty()
        return when {
            trimmed.isEmpty() -> {
                ValidationResult(false, "Password tidak boleh kosong.")
            }
            trimmed.length < MIN_PASSWORD_LENGTH -> {
                ValidationResult(false, "Password minimal terdiri dari $MIN_PASSWORD_LENGTH karakter.")
            }
            else -> {
                ValidationResult(true)
            }
        }
    }

    /**
     * validasi form login email dan password.
     */
    fun validateLoginForm(email: String?, password: String?): ValidationResult {
        val emailValidation = validateEmail(email)
        if (!emailValidation.isValid) return emailValidation

        val passwordValidation = validatePassword(password)
        if (!passwordValidation.isValid) return passwordValidation

        return ValidationResult(true)
    }

    /**
     * validasi form pendaftaran (sign up) dengan opsi konfirmasi password.
     */
    fun validateSignUpForm(
        email: String?,
        password: String?,
        confirmPassword: String? = null
    ): ValidationResult {
        val baseValidation = validateLoginForm(email, password)
        if (!baseValidation.isValid) return baseValidation

        if (confirmPassword != null && password?.trim() != confirmPassword.trim()) {
            return ValidationResult(false, "Konfirmasi password tidak cocok.")
        }

        return ValidationResult(true)
    }
}
