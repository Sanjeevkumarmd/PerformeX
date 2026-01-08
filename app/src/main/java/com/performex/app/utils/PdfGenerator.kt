package com.performex.app.utils

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.widget.Toast
import com.performex.app.data.PayrollEntry
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfGenerator {

    fun generatePayslipPdf(context: Context, entry: PayrollEntry): File? {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas
        val paint = Paint()

        // --- Colors ---
        val primaryColor = Color.parseColor("#1A73E8") // Google Blue
        val darkGray = Color.DKGRAY
        val lightGray = Color.LTGRAY
        val tableHeaderColor = Color.parseColor("#E8F0FE") // Light Blue Background

        // --- Header Section ---
        paint.color = primaryColor
        paint.textSize = 28f
        paint.isFakeBoldText = true
        canvas.drawText("PerformEx Solutions Pvt. Ltd.", 40f, 60f, paint)

        paint.color = darkGray
        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText("Tech Park, Electronic City, Bangalore - 560100", 40f, 80f, paint)
        canvas.drawText("Email: hr@performex.com | Phone: +91 80 1234 5678", 40f, 95f, paint)

        // Payslip Title
        paint.color = Color.BLACK
        paint.textSize = 18f
        paint.isFakeBoldText = true
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("PAYSLIP", 555f, 60f, paint)
        
        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText("For the month of: ${entry.month}", 555f, 80f, paint)

        // Divider
        paint.color = lightGray
        paint.strokeWidth = 1f
        canvas.drawLine(40f, 110f, 555f, 110f, paint)

        // --- Employee Details Section ---
        var y = 140f
        paint.color = Color.BLACK
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 12f
        
        // Left Column
        drawLabelValue(canvas, paint, "Employee Name:", entry.name, 40f, y)
        drawLabelValue(canvas, paint, "Employee ID:", entry.id, 40f, y + 20f)
        drawLabelValue(canvas, paint, "Designation:", entry.role, 40f, y + 40f)

        // Right Column
        drawLabelValue(canvas, paint, "Department:", "Engineering", 350f, y)
        drawLabelValue(canvas, paint, "Bank Account:", "XXXX-XXXX-1234", 350f, y + 20f)
        drawLabelValue(canvas, paint, "PAN Number:", "ABCDE1234F", 350f, y + 40f)

        y += 80f

        // --- Salary Details Table ---
        // Table Header Background
        paint.color = tableHeaderColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(40f, y, 555f, y + 30f, paint)
        
        // Table Header Text
        paint.color = Color.BLACK
        paint.style = Paint.Style.FILL
        paint.textSize = 12f
        paint.isFakeBoldText = true
        
        canvas.drawText("EARNINGS", 50f, y + 20f, paint)
        
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("AMOUNT (INR)", 280f, y + 20f, paint) // Aligned with values
        
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("DEDUCTIONS", 300f, y + 20f, paint)
        
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("AMOUNT (INR)", 540f, y + 20f, paint) // Aligned with values
        paint.textAlign = Paint.Align.LEFT

        y += 30f
        paint.isFakeBoldText = false
        
        // Table Rows
        val earnings = listOf(
            "Basic Salary" to "60,000.00",
            "HRA" to "30,000.00",
            "Special Allowance" to "45,000.00",
            "Medical Allowance" to "5,000.00",
            "Internet Allowance" to "5,000.00"
        )
        
        val deductions = listOf(
            "Provident Fund" to "3,600.00",
            "Professional Tax" to "200.00",
            "Income Tax (TDS)" to "10,000.00"
        )

        val maxRows = maxOf(earnings.size, deductions.size)
        
        for (i in 0 until maxRows) {
            val rowY = y + (i * 25f) + 20f
            
            // Earnings Column
            if (i < earnings.size) {
                canvas.drawText(earnings[i].first, 50f, rowY, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(earnings[i].second, 280f, rowY, paint)
                paint.textAlign = Paint.Align.LEFT
            }
            
            // Deductions Column
            if (i < deductions.size) {
                canvas.drawText(deductions[i].first, 300f, rowY, paint)
                paint.textAlign = Paint.Align.RIGHT
                canvas.drawText(deductions[i].second, 540f, rowY, paint)
                paint.textAlign = Paint.Align.LEFT
            }
        }
        
        y += (maxRows * 25f) + 20f
        
        // Divider
        paint.color = lightGray
        canvas.drawLine(40f, y, 555f, y, paint)
        y += 10f

        // --- Totals ---
        paint.color = Color.BLACK
        paint.textSize = 14f
        paint.isFakeBoldText = true
        
        canvas.drawText("Total Earnings:", 50f, y + 20f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("1,45,000.00", 280f, y + 20f, paint)
        
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Total Deductions:", 300f, y + 20f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("13,800.00", 540f, y + 20f, paint)
        
        paint.textAlign = Paint.Align.LEFT
        y += 50f
        
        // --- Net Pay Box ---
        paint.color = primaryColor
        paint.style = Paint.Style.FILL
        canvas.drawRect(40f, y, 555f, y + 50f, paint)
        
        paint.color = Color.WHITE
        paint.textAlign = Paint.Align.LEFT
        paint.textSize = 16f
        canvas.drawText("NET PAY:", 60f, y + 32f, paint)
        
        paint.textSize = 20f
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("INR 1,31,200.00", 540f, y + 32f, paint)
        
        paint.textSize = 12f
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("(One Lakh Thirty One Thousand Two Hundred Only)", 150f, y + 32f, paint)

        // --- Footer ---
        y = 800f
        paint.color = darkGray
        paint.textSize = 10f
        paint.isFakeBoldText = false
        
        val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
        val generatedDate = dateFormat.format(Date())
        
        canvas.drawText("Generated on: $generatedDate", 40f, y, paint)
        canvas.drawText("This is a computer-generated document and does not require a signature.", 40f, y + 15f, paint)

        pdfDocument.finishPage(page)

        // Save File
        val fileName = "Payslip_${entry.name.replace(" ", "_")}_${entry.month.replace(" ", "_")}.pdf"
        val file = File(context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)

        try {
            pdfDocument.writeTo(FileOutputStream(file))
            // Toast handled by caller or here? Let's keep it minimal here.
        } catch (e: IOException) {
            e.printStackTrace()
            return null
        } finally {
            pdfDocument.close()
        }

        return file
    }

    private fun drawLabelValue(canvas: Canvas, paint: Paint, label: String, value: String, x: Float, y: Float) {
        val originalColor = paint.color
        val originalSize = paint.textSize
        val originalBold = paint.isFakeBoldText
        
        paint.color = Color.DKGRAY
        paint.textSize = 12f
        paint.isFakeBoldText = false
        canvas.drawText(label, x, y, paint)
        
        paint.color = Color.BLACK
        paint.isFakeBoldText = true
        canvas.drawText(value, x + 100f, y, paint) // Offset for value
        
        paint.color = originalColor
        paint.textSize = originalSize
        paint.isFakeBoldText = originalBold
    }
}
