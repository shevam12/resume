package com.free.resume.builder.payment

import android.app.Activity
import android.util.Log
import com.razorpay.Checkout
import com.razorpay.PaymentResultListener
import org.json.JSONArray
import org.json.JSONObject

object PaymentGatewayManager {

    fun startPayment(
        activity: Activity,
        amount: Int,
        userEmail: String,
        userPhone: String,
        templateId: String,
        planDays: Int,
        onSuccess: (orderId: String, paymentId: String) -> Unit,
        onFailure: (error: String) -> Unit
    ) {
        val checkout = Checkout()
        checkout.setKeyID("rzp_test_LY394iY3RbYKPg") // Replace with your Razorpay key

        val amountInPaise = amount * 100

        try {
            val options = JSONObject()
            options.put("name", "Resume Builder")
            options.put("description", "Template Purchase")
            options.put("currency", "INR")
            options.put("amount", amountInPaise)
            options.put("prefill", JSONObject().apply {
                put("email", userEmail)
                put("contact", userPhone)
            })
            options.put("theme.color", "#0B57D0")
            options.put("external", JSONObject().put("wallets", JSONArray().put("paytm")))

            // Open Razorpay Checkout
            checkout.open(activity, options)

            // Payment result handled by PaymentResultListener interface in Activity
        } catch (e: Exception) {
            onFailure(e.message ?: "Payment failed to start")
        }
    }

    // In your Activity: implement PaymentResultListener and handle callbacks

    // Call on payment success/failure from Activity and then save purchase using PurchaseStatusManager
}
