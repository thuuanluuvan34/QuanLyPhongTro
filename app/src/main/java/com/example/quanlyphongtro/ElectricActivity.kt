package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.*

class ElectricActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvElectric: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_electric)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() } ?: SessionManager(this).getUsername()
        dbHelper = RoomDbHelper(this)
        lvElectric = findViewById(R.id.lvElectric)

        findViewById<Button>(R.id.btnAddElectric).setOnClickListener {
            showElectricDialog()
        }

        findViewById<Button>(R.id.btnLegalGuide).setOnClickListener {
            showLegalGuideDialog()
        }

        loadElectricRecords()
    }

    private fun showLegalGuideDialog() {
        val msg = """
            📌 QUY ĐỊNH PHÁP LÝ VỀ GIÁ ĐIỆN NHÀ TRỌ TẠI VIỆT NAM (Thông tư 09/2023/TT-BCT):
            
            1. Áp dụng giá bán lẻ điện sinh hoạt:
            - Trường hợp người thuê nhà có hợp đồng thuê nhà từ 12 tháng trở lên và có đăng ký tạm trú, chủ nhà trọ kê khai số lượng người để cơ quan điện lực cấp định mức điện sinh hoạt bậc thang tương ứng.
            
            2. Trường hợp ngắn hạn dưới 12 tháng:
            - Chủ nhà trọ được tính tiền điện theo giá bán lẻ điện sinh hoạt bậc 3 (hoặc theo thỏa thuận nhưng không được vượt quá mức trần quy định của Nhà nước nhằm tránh trục lợi).
            
            3. Xử lý vi phạm:
            - Hành vi thu tiền điện của người thuê nhà cao hơn giá quy định của Nhà nước có thể bị xử phạt hành chính theo quy định pháp luật.
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("⚖️ Quy định Pháp luật Giá Điện Nhà Trọ")
            .setMessage(msg)
            .setPositiveButton("Đã hiểu", null)
            .show()
    }

    private fun loadElectricRecords() {
        val cursor = dbHelper.getElectricRecords(owner)
        val records = ArrayList<ElectricAdapter.ElectricInfo>()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID))
            val month = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ELEC_MONTH))
            val oldIdx = cursor.getInt(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ELEC_OLD))
            val newIdx = cursor.getInt(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ELEC_NEW))
            val consumption = cursor.getInt(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ELEC_CONSUMPTION))
            val total = cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ELEC_TOTAL))

            records.add(ElectricAdapter.ElectricInfo(id, month, oldIdx, newIdx, consumption, total))
        }
        cursor.close()

        val adapter = ElectricAdapter(this, records)
        lvElectric.adapter = adapter

        lvElectric.setOnItemClickListener { _, _, position, _ ->
            val id = records[position].id
            AlertDialog.Builder(this)
                .setTitle("Xóa bản ghi số điện này?")
                .setPositiveButton("Xóa") { _, _ ->
                    dbHelper.deleteElectricRecord(id)
                    Toast.makeText(this, "Đã xóa bản ghi", Toast.LENGTH_SHORT).show()
                    loadElectricRecords()
                }
                .setNegativeButton("Hủy", null)
                .show()
        }
    }

    private fun showElectricDialog() {
        val roomIds = ArrayList<Long>()
        val roomLabels = ArrayList<String>()
        dbHelper.getRooms(owner).use { c ->
            while (c.moveToNext()) {
                roomIds.add(c.getLong(c.getColumnIndexOrThrow(RoomDbHelper.COL_ID)))
                roomLabels.add("Phòng " + c.getString(c.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_NUMBER)))
            }
        }
        if (roomIds.isEmpty()) {
            Toast.makeText(this, "Vui lòng tạo phòng trước", Toast.LENGTH_LONG).show()
            return
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }

        val spRoom = Spinner(this).apply {
            adapter = ArrayAdapter(this@ElectricActivity, android.R.layout.simple_spinner_dropdown_item, roomLabels)
        }
        val cal = java.util.Calendar.getInstance()
        val defaultMonth = String.format(
            java.util.Locale.US, "%04d-%02d",
            cal.get(java.util.Calendar.YEAR), cal.get(java.util.Calendar.MONTH) + 1
        )
        val etMonth = EditText(this).apply { hint = "Tháng (YYYY-MM)"; setText(defaultMonth) }
        val etOld = EditText(this).apply { hint = "Chỉ số cũ (tự điền theo lần ghi trước)"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val etNew = EditText(this).apply { hint = "Chỉ số mới"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val cbEvnTiered = CheckBox(this).apply { text = "Tính theo biểu giá bậc thang EVN (Nhà nước)"; isChecked = true }
        val etPrice = EditText(this).apply {
            hint = "Đơn giá tùy chỉnh (VNĐ/kWh)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            visibility = View.GONE
        }
        val tvPreview = TextView(this).apply {
            textSize = 14f
            setTextColor(android.graphics.Color.parseColor("#2563EB"))
            setPadding(0, 16, 0, 0)
        }

        fun money(v: Double) = String.format(java.util.Locale.US, "%,.0f", v).replace(',', '.')

        fun calc(): Pair<Int, Double>? {
            val oldIdx = etOld.text.toString().toIntOrNull() ?: return null
            val newIdx = etNew.text.toString().toIntOrNull() ?: return null
            if (newIdx < oldIdx) return null
            val consumption = newIdx - oldIdx
            val total = if (cbEvnTiered.isChecked) {
                dbHelper.calculateTieredElectricity(consumption)
            } else {
                consumption * (etPrice.text.toString().toDoubleOrNull() ?: 3000.0)
            }
            return Pair(consumption, total)
        }

        fun refreshPreview() {
            val oldIdx = etOld.text.toString().toIntOrNull()
            val newIdx = etNew.text.toString().toIntOrNull()
            tvPreview.text = when {
                oldIdx == null || newIdx == null -> "Nhập chỉ số mới để xem thành tiền"
                newIdx < oldIdx -> "⚠️ Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ"
                else -> {
                    val r = calc()
                    if (r == null) "" else "⚡ Tiêu thụ: ${r.first} kWh  •  Thành tiền: ${money(r.second)} VNĐ"
                }
            }
        }

        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { refreshPreview() }
        }
        etOld.addTextChangedListener(watcher)
        etNew.addTextChangedListener(watcher)
        etPrice.addTextChangedListener(watcher)

        cbEvnTiered.setOnCheckedChangeListener { _, checked ->
            etPrice.visibility = if (checked) View.GONE else View.VISIBLE
            refreshPreview()
        }

        spRoom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val last = dbHelper.getLastElectricIndex(owner, roomIds[position])
                etOld.setText(last?.toString() ?: "")
                etNew.setText("")
                refreshPreview()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        layout.addView(spRoom)
        layout.addView(etMonth)
        layout.addView(etOld)
        layout.addView(etNew)
        layout.addView(cbEvnTiered)
        layout.addView(etPrice)
        layout.addView(tvPreview)
        refreshPreview()

        AlertDialog.Builder(this)
            .setTitle("Ghi số điện")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val month = etMonth.text.toString().trim()
                if (!Regex("\\d{4}-(0[1-9]|1[0-2])").matches(month)) {
                    Toast.makeText(this, "Tháng không hợp lệ. Vui lòng nhập dạng YYYY-MM", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                val oldIdx = etOld.text.toString().toIntOrNull()
                val newIdx = etNew.text.toString().toIntOrNull()
                if (oldIdx == null || newIdx == null || newIdx < oldIdx) {
                    Toast.makeText(this, "Chỉ số mới phải lớn hơn hoặc bằng chỉ số cũ", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                val consumption = newIdx - oldIdx
                val price = if (cbEvnTiered.isChecked) {
                    if (consumption > 0) dbHelper.calculateTieredElectricity(consumption) / consumption else 3000.0
                } else {
                    etPrice.text.toString().toDoubleOrNull() ?: 3000.0
                }

                val roomId = roomIds[spRoom.selectedItemPosition]
                val saved = dbHelper.addElectricRecord(owner, roomId, month, oldIdx, newIdx, price)
                Toast.makeText(this, if (saved) "Đã lưu ghi số điện" else "Không thể lưu", Toast.LENGTH_SHORT).show()
                loadElectricRecords()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
