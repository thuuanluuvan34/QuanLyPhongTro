package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*

class TenantReportsListActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_reports_list)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        val dbHelper = RoomDbHelper(this)
        val lvReports = findViewById<ListView>(R.id.lvTenantReports)
        val cursor = dbHelper.getTenantReports()
        val list = ArrayList<String>()
        val imageUris = ArrayList<String>()

        while (cursor.moveToNext()) {
            val roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"))
            val tenantName = cursor.getString(cursor.getColumnIndexOrThrow("tenant_name"))
            val type = cursor.getString(cursor.getColumnIndexOrThrow("report_type"))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow("description"))
            val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))
            val img = cursor.getString(cursor.getColumnIndexOrThrow("image_uri")) ?: ""

            list.add("🏠 Phòng: $roomNum - Người gửi: $tenantName\nLoại: $type\nNội dung: $desc\nNgày: $date\n👉 Chạm để xem ảnh thực tế")
            imageUris.add(img)
        }
        cursor.close()

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, list)
        lvReports.adapter = adapter

        lvReports.setOnItemClickListener { _, _, position, _ ->
            val imgUriStr = imageUris[position]
            if (imgUriStr.isNotEmpty()) {
                val dialogView = ImageView(this).apply {
                    setImageURI(Uri.parse(imgUriStr))
                    setPadding(16, 16, 16, 16)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        800
                    )
                }
                AlertDialog.Builder(this)
                    .setTitle("📸 Hình ảnh thực tế từ khách thuê")
                    .setView(dialogView)
                    .setPositiveButton("Đóng", null)
                    .show()
            } else {
                Toast.makeText(this, "Không có hình ảnh đính kèm", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
