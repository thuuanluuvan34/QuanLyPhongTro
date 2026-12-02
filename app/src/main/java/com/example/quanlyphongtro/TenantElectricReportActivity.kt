package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class TenantElectricReportActivity : Activity() {

    private val PICK_IMAGE_REQUEST = 102
    private var selectedImageUri: Uri? = null
    private lateinit var ivSelectedPhoto: ImageView
    private lateinit var spinnerLandlord: Spinner
    private lateinit var spinnerRoomNumber: Spinner
    private lateinit var etMonth: EditText
    private lateinit var dbHelper: RoomDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_electric_report)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        dbHelper = RoomDbHelper(this)
        spinnerLandlord = findViewById(R.id.spinnerLandlord)
        spinnerRoomNumber = findViewById(R.id.spinnerRoomNumber)
        etMonth = findViewById(R.id.etMonth)
        val etTenantName = findViewById<EditText>(R.id.etTenantName)
        val etOldIndex = findViewById<EditText>(R.id.etOldIndex)
        val etNewIndex = findViewById<EditText>(R.id.etNewIndex)
        ivSelectedPhoto = findViewById<ImageView>(R.id.ivSelectedPhoto)
        val btnSelectPhoto = findViewById<Button>(R.id.btnSelectPhoto)
        val btnSubmitElectricReport = findViewById<Button>(R.id.btnSubmitElectricReport)

        // Pre-fill current month (YYYY-MM)
        val cal = Calendar.getInstance()
        etMonth.setText(String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1))

        // Populate landlords spinner
        val userDbHelper = UserDatabaseHelper(this)
        var owners = userDbHelper.getAllOwnerUsernames()
        if (owners.isEmpty()) {
            owners = listOf("admin")
        }
        val landlordAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, owners)
        landlordAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerLandlord.adapter = landlordAdapter

        spinnerLandlord.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateAvailableRooms()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        etMonth.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateAvailableRooms()
            }
        })

        btnSelectPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        btnSubmitElectricReport.setOnClickListener {
            val owner = spinnerLandlord.selectedItem?.toString()?.trim() ?: "admin"
            val roomNum = spinnerRoomNumber.selectedItem?.toString() ?: ""
            val tenantName = etTenantName.text.toString().trim()
            val month = etMonth.text.toString().trim()
            val oldIdx = etOldIndex.text.toString().toIntOrNull() ?: 0
            val newIdx = etNewIndex.text.toString().toIntOrNull() ?: 0

            if (roomNum.isEmpty() || roomNum.contains("đã gửi") || tenantName.isEmpty() || month.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn phòng chưa gửi, nhập tên và tháng hợp lệ.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!month.matches(Regex("[0-9]{4}-(0[1-9]|1[0-2])"))) {
                Toast.makeText(this, "Tháng không hợp lệ. Vui lòng nhập định dạng YYYY-MM.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // Check if already submitted for this room and month
            if (dbHelper.hasTenantElectricReport(owner, roomNum, month)) {
                Toast.makeText(this, "⚠️ Phòng $roomNum đã gửi số điện cho tháng $month rồi, không thể gửi trùng lặp!", Toast.LENGTH_LONG).show()
                updateAvailableRooms()
                return@setOnClickListener
            }

            if (newIdx < oldIdx) {
                Toast.makeText(this, "Chỉ số điện mới phải lớn hơn hoặc bằng chỉ số cũ.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedImageUri == null) {
                Toast.makeText(this, "⚠️ Bắt buộc phải đính kèm hình ảnh công tơ điện thực tế!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            val saved = dbHelper.addTenantElectricReport(
                owner = owner,
                roomNumber = roomNum,
                tenantName = tenantName,
                month = month,
                oldIdx = oldIdx,
                newIdx = newIdx,
                imageUri = selectedImageUri.toString(),
                date = currentDate
            )

            if (saved) {
                Toast.makeText(this, "Gửi số điện thành công tới chủ trọ [$owner]!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Không thể gửi số điện. Vui lòng thử lại.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateAvailableRooms() {
        if (!::spinnerLandlord.isInitialized || spinnerLandlord.selectedItem == null) return
        val owner = spinnerLandlord.selectedItem.toString().trim()
        val month = etMonth.text.toString().trim()
        val availableRooms = mutableListOf<String>()

        dbHelper.getRooms(owner).use { roomCursor ->
            while (roomCursor.moveToNext()) {
                val num = roomCursor.getString(roomCursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_NUMBER))
                // Only include rooms that do NOT have a report submitted for this month yet
                if (month.isBlank() || !dbHelper.hasTenantElectricReport(owner, num, month)) {
                    availableRooms.add(num)
                }
            }
        }

        if (availableRooms.isEmpty()) {
            availableRooms.add("Tất cả phòng đã gửi số điện tháng này")
        }

        val roomAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, availableRooms)
        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerRoomNumber.adapter = roomAdapter
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                try {
                    contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) {
                }
                selectedImageUri = uri
                ivSelectedPhoto.setImageURI(uri)
                ivSelectedPhoto.visibility = View.VISIBLE
                Toast.makeText(this, "Đã đính kèm ảnh công tơ điện thực tế!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
