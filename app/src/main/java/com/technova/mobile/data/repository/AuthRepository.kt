package com.technova.mobile.data.repository

import android.content.Context
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.technova.mobile.data.model.AuthResult
import com.technova.mobile.data.model.UserSession
import com.technova.mobile.data.preference.SessionManager
import com.technova.mobile.utils.NetworkUtils
import com.technova.mobile.utils.RoleConfig
import com.technova.mobile.utils.ValidationUtils

/**
 * repository utama untuk mengelola logika autentikasi.
 */
class AuthRepository(
    private val context: Context,
    private val firebaseAuth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val sessionManager: SessionManager = SessionManager(context)
) {

    /**
     * memproses login menggunakan Email dan Password.
     */
    fun login(
        email: String,
        password: String,
        keepSignedIn: Boolean,
        onResult: (AuthResult<UserSession>) -> Unit
    ) {
        // validasi koneksi internet
        if (!NetworkUtils.isNetworkAvailable(context)) {
            onResult(AuthResult.Error("Tidak ada koneksi internet. Periksa jaringan Anda."))
            return
        }

        // validasi format input
        val formValidation = ValidationUtils.validateLoginForm(email, password)
        if (!formValidation.isValid) {
            onResult(AuthResult.Error(formValidation.errorMessage ?: "Data login tidak valid."))
            return
        }

        val cleanEmail = email.trim()
        val cleanPassword = password.trim()

        // panggil firebase authentication
        firebaseAuth.signInWithEmailAndPassword(cleanEmail, cleanPassword)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = firebaseAuth.currentUser
                    if (firebaseUser != null) {
                        val userEmail = firebaseUser.email ?: cleanEmail
                        // tentukan role dengan Config-based
                        val role = RoleConfig.determineRole(userEmail)

                        // simpan sesi ke SharedPreferences
                        sessionManager.saveSession(
                            uid = firebaseUser.uid,
                            email = userEmail,
                            role = role,
                            keepSignedIn = keepSignedIn
                        )

                        val session = UserSession(
                            uid = firebaseUser.uid,
                            email = userEmail,
                            role = role,
                            keepSignedIn = keepSignedIn
                        )
                        onResult(AuthResult.Success(session))
                    } else {
                        onResult(AuthResult.Error("Gagal memuat profil pengguna dari server."))
                    }
                } else {
                    val message = mapAuthException(task.exception)
                    onResult(AuthResult.Error(message, task.exception))
                }
            }
    }

    /**
     * memproses pendaftaran akun baru dengan email dan password.
     */
    fun signUp(
        email: String,
        password: String,
        keepSignedIn: Boolean = false,
        onResult: (AuthResult<UserSession>) -> Unit
    ) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            onResult(AuthResult.Error("Tidak ada koneksi internet. Periksa jaringan Anda."))
            return
        }

        val formValidation = ValidationUtils.validateLoginForm(email, password)
        if (!formValidation.isValid) {
            onResult(AuthResult.Error(formValidation.errorMessage ?: "Data pendaftaran tidak valid."))
            return
        }

        val cleanEmail = email.trim()
        val cleanPassword = password.trim()

        firebaseAuth.createUserWithEmailAndPassword(cleanEmail, cleanPassword)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val firebaseUser = firebaseAuth.currentUser
                    if (firebaseUser != null) {
                        val userEmail = firebaseUser.email ?: cleanEmail
                        val role = RoleConfig.determineRole(userEmail)

                        sessionManager.saveSession(
                            uid = firebaseUser.uid,
                            email = userEmail,
                            role = role,
                            keepSignedIn = keepSignedIn
                        )

                        val session = UserSession(
                            uid = firebaseUser.uid,
                            email = userEmail,
                            role = role,
                            keepSignedIn = keepSignedIn
                        )
                        onResult(AuthResult.Success(session))
                    } else {
                        onResult(AuthResult.Error("Registrasi berhasil, tetapi profil gagal dimuat."))
                    }
                } else {
                    val message = mapAuthException(task.exception)
                    onResult(AuthResult.Error(message, task.exception))
                }
            }
    }

    /**
     * mengirim link reset password ke email pengguna.
     */
    fun sendPasswordReset(
        email: String,
        onResult: (AuthResult<Unit>) -> Unit
    ) {
        if (!NetworkUtils.isNetworkAvailable(context)) {
            onResult(AuthResult.Error("Tidak ada koneksi internet. Periksa jaringan Anda."))
            return
        }

        val emailValidation = ValidationUtils.validateEmail(email)
        if (!emailValidation.isValid) {
            onResult(AuthResult.Error(emailValidation.errorMessage ?: "Format email salah."))
            return
        }

        val cleanEmail = email.trim()

        firebaseAuth.sendPasswordResetEmail(cleanEmail)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    onResult(AuthResult.Success(Unit))
                } else {
                    val message = mapAuthException(task.exception)
                    onResult(AuthResult.Error(message, task.exception))
                }
            }
    }

    /**
     * melakukan logout pengguna: menghapus sesi Firebase dan SharedPreferences.
     */
    fun logout(onComplete: () -> Unit = {}) {
        firebaseAuth.signOut()
        sessionManager.clearSession()
        onComplete()
    }

    /**
     * memeriksa apakah aplikasi dapat langsung auto-login ke Home.
     */
    fun shouldAutoLogin(): Boolean {
        val hasFirebaseUser = firebaseAuth.currentUser != null
        return sessionManager.shouldAutoLogin(hasFirebaseUser)
    }

    /**
     * untuk kebijakan sesi saat menjalankan aplikasi.
     * Jika tidak memenuhi syarat auto-login tetapi masih ada sisa sesi Firebase/lokal,
     * bersihkan sesi dan kembalikan false.
     */
    fun enforceStartupSessionPolicy(): Boolean {
        if (shouldAutoLogin()) return true
        if (firebaseAuth.currentUser != null || sessionManager.isLoggedIn()) {
            logout()
        }
        return false
    }

    /**
     * mengambil sesi aktif saat ini.
     */
    fun getCurrentSession(): UserSession? {
        return if (firebaseAuth.currentUser != null) {
            sessionManager.getUserSession()
        } else {
            null
        }
    }

    /**
     * mengubah exception Firebase menjadi pesan bahasa Indonesia.
     */
    private fun mapAuthException(exception: Throwable?): String {
        return when (exception) {
            is FirebaseAuthInvalidUserException -> {
                "Akun dengan email ini tidak ditemukan. Silakan mendaftar terlebih dahulu."
            }
            is FirebaseAuthInvalidCredentialsException -> {
                "Email atau password yang Anda masukkan salah."
            }
            is FirebaseAuthUserCollisionException -> {
                "Email ini sudah terdaftar. Silakan login atau gunakan email lain."
            }
            is FirebaseAuthWeakPasswordException -> {
                "Password terlalu lemah. Gunakan minimal 6 karakter kombinasi."
            }
            is FirebaseNetworkException -> {
                "Gagal terhubung ke server Firebase. Periksa koneksi internet Anda."
            }
            is FirebaseTooManyRequestsException -> {
                "Terlalu banyak percobaan gagal. Silakan tunggu beberapa saat sebelum mencoba lagi."
            }
            else -> {
                exception?.localizedMessage ?: "Terjadi kesalahan pada proses autentikasi. Silakan coba lagi."
            }
        }
    }
}
