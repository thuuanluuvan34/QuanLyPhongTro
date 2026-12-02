package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.*

class FutureReservesActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvFutureReserves: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_future_reserves)

        findViewById<android.view.View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner") ?: SessionManager(this).getUsername().ifBlank { "admin" }
        dbHelper = RoomDbHelper(this)
        lvFutureReserves = findViewById(R.id.lvFutureReserves)

        findViewById<Button>(R.id.btnAddReserve).setOnClickListener {
            showAddReserveDialog()
        }

        loadReserves()
    }

    private fun loadReserves() {
        val cursor = dbHelper.getFutureReserves(owner)
        val list = ArrayList<String>()
        val ids = ArrayList<Long>()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID))
            val category = cursor.getString(cursor.getColumnIndexOrThrow("category_name"))
            val cost = cursor.getDouble(cursor.getColumnIndexOrThrow("estimated_cost"))
            val targetDate = cursor.getString(cursor.getColumnIndexOrThrow("target_date"))
            val monthly = cursor.getDouble(cursor.getColumnIndexOrThrow("monthly_allocation"))
            val notes = cursor.getString(cursor.getColumnIndexOrThrow("notes"))

            val formattedCost = String.format("%,.0f", cost).replace(',', '.')
            val formattedMonthly = String.format("%,.0f", monthly).replace(',', '.')

            list.add("🛠️ $category\n💵 Dự toán: $formattedCost VNĐ | Trích lập: $formattedMonthly VNĐ/tháng\n📅 Hạn: $targetDate | Ghi chú: $notes")
            ids.add(id)
        }
        cursor.close()

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, list)
        lvFutureReserves.adapter = adapter

        lvFutureReserves.setOnItemClickListener { _, _, position, _ ->
            val reserveId = ids[position]
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn Quỹ Dự Phòng")
                .setItems(arrayOf("Xóa khoản dự phòng")) { _, which ->
                    if (which == 0) {
                        dbHelper.deleteFutureReserve(reserveId)
                        Toast.makeText(this, "Đã xóa khoản dự phòng", Toast.LENGTH_SHORT).show()
                        loadReserves()
                    }
                }
                .show()
        }
    }

    private fun showAddReserveDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        val etCategory = EditText(this).apply { hint = "Tên hạng mục (VD: Sơn sửa phòng, Thay máy bơm)" }
        val etCost = EditText(this).apply { hint = "Chi phí dự toán (VNĐ)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etMonthly = EditText(this).apply { hint = "Trích lập dự phòng hàng tháng (VNĐ)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etTarget = EditText(this).apply { hint = "Thời hạn (VD: 2024-12-31)" }
        val etNotes = EditText(this).apply { hint = "Ghi chú" }

        layout.addView(etCategory)
        layout.addView(etCost)
        layout.addView(etMonthly)
        layout.addView(etTarget)
        layout.addView(etNotes)

        AlertDialog.Builder(this)
            .setTitle("Thêm Khoản Dự Phòng Tương Lai")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val category = etCategory.text.toString().trim()
                val cost = etCost.text.toString().toDoubleOrNull() ?: 0.0
                val monthly = etMonthly.text.toString().toDoubleOrNull() ?: 0.0
                val target = etTarget.text.toString().trim()
                val notes = etNotes.text.toString().trim()

                if (category.isNotEmpty()) {
                    val saved = dbHelper.addFutureReserve(owner, category, cost, target, monthly, notes)
                    Toast.makeText(this, if (saved) "Đã thêm quỹ dự phòng" else "Lỗi lưu dữ liệu", Toast.LENGTH_SHORT).show()
                    loadReserves()
                } else {
                    Toast.makeText(this, "Vui lòng nhập tên hạng mục", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
