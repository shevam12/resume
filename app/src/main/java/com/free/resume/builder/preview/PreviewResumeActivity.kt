package com.free.resume.builder.preview

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.free.resume.builder.databinding.ActivityPreviewResumeBinding
import com.free.resume.builder.resumeform.ResumeDataManager
import com.free.resume.builder.templates.TemplateModel
import kotlinx.coroutines.launch

class PreviewResumeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPreviewResumeBinding
    private lateinit var resumeRenderer: ResumeRenderer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPreviewResumeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. Get selected templateId (from intent or database)
        val templateId = intent.getStringExtra("TEMPLATE_ID") ?: "t1"

        // 2. Load resume data
        lifecycleScope.launch {
            val resumeData = ResumeDataManager.getResume()
            if (resumeData == null) {
                Toast.makeText(this@PreviewResumeActivity, "No data found!", Toast.LENGTH_SHORT).show()
                finish()
                return@launch
            }

            // 3. Render preview (dynamic)
            resumeRenderer = ResumeRenderer(this@PreviewResumeActivity, binding.previewContainer)
            resumeRenderer.render(resumeData, templateId)

            // 4. Download Button
            binding.btnDownload.setOnClickListener {
                PDFGenerator.generatePdfFromView(
                    context = this@PreviewResumeActivity,
                    view = binding.previewContainer,
                    fileName = "MyResume.pdf"
                ) { path ->
                    Toast.makeText(this@PreviewResumeActivity, "Saved at: $path", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
