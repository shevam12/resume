package com.free.resume.builder.profile

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class ProfileViewModel : ViewModel() {

    private val _profile = MutableStateFlow<ProfileModel?>(null)
    val profile: StateFlow<ProfileModel?> get() = _profile

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> get() = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> get() = _error

    private val _success = MutableStateFlow<Boolean?>(null)
    val success: StateFlow<Boolean?> get() = _success

    private val _imageUploadState = MutableStateFlow<ImageUploadState>(ImageUploadState.Idle)
    val imageUploadState: StateFlow<ImageUploadState> get() = _imageUploadState

    // Call to load profile (on Activity/Fragment start)
    fun loadProfile() {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            try {
                _profile.value = ProfileManager.getProfile()
            } catch (e: Exception) {
                _error.value = "Profile load failed: ${e.localizedMessage ?: "Unknown error"}"
            }
            _loading.value = false
        }
    }

    // Update fields (name, phone, email, profilePic, etc.)
    fun updateProfile(updates: Map<String, Any>, onDone: (() -> Unit)? = null) {
        viewModelScope.launch {
            _loading.value = true
            _error.value = null
            _success.value = null
            try {
                ProfileManager.updateProfile(updates)
                // Reload profile after update
                _profile.value = ProfileManager.getProfile()
                _success.value = true
                onDone?.invoke()
            } catch (e: Exception) {
                _error.value = "Update failed: ${e.localizedMessage ?: "Unknown error"}"
                _success.value = false
            }
            _loading.value = false
        }
    }

    // Profile image upload to storage and Firestore update
    fun uploadProfileImage(uri: Uri, onDone: ((String?) -> Unit)? = null) {
        viewModelScope.launch {
            _imageUploadState.value = ImageUploadState.Uploading
            try {
                val url = ProfileManager.uploadProfileImage(uri)
                if (url != null) {
                    updateProfile(mapOf("profilePic" to url)) {
                        _imageUploadState.value = ImageUploadState.Success(url)
                        onDone?.invoke(url)
                    }
                } else {
                    _imageUploadState.value = ImageUploadState.Failure("Image upload failed!")
                    onDone?.invoke(null)
                }
            } catch (e: Exception) {
                _imageUploadState.value = ImageUploadState.Failure(e.localizedMessage ?: "Upload error")
                onDone?.invoke(null)
            }
        }
    }

    // Reset error and success for UI (optional)
    fun resetState() {
        _error.value = null
        _success.value = null
        _imageUploadState.value = ImageUploadState.Idle
    }
}

// Helper sealed class for image upload state
sealed class ImageUploadState {
    object Idle : ImageUploadState()
    object Uploading : ImageUploadState()
    data class Success(val url: String) : ImageUploadState()
    data class Failure(val error: String) : ImageUploadState()
}
