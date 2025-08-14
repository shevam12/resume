package com.free.resume.builder.resumeform

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object ResumeDataManager {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private const val RESUME_COLLECTION = "resumes"

    // Save/update resume (single latest per user)
    suspend fun saveResume(resumeData: ResumeDataModel) {
        val user = auth.currentUser ?: return
        db.collection(RESUME_COLLECTION)
            .document(user.uid)
            .set(resumeData)
            .await()
    }

    // Fetch current user's resume
    suspend fun getResume(): ResumeDataModel? {
        val user = auth.currentUser ?: return null
        val doc = db.collection(RESUME_COLLECTION)
            .document(user.uid)
            .get()
            .await()
        return doc.toObject(ResumeDataModel::class.java)
    }

    // (Optional) For saving multiple resumes per user, use .collection("user_resumes").document(resumeId)
}
