package com.free.resume.builder.resumeform

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.free.resume.builder.databinding.ActivityFillDetailsBinding
import com.free.resume.builder.preview.PreviewResumeActivity
import kotlinx.coroutines.launch
import android.content.Intent

class FillDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityFillDetailsBinding
    private var resumeData = ResumeDataModel() // Initially empty

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityFillDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Optionally, prefill if already saved (for edit/update)
        lifecycleScope.launch {
            val savedResume = ResumeDataManager.getResume()
            if (savedResume != null) {
                resumeData = savedResume
                prefillForm(resumeData)
            }
        }

        // Save button
        binding.btnSave.setOnClickListener {
            if (collectFormData()) {
                lifecycleScope.launch {
                    ResumeDataManager.saveResume(resumeData)
                    Toast.makeText(this@FillDetailsActivity, "Resume saved!", Toast.LENGTH_SHORT).show()
                    goToPreview()
                }
            }
        }
    }

    // Collect all form fields into resumeData
    private fun collectFormData(): Boolean {
        val name = binding.etFullName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val phone = binding.etPhone.text.toString().trim()

        if (name.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Personal details required!", Toast.LENGTH_SHORT).show()
            return false
        }

        // Personal
        val personal = PersonalModel(
            fullName = name,
            email = email,
            phone = phone,
            address = binding.etAddress.text.toString().trim(),
            linkedin = binding.etLinkedin.text.toString().trim()
        )

        // Education (example: only one for demo, tu multiple bhi add kar sakta hai)
        val education = listOf(
            EducationModel(
                degree = binding.etDegree.text.toString().trim(),
                institute = binding.etInstitute.text.toString().trim(),
                board = binding.etBoard.text.toString().trim(),
                year = binding.etYear.text.toString().trim(),
                percentage = binding.etPercentage.text.toString().trim()
            )
        )

        // Work Experience
        val work = listOf(
            WorkModel(
                company = binding.etCompany.text.toString().trim(),
                position = binding.etPosition.text.toString().trim(),
                duration = binding.etDuration.text.toString().trim(),
                description = binding.etWorkDesc.text.toString().trim()
            )
        )

        // Projects
        val projects = listOf(
            ProjectModel(
                title = binding.etProjectTitle.text.toString().trim(),
                description = binding.etProjectDesc.text.toString().trim(),
                technologies = binding.etProjectTech.text.toString().trim()
            )
        )

        // Skills (comma separated)
        val skills = binding.etSkills.text.toString().split(",").map { it.trim() }.filter { it.isNotEmpty() }

        // Summary
        val summary = binding.etSummary.text.toString().trim()

        resumeData = ResumeDataModel(
            personal = personal,
            educationList = education,
            workList = work,
            projectList = projects,
            skills = skills,
            summary = summary
        )
        return true
    }

    // Prefill form with saved data (for edit/update)
    private fun prefillForm(data: ResumeDataModel) {
        binding.etFullName.setText(data.personal.fullName)
        binding.etEmail.setText(data.personal.email)
        binding.etPhone.setText(data.personal.phone)
        binding.etAddress.setText(data.personal.address)
        binding.etLinkedin.setText(data.personal.linkedin)
        binding.etSummary.setText(data.summary)
        if (data.educationList.isNotEmpty()) {
            val edu = data.educationList[0]
            binding.etDegree.setText(edu.degree)
            binding.etInstitute.setText(edu.institute)
            binding.etBoard.setText(edu.board)
            binding.etYear.setText(edu.year)
            binding.etPercentage.setText(edu.percentage)
        }
        if (data.workList.isNotEmpty()) {
            val work = data.workList[0]
            binding.etCompany.setText(work.company)
            binding.etPosition.setText(work.position)
            binding.etDuration.setText(work.duration)
            binding.etWorkDesc.setText(work.description)
        }
        if (data.projectList.isNotEmpty()) {
            val project = data.projectList[0]
            binding.etProjectTitle.setText(project.title)
            binding.etProjectDesc.setText(project.description)
            binding.etProjectTech.setText(project.technologies)
        }
        binding.etSkills.setText(data.skills.joinToString(", "))
    }

    // Go to preview screen (send ResumeData)
    private fun goToPreview() {
        val intent = Intent(this, PreviewResumeActivity::class.java)
        // Option 1: Save in Firebase and fetch in Preview (recommended)
        // Option 2: Pass via intent (can use Gson to JSON)
        startActivity(intent)
        finish()
    }
}
