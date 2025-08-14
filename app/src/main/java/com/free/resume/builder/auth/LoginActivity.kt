package com.free.resume.builder.auth

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.free.resume.builder.R
import com.free.resume.builder.databinding.ActivityLoginBinding
import com.free.resume.builder.templates.TemplateSelectionActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleSignInClient: GoogleSignInClient
    private val auth = FirebaseAuth.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogleSignIn()
        setupListeners()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupListeners() {
        binding.btnGoogleSignIn.setOnClickListener {
            val signInIntent = googleSignInClient.signInIntent
            googleSignInLauncher.launch(signInIntent)
        }
        binding.btnMobileLogin.setOnClickListener {
            val phone = binding.etPhone.text.toString().trim()
            if (phone.length == 10) {
                startPhoneAuth("+91$phone")
            } else {
                binding.etPhone.error = "Valid 10-digit number required"
            }
        }
    }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.result
                AuthManager.signInWithGoogle(account, this) { authResult ->
                    authResult.onSuccess {
                        // == Professional: Save profile after Google sign-in ==
                        val user = FirebaseAuth.getInstance().currentUser
                        if (user != null) {
                            lifecycleScope.launch {
                                val profileData = mapOf(
                                    "uid" to user.uid,
                                    "name" to (user.displayName ?: ""),
                                    "email" to (user.email ?: ""),
                                    "phone" to (user.phoneNumber ?: ""),
                                    "profilePic" to (user.photoUrl?.toString() ?: "")
                                )
                                UserRepository.saveUserProfile(user, profileData)
                                goToHomeScreen()
                            }
                        } else goToHomeScreen()
                    }
                        .onFailure { showToast("Google Sign-in failed: ${it.message}") }
                }
            } catch (e: Exception) {
                showToast("Google Sign-in failed.")
            }
        }
    }

    private fun startPhoneAuth(phoneNumber: String) {
        AuthManager.startPhoneAuth(this, phoneNumber, phoneAuthCallbacks)
        showToast("OTP sent to $phoneNumber")
    }

    private val phoneAuthCallbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            firebaseSignInWithCredential(credential)
        }
        override fun onVerificationFailed(e: FirebaseException) {
            showToast("Verification failed: ${e.message}")
        }
        override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
            val intent = Intent(this@LoginActivity, OtpVerificationActivity::class.java)
            intent.putExtra("verificationId", verificationId)
            intent.putExtra("phone", binding.etPhone.text.toString().trim())
            startActivity(intent)
        }
    }

    private fun firebaseSignInWithCredential(credential: AuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // == Professional: Save profile after Phone login ==
                    val user = FirebaseAuth.getInstance().currentUser
                    if (user != null) {
                        lifecycleScope.launch {
                            val profileData = mapOf(
                                "uid" to user.uid,
                                "name" to "",
                                "email" to "",
                                "phone" to (user.phoneNumber ?: ""),
                                "profilePic" to ""
                            )
                            UserRepository.saveUserProfile(user, profileData)
                            goToHomeScreen()
                        }
                    } else goToHomeScreen()
                } else {
                    showToast("Login failed: ${task.exception?.message}")
                }
            }
    }

    private fun goToHomeScreen() {
        val intent = Intent(this, TemplateSelectionActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun showToast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
}
