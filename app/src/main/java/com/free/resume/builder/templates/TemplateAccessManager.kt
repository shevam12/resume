package com.free.resume.builder.templates

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.tasks.await

object TemplateAccessManager {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private const val PURCHASES_COLLECTION = "template_purchases"

    // Check if user has access to this template (true = free OR paid + not expired)
    suspend fun hasAccess(templateId: String): Boolean {
        val user = auth.currentUser ?: return false
        val doc = db.collection(PURCHASES_COLLECTION)
            .document(user.uid)
            .collection("purchased")
            .document(templateId)
            .get()
            .await()

        if (!doc.exists()) return false
        val expiry = doc.getLong("expiry") ?: 0L
        return System.currentTimeMillis() < expiry
    }

    // Save/Update purchase info after payment & update plusMember = true
//    suspend fun savePurchase(templateId: String, durationDays: Int) {
//        try {
//            val user = auth.currentUser ?: throw Exception("User not logged in")
//            val expiryTime = System.currentTimeMillis() + durationDays * 24 * 60 * 60 * 1000L
//
//            val purchaseMap = mapOf(
//                "templateId" to templateId,
//                "expiry" to expiryTime
//            )
//            // Firestore me purchase info save karo
//            db.collection(PURCHASES_COLLECTION)
//                .document(user.uid)
//                .collection("purchased")
//                .document(templateId)
//                .set(purchaseMap)
//                .await()
//
//            // User profile me plusMember update karo
//            db.collection("users").document(user.uid)
//                .update("plusMember", true)
//                .addOnSuccessListener {
//                    Log.d("PLUS_MEMBER", "plusMember updated to true")
//                }
//                .addOnFailureListener {
//                    Log.e("PLUS_MEMBER", "Failed to update plusMember: ${it.message}")
//                }
//        } catch (e: Exception) {
//            Log.e("SAVE_PURCHASE", "Error: ${e.message}", e)
//            throw e
//        }
//    }
    suspend fun savePurchase(templateId: String, durationDays: Int) {
        val user = FirebaseAuth.getInstance().currentUser ?: return
        val expiryTime = System.currentTimeMillis() + durationDays * 24 * 60 * 60 * 1000L

        val purchaseMap = mapOf(
            "templateId" to templateId,
            "expiry" to expiryTime
        )
        FirebaseFirestore.getInstance()
            .collection("template_purchases")
            .document(user.uid)
            .collection("purchased")
            .document(templateId)
            .set(purchaseMap)
            .await()

        // User profile me bhi plusMember update karo
        FirebaseFirestore.getInstance().collection("users").document(user.uid)
            .update("plusMember", true)
    }

    // Fetch all purchased template IDs (for UI lock/unlock)
    suspend fun getPurchasedTemplateIds(): List<String> {
        val user = auth.currentUser ?: return emptyList()
        val result = db.collection(PURCHASES_COLLECTION)
            .document(user.uid)
            .collection("purchased")
            .get()
            .await()
        return result.documents.mapNotNull { it.getString("templateId") }
    }
}
