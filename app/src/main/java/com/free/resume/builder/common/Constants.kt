package com.free.resume.builder.common

object Constants {
    // Firebase Collections
    const val USERS_COLLECTION = "users"
    const val RESUMES_COLLECTION = "resumes"
    const val PURCHASES_COLLECTION = "template_purchases"
    const val PAYMENT_HISTORY_COLLECTION = "payment_history"

    // Payment
    const val RAZORPAY_KEY_ID = "YOUR_RAZORPAY_KEY_ID" // Replace in prod!
    const val SUPPORT_EMAIL = "support@yourapp.com"

    // Template IDs (if using hardcoded)
    val FREE_TEMPLATE_IDS = listOf("t1", "t2", "t3")

    // Other constants
    const val EXTRA_TEMPLATE_ID = "TEMPLATE_ID"
    const val EXTRA_VERIFICATION_ID = "verificationId"
    const val EXTRA_PHONE = "phone"
}
