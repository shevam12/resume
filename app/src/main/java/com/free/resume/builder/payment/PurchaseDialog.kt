package com.free.resume.builder.payment

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.free.resume.builder.databinding.DialogPurchaseBinding

class PurchaseDialog(
    private val templateId: String,
    private val userEmail: String,
    private val userPhone: String,
    private val onPurchased: (planDays: Int) -> Unit
) : DialogFragment() {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val binding = DialogPurchaseBinding.inflate(LayoutInflater.from(context))
        val dialog = Dialog(requireContext())
        dialog.setContentView(binding.root)

        var selectedDays = 1
        var selectedAmount = 1

        binding.plan1Day.setOnClickListener {
            selectedDays = 1
            selectedAmount = 1
            updateSelection(binding, 1)
        }
        binding.plan15Day.setOnClickListener {
            selectedDays = 15
            selectedAmount = 1
            updateSelection(binding, 15)
        }
        binding.plan30Day.setOnClickListener {
            selectedDays = 30
            selectedAmount = 1
            updateSelection(binding, 30)
        }

        binding.btnBuy.setOnClickListener {
            // Trigger payment
            PaymentGatewayManager.startPayment(
                activity = requireActivity(),
                amount = selectedAmount,
                userEmail = userEmail,
                userPhone = userPhone,
                templateId = templateId,
                planDays = selectedDays,
                onSuccess = { orderId, paymentId ->
                    // Save purchase on success
                    onPurchased(selectedDays)
                    dismiss()
                },
                onFailure = { error ->
                    Toast.makeText(context, "Payment failed: $error", Toast.LENGTH_SHORT).show()
                }
            )
        }
        return dialog
    }
    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            (resources.displayMetrics.widthPixels * 0.92).toInt(),
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
    }

    private fun updateSelection(binding: DialogPurchaseBinding, plan: Int) {
        // Highlight selected plan (UI logic)
        binding.plan1Day.isSelected = (plan == 1)
        binding.plan15Day.isSelected = (plan == 15)
        binding.plan30Day.isSelected = (plan == 30)
    }
}
