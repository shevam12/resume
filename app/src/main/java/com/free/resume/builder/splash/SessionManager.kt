package com.free.resume.builder.splash

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

/**
 * SessionManager handles user session management.
 * It checks login state via Firebase Auth, and can also save custom session data if needed.
 */
class SessionManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    companion object {
        private const val PREF_NAME = "resume_builder_session"
        private const val KEY_ONBOARDING_SHOWN = "onboarding_shown" // For future use
        // Add other custom keys as needed
    }

    /**
     * Checks if a user is currently logged in via Firebase Auth.
     * @return Boolean true if logged in, false otherwise.
     */
    fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    /**
     * Gets the currently logged-in Firebase user, if any.
     * @return FirebaseUser or null
     */
    fun getCurrentUser(): FirebaseUser? {
        return auth.currentUser
    }

    /**
     * Clears all session data (call this on logout).
     */
    fun clearSession() {
        // Firebase sign out
        auth.signOut()

        // Also clear local preferences if any custom data is stored
        prefs.edit().clear().apply()
    }

    // Example: Use for onboarding state, etc.
    fun setOnboardingShown(shown: Boolean) {
        prefs.edit().putBoolean(KEY_ONBOARDING_SHOWN, shown).apply()
    }

    fun isOnboardingShown(): Boolean {
        return prefs.getBoolean(KEY_ONBOARDING_SHOWN, false)
    }
}
