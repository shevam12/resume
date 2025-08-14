package com.free.resume.builder.templates

data class TemplateModel(
    val id: String = "",
    val name: String = "",
    val previewUrl: String? = null,
    val isPaid: Boolean = false,
)

