package com.technova.mobile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.technova.mobile.data.repository.AuthRepository
import com.technova.mobile.databinding.ActivityProfileBinding
import java.util.Locale

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        authRepository = AuthRepository(this)

        displayUserData()
        setupListeners()
    }

    private fun displayUserData() {
        val session = authRepository.getCurrentSession()
        if (session != null) {
            binding.tvUserEmail.text = session.email

            // Format dynamic username from email prefix (e.g. reina.pratiwi -> Reina Pratiwi)
            val emailPrefix = session.email.substringBefore("@")
            val formattedName = emailPrefix
                .split(".", "_", "-")
                .filter { it.isNotBlank() }
                .joinToString(" ") { part ->
                    part.replaceFirstChar { char ->
                        if (char.isLowerCase()) char.titlecase(Locale.ROOT) else char.toString()
                    }
                }

            if (formattedName.isNotEmpty()) {
                val roleSuffix = if (session.isAdmin) " (Admin)" else ""
                binding.tvUserName.text = "$formattedName$roleSuffix"
            }
        }
    }

    private fun setupListeners() {
        binding.btnProfileBack.setOnClickListener {
            finish()
        }

        binding.btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Keluar Akun")
                .setMessage("Apakah Anda yakin ingin keluar dari akun ini?")
                .setPositiveButton("Ya, Keluar") { _, _ ->
                    performLogout()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }

    private fun performLogout() {
        authRepository.logout {
            Toast.makeText(this, "Berhasil keluar akun.", Toast.LENGTH_SHORT).show()

            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}
