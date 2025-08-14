package com.free.resume.builder.auth

import android.app.Activity
import android.util.Log
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import java.util.concurrent.TimeUnit

object AuthManager {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    /**
     * Sign in with Google account using Firebase Auth
     */
    fun signInWithGoogle(
        account: GoogleSignInAccount,
        activity: Activity,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                result.user?.let { onResult(Result.success(it)) }
            }
            .addOnFailureListener { e ->
                Log.e("AuthManager", "Google Sign-In Failed: ${e.message}", e)
                onResult(Result.failure(e))
            }
    }

    /**
     * Start phone number authentication (send OTP)
     */
    fun startPhoneAuth(
        activity: Activity,
        phoneNumber: String,
        callbacks: PhoneAuthProvider.OnVerificationStateChangedCallbacks
    ) {
        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
            .build()
        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    /**
     * Verify OTP code and sign in
     */
    fun verifyOtp(
        verificationId: String,
        code: String,
        onResult: (Result<FirebaseUser>) -> Unit
    ) {
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                result.user?.let { onResult(Result.success(it)) }
            }
            .addOnFailureListener { e ->
                Log.e("AuthManager", "OTP Verification Failed: ${e.message}", e)
                onResult(Result.failure(e))
            }
    }

    fun isLoggedIn(): Boolean = auth.currentUser != null

    fun getCurrentUser(): FirebaseUser? = auth.currentUser

    fun logout(onComplete: (() -> Unit)? = null) {
        auth.signOut()
        onComplete?.invoke()
    }
}
