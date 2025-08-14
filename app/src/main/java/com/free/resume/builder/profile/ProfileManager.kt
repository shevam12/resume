package com.free.resume.builder.profile

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

object ProfileManager {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private const val USERS_COLLECTION = "users"

    // Get user profile from Firestore
    suspend fun getProfile(): ProfileModel? {
        val user = auth.currentUser ?: return null
        val doc = db.collection(USERS_COLLECTION).document(user.uid).get().await()
        return doc.toObject(ProfileModel::class.java)
    }

    // Update profile fields (partial or all)
    suspend fun updateProfile(updates: Map<String, Any>) {
        val user = auth.currentUser ?: return
        db.collection(USERS_COLLECTION).document(user.uid)
            .set(updates, SetOptions.merge()).await()
    }

    // Upload profile photo, return URL
    suspend fun uploadProfileImage(uri: Uri): String? {
        val user = auth.currentUser ?: return null
        val ref = storage.reference.child("profile_pics/${user.uid}_${System.currentTimeMillis()}.jpg")
        ref.putFile(uri).await()
        return ref.downloadUrl.await().toString()
    }
}
