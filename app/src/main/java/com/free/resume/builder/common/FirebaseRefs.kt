package com.free.resume.builder.common

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseRefs {
    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    fun usersCollection(): CollectionReference {
        return db.collection(Constants.USERS_COLLECTION)
    }

    fun userDoc(uid: String? = null): DocumentReference {
        val userId = uid ?: auth.currentUser?.uid.orEmpty()
        return usersCollection().document(userId)
    }

    fun resumeDoc(): DocumentReference {
        val userId = auth.currentUser?.uid.orEmpty()
        return db.collection(Constants.RESUMES_COLLECTION).document(userId)
    }

    fun purchasesCollection(): CollectionReference {
        val userId = auth.currentUser?.uid.orEmpty()
        return db.collection(Constants.PURCHASES_COLLECTION)
            .document(userId).collection("purchased")
    }

    fun paymentHistoryCollection(): CollectionReference {
        val userId = auth.currentUser?.uid.orEmpty()
        return db.collection(Constants.PAYMENT_HISTORY_COLLECTION)
            .document(userId).collection("orders")
    }
}
