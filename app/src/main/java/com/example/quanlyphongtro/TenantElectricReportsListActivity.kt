package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*

class TenantElectricReportsListActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvReports: ListView
    private val allReports = mutableListOf<TenantElectricReportAdapter.ReportInfo>()
    private var shownReports = mutableListOf<TenantElectricReportAdapter.ReportInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_electric_reports_list)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() } ?: SessionManager(this).getUsername()
        dbHelper = RoomDbHelper(this)
        lvReports = findViewById(R.id.lvTenantElectricReports)

        findViewById<EditText>(R.id.etSearchReports).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { applyFilter() }
        })

        loadReports()
    }

    private fun applyFilter() {
        val query = findViewById<EditText>(R.id.etSearchReports).text.toString().trim().lowercase()
        shownReports = ArrayList(
            if (query.isEmpty()) allReports
            else allReports.filter {
                it.roomNumber.lowercase().contains(query) ||
                    it.tenantName.lowercase().contains(query) ||
                    it.month.lowercase().contains(query) ||
                    it.date.lowercase().contains(query)
            }
        )
        val adapter = TenantElectricReportAdapter(this, shownReports)
        lvReports.adapter = adapter
    }

    private fun loadReports() {
        val cursor = dbHelper.getTenantElectricReports(owner)
        allReports.clear()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val roomNum = cursor.getString(cursor.getColumnIndexOrThrow("room_number"))
            val tenantName = cursor.getString(cursor.getColumnIndexOrThrow("tenant_name"))
            val month = cursor.getString(cursor.getColumnIndexOrThrow("month"))
            val oldIdx = cursor.getInt(cursor.getColumnIndexOrThrow("old_index"))
            val newIdx = cursor.getInt(cursor.getColumnIndexOrThrow("new_index"))
            val consumption = cursor.getInt(cursor.getColumnIndexOrThrow("consumption"))
            val date = cursor.getString(cursor.getColumnIndexOrThrow("date"))
            val img = cursor.getString(cursor.getColumnIndexOrThrow("image_uri")) ?: ""

            allReports.add(
                TenantElectricReportAdapter.ReportInfo(
                    id, roomNum, tenantName, month, oldIdx, newIdx, consumption, date, img
                )
            )
        }
        cursor.close()

        applyFilter()

        lvReports.setOnItemClickListener { _, _, position, _ ->
            if (position !in shownReports.indices) return@setOnItemClickListener
            val report = shownReports[position]
            if (report.imageUri.isNotEmpty()) {
                val dialogView = ImageView(this).apply {
                    setImageURI(Uri.parse(report.imageUri))
                    setPadding(16, 16, 16, 16)
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        800
                    )
                }
                AlertDialog.Builder(this)
                    .setTitle("📸 Ảnh công tơ phòng ${report.roomNumber} (${report.month})")
                    .setView(dialogView)
                    .setPositiveButton("Đóng", null)
                    .show()
            } else {
                Toast.makeText(this, "Không có hình ảnh đính kèm", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
