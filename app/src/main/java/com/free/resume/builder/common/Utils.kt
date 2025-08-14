package com.free.resume.builder.common

import android.util.Patterns
import java.text.SimpleDateFormat
import java.util.*

object Utils {

    fun isValidEmail(email: String): Boolean {
        return Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun isValidPhone(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }

    fun formatDateTime(timeMillis: Long, pattern: String = "dd MMM yyyy, hh:mm a"): String {
        return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(timeMillis))
    }

    fun formatRupee(amount: Int): String {
        return "₹${String.format("%,d", amount)}"
    }

    fun timeLeft(expiryMillis: Long): String {
        val diff = expiryMillis - System.currentTimeMillis()
        if (diff <= 0) return "Expired"
        val days = diff / (1000 * 60 * 60 * 24)
        val hours = (diff / (1000 * 60 * 60)) % 24
        return when {
            days > 0 -> "$days day(s) left"
            hours > 0 -> "$hours hr(s) left"
            else -> "Less than 1 hour left"
        }
    }
}
