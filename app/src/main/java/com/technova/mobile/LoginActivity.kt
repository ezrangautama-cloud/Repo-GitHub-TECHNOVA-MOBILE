package com.technova.mobile

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.technova.mobile.data.model.AuthResult
import com.technova.mobile.data.repository.AuthRepository
import com.technova.mobile.databinding.ActivityLoginBinding
import com.technova.mobile.utils.ValidationUtils

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var authRepository: AuthRepository
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        authRepository = AuthRepository(this)

        // Enforce startup session policy (auto-login if eligible, otherwise clear stale session)
        if (authRepository.enforceStartupSessionPolicy()) {
            navigateToMain()
            return
        }

        setupListeners()
    }

    private fun setupListeners() {
        // Toggle password visibility
        binding.ivTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etLoginPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.ivTogglePassword.setColorFilter(
                    ContextCompat.getColor(this, R.color.text_blue_accent)
                )
            } else {
                binding.etLoginPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.ivTogglePassword.clearColorFilter()
            }
            binding.etLoginPassword.setSelection(binding.etLoginPassword.text?.length ?: 0)
        }

        // Forgot password
        binding.tvForgotPassword.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val validation = ValidationUtils.validateEmail(email)
            if (!validation.isValid) {
                binding.etLoginEmail.error = validation.errorMessage ?: "Masukkan email yang valid"
                binding.etLoginEmail.requestFocus()
                return@setOnClickListener
            }

            binding.tvForgotPassword.isEnabled = false
            authRepository.sendPasswordReset(email) { result ->
                binding.tvForgotPassword.isEnabled = true
                when (result) {
                    is AuthResult.Success -> {
                        Toast.makeText(
                            this,
                            "Link reset password telah dikirim ke $email",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    is AuthResult.Error -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        // Login Submit
        binding.btnLoginSubmit.setOnClickListener {
            val email = binding.etLoginEmail.text.toString().trim()
            val password = binding.etLoginPassword.text.toString().trim()
            val keepSignedIn = binding.cbKeepSignedIn.isChecked

            val validation = ValidationUtils.validateLoginForm(email, password)
            if (!validation.isValid) {
                val emailVal = ValidationUtils.validateEmail(email)
                if (!emailVal.isValid) {
                    binding.etLoginEmail.error = emailVal.errorMessage
                    binding.etLoginEmail.requestFocus()
                } else {
                    binding.etLoginPassword.error = validation.errorMessage
                    binding.etLoginPassword.requestFocus()
                }
                return@setOnClickListener
            }

            setLoading(true)

            authRepository.login(email, password, keepSignedIn) { result ->
                setLoading(false)
                when (result) {
                    is AuthResult.Success -> {
                        Toast.makeText(
                            this,
                            "Login berhasil! Selamat datang kembali.",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToMainViaSplash(result.data.email)
                    }
                    is AuthResult.Error -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        // Switch to Sign Up
        binding.tvGoToSignUp.setOnClickListener {
            val intent = Intent(this, SignUpActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnLoginSubmit.isEnabled = !isLoading
        binding.btnLoginSubmit.text = if (isLoading) "Memproses..." else "Login"
        binding.etLoginEmail.isEnabled = !isLoading
        binding.etLoginPassword.isEnabled = !isLoading
        binding.cbKeepSignedIn.isEnabled = !isLoading
    }

    private fun navigateToMainViaSplash(userEmail: String?) {
        startActivity(SplashActivity.createPostLoginIntent(this, userEmail))
        finish()
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
