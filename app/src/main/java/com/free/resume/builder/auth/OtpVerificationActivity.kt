package com.free.resume.builder.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.free.resume.builder.databinding.ActivityOtpVerificationBinding
import com.free.resume.builder.templates.TemplateSelectionActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.launch

class OtpVerificationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOtpVerificationBinding
    private lateinit var auth: FirebaseAuth

    private var verificationId: String? = null
    private var phone: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOtpVerificationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        verificationId = intent.getStringExtra("verificationId")
        phone = intent.getStringExtra("phone")
        binding.txtPhone.text = "+91 $phone"

        binding.btnVerifyOtp.setOnClickListener {
            val otp = binding.etOtp.text.toString().trim()
            if (otp.length == 6 && !verificationId.isNullOrEmpty()) {
                verifyOtp(otp)
            } else {
                binding.etOtp.error = "Enter valid 6-digit OTP"
            }
        }

        binding.btnResend.setOnClickListener {
            Toast.makeText(this, "Resend feature coming soon!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun verifyOtp(otp: String) {
        val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)
        signInWithPhoneAuthCredential(credential)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // == Professional: Save profile after OTP login ==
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
                    Toast.makeText(this, "Invalid OTP. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun goToHomeScreen() {
        val intent = Intent(this, TemplateSelectionActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
