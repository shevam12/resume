package com.free.resume.builder.templates

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.free.resume.builder.databinding.ActivityTemplateSelectionBinding
import com.free.resume.builder.resumeform.FillDetailsActivity
import com.free.resume.builder.payment.PurchaseDialog
import com.free.resume.builder.profile.ProfileActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.razorpay.PaymentResultListener // <<== Razorpay Listener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class TemplateSelectionActivity : AppCompatActivity(), PaymentResultListener { // <<== Add this

    private lateinit var binding: ActivityTemplateSelectionBinding
    private lateinit var templates: List<TemplateModel>
    private var purchasedIds: List<String> = emptyList()

    // Razorpay ke liye
    private var templateIdToUnlock: String? = null
    private var planDaysToUnlock: Int = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTemplateSelectionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Templates list
        templates = listOf(
            TemplateModel("t1", "Classic (Free)", "https://...", false),
            TemplateModel("t2", "Modern (Free)", "https://...", false),
            TemplateModel("t3", "Creative (Free)", "https://...", false),
            TemplateModel("t4", "Elegant Blue",      "https://...", true),
            TemplateModel("t5", "Minimalist Pro",    "https://...", true),
            TemplateModel("t6", "Corporate Edge",    "https://...", true),
            TemplateModel("t7", "Designer Resume",   "https://...", true),
            TemplateModel("t8", "ATS Friendly",      "https://...", true),
            TemplateModel("t9", "Portfolio Style",   "https://...", true),
            TemplateModel("t10", "Smart Infographic","https://...", true)
        )

        // Fetch purchased template IDs
        lifecycleScope.launch {
            purchasedIds = TemplateAccessManager.getPurchasedTemplateIds()
            setupRecyclerView()
        }
        binding.imgProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

//    private fun setupRecyclerView() {
//        binding.recyclerViewTemplates.layoutManager = LinearLayoutManager(this)
//        val adapter = TemplateAdapter(templates, purchasedIds) { template ->
//            if (!template.isPaid || purchasedIds.contains(template.id)) {
//                goToFillDetails(template)
//            } else {
//                showPurchaseDialog(template)
//            }
//        }
//        binding.recyclerViewTemplates.adapter = adapter
//    }
    private fun setupRecyclerView() {
    binding.recyclerViewTemplates.layoutManager = LinearLayoutManager(this)
    val adapter = TemplateAdapter(
        templates = templates,
        purchasedIds = purchasedIds,
        onTemplateClick = { template ->
            // User ne template select kiya (agar unlock hai ya free hai)
            goToFillDetails(template)
        },
        onPaywallClick = { template ->
            // User ne paid/locked template pe click kiya
            showPurchaseDialog(template)
        }
    )
    binding.recyclerViewTemplates.adapter = adapter
}


    private fun goToFillDetails(template: TemplateModel) {
        val intent = Intent(this, FillDetailsActivity::class.java)
        intent.putExtra("TEMPLATE_ID", template.id)
        startActivity(intent)
    }

    // -- UPDATE: Razorpay Payment Integration --
    private fun showPurchaseDialog(template: TemplateModel) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        val userEmail = currentUser?.email ?: ""
        val userPhone = currentUser?.phoneNumber ?: ""

        if (userEmail.isEmpty() && userPhone.isEmpty()) {
            Toast.makeText(this, "Login required!", Toast.LENGTH_SHORT).show()
            return
        }

        val dialog = PurchaseDialog(
            templateId = template.id,
            userEmail = userEmail,
            userPhone = userPhone
        ) { planDays ->
            // Dialog se user ne plan select kiya -> ab Razorpay checkout start karo
            // Tumhare code me yaha direct Razorpay checkout call karo
            templateIdToUnlock = template.id
            planDaysToUnlock = planDays

            // TODO: yaha Razorpay checkout launch karo (jaise tumne setup kiya hai)
            // Example: launchRazorpayCheckout(template.id, planDays, userEmail, userPhone)
            // For now, just unlock for demo/test without payment:
            //onPaymentSuccess("demo_razorpay_payment_id") // Uncomment for direct unlock without payment
        }
        dialog.show(supportFragmentManager, "PurchaseDialog")
    }

    // ** Razorpay PaymentResultListener **
//    override fun onPaymentSuccess(razorpayPaymentID: String?) {
//        val templateId = templateIdToUnlock ?: return
//        val planDays = planDaysToUnlock
//
//        lifecycleScope.launch {
//            val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return@launch
//            TemplateAccessManager.savePurchase(templateId, planDays)
//            withContext(Dispatchers.Main) {
//                purchasedIds = TemplateAccessManager.getPurchasedTemplateIds()
//                setupRecyclerView()
//                Toast.makeText(this@TemplateSelectionActivity, "Unlocked!", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
    override fun onPaymentSuccess(razorpayPaymentID: String?) {
        lifecycleScope.launch {
            try {
                val user = FirebaseAuth.getInstance().currentUser
                val userId = user?.uid ?: throw Exception("User not logged in")
                val templateId = templateIdToUnlock ?: throw Exception("Template not selected")
                val planDays = planDaysToUnlock

                // Unlock template
                TemplateAccessManager.savePurchase(templateId, planDays)

                // Update plusMember field
                val db = FirebaseFirestore.getInstance()
                val userDoc = db.collection("users").document(userId)
                userDoc.set(mapOf("plusMember" to true), SetOptions.merge()).await()

                withContext(Dispatchers.Main) {
                    purchasedIds = TemplateAccessManager.getPurchasedTemplateIds()
                    setupRecyclerView()
                    Toast.makeText(this@TemplateSelectionActivity, "Unlocked!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@TemplateSelectionActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    Log.e("PaymentUnlock", "Error: ", e)
                }
            }
        }
    }



    override fun onPaymentError(code: Int, response: String?) {
        Toast.makeText(this, "Payment Failed! $response", Toast.LENGTH_LONG).show()
    }

    // --- (Optional): Firestore se templates lana ---
    /*
    private fun fetchTemplatesFromFirestore() {
        val db = FirebaseFirestore.getInstance()
        db.collection("templates")
            .get()
            .addOnSuccessListener { result ->
                templates = result.toObjects(TemplateModel::class.java)
                setupRecyclerView()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Failed to load templates", Toast.LENGTH_SHORT).show()
            }
    }
    */
}
