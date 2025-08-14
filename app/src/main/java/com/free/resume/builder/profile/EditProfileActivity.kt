package com.free.resume.builder.profile

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.free.resume.builder.R
import com.free.resume.builder.databinding.ActivityEditProfileBinding
import kotlinx.coroutines.launch

class EditProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private val viewModel: ProfileViewModel by viewModels()
    private var selectedImageUri: Uri? = null

    // ActivityResultLauncher for gallery
    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            Glide.with(this)
                .load(uri)
                .circleCrop()
                .into(binding.imgProfile)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load profile data
        viewModel.loadProfile()

        // Observe Profile State
        lifecycleScope.launchWhenStarted {
            viewModel.profile.collect { profile ->
                if (profile != null) {
                    binding.etName.setText(profile.name)
                    binding.etEmail.setText(profile.email)
                    binding.etPhone.setText(profile.phone)
                    binding.etEmail.isEnabled = false // Email editable na ho

                    if (!profile.profilePic.isNullOrBlank() && profile.profilePic != "null") {
                        Glide.with(this@EditProfileActivity)
                            .load(profile.profilePic)
                            .circleCrop()
                            .into(binding.imgProfile)
                    } else {
                        binding.imgProfile.setImageResource(R.drawable.ic_profile_avatar)
                    }
                }
            }
        }

        // Profile image select
        binding.imgProfile.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }

        // Save button
        binding.btnSave.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val phone = binding.etPhone.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Name & phone required!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.btnSave.isEnabled = false

            if (selectedImageUri != null) {
                // Agar nayi image select ki hai, upload karo aur naya URL save karo
                viewModel.uploadProfileImage(selectedImageUri!!) { downloadUrl ->
                    saveProfile(name, phone, email, downloadUrl)
                }
            } else {
                // Agar image nahi select ki, toh purana image url use karo
                lifecycleScope.launch {
                    val currentProfile = viewModel.profile.value
                    saveProfile(name, phone, email, currentProfile?.profilePic)
                }
            }
        }
    }

    // profilePicUrl can be null, blank, or a valid url
    private fun saveProfile(name: String, phone: String, email: String, profilePicUrl: String?) {
        val updates = mutableMapOf<String, Any>(
            "name" to name,
            "phone" to phone,
            "email" to email
        )
        // Sirf tabhi profilePic update karo jab actual url ho
        if (!profilePicUrl.isNullOrBlank() && profilePicUrl != "null") {
            updates["profilePic"] = profilePicUrl
        }

        viewModel.updateProfile(updates) {
            Toast.makeText(this, "Profile updated!", Toast.LENGTH_SHORT).show()
            binding.btnSave.isEnabled = true
            finish()
        }
    }
}
