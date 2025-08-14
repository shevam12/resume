package com.free.resume.builder.preview

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import com.free.resume.builder.R
import com.free.resume.builder.resumeform.ResumeDataModel

class ResumeRenderer(
    private val context: Context,
    private val container: LinearLayout // ActivityPreviewResumeBinding.previewContainer
) {

    fun render(resume: ResumeDataModel, templateId: String) {
        container.removeAllViews()
        val inflater = LayoutInflater.from(context)

        // Simple switch (expand for all 10 templates)
        val templateView: View = when (templateId) {
            "t1" -> inflater.inflate(R.layout.template_classic, container, false)
            "t2" -> inflater.inflate(R.layout.template_modern, container, false)
            "t3" -> inflater.inflate(R.layout.template_creative, container, false)
            // ...more templates
            else -> inflater.inflate(R.layout.template_classic, container, false)
        }

        // Bind resume data (example for template_classic)
        // You need to define IDs in template XML accordingly
        templateView.findViewById<TextView>(R.id.txtFullName)?.text = resume.personal.fullName
        templateView.findViewById<TextView>(R.id.txtEmail)?.text = resume.personal.email
        templateView.findViewById<TextView>(R.id.txtPhone)?.text = resume.personal.phone
        templateView.findViewById<TextView>(R.id.txtAddress)?.text = resume.personal.address
        templateView.findViewById<TextView>(R.id.txtSummary)?.text = resume.summary
        // ... bind rest: education, work, projects, skills, etc

// --- Education ---
//        val educationStr = if (resume.educationList.isNotEmpty()) {
//            resume.educationList.joinToString("\n\n") {
//                "${it.degree} - ${it.institute} (${it.year})\n${it.board}, ${it.percentage}%"
//            }
//        } else "No education added"
//        templateView.findViewById<TextView>(R.id.txtEducation)?.text = educationStr
//
//// --- Work Experience ---
//        val workStr = if (resume.workList.isNotEmpty()) {
//            resume.workList.joinToString("\n\n") {
//                "${it.company} (${it.duration})\n${it.position} - ${it.description}"
//            }
//        } else "No work experience"
//        templateView.findViewById<TextView>(R.id.txtWork)?.text = workStr
//
//// --- Projects ---
//        val projectsStr = if (resume.projectList.isNotEmpty()) {
//            resume.projectList.joinToString("\n\n") {
//                "${it.title}: ${it.description}\nTech: ${it.technologies}"
//            }
//        } else "No projects"
//        templateView.findViewById<TextView>(R.id.txtProjects)?.text = projectsStr

// --- Skills ---
        val skillsStr = if (resume.skills.isNotEmpty()) {
            resume.skills.joinToString(", ")
        } else "No skills"
        templateView.findViewById<TextView>(R.id.txtSkills)?.text = skillsStr


        container.addView(templateView)
    }
}
