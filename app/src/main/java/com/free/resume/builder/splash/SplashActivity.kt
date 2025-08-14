package com.free.resume.builder.splash

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.free.resume.builder.R
import com.free.resume.builder.auth.LoginActivity
import com.free.resume.builder.templates.TemplateSelectionActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    // SessionManager instance (assuming you have written this)
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash) // Your splash screen layout

        sessionManager = SessionManager(this)

        // Start splash timer (2 seconds), then decide navigation
        lifecycleScope.launch {
            delay(2000L) // 2 seconds splash
            navigateNext()
        }
    }

    private fun navigateNext() {
        if (sessionManager.isUserLoggedIn()) {
            // User already logged in, go to template selection
            val intent = Intent(this, TemplateSelectionActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        } else {
            // User not logged in, go to Login screen
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        // Finish SplashActivity so it's not in the back stack
        finish()
    }
}
