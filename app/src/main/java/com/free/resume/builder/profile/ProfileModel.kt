package com.free.resume.builder.profile

data class ProfileModel(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
//    val profilePic: String = "",
    val profilePic: String? = null,
    val createdAt: Long = 0L
)
