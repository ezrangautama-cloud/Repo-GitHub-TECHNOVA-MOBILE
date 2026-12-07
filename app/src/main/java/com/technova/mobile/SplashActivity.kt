package com.technova.mobile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.technova.mobile.data.repository.AuthRepository
import com.technova.mobile.databinding.ActivitySplashBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        authRepository = AuthRepository(this)

        val mode = intent.getStringExtra(EXTRA_MODE) ?: MODE_STARTUP
        playEntranceAnimation()

        val splashDurationMs = if (mode == MODE_POST_LOGIN) {
            POST_LOGIN_DELAY_MS
        } else {
            STARTUP_DELAY_MS
        }

        lifecycleScope.launch {
            delay(splashDurationMs)
            navigateNext(mode)
        }
    }

    private fun playEntranceAnimation() {
        binding.layoutSplashCenter.alpha = 0f
        binding.layoutSplashCenter.translationY = 20f
        binding.layoutSplashCenter.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(400L)
            .start()
    }

    private fun navigateNext(mode: String) {
        val targetActivity = when (mode) {
            MODE_POST_LOGIN -> MainActivity::class.java
            else -> {
                if (authRepository.enforceStartupSessionPolicy()) {
                    MainActivity::class.java
                } else {
                    LoginActivity::class.java
                }
            }
        }

        val nextIntent = Intent(this, targetActivity).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(nextIntent)
        finish()
    }

    companion object {
        private const val EXTRA_MODE = "EXTRA_SPLASH_MODE"
        private const val EXTRA_USER_EMAIL = "EXTRA_USER_EMAIL"

        const val MODE_STARTUP = "MODE_STARTUP"
        const val MODE_POST_LOGIN = "MODE_POST_LOGIN"

        private const val STARTUP_DELAY_MS = 1400L
        private const val POST_LOGIN_DELAY_MS = 1100L

        fun createPostLoginIntent(context: Context, userEmail: String? = null): Intent {
            return Intent(context, SplashActivity::class.java).apply {
                putExtra(EXTRA_MODE, MODE_POST_LOGIN)
                if (!userEmail.isNullOrBlank()) {
                    putExtra(EXTRA_USER_EMAIL, userEmail)
                }
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        }
    }
}
