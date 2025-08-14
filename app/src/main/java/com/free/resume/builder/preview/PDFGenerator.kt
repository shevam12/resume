package com.free.resume.builder.preview

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.view.View
import java.io.File
import java.io.FileOutputStream

object PDFGenerator {

    fun generatePdfFromView(context: Context, view: View, fileName: String, onComplete: (String) -> Unit) {
        // Step 1: Convert view to bitmap
        view.isDrawingCacheEnabled = true
        val bitmap = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        view.draw(canvas)

        // Step 2: Create PDF
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        page.canvas.drawBitmap(bitmap, 0f, 0f, null)
        pdfDocument.finishPage(page)

        // Step 3: Save to storage
        val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), "resumes")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        val outputStream = FileOutputStream(file)
        pdfDocument.writeTo(outputStream)
        pdfDocument.close()
        outputStream.close()

        // Step 4: Callback with file path
        onComplete(file.absolutePath)
    }
}
