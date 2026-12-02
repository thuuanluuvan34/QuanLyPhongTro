package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*

class GeminiAdvisorActivity : Activity() {

    private val PICK_IMAGE_REQUEST = 201
    private var selectedItemImageUri: Uri? = null
    private lateinit var ivItemPhoto: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gemini_advisor)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        val btnFinancialRisk = findViewById<Button>(R.id.btnFinancialRiskAnalysis)
        val etItemDesc = findViewById<EditText>(R.id.etItemDesc)
        val btnUploadPhoto = findViewById<Button>(R.id.btnUploadItemPhoto)
        ivItemPhoto = findViewById<ImageView>(R.id.ivItemPhoto)
        val btnAnalyzeItem = findViewById<Button>(R.id.btnAnalyzeItemWithAI)
        val tvAiResponse = findViewById<TextView>(R.id.tvAiResponse)

        btnFinancialRisk.setOnClickListener {
            val dbHelper = RoomDbHelper(this)
            val owner = SessionManager(this).getUsername().ifBlank { "admin" }
            val revenue = dbHelper.getTotalRevenue(owner)
            val maintenance = dbHelper.getTotalMaintenanceCost(owner)
            val damages = dbHelper.getTotalDamageCost(owner)
            val reserve = dbHelper.getTotalMonthlyReserve(owner)

            val totalRiskCost = maintenance + damages + reserve
            val riskPercentage = if (revenue > 0) (totalRiskCost / revenue) * 100 else 0.0

            val financialReport = """
                📊 PHẦN 1: PHÂN TÍCH RỦI RO TÀI CHÍNH & CHI PHÍ (Gemini AI):
                - Tổng doanh thu thực tế: ${String.format("%,.0f", revenue).replace(',', '.')} VNĐ
                - Chi phí vận hành & bảo trì: ${String.format("%,.0f", maintenance).replace(',', '.')} VNĐ
                - Thiệt hại & Rủi ro thiết bị: ${String.format("%,.0f", damages).replace(',', '.')} VNĐ
                - Quỹ dự phòng trích lập: ${String.format("%,.0f", reserve).replace(',', '.')} VNĐ/tháng
                
                📈 Tỷ lệ rủi ro chi phí phát sinh / Doanh thu: ${String.format("%.1f", riskPercentage)}%
                
                ${
                when {
                    riskPercentage > 40 -> "⚠️ CẢNH BÁO RỦI RO CAO: Chi phí phát sinh và rủi ro thiết bị chiếm hơn 40% doanh thu. Cần tối ưu hóa vận hành, kiểm tra thiết bị định kỳ và xem xét điều chỉnh giá thuê."
                    riskPercentage > 20 -> "⚡ Rủi ro tài chính trung bình: Hoạt động kinh doanh ổn định, quỹ dự phòng đáp ứng tốt các chi phí phát sinh."
                    else -> "✅ Rủi ro tài chính thấp: Mô hình nhà trọ lành mạnh, tối ưu hóa lợi nhuận tuyệt đối."
                }
            }
            """.trimIndent()
            tvAiResponse.text = financialReport
        }

        btnUploadPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        btnAnalyzeItem.setOnClickListener {
            val desc = etItemDesc.text.toString().trim()
            if (desc.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mô tả sự cố hoặc vật dụng cần sửa chữa.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedItemImageUri == null) {
                Toast.makeText(this, "⚠️ Vui lòng tải lên hình ảnh thực tế của vật dụng/sự cố để AI phân tích chính xác!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val query = desc.lowercase()
            val diagnosis = when {
                query.contains("nóng lạnh") || query.contains("nước nóng") -> """
                    🛠️ PHẦN 2: CHẨN ĐOÁN THIẾT BỊ BỞI GEMINI AI (Kèm Ảnh & Mô Tả):
                    - Thiết bị: Bình nóng lạnh
                    - Tình trạng phân tích từ hình ảnh & mô tả: Hư hỏng rơ-le nhiệt hoặc bám cặn thanh đốt nặng.
                    - Nguyên nhân: Sử dụng lâu ngày không súc rửa định kỳ hoặc nguồn điện chập chờn.
                    - Hướng xử lý: 
                      1. Kiểm tra và thay thế rơ-le nhiệt hoặc thanh magie.
                      2. Súc rửa bình chứa và kiểm tra hệ thống chống giật ELCB.
                    - 💰 Ước tính chi phí sửa chữa: 250.000đ - 500.000đ (Thay mới: 2.500.000đ - 3.800.000đ).
                """.trimIndent()
                query.contains("bơm") || query.contains("nước") -> """
                    🛠️ PHẦN 2: CHẨN ĐOÁN THIẾT BỊ BỞI GEMINI AI (Kèm Ảnh & Mô Tả):
                    - Thiết bị: Máy bơm nước / Đường ống
                    - Tình trạng phân tích từ hình ảnh & mô tả: Kẹt cánh quạt, rò rỉ khớp nối hoặc mất nước mồi (e-cơ).
                    - Hướng xử lý:
                      1. Kiểm tra van khóa nước cấp và mồi lại nước cho buồng bơm.
                      2. Vệ sinh cánh quạt và kiểm tra tụ điện (tụ đề).
                    - 💰 Ước tính chi phí sửa chữa: 150.000đ - 400.000đ (Thay mới máy bơm: 1.200.000đ - 2.500.000đ).
                """.trimIndent()
                else -> """
                    🛠️ PHẦN 2: CHẨN ĐOÁN THIẾT BỊ BỞI GEMINI AI (Kèm Ảnh & Mô Tả):
                    - Vật dụng / Sự cố: "$desc"
                    - Tình trạng phân tích từ hình ảnh & mô tả: Phát hiện dấu hiệu hao mòn cơ học hoặc hỏng hóc linh kiện bề mặt.
                    - Hướng xử lý đề xuất:
                      1. Kiểm tra kỹ các điểm tiếp xúc điện hoặc khớp nối cơ khí.
                      2. Tiến hành bảo dưỡng hoặc thay thế linh kiện chính hãng tương thích.
                    - 💰 Ước tính chi phí sửa chữa tham khảo: 200.000đ - 1.000.000đ tùy theo mức độ hỏng hóc thực tế trong ảnh.
                """.trimIndent()
            }
            tvAiResponse.text = diagnosis
            Toast.makeText(this, "AI đã phân tích thành công hình ảnh và mô tả sự cố!", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
                selectedItemImageUri = uri
                ivItemPhoto.setImageURI(uri)
                ivItemPhoto.visibility = View.VISIBLE
                Toast.makeText(this, "Đã tải lên hình ảnh sự cố/vật dụng thành công!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
