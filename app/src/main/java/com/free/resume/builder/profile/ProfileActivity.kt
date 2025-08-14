package com.free.resume.builder.profile

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.bumptech.glide.Glide
import com.free.resume.builder.databinding.ActivityProfileBinding
import kotlinx.coroutines.launch
import com.free.resume.builder.R

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val viewModel: ProfileViewModel by viewModels()

    private val imagePicker =
        registerForActivityResult(androidx.activity.result.contract.ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                viewModel.uploadProfileImage(it)
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Load profile on open
        viewModel.loadProfile()

        // Observe profile data
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.profile.collect { profile ->
                    if (profile != null) {
                        binding.txtName.text = profile.name
                        binding.txtEmail.text = profile.email
                        binding.txtPhone.text = profile.phone
                        Glide.with(this@ProfileActivity)
                            .load(profile.profilePic)
                            .placeholder(R.drawable.ic_user_placeholder)
                            .into(binding.imgProfile)
                    }
                }
            }
        }

        // Edit button
        binding.btnEdit.setOnClickListener {
            val intent = Intent(this, EditProfileActivity::class.java)
            startActivity(intent)
        }

        // Change profile image
        binding.imgProfile.setOnClickListener {
            imagePicker.launch("image/*")
        }
    }
}
