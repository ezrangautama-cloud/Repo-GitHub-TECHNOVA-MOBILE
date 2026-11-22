package com.technova.mobile.data.model

/**
 * sealed class untuk status dan hasil operasi autentikasi (Success / Error).
 */
sealed class AuthResult<out T> {
    data class Success<out T>(val data: T) : AuthResult<T>()
    data class Error(val message: String, val exception: Throwable? = null) : AuthResult<Nothing>()
}
