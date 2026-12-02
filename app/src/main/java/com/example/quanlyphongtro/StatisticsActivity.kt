package com.example.quanlyphongtro

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.widget.ProgressBar
import android.widget.TextView
import java.text.NumberFormat
import java.util.Locale

open class StatisticsActivity : Activity() {
    private val tag = "StatisticsDebug"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_statistics)
        findViewById<android.view.View>(R.id.btnBack)?.setOnClickListener { finish() }
    }

    override fun onResume() {
        super.onResume()
        loadStatistics()
    }

    private fun loadStatistics() {
        try {
            val owner = intent.getStringExtra("owner")
                ?.takeIf { it.isNotBlank() }
                ?: SessionManager(this).getUsername()
            if (owner.isBlank()) return

            val helper = RoomDbHelper(this)
            val revenue = helper.getTotalRevenue(owner)
            val maintenance = helper.getTotalMaintenanceCost(owner)
            val damage = helper.getTotalDamageCost(owner)
            val reserve = helper.getTotalMonthlyReserve(owner)
            val counts = helper.getRoomCounts(owner)

            val fmt = NumberFormat.getNumberInstance(Locale("vi", "VN"))
            fun money(amount: Double) = "${fmt.format(amount)} VNĐ"
            fun show(id: Int, value: String) {
                findViewById<TextView>(id)?.text = value
            }

            val netAfterRecordedCosts = revenue - maintenance - damage
            val costRatio = if (revenue > 0.0) (maintenance + damage) / revenue else 0.0
            val riskMessage = if (revenue <= 0.0) {
                "Chưa có dữ liệu doanh thu để đánh giá rủi ro."
            } else when {
                costRatio > 0.4 -> "⚠️ Chi phí ghi nhận chiếm trên 40% doanh thu — mức rủi ro CAO."
                costRatio > 0.2 -> "⚡ Chi phí ghi nhận chiếm 20%–40% doanh thu — mức rủi ro TRUNG BÌNH."
                else -> "✅ Chi phí ghi nhận dưới 20% doanh thu — mức rủi ro THẤP."
            }

            show(R.id.txtTotalRevenue, money(revenue))
            show(R.id.txtMaintenanceCost, money(maintenance))
            show(R.id.txtDamageCost, money(damage))
            show(R.id.txtReserveFund, "${money(reserve)} / tháng (dự kiến)")
            show(R.id.txtNetProfit, "Lợi nhuận ròng sau chi phí: ${money(netAfterRecordedCosts)}")
            show(R.id.txtRiskAnalysis, riskMessage)
            show(R.id.txtRoomStats, "Tổng số phòng: ${counts.first} | Đang thuê: ${counts.second} | Trống: ${counts.first - counts.second}")

            findViewById<BarChartView>(R.id.chartRevenue)?.setData(helper.getMonthlyRevenue(owner, 6))

            val maxVal = maxOf(revenue, 1.0)
            findViewById<ProgressBar>(R.id.progressRevenue)?.progress = 100
            findViewById<ProgressBar>(R.id.progressMaintenance)?.progress = ((maintenance / maxVal) * 100).toInt().coerceIn(0, 100)
            findViewById<ProgressBar>(R.id.progressDamages)?.progress = ((damage / maxVal) * 100).toInt().coerceIn(0, 100)
            findViewById<ProgressBar>(R.id.progressNetProfit)?.progress = ((maxOf(0.0, netAfterRecordedCosts) / maxVal) * 100).toInt().coerceIn(0, 100)
        } catch (e: Exception) {
            Log.e(tag, "Statistics failed", e)
        }
    }
}
