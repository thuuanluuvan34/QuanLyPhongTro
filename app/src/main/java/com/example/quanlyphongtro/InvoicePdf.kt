package com.example.quanlyphongtro

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/** Builds a one-page PDF invoice with the framework PdfDocument API and shares it. */
object InvoicePdf {

    private fun money(v: Double) = String.format(Locale.US, "%,.0f", v).replace(',', '.') + " VNĐ"

    fun create(context: Context, bill: RoomDbHelper.BillInfo): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create())
        val c = page.canvas

        val blue = Color.parseColor("#2563EB")
        val dark = Color.parseColor("#0F172A")
        val gray = Color.parseColor("#64748B")

        val fill = Paint(Paint.ANTI_ALIAS_FLAG)
        val text = Paint(Paint.ANTI_ALIAS_FLAG)
        val line = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1f }

        // Header band
        fill.color = blue
        c.drawRect(0f, 0f, 595f, 110f, fill)
        text.color = Color.WHITE
        text.textSize = 26f
        text.typeface = Typeface.DEFAULT_BOLD
        c.drawText("HÓA ĐƠN TIỀN PHÒNG", 40f, 58f, text)
        text.textSize = 13f
        text.typeface = Typeface.DEFAULT
        c.drawText("Kỳ thanh toán: ${bill.month}", 40f, 84f, text)

        // Info block
        var y = 160f
        fun info(label: String, value: String) {
            text.color = gray; text.textSize = 13f; text.typeface = Typeface.DEFAULT
            c.drawText(label, 40f, y, text)
            text.color = dark; text.typeface = Typeface.DEFAULT_BOLD
            c.drawText(value, 190f, y, text)
            y += 26f
        }
        info("Phòng", bill.roomNumber)
        info("Khách thuê", bill.tenantName)
        info("Tháng", bill.month)

        // Table
        y += 14f
        fill.color = Color.parseColor("#EFF6FF")
        c.drawRoundRect(RectF(40f, y - 20f, 555f, y + 8f), 8f, 8f, fill)
        text.color = blue; text.textSize = 13f; text.typeface = Typeface.DEFAULT_BOLD
        c.drawText("Khoản mục", 52f, y, text)
        text.textAlign = Paint.Align.RIGHT
        c.drawText("Thành tiền", 543f, y, text)
        y += 34f

        val rows = listOf(
            "Tiền phòng" to bill.rent,
            "Tiền điện" to bill.electric,
            "Tiền nước" to bill.water,
            "Chi phí khác" to bill.other
        )
        for ((name, value) in rows) {
            text.textAlign = Paint.Align.LEFT
            text.color = dark; text.typeface = Typeface.DEFAULT; text.textSize = 14f
            c.drawText(name, 52f, y, text)
            text.textAlign = Paint.Align.RIGHT
            c.drawText(money(value), 543f, y, text)
            y += 12f
            c.drawLine(40f, y, 555f, y, line)
            y += 24f
        }

        // Total
        y += 6f
        text.textAlign = Paint.Align.LEFT
        text.color = dark; text.typeface = Typeface.DEFAULT_BOLD; text.textSize = 16f
        c.drawText("TỔNG CỘNG", 52f, y, text)
        text.textAlign = Paint.Align.RIGHT
        text.color = blue; text.textSize = 20f
        c.drawText(money(bill.totalAmount), 543f, y, text)

        // Status
        y += 50f
        val paid = bill.status.equals("Paid", ignoreCase = true)
        fill.color = if (paid) Color.parseColor("#DCFCE7") else Color.parseColor("#FEE2E2")
        c.drawRoundRect(RectF(40f, y - 22f, 200f, y + 12f), 17f, 17f, fill)
        text.textAlign = Paint.Align.CENTER
        text.color = if (paid) Color.parseColor("#15803D") else Color.parseColor("#B91C1C")
        text.textSize = 14f
        c.drawText(if (paid) "ĐÃ THANH TOÁN" else "CHƯA THANH TOÁN", 120f, y, text)

        // Footer
        text.textAlign = Paint.Align.CENTER
        text.color = gray; text.typeface = Typeface.DEFAULT; text.textSize = 11f
        c.drawText("Cảm ơn quý khách. Vui lòng thanh toán đúng hạn.", 297f, 800f, text)

        doc.finishPage(page)

        val dir = File(context.cacheDir, "invoices").apply { mkdirs() }
        val safeRoom = bill.roomNumber.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val file = File(dir, "hoa_don_${safeRoom}_${bill.month}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun share(activity: Activity, file: File) {
        val uri = FileProvider.getUriForFile(activity, "${activity.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        activity.startActivity(Intent.createChooser(send, "Chia sẻ hóa đơn"))
    }
}
