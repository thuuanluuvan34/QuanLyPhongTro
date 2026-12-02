package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.*

class TenantsActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvTenants: ListView
    private val allTenants = ArrayList<TenantAdapter.TenantInfo>()
    private var shownTenants = ArrayList<TenantAdapter.TenantInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenants)

        findViewById<android.view.View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() } ?: SessionManager(this).getUsername()
        dbHelper = RoomDbHelper(this)
        lvTenants = findViewById(R.id.lvTenants)

        findViewById<Button>(R.id.btnAddTenant).setOnClickListener {
            showTenantDialog(0L)
        }

        findViewById<EditText>(R.id.etSearchTenants).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { applyTenantFilter() }
        })

        loadTenants()
    }

    private fun applyTenantFilter() {
        val query = findViewById<EditText>(R.id.etSearchTenants).text.toString().trim().lowercase()
        shownTenants = ArrayList(
            if (query.isEmpty()) allTenants
            else allTenants.filter {
                it.name.lowercase().contains(query) ||
                    it.phone.lowercase().contains(query) ||
                    it.idCard.lowercase().contains(query) ||
                    it.gender.lowercase().contains(query)
            }
        )
        lvTenants.adapter = TenantAdapter(this, shownTenants)
    }

    private fun loadTenants() {
        val cursor = dbHelper.getTenants(owner)
        allTenants.clear()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID))
            val roomId = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_ROOM_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_NAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_PHONE))
            val idCard = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_IDCARD))
            val gender = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_GENDER)) ?: ""
            val startDate = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_START_DATE)) ?: ""

            allTenants.add(TenantAdapter.TenantInfo(id, roomId, name, phone, idCard, gender, startDate))
        }
        cursor.close()

        applyTenantFilter()

        lvTenants.setOnItemClickListener { _, _, position, _ ->
            if (position !in shownTenants.indices) return@setOnItemClickListener
            val tenantId = shownTenants[position].id
            AlertDialog.Builder(this)
                .setTitle("Tùy chọn khách thuê")
                .setItems(arrayOf("Xóa khách thuê")) { _, _ ->
                    AlertDialog.Builder(this)
                        .setTitle("Xóa khách thuê này?")
                        .setMessage("Thao tác này không thể hoàn tác.")
                        .setPositiveButton("Xóa") { _, _ ->
                            dbHelper.deleteTenant(tenantId)
                            Toast.makeText(this, "Đã xóa khách thuê", Toast.LENGTH_SHORT).show()
                            loadTenants()
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                }
                .show()
        }
    }

    private fun showTenantDialog(tenantId: Long) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        val etName = EditText(this).apply { hint = "Họ và tên" }
        val etPhone = EditText(this).apply { hint = "Số điện thoại"; inputType = android.text.InputType.TYPE_CLASS_PHONE }
        val etIdCard = EditText(this).apply { hint = "ID Card / CCCD" }
        val etGender = EditText(this).apply { hint = "Gender (Nam / Nữ)" }
        val etStartDate = EditText(this).apply { hint = "Ngày bắt đầu (YYYY-MM-DD)" }

        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etIdCard)
        layout.addView(etGender)
        layout.addView(etStartDate)

        AlertDialog.Builder(this)
            .setTitle("Thêm khách thuê mới")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val idCard = etIdCard.text.toString().trim()
                val gender = etGender.text.toString().trim().ifEmpty { "Nam" }
                val startDate = etStartDate.text.toString().trim().ifEmpty { "2024-01-01" }

                RoomSelection.choose(this, dbHelper, owner) { roomId ->
                    val saved = dbHelper.addTenant(owner, roomId, name, phone, idCard, gender, startDate)
                    Toast.makeText(this, if (saved) "Đã thêm khách thuê" else "Không thể lưu", Toast.LENGTH_SHORT).show()
                    loadTenants()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
