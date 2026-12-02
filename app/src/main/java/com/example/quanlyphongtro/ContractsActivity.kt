package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.*

class ContractsActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvContracts: ListView
    private val allContracts = ArrayList<ContractAdapter.ContractInfo>()
    private var shownContracts = ArrayList<ContractAdapter.ContractInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_contracts)

        findViewById<android.view.View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() } ?: SessionManager(this).getUsername()
        dbHelper = RoomDbHelper(this)
        lvContracts = findViewById(R.id.lvContracts)

        findViewById<Button>(R.id.btnAddContract).setOnClickListener {
            showContractDialog()
        }

        findViewById<EditText>(R.id.etSearchContracts).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { applyContractFilter() }
        })

        loadContracts()
    }

    private fun applyContractFilter() {
        val query = findViewById<EditText>(R.id.etSearchContracts).text.toString().trim().lowercase()
        shownContracts = ArrayList(
            if (query.isEmpty()) allContracts
            else allContracts.filter {
                it.number.lowercase().contains(query) ||
                    it.terms.lowercase().contains(query) ||
                    it.start.lowercase().contains(query) ||
                    it.end.lowercase().contains(query)
            }
        )
        lvContracts.adapter = ContractAdapter(this, shownContracts)
    }

    private fun loadContracts() {
        val cursor = dbHelper.getContracts(owner)
        allContracts.clear()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID))
            val number = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_CONTRACT_NUMBER))
            val start = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_CONTRACT_START))
            val end = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_CONTRACT_END))
            val deposit = cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_CONTRACT_DEPOSIT))
            val terms = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_CONTRACT_TERMS)) ?: ""

            allContracts.add(ContractAdapter.ContractInfo(id, number, start, end, deposit, terms))
        }
        cursor.close()

        applyContractFilter()

        lvContracts.setOnItemClickListener { _, _, position, _ ->
            if (position !in shownContracts.indices) return@setOnItemClickListener
            val id = shownContracts[position].id
            AlertDialog.Builder(this)
                .setTitle("Xóa hợp đồng này?")
                .setPositiveButton("Xóa") { _, _ ->
                    dbHelper.deleteContract(id)
                    Toast.makeText(this, "Đã xóa hợp đồng", Toast.LENGTH_SHORT).show()
                    loadContracts()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun showContractDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        val etNumber = EditText(this).apply { hint = "Số hợp đồng (VD: HD-2024-01)" }
        val etStart = EditText(this).apply { hint = "Ngày bắt đầu (YYYY-MM-DD)" }
        val etEnd = EditText(this).apply { hint = "Ngày kết thúc (YYYY-MM-DD)" }
        val etDeposit = EditText(this).apply { hint = "Tiền đặt cọc"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etTerms = EditText(this).apply { hint = "Terms & Conditions" }

        layout.addView(etNumber)
        layout.addView(etStart)
        layout.addView(etEnd)
        layout.addView(etDeposit)
        layout.addView(etTerms)

        dbHelper.getTenants(owner).use { cursor ->
            if (cursor.count == 0) {
                Toast.makeText(this, "Vui lòng tạo khách thuê trước", Toast.LENGTH_LONG).show()
                return
            }
        }

        RoomSelection.choose(this, dbHelper, owner) { roomId ->
            val tenantIds = mutableListOf<Long>()
            val tenantNames = mutableListOf<String>()
            dbHelper.getTenants(owner).use { cursor ->
                while (cursor.moveToNext()) {
                    if (cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_ROOM_ID)) == roomId) {
                        tenantIds.add(cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID)))
                        tenantNames.add(cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_TENANT_NAME)))
                    }
                }
            }
            if (tenantIds.isEmpty()) {
                Toast.makeText(this, "Phòng này chưa có khách thuê", Toast.LENGTH_LONG).show()
                return@choose
            }

            AlertDialog.Builder(this)
                .setTitle("Chọn khách thuê cho hợp đồng")
                .setItems(tenantNames.toTypedArray()) { _, selected ->
                    val tenantId = tenantIds[selected]
                    AlertDialog.Builder(this)
                        .setTitle("Thông tin hợp đồng mới")
                        .setView(layout)
                        .setPositiveButton("Lưu") { _, _ ->
                            val number = etNumber.text.toString().trim()
                            val start = etStart.text.toString().trim()
                            val end = etEnd.text.toString().trim()
                            val deposit = etDeposit.text.toString().toDoubleOrNull() ?: 0.0
                            val terms = etTerms.text.toString().trim()

                            val saved = dbHelper.addContract(owner, roomId, tenantId, number, start, end, deposit, terms)
                            Toast.makeText(this, if (saved) "Đã lưu hợp đồng" else "Không thể lưu hợp đồng", Toast.LENGTH_SHORT).show()
                            loadContracts()
                        }
                        .setNegativeButton("Hủy", null)
                        .show()
                }
                .show()
        }
    }
}
