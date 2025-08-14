package com.free.resume.builder.payment

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

object PurchaseStatusManager {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private const val PURCHASES_COLLECTION = "template_purchases"

    // After successful payment, save purchase info
    suspend fun savePurchase(templateId: String, days: Int, amount: Int, orderId: String) {
        val user = auth.currentUser ?: return
        val expiry = System.currentTimeMillis() + days * 24 * 60 * 60 * 1000L
        val map = mapOf(
            "templateId" to templateId,
            "expiry" to expiry,
            "amount" to amount,
            "orderId" to orderId
        )
        db.collection(PURCHASES_COLLECTION)
            .document(user.uid)
            .collection("purchased")
            .document(templateId)
            .set(map)
            .await()

        // Save history also
        db.collection("payment_history")
            .document(user.uid)
            .collection("orders")
            .document(orderId)
            .set(PaymentHistoryModel(orderId, templateId, days, amount, "success", System.currentTimeMillis()))
            .await()
    }

    // Check if template is purchased and valid
    suspend fun isPurchased(templateId: String): Boolean {
        val user = auth.currentUser ?: return false
        val doc = db.collection(PURCHASES_COLLECTION)
            .document(user.uid)
            .collection("purchased")
            .document(templateId)
            .get()
            .await()
        val expiry = doc.getLong("expiry") ?: 0L
        return System.currentTimeMillis() < expiry
    }

    // Get all payment history (for profile screen/history)
    suspend fun getPaymentHistory(): List<PaymentHistoryModel> {
        val user = auth.currentUser ?: return emptyList()
        val docs = db.collection("payment_history")
            .document(user.uid)
            .collection("orders")
            .get()
            .await()
        return docs.toObjects(PaymentHistoryModel::class.java)
    }
}
