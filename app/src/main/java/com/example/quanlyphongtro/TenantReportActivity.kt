package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class TenantReportActivity : Activity() {

    private val PICK_IMAGE_REQUEST = 101
    private var selectedImageUri: Uri? = null
    private lateinit var ivSelectedPhoto: ImageView
    private lateinit var spinnerLandlord: Spinner
    private lateinit var spinnerRoomNumber: Spinner
    private lateinit var spinnerReportType: Spinner
    private lateinit var dbHelper: RoomDbHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_report)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        dbHelper = RoomDbHelper(this)
        spinnerLandlord = findViewById(R.id.spinnerLandlord)
        spinnerRoomNumber = findViewById(R.id.spinnerRoomNumber)
        spinnerReportType = findViewById(R.id.spinnerReportType)
        val etTenantName = findViewById<EditText>(R.id.etTenantName)
        val etDescription = findViewById<EditText>(R.id.etDescription)
        ivSelectedPhoto = findViewById<ImageView>(R.id.ivSelectedPhoto)
        val btnSelectPhoto = findViewById<Button>(R.id.btnSelectPhoto)
        val btnSubmitReport = findViewById<Button>(R.id.btnSubmitReport)
        val btnSendGmail = findViewById<Button>(R.id.btnSendGmail)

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
                updateRoomsForSelectedLandlord()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Populate Report Types
        val reportTypes = arrayOf(
            "Hỏng thiết bị điện nước (Bình nóng lạnh, điều hòa, vòi nước)",
            "Báo cáo số điện / chỉ số công tơ",
            "Báo cáo nước / rò rỉ nước",
            "Sự cố khóa cửa / cửa sổ",
            "Vấn đề vệ sinh / môi trường chung",
            "Yêu cầu hỗ trợ khác"
        )
        val reportAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, reportTypes)
        reportAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerReportType.adapter = reportAdapter

        // Pre-fill tenant name if passed
        intent.getStringExtra("tenant_name")?.let {
            etTenantName.setText(it)
        }

        btnSelectPhoto.setOnClickListener {
            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
                addCategory(Intent.CATEGORY_OPENABLE)
                type = "image/*"
            }
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }

        btnSubmitReport.setOnClickListener {
            val owner = spinnerLandlord.selectedItem?.toString()?.trim() ?: "admin"
            val roomNum = spinnerRoomNumber.selectedItem?.toString() ?: "P.101"
            val tenantName = etTenantName.text.toString().trim()
            val reportType = spinnerReportType.selectedItem?.toString() ?: "Hỏng thiết bị"
            val description = etDescription.text.toString().trim()

            if (tenantName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập họ tên người gửi.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (selectedImageUri == null) {
                Toast.makeText(this, "⚠️ Bắt buộc phải đính kèm hình ảnh thực tế!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

            val saved = dbHelper.addTenantReport(
                owner = owner,
                roomNumber = roomNum,
                tenantName = tenantName,
                reportType = reportType,
                description = description,
                imageUri = selectedImageUri.toString(),
                date = currentDate
            )

            if (saved) {
                Toast.makeText(this, "Gửi báo cáo thành công tới chủ trọ [$owner]!", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Không thể gửi báo cáo. Vui lòng thử lại.", Toast.LENGTH_SHORT).show()
            }
        }

        btnSendGmail.setOnClickListener {
            val roomNum = spinnerRoomNumber.selectedItem?.toString() ?: "P.101"
            val tenantName = etTenantName.text.toString().trim()
            val reportType = spinnerReportType.selectedItem?.toString() ?: "Hỏng thiết bị"
            val description = etDescription.text.toString().trim()

            if (tenantName.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập họ tên trước khi gửi Gmail.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val emailIntent = Intent(Intent.ACTION_SEND).apply {
                type = "message/rfc822"
                putExtra(Intent.EXTRA_EMAIL, arrayOf("chutro.smartrental@gmail.com"))
                putExtra(Intent.EXTRA_SUBJECT, "[$reportType] Báo cáo từ phòng $roomNum - $tenantName")
                putExtra(Intent.EXTRA_TEXT, "Phòng: $roomNum\nNgười gửi: $tenantName\nLoại báo cáo: $reportType\n\nNội dung:\n$description")
                selectedImageUri?.let { uri ->
                    putExtra(Intent.EXTRA_STREAM, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }

            try {
                startActivity(Intent.createChooser(emailIntent, "Gửi email qua Gmail..."))
            } catch (_: Exception) {
                Toast.makeText(this, "Không tìm thấy ứng dụng email trên thiết bị.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateRoomsForSelectedLandlord() {
        val owner = spinnerLandlord.selectedItem?.toString()?.trim() ?: "admin"
        val roomList = mutableListOf<String>()
        dbHelper.getRooms(owner).use { roomCursor ->
            while (roomCursor.moveToNext()) {
                val num = roomCursor.getString(roomCursor.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_NUMBER))
                roomList.add(num)
            }
        }

        if (roomList.isEmpty()) {
            roomList.addAll(listOf("P.101", "P.102", "P.103", "P.104", "P.105", "P.106", "P.107", "P.108", "P.109", "P.110"))
        }

        val roomAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, roomList)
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
                Toast.makeText(this, "Đã đính kèm ảnh thực tế thành công!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
