package com.free.resume.builder.payment

data class PaymentHistoryModel(
    val orderId: String = "",
    val templateId: String = "",
    val planDays: Int = 1,
    val amount: Int = 0,
    val paymentStatus: String = "pending", // pending, success, failed
    val paymentTime: Long = 0L
)
