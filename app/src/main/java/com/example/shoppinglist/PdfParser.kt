package com.example.shoppinglist

import android.content.ContentResolver
import android.net.Uri
import com.itextpdf.kernel.pdf.PdfDocument
import com.itextpdf.kernel.pdf.PdfReader
import com.itextpdf.kernel.pdf.canvas.parser.PdfTextExtractor
import java.io.InputStream

object PdfParser {

    fun getTextFromPdf(uri: Uri, contentResolver: ContentResolver): String {
        val stringBuilder = StringBuilder()
        try {
            val inputStream: InputStream? = contentResolver.openInputStream(uri)
            inputStream?.use {
                val reader = PdfReader(it)
                val pdfDoc = PdfDocument(reader)
                for (i in 1..pdfDoc.numberOfPages) {
                    val page = pdfDoc.getPage(i)
                    val text = PdfTextExtractor.getTextFromPage(page)
                    stringBuilder.append(text)
                }
                pdfDoc.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return stringBuilder.toString()
    }
}
