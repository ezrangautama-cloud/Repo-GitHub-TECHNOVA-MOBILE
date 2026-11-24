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
import com.technova.mobile.databinding.ActivitySignUpBinding
import com.technova.mobile.utils.ValidationUtils

class SignUpActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignUpBinding
    private lateinit var authRepository: AuthRepository
    private var isPasswordVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySignUpBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        authRepository = AuthRepository(this)

        setupListeners()
    }

    private fun setupListeners() {
        // Toggle password visibility
        binding.ivToggleSignUpPassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            if (isPasswordVisible) {
                binding.etSignUpPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                binding.ivToggleSignUpPassword.setColorFilter(
                    ContextCompat.getColor(this, R.color.text_blue_accent)
                )
            } else {
                binding.etSignUpPassword.inputType =
                    InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                binding.ivToggleSignUpPassword.clearColorFilter()
            }
            binding.etSignUpPassword.setSelection(binding.etSignUpPassword.text?.length ?: 0)
        }

        binding.btnSignUpSubmit.setOnClickListener {
            val email = binding.etSignUpEmail.text.toString().trim()
            val password = binding.etSignUpPassword.text.toString().trim()
            val keepSignedIn = binding.cbKeepSignedIn.isChecked

            val validation = ValidationUtils.validateLoginForm(email, password)
            if (!validation.isValid) {
                val emailVal = ValidationUtils.validateEmail(email)
                if (!emailVal.isValid) {
                    binding.etSignUpEmail.error = emailVal.errorMessage
                    binding.etSignUpEmail.requestFocus()
                } else {
                    binding.etSignUpPassword.error = validation.errorMessage
                    binding.etSignUpPassword.requestFocus()
                }
                return@setOnClickListener
            }

            setLoading(true)

            authRepository.signUp(email, password, keepSignedIn) { result ->
                setLoading(false)
                when (result) {
                    is AuthResult.Success -> {
                        Toast.makeText(
                            this,
                            "Registrasi berhasil! Selamat datang di TECHNOVA.",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToMain()
                    }
                    is AuthResult.Error -> {
                        Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }

        binding.tvGoToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun setLoading(isLoading: Boolean) {
        binding.btnSignUpSubmit.isEnabled = !isLoading
        binding.btnSignUpSubmit.text = if (isLoading) "Memproses..." else "Sign Up"
        binding.etSignUpEmail.isEnabled = !isLoading
        binding.etSignUpPassword.isEnabled = !isLoading
        binding.cbKeepSignedIn.isEnabled = !isLoading
    }

    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
