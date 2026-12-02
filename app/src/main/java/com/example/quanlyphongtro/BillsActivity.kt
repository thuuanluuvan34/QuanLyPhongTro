package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import java.util.Calendar
import java.util.Locale

class BillsActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvBills: ListView
    private lateinit var txtDebtSummary: TextView
    private var currentFilterUnpaid = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bills)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() } ?: SessionManager(this).getUsername()
        dbHelper = RoomDbHelper(this)
        lvBills = findViewById(R.id.lvBills)
        txtDebtSummary = findViewById(R.id.txtDebtSummary)

        findViewById<Button>(R.id.btnAddBill).setOnClickListener {
            val role = SessionManager(this).getRole()
            if (role != "ADMIN" && role != "OWNER") {
                Toast.makeText(this, "⚠️ Bạn cần có quyền Chủ trọ hoặc Admin để tạo hóa đơn!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            showBillDialog()
        }

        findViewById<Button>(R.id.btnAllBills).setOnClickListener {
            currentFilterUnpaid = false
            loadBills(false)
        }

        findViewById<Button>(R.id.btnUnpaidBills).setOnClickListener {
            currentFilterUnpaid = true
            loadBills(true)
        }

        loadBills(false)
    }

    private fun money(v: Double) = String.format(Locale.US, "%,.0f", v).replace(',', '.')

    private fun today(): String {
        val c = Calendar.getInstance()
        return String.format(
            Locale.US, "%04d-%02d-%02d",
            c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun loadBills(onlyUnpaid: Boolean) {
        val allBills = dbHelper.getBillsWithDetails(owner, false)
        val unpaidBills = allBills.filter { it.status.equals("Unpaid", ignoreCase = true) }
        val totalDebt = unpaidBills.sumOf { it.totalAmount }
        txtDebtSummary.text = "Tổng tiền nợ chưa thanh toán: ${money(totalDebt)} VNĐ (${unpaidBills.size} hóa đơn)"

        val bills = if (onlyUnpaid) unpaidBills else allBills

        lvBills.adapter = BillAdapter(this, bills)

        lvBills.setOnItemClickListener { _, _, position, _ ->
            if (position !in bills.indices) return@setOnItemClickListener
            val bill = bills[position]
            val role = SessionManager(this).getRole()
            val canEdit = role == "ADMIN" || role == "OWNER"

            val options = mutableListOf<String>()
            if (canEdit && !bill.status.equals("Paid", ignoreCase = true)) options.add("Đánh dấu Đã trả")
            options.add("Xuất PDF & chia sẻ")
            if (canEdit) options.add("Xóa hóa đơn")

            AlertDialog.Builder(this)
                .setTitle("Hóa đơn phòng ${bill.roomNumber} • ${bill.month}")
                .setItems(options.toTypedArray()) { _, which ->
                    when (options[which]) {
                        "Đánh dấu Đã trả" -> {
                            val saved = dbHelper.addPayment(bill.id, today(), bill.totalAmount, "Tiền mặt", "Thanh toán toàn bộ")
                            Toast.makeText(this, if (saved) "Đã ghi nhận thanh toán!" else "Lỗi ghi nhận thanh toán", Toast.LENGTH_SHORT).show()
                            loadBills(currentFilterUnpaid)
                        }
                        "Xuất PDF & chia sẻ" -> exportPdf(bill)
                        "Xóa hóa đơn" -> {
                            AlertDialog.Builder(this)
                                .setTitle("Xóa hóa đơn này?")
                                .setMessage("Thao tác này không thể hoàn tác.")
                                .setPositiveButton("Xóa") { _, _ ->
                                    dbHelper.deleteBill(bill.id)
                                    Toast.makeText(this, "Đã xóa hóa đơn", Toast.LENGTH_SHORT).show()
                                    loadBills(currentFilterUnpaid)
                                }
                                .setNegativeButton("Hủy", null)
                                .show()
                        }
                    }
                }
                .show()
        }
    }

    private fun exportPdf(bill: RoomDbHelper.BillInfo) {
        try {
            val file = InvoicePdf.create(this, bill)
            InvoicePdf.share(this, file)
        } catch (e: Exception) {
            Toast.makeText(this, "Không thể tạo file PDF", Toast.LENGTH_LONG).show()
        }
    }

    private fun showBillDialog() {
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

        val numberType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
        val spRoom = Spinner(this).apply {
            adapter = ArrayAdapter(this@BillsActivity, android.R.layout.simple_spinner_dropdown_item, roomLabels)
        }
        val cal = Calendar.getInstance()
        val etMonth = EditText(this).apply {
            hint = "Tháng (YYYY-MM)"
            setText(String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1))
        }
        val etRent = EditText(this).apply { hint = "Tiền phòng (tự điền theo giá phòng)"; inputType = numberType }
        val etElectric = EditText(this).apply { hint = "Tiền điện (tự điền theo số điện tháng)"; inputType = numberType }
        val etWater = EditText(this).apply { hint = "Tiền nước"; inputType = numberType }
        val etOther = EditText(this).apply { hint = "Chi phí khác"; inputType = numberType }
        val tvPreview = TextView(this).apply {
            textSize = 15f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(Color.parseColor("#2563EB"))
            setPadding(0, 16, 0, 0)
        }

        fun value(e: EditText) = e.text.toString().toDoubleOrNull() ?: 0.0

        fun refreshTotal() {
            val total = value(etRent) + value(etElectric) + value(etWater) + value(etOther)
            tvPreview.text = "Tổng cộng: ${money(total)} VNĐ"
        }

        fun autoFill() {
            val roomId = roomIds[spRoom.selectedItemPosition]
            val month = etMonth.text.toString().trim()
            val price = dbHelper.getRoomPrice(roomId)
            etRent.setText(if (price > 0) price.toLong().toString() else "")
            val electric = if (month.length == 7) dbHelper.getElectricCost(owner, roomId, month) else null
            etElectric.setText(if (electric != null) electric.toLong().toString() else "")
            refreshTotal()
        }

        val watcher = object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { refreshTotal() }
        }
        etRent.addTextChangedListener(watcher)
        etElectric.addTextChangedListener(watcher)
        etWater.addTextChangedListener(watcher)
        etOther.addTextChangedListener(watcher)

        etMonth.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if ((s?.length ?: 0) == 7) autoFill()
            }
        })

        spRoom.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                autoFill()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        layout.addView(spRoom)
        layout.addView(etMonth)
        layout.addView(etRent)
        layout.addView(etElectric)
        layout.addView(etWater)
        layout.addView(etOther)
        layout.addView(tvPreview)
        refreshTotal()

        AlertDialog.Builder(this)
            .setTitle("Tạo hóa đơn mới")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val month = etMonth.text.toString().trim()
                if (!Regex("\\d{4}-(0[1-9]|1[0-2])").matches(month)) {
                    Toast.makeText(this, "Tháng không hợp lệ. Vui lòng nhập dạng YYYY-MM (VD: 2024-01)", Toast.LENGTH_LONG).show()
                    return@setPositiveButton
                }
                val roomId = roomIds[spRoom.selectedItemPosition]
                val saved = dbHelper.addBill(
                    owner, roomId, month,
                    value(etRent), value(etElectric), value(etWater), value(etOther), "Unpaid"
                )
                Toast.makeText(
                    this,
                    if (saved) "Đã lưu hóa đơn" else "Không thể lưu: hóa đơn tháng này của phòng đã tồn tại hoặc dữ liệu không hợp lệ",
                    Toast.LENGTH_LONG
                ).show()
                loadBills(currentFilterUnpaid)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
