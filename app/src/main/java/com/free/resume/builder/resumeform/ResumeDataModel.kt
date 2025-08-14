package com.free.resume.builder.resumeform

data class ResumeDataModel(
    val personal: PersonalModel = PersonalModel(),
    val educationList: List<EducationModel> = emptyList(),
    val workList: List<WorkModel> = emptyList(),
    val projectList: List<ProjectModel> = emptyList(),
    val skills: List<String> = emptyList(),
    val summary: String = ""
)

data class PersonalModel(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val address: String = "",
    val linkedin: String = "",
    val profileImageUrl: String = ""
)
