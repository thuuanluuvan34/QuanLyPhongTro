package com.example.quanlyphongtro

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast

class AIPredictiveAdvisorActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_predictive_advisor)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        runAiPrediction()

        findViewById<Button>(R.id.btnRunAnalysis).setOnClickListener {
            runAiPrediction()
            Toast.makeText(this, "🔄 Đã cập nhật và phân tích lại dữ liệu thực tế mới nhất!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun runAiPrediction() {
        val owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() }
            ?: SessionManager(this).getUsername().takeIf { it.isNotBlank() }
            ?: "admin"

        val dbHelper = RoomDbHelper(this)

        val totalRevenue = dbHelper.getTotalRevenue(owner)
        val totalMaintenance = dbHelper.getTotalMaintenanceCost(owner)
        val totalDamage = dbHelper.getTotalDamageCost(owner)
        val roomCounts = dbHelper.getRoomCounts(owner)
        val totalRooms = roomCounts.first
        val occupiedRooms = roomCounts.second
        val vacancyRate = if (totalRooms > 0) ((totalRooms - occupiedRooms).toDouble() / totalRooms) * 100 else 0.0

        val unpaidBillsCount = dbHelper.getBillsWithDetails(owner, true).size

        // 1. Stats Summary (Real-time live data)
        val fRev = String.format("%,.0f", totalRevenue).replace(',', '.')
        val fMaint = String.format("%,.0f", totalMaintenance).replace(',', '.')
        val fDmg = String.format("%,.0f", totalDamage).replace(',', '.')
        val statsText = """
            - Tài khoản đang phân tích: $owner
            - Tổng số phòng: $totalRooms (Đang thuê: $occupiedRooms, Trống: ${totalRooms - occupiedRooms})
            - Tỷ lệ phòng trống: ${String.format("%.1f", vacancyRate)}%
            - Tổng doanh thu thực tế: $fRev VNĐ
            - Chi phí bảo trì & vận hành: $fMaint VNĐ
            - Thiệt hại thiết bị ghi nhận: $fDmg VNĐ
            - Số hóa đơn chưa thanh toán (Nợ): $unpaidBillsCount hóa đơn
        """.trimIndent()
        findViewById<TextView>(R.id.txtStatsSummary).text = statsText

        // 2. Predicted Issues (Dynamic AI Forecasting based on live stats)
        val issuesText = buildString {
            if (unpaidBillsCount > 0) {
                append("1. ⚠️ Cảnh báo công nợ quá hạn: Phát hiện $unpaidBillsCount hóa đơn chưa thanh toán trong hệ thống của bạn. Cần đôn đốc thu hồi công nợ để tránh thâm hụt dòng tiền.\n\n")
            } else {
                append("1. ✅ Dòng tiền rất ổn định: Không có hóa đơn nào quá hạn thanh toán.\n\n")
            }

            if (vacancyRate > 20.0) {
                append("2. ⚠️ Cảnh báo tỷ lệ phòng trống cao (${String.format("%.1f", vacancyRate)}%): Cần xem xét điều chỉnh giá thuê hoặc đẩy mạnh truyền thông tìm khách.\n\n")
            } else {
                append("2. ✅ Công suất phòng rất tốt: Tỷ lệ lấp đầy cao.\n\n")
            }

            if (totalMaintenance > 500000.0 || totalDamage > 500000.0) {
                append("3. ⚠️ Cảnh báo chi phí phát sinh: Chi phí tu sửa và thiệt hại thiết bị đang ở mức đáng chú ý. Cần kiểm tra định kỳ thiết bị phòng trọ.")
            } else {
                append("3. ✅ Chi phí vận hành và thiệt hại đang nằm trong tầm kiểm soát an toàn.")
            }
        }
        findViewById<TextView>(R.id.txtPredictedIssues).text = issuesText

        // 3. Preventive Contingency Plan (Dynamic recommendations)
        val planText = buildString {
            append("🛡️ Kế hoạch phòng ngừa & Hành động đề xuất từ AI cho tài khoản [$owner]:\n\n")
            if (unpaidBillsCount > 0) {
                append("- Gửi thông báo nhắc nhở tự động đến các phòng còn nợ tiền phòng/điện nước.\n")
            }
            if (vacancyRate > 0) {
                append("- Đăng tin cho thuê linh hoạt đối với ${totalRooms - occupiedRooms} phòng đang trống.\n")
            }
            append("- Trích lập Quỹ dự phòng tương lai đều đặn hàng tháng để chủ động chi trả khi thiết bị hỏng hóc hoặc cần sơn sửa.")
        }
        findViewById<TextView>(R.id.txtContingencyPlan).text = planText
    }
}
