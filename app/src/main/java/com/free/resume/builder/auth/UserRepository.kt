package com.free.resume.builder.auth

import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

object UserRepository {

    private val db = FirebaseFirestore.getInstance()
    private const val USERS_COLLECTION = "users"

    /**
     * Save or update user profile in Firestore
     */
    suspend fun saveUserProfile(user: FirebaseUser, extraData: Map<String, Any>? = null) {
        val userMap = mutableMapOf<String, Any>(
            "uid" to user.uid,
            "name" to (user.displayName ?: ""),
            "email" to (user.email ?: ""),
            "phone" to (user.phoneNumber ?: ""),
            "profilePic" to (user.photoUrl?.toString() ?: ""),
            "createdAt" to System.currentTimeMillis()
        )
        extraData?.let { userMap.putAll(it) }
        db.collection(USERS_COLLECTION)
            .document(user.uid)
            .set(userMap, SetOptions.merge())
            .await()
    }

    /**
     * Fetch user profile from Firestore
     */
    suspend fun getUserProfile(uid: String): UserModel? {
        val doc = db.collection(USERS_COLLECTION)
            .document(uid)
            .get()
            .await()
        return doc.toObject(UserModel::class.java)
    }

    /**
     * Update a specific field in user profile
     */
    suspend fun updateUserField(uid: String, field: String, value: Any) {
        db.collection(USERS_COLLECTION)
            .document(uid)
            .update(field, value)
            .await()
    }

    /**
     * Delete a user profile
     */
    suspend fun deleteUser(uid: String) {
        db.collection(USERS_COLLECTION)
            .document(uid)
            .delete()
            .await()
    }
}
