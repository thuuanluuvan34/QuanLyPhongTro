package com.example.quanlyphongtro

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.View
import java.util.Locale

/** Dependency-free stacked bar chart: paid vs. unpaid billing per month. */
class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var data: List<RoomDbHelper.MonthlyRevenue> = emptyList()
    private val d = resources.displayMetrics.density

    private val paidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#16A34A") }
    private val unpaidPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F59E0B") }
    private val gridPaint = Paint().apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 1f * d }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#64748B"); textSize = 11f * d; textAlign = Paint.Align.CENTER
    }
    private val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0F172A"); textSize = 10f * d; textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }
    private val legendPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#475569"); textSize = 12f * d
    }
    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#94A3B8"); textSize = 14f * d; textAlign = Paint.Align.CENTER
    }

    fun setData(items: List<RoomDbHelper.MonthlyRevenue>) {
        data = items
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val h = (240 * d).toInt()
        setMeasuredDimension(
            resolveSize(suggestedMinimumWidth, widthMeasureSpec),
            resolveSize(h, heightMeasureSpec)
        )
    }

    private fun shortMoney(v: Double): String = when {
        v >= 1_000_000_000 -> String.format(Locale.US, "%.1f tỷ", v / 1_000_000_000)
        v >= 1_000_000 -> String.format(Locale.US, "%.1ftr", v / 1_000_000)
        v >= 1_000 -> String.format(Locale.US, "%.0fk", v / 1_000)
        v > 0 -> String.format(Locale.US, "%.0f", v)
        else -> ""
    }

    private fun monthLabel(m: String): String {
        val parts = m.split("-")
        return if (parts.size == 2) "${parts[1]}/${parts[0].takeLast(2)}" else m
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()

        if (data.isEmpty()) {
            canvas.drawText("Chưa có dữ liệu hóa đơn", w / 2, h / 2, emptyPaint)
            return
        }

        // Legend
        val legendY = 14f * d
        canvas.drawRoundRect(RectF(0f, legendY - 9f * d, 10f * d, legendY + 1f * d), 3f * d, 3f * d, paidPaint)
        canvas.drawText("Đã thu", 15f * d, legendY, legendPaint)
        val x2 = 15f * d + legendPaint.measureText("Đã thu") + 18f * d
        canvas.drawRoundRect(RectF(x2, legendY - 9f * d, x2 + 10f * d, legendY + 1f * d), 3f * d, 3f * d, unpaidPaint)
        canvas.drawText("Chưa thu", x2 + 15f * d, legendY, legendPaint)

        val top = 36f * d
        val bottom = h - 24f * d
        val chartH = bottom - top
        canvas.drawLine(0f, bottom, w, bottom, gridPaint)
        canvas.drawLine(0f, top, w, top, gridPaint)
        canvas.drawLine(0f, (top + bottom) / 2, w, (top + bottom) / 2, gridPaint)

        val maxVal = (data.maxOf { it.paid + it.unpaid }).coerceAtLeast(1.0)
        val slot = w / data.size
        val barW = (slot * 0.55f).coerceAtMost(48f * d)

        data.forEachIndexed { i, item ->
            val cx = slot * i + slot / 2
            val paidH = (item.paid / maxVal * (chartH - 16f * d)).toFloat()
            val unpaidH = (item.unpaid / maxVal * (chartH - 16f * d)).toFloat()
            val left = cx - barW / 2
            val right = cx + barW / 2

            if (paidH > 0f) {
                canvas.drawRoundRect(RectF(left, bottom - paidH, right, bottom), 6f * d, 6f * d, paidPaint)
            }
            if (unpaidH > 0f) {
                canvas.drawRoundRect(
                    RectF(left, bottom - paidH - unpaidH, right, bottom - paidH),
                    6f * d, 6f * d, unpaidPaint
                )
            }
            val total = item.paid + item.unpaid
            canvas.drawText(shortMoney(total), cx, bottom - paidH - unpaidH - 5f * d, valuePaint)
            canvas.drawText(monthLabel(item.month), cx, h - 6f * d, labelPaint)
        }
    }
}
