package com.free.resume.builder.auth

data class UserModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val profilePic: String = "",
    val createdAt: Long = 0L,
    // Optional fields
    val city: String = "",
    val gender: String = "",
    val dob: String = ""
)
