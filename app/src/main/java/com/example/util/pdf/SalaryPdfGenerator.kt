package com.example.util.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.db.SalaryRecordEntity
import com.example.data.local.db.WorkerProfileEntity
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object SalaryPdfGenerator {

    fun generateSalaryPdf(
        context: Context,
        profile: WorkerProfileEntity,
        record: SalaryRecordEntity
    ): File? {
        try {
            val pdfDoc = PdfDocument()
            val pageWidth = 595 // A4 standard width in points
            val pageHeight = 842 // A4 standard height in points
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val paint = Paint()
            val currencyFormatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))

            // Background Fill (Pure White)
            paint.color = Color.WHITE
            paint.style = Paint.Style.FILL
            canvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paint)

            // Outer Border
            paint.color = Color.rgb(220, 224, 230)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 2f
            canvas.drawRoundRect(RectF(24f, 24f, pageWidth - 24f, pageHeight - 24f), 12f, 12f, paint)

            // Header Banner
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(15, 23, 42) // Worker Navy #0F172A
            canvas.drawRoundRect(RectF(24f, 24f, pageWidth - 24f, 110f), 12f, 12f, paint)

            // App Name & Tagline in Header
            paint.color = Color.rgb(245, 158, 11) // Worker Amber #F59E0B
            paint.textSize = 20f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("WORKER SINU", 44f, 60f, paint)

            paint.color = Color.rgb(203, 213, 225)
            paint.textSize = 10f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("Har Worker Ka Free Digital Sinu • Worker Salary Record", 44f, 80f, paint)

            // Right header badge
            paint.color = Color.rgb(245, 158, 11)
            paint.textSize = 14f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            val monthYearTitle = "${record.salaryMonth} ${record.salaryYear}"
            canvas.drawText(monthYearTitle, pageWidth - 180f, 65f, paint)

            // Mandatory Worker-generated Disclaimer Banner
            paint.color = Color.rgb(254, 243, 199) // Light Amber Container
            canvas.drawRoundRect(RectF(40f, 122f, pageWidth - 40f, 158f), 6f, 6f, paint)

            paint.color = Color.rgb(180, 83, 9) // Amber Dark
            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("WORKER-GENERATED SALARY RECORD (श्रमिक द्वारा सहेजा गया विवरण)", 50f, 138f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText("Note: This document is recorded by the worker in WORKER SINU for personal tracking. Not an official company payslip.", 50f, 151f, paint)

            // Section 1: Employer & Worker Information Box
            var currentY = 175f
            paint.style = Paint.Style.STROKE
            paint.color = Color.rgb(226, 232, 240)
            paint.strokeWidth = 1f
            canvas.drawRoundRect(RectF(40f, currentY, pageWidth - 40f, currentY + 115f), 8f, 8f, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(248, 250, 252)
            canvas.drawRoundRect(RectF(41f, currentY + 1f, pageWidth - 41f, currentY + 30f), 8f, 8f, paint)

            paint.color = Color.rgb(15, 23, 42)
            paint.textSize = 11f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("EMPLOYER & WORKER DETAILS (कंपनी व कर्मचारी विवरण)", 52f, currentY + 20f, paint)

            // Company Name
            val displayCompany = if (record.companyName.isNotBlank()) record.companyName else if (profile.companyName.isNotBlank()) profile.companyName else "Not Specified"
            val displayEmpId = if (record.employeeId.isNotBlank()) record.employeeId else if (profile.employeeId.isNotBlank()) profile.employeeId else "N/A"

            paint.textSize = 9.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText("Company / Employer:", 52f, currentY + 48f, paint)
            canvas.drawText("Worker Name:", 52f, currentY + 68f, paint)
            canvas.drawText("Job Category / Role:", 52f, currentY + 88f, paint)
            canvas.drawText("UAN / PF Number:", 52f, currentY + 104f, paint)

            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(displayCompany, 180f, currentY + 48f, paint)
            canvas.drawText(profile.fullName, 180f, currentY + 68f, paint)
            canvas.drawText(profile.jobCategory, 180f, currentY + 88f, paint)
            val uanDisplay = if (profile.uanNumber.isNotBlank()) profile.uanNumber else "Not Added"
            canvas.drawText(uanDisplay, 180f, currentY + 104f, paint)

            // Right side of info
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText("Employee ID:", 370f, currentY + 48f, paint)
            canvas.drawText("Mobile / Contact:", 370f, currentY + 68f, paint)
            canvas.drawText("Working / Present:", 370f, currentY + 88f, paint)
            canvas.drawText("ESI Number:", 370f, currentY + 104f, paint)

            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText(displayEmpId, 460f, currentY + 48f, paint)
            canvas.drawText("+91 ${profile.mobileNumber}", 460f, currentY + 68f, paint)
            canvas.drawText("${record.workingDays} Days / ${record.presentDays} Days", 460f, currentY + 88f, paint)
            val esiDisplay = if (profile.esiNumber.isNotBlank()) profile.esiNumber else "Not Added"
            canvas.drawText(esiDisplay, 460f, currentY + 104f, paint)

            // Section 2: Earnings & Deductions Tables Side-by-Side
            currentY += 130f
            val colWidth = (pageWidth - 90f) / 2f

            // Left Box: EARNINGS
            paint.style = Paint.Style.STROKE
            paint.color = Color.rgb(226, 232, 240)
            canvas.drawRoundRect(RectF(40f, currentY, 40f + colWidth, currentY + 220f), 8f, 8f, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(241, 245, 249)
            canvas.drawRoundRect(RectF(41f, currentY + 1f, 40f + colWidth - 1f, currentY + 28f), 8f, 8f, paint)

            paint.color = Color.rgb(15, 23, 42)
            paint.textSize = 10.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("EARNINGS (कमाई)", 52f, currentY + 18f, paint)
            canvas.drawText("AMOUNT (₹)", 40f + colWidth - 70f, currentY + 18f, paint)

            var earnY = currentY + 48f
            drawRow(canvas, paint, "Basic Salary (मूल वेतन)", formatAmt(record.basicSalary), 52f, 40f + colWidth - 20f, earnY)
            earnY += 22f

            val allowances = (record.monthlyWage - record.basicSalary).coerceAtLeast(0.0)
            drawRow(canvas, paint, "HRA / Allowances", formatAmt(allowances), 52f, 40f + colWidth - 20f, earnY)
            earnY += 22f

            val otLabel = "Overtime (${record.otHours} hrs @ ${record.otMultiplier}x)"
            drawRow(canvas, paint, otLabel, formatAmt(record.otAmount), 52f, 40f + colWidth - 20f, earnY)
            earnY += 22f

            drawRow(canvas, paint, "Bonus / Incentive", formatAmt(record.bonus), 52f, 40f + colWidth - 20f, earnY)
            earnY += 35f

            // Gross Salary Line
            paint.style = Paint.Style.STROKE
            paint.color = Color.rgb(203, 213, 225)
            canvas.drawLine(50f, earnY - 10f, 40f + colWidth - 10f, earnY - 10f, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(15, 23, 42)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            drawRow(canvas, paint, "GROSS SALARY", formatAmt(record.grossSalary), 52f, 40f + colWidth - 20f, earnY, isBold = true)

            // Right Box: DEDUCTIONS
            val rightBoxX = 50f + colWidth
            paint.style = Paint.Style.STROKE
            paint.color = Color.rgb(226, 232, 240)
            canvas.drawRoundRect(RectF(rightBoxX, currentY, pageWidth - 40f, currentY + 220f), 8f, 8f, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(241, 245, 249)
            canvas.drawRoundRect(RectF(rightBoxX + 1f, currentY + 1f, pageWidth - 41f, currentY + 28f), 8f, 8f, paint)

            paint.color = Color.rgb(15, 23, 42)
            paint.textSize = 10.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("DEDUCTIONS (कटौती)", rightBoxX + 12f, currentY + 18f, paint)
            canvas.drawText("AMOUNT (₹)", pageWidth - 90f, currentY + 18f, paint)

            var dedY = currentY + 48f
            drawRow(canvas, paint, "Provident Fund (PF - 12%)", formatAmt(record.pfDeduction), rightBoxX + 12f, pageWidth - 50f, dedY)
            dedY += 22f

            drawRow(canvas, paint, "ESI Contribution (0.75%)", formatAmt(record.esiDeduction), rightBoxX + 12f, pageWidth - 50f, dedY)
            dedY += 22f

            drawRow(canvas, paint, "Other / Advance Deductions", formatAmt(record.otherDeductions), rightBoxX + 12f, pageWidth - 50f, dedY)
            dedY += 57f

            // Total Deductions Line
            paint.style = Paint.Style.STROKE
            paint.color = Color.rgb(203, 213, 225)
            canvas.drawLine(rightBoxX + 10f, dedY - 10f, pageWidth - 50f, dedY - 10f, paint)

            val totalDeductions = record.pfDeduction + record.esiDeduction + record.otherDeductions
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(220, 38, 38)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            drawRow(canvas, paint, "TOTAL DEDUCTIONS", formatAmt(totalDeductions), rightBoxX + 12f, pageWidth - 50f, dedY, isBold = true)

            // Section 3: Net Take-Home Salary Banner
            currentY += 235f
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(15, 23, 42) // Navy Blue
            canvas.drawRoundRect(RectF(40f, currentY, pageWidth - 40f, currentY + 65f), 10f, 10f, paint)

            paint.color = Color.rgb(245, 158, 11) // Amber
            paint.textSize = 12f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            canvas.drawText("NET TAKE-HOME SALARY (हाथ में आने वाला शुद्ध वेतन):", 56f, currentY + 28f, paint)

            paint.textSize = 22f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            canvas.drawText("₹ ${formatAmt(record.netTakeHome)}", 56f, currentY + 54f, paint)

            // Notes Section
            currentY += 80f
            if (record.notes.isNotBlank()) {
                paint.style = Paint.Style.STROKE
                paint.color = Color.rgb(226, 232, 240)
                canvas.drawRoundRect(RectF(40f, currentY, pageWidth - 40f, currentY + 45f), 6f, 6f, paint)

                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(100, 116, 139)
                paint.textSize = 9f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("Remarks / Notes: ", 50f, currentY + 18f, paint)
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                canvas.drawText(record.notes, 50f, currentY + 34f, paint)
                currentY += 55f
            }

            // Footer / Signatures
            val footerY = pageHeight - 75f
            paint.style = Paint.Style.STROKE
            paint.color = Color.rgb(203, 213, 225)
            paint.strokeWidth = 1f
            canvas.drawLine(40f, footerY - 25f, pageWidth - 40f, footerY - 25f, paint)

            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(100, 116, 139)
            paint.textSize = 8.5f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)

            val currentDateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date())
            canvas.drawText("Generated by WORKER SINU Android App • Record Timestamp: $currentDateStr", 44f, footerY - 10f, paint)
            canvas.drawText("Free App for Industrial & Factory Workers • Secure Local Storage", 44f, footerY + 4f, paint)

            // Worker signature line
            canvas.drawLine(pageWidth - 180f, footerY - 5f, pageWidth - 44f, footerY - 5f, paint)
            canvas.drawText("Worker Signature / सत्यापन", pageWidth - 165f, footerY + 10f, paint)

            pdfDoc.finishPage(page)

            // Save to internal/external documents storage
            val outputDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val sanitizedComp = displayCompany.replace("[^a-zA-Z0-9]".toRegex(), "_")
            val fileName = "Salary_Slip_${sanitizedComp}_${record.salaryMonth}_${record.salaryYear}_${System.currentTimeMillis()}.pdf"
            val file = File(outputDir, fileName)

            val fos = FileOutputStream(file)
            pdfDoc.writeTo(fos)
            fos.close()
            pdfDoc.close()

            return file
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    private fun drawRow(
        canvas: Canvas,
        paint: Paint,
        title: String,
        amount: String,
        x1: Float,
        x2: Float,
        y: Float,
        isBold: Boolean = false
    ) {
        paint.textSize = 9.5f
        paint.typeface = Typeface.create(Typeface.DEFAULT, if (isBold) Typeface.BOLD else Typeface.NORMAL)
        canvas.drawText(title, x1, y, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("₹ $amount", x2, y, paint)
        paint.textAlign = Paint.Align.LEFT
    }

    private fun formatAmt(amount: Double): String {
        return String.format(Locale.ENGLISH, "%,.2f", amount)
    }

    fun viewPdf(context: Context, file: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(Intent.createChooser(intent, "Open Salary Slip PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not open PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun sharePdf(context: Context, file: File, subject: String = "My Salary Record - WORKER SINU") {
        try {
            val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, subject)
                putExtra(Intent.EXTRA_TEXT, "Here is my worker-recorded salary slip generated via WORKER SINU.")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(Intent.createChooser(intent, "Share Salary Statement"))
        } catch (e: Exception) {
            Toast.makeText(context, "Could not share PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    fun printPdf(context: Context, file: File) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                Toast.makeText(context, "Printing service unavailable on this device", Toast.LENGTH_SHORT).show()
                return
            }

            val jobName = "WORKER_SINU_${file.name}"
            printManager.print(jobName, object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(file.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    var input: FileInputStream? = null
                    var output: FileOutputStream? = null
                    try {
                        input = FileInputStream(file)
                        output = FileOutputStream(destination?.fileDescriptor)
                        val buf = ByteArray(1024)
                        var bytesRead: Int
                        while (input.read(buf).also { bytesRead = it } > 0) {
                            if (cancellationSignal?.isCanceled == true) {
                                callback?.onWriteCancelled()
                                return
                            }
                            output.write(buf, 0, bytesRead)
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    } finally {
                        try {
                            input?.close()
                            output?.close()
                        } catch (_: IOException) {}
                    }
                }
            }, null)
        } catch (e: Exception) {
            Toast.makeText(context, "Print error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }
}
