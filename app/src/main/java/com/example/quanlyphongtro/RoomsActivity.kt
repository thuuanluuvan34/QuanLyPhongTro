package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.widget.*

class RoomsActivity : Activity() {

    private lateinit var dbHelper: RoomDbHelper
    private lateinit var owner: String
    private lateinit var lvRooms: ListView
    private val allRooms = ArrayList<RoomAdapter.RoomInfo>()
    private var shownRooms = ArrayList<RoomAdapter.RoomInfo>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_rooms)

        findViewById<android.view.View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        owner = intent.getStringExtra("owner")?.takeIf { it.isNotBlank() } ?: SessionManager(this).getUsername()
        dbHelper = RoomDbHelper(this)
        lvRooms = findViewById(R.id.lvRooms)

        findViewById<Button>(R.id.btnAddRoom).setOnClickListener {
            val role = SessionManager(this).getRole()
            if (role != "ADMIN" && role != "OWNER") {
                Toast.makeText(this, "⚠️ Bạn cần có quyền Chủ trọ hoặc Admin để thêm phòng!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            showRoomDialog(0L)
        }

        findViewById<EditText>(R.id.etSearchRooms).addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) { applyRoomFilter() }
        })
        lvRooms.emptyView = findViewById(R.id.txtEmptyRooms)

        lvRooms.setOnItemClickListener { _, _, position, _ ->
            val role = SessionManager(this).getRole()
            if (role != "ADMIN" && role != "OWNER") {
                Toast.makeText(this, "⚠️ Bạn cần có quyền Chủ trọ hoặc Admin để quản lý phòng!", Toast.LENGTH_LONG).show()
                return@setOnItemClickListener
            }
            if (position !in shownRooms.indices) return@setOnItemClickListener

            val room = shownRooms[position]
            val options = arrayOf(
                "Sửa thông tin phòng",
                "Bổ sung thông tin Khách thuê",
                "Thêm chỉ số Điện",
                "Tạo Hóa đơn tháng",
                "Xóa phòng"
            )
            AlertDialog.Builder(this)
                .setTitle("Quản lý Phòng ${room.number}")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> showRoomDialog(room.id)
                        1 -> showAddTenantDialog(room.id)
                        2 -> showAddElectricDialog(room.id, room.number)
                        3 -> showAddBillDialog(room.id, room.number)
                        4 -> confirmDeleteRoom(room)
                    }
                }
                .show()
        }

        loadRooms()
    }

    private fun confirmDeleteRoom(room: RoomAdapter.RoomInfo) {
        AlertDialog.Builder(this)
            .setTitle("Xóa phòng ${room.number}?")
            .setMessage("Thao tác này không thể hoàn tác. Dữ liệu liên quan đến phòng có thể bị ảnh hưởng.")
            .setPositiveButton("Xóa") { _, _ ->
                dbHelper.deleteRoom(room.id)
                Toast.makeText(this, "Đã xóa phòng", Toast.LENGTH_SHORT).show()
                loadRooms()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun applyRoomFilter() {
        val query = findViewById<EditText>(R.id.etSearchRooms).text.toString().trim().lowercase()
        shownRooms = ArrayList(
            if (query.isEmpty()) allRooms
            else allRooms.filter {
                val statusLabel = if (it.status == "Occupied") "đang thuê" else "trống"
                it.number.lowercase().contains(query) ||
                    it.desc.lowercase().contains(query) ||
                    statusLabel.contains(query)
            }
        )
        lvRooms.adapter = RoomAdapter(this, shownRooms)
    }

    private fun loadRooms() {
        val cursor = dbHelper.getRooms(owner)
        allRooms.clear()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID))
            val number = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_NUMBER))
            val price = cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_PRICE))
            val area = cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_AREA))
            val status = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_STATUS))
            val desc = cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_DESC)) ?: ""

            allRooms.add(RoomAdapter.RoomInfo(id, number, price, area, status, desc))
        }
        cursor.close()

        applyRoomFilter()
    }

    private fun showRoomDialog(roomId: Long) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        val role = SessionManager(this).getRole()
        val isOwner = (role == "OWNER")

        val etNum = EditText(this).apply { hint = "Số phòng (VD: P.101)" }
        val etPrice = EditText(this).apply {
            hint = "Giá phòng (VNĐ)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            if (isOwner) {
                isEnabled = false
                alpha = 0.6f
            }
        }
        val etArea = EditText(this).apply {
            hint = "Diện tích (m²)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
            if (isOwner) {
                isEnabled = false
                alpha = 0.6f
            }
        }
        val statusLabels = arrayOf("Trống", "Đang thuê")
        val spStatus = Spinner(this).apply {
            adapter = ArrayAdapter(this@RoomsActivity, android.R.layout.simple_spinner_dropdown_item, statusLabels)
        }
        val etDesc = EditText(this).apply { hint = "Mô tả / Tiện ích phòng" }

        layout.addView(etNum)
        layout.addView(etPrice)
        layout.addView(etArea)
        layout.addView(spStatus)
        layout.addView(etDesc)

        if (roomId != 0L) {
            val cursor = dbHelper.getRooms(owner)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID))
                if (id == roomId) {
                    etNum.setText(cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_NUMBER)))
                    etPrice.setText(cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_PRICE)).toString())
                    etArea.setText(cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_AREA)).toString())
                    spStatus.setSelection(
                        if (cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_STATUS)) == "Occupied") 1 else 0
                    )
                    etDesc.setText(cursor.getString(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_DESC)))
                    break
                }
            }
            cursor.close()
        }

        AlertDialog.Builder(this)
            .setTitle(if (roomId == 0L) "Thêm phòng mới" else "Sửa thông tin phòng")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val num = etNum.text.toString().trim()
                if (num.isEmpty()) {
                    Toast.makeText(this, "Vui lòng nhập số phòng", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                
                val price = if (isOwner && roomId != 0L) {
                    var origPrice = 0.0
                    dbHelper.getRooms(owner).use { cursor ->
                        while (cursor.moveToNext()) {
                            if (cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID)) == roomId) {
                                origPrice = cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_PRICE))
                                break
                            }
                        }
                    }
                    origPrice
                } else {
                    etPrice.text.toString().toDoubleOrNull() ?: 0.0
                }

                val area = if (isOwner && roomId != 0L) {
                    var origArea = 0.0
                    dbHelper.getRooms(owner).use { cursor ->
                        while (cursor.moveToNext()) {
                            if (cursor.getLong(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ID)) == roomId) {
                                origArea = cursor.getDouble(cursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_AREA))
                                break
                            }
                        }
                    }
                    origArea
                } else {
                    etArea.text.toString().toDoubleOrNull() ?: 0.0
                }

                val status = if (spStatus.selectedItemPosition == 1) "Occupied" else "Available"
                val desc = etDesc.text.toString().trim()

                if (roomId == 0L) {
                    dbHelper.addRoom(owner, num, price, area, status, desc)
                    Toast.makeText(this, "Đã thêm phòng thành công", Toast.LENGTH_SHORT).show()
                } else {
                    dbHelper.updateRoom(roomId, num, price, area, status, desc)
                    Toast.makeText(this, "Đã cập nhật phòng", Toast.LENGTH_SHORT).show()
                }
                loadRooms()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddTenantDialog(roomId: Long) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }
        val etName = EditText(this).apply { hint = "Họ và tên khách thuê" }
        val etPhone = EditText(this).apply { hint = "Số điện thoại"; inputType = android.text.InputType.TYPE_CLASS_PHONE }
        val etIdCard = EditText(this).apply { hint = "CCCD / CMND" }
        val etGender = EditText(this).apply { hint = "Giới tính (Nam / Nữ)" }
        val etStartDate = EditText(this).apply { hint = "Ngày vào ở (YYYY-MM-DD)" }

        layout.addView(etName)
        layout.addView(etPhone)
        layout.addView(etIdCard)
        layout.addView(etGender)
        layout.addView(etStartDate)

        AlertDialog.Builder(this)
            .setTitle("Bổ sung thông tin Khách thuê")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val idCard = etIdCard.text.toString().trim()
                val gender = etGender.text.toString().trim().ifEmpty { "Nam" }
                val date = etStartDate.text.toString().trim().ifEmpty { "2024-01-01" }

                if (name.isNotEmpty()) {
                    val saved = dbHelper.addTenant(owner, roomId, name, phone, idCard, gender, date)
                    Toast.makeText(this, if (saved) "Đã thêm khách thuê" else "Lỗi lưu dữ liệu", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Vui lòng nhập tên khách thuê", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddElectricDialog(roomId: Long, roomNumber: String) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }
        val etMonth = EditText(this).apply { hint = "Tháng (VD: 2024-01)" }
        val etOld = EditText(this).apply { hint = "Chỉ số điện cũ"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }
        val etNew = EditText(this).apply { hint = "Chỉ số điện mới"; inputType = android.text.InputType.TYPE_CLASS_NUMBER }

        layout.addView(etMonth)
        layout.addView(etOld)
        layout.addView(etNew)

        AlertDialog.Builder(this)
            .setTitle("Bổ sung số điện phòng $roomNumber")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val month = etMonth.text.toString().trim()
                val oldIdx = etOld.text.toString().toIntOrNull() ?: 0
                val newIdx = etNew.text.toString().toIntOrNull() ?: 0
                val consumption = maxOf(0, newIdx - oldIdx)
                val price = dbHelper.calculateTieredElectricity(consumption).let { if (consumption > 0) it / consumption else 3500.0 }

                val saved = dbHelper.addElectricRecord(owner, roomId, month, oldIdx, newIdx, price)
                Toast.makeText(this, if (saved) "Đã lưu số điện" else "Không thể lưu", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showAddBillDialog(roomId: Long, roomNumber: String) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }
        val etMonth = EditText(this).apply { hint = "Tháng (VD: 2024-01)" }
        val etRent = EditText(this).apply { hint = "Tiền phòng"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etElectric = EditText(this).apply { hint = "Tiền điện"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etWater = EditText(this).apply { hint = "Tiền nước"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }
        val etOther = EditText(this).apply { hint = "Chi phí khác"; inputType = android.text.InputType.TYPE_CLASS_NUMBER or android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL }

        layout.addView(etMonth)
        layout.addView(etRent)
        layout.addView(etElectric)
        layout.addView(etWater)
        layout.addView(etOther)

        AlertDialog.Builder(this)
            .setTitle("Tạo hóa đơn phòng $roomNumber")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val month = etMonth.text.toString().trim()
                val rent = etRent.text.toString().toDoubleOrNull() ?: 0.0
                val electric = etElectric.text.toString().toDoubleOrNull() ?: 0.0
                val water = etWater.text.toString().toDoubleOrNull() ?: 0.0
                val other = etOther.text.toString().toDoubleOrNull() ?: 0.0

                val saved = dbHelper.addBill(owner, roomId, month, rent, electric, water, other, "Unpaid")
                Toast.makeText(this, if (saved) "Đã tạo hóa đơn" else "Không thể tạo hóa đơn", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
