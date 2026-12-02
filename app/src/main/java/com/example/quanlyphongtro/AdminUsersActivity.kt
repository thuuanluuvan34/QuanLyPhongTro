package com.example.quanlyphongtro

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*

class AdminUsersActivity : Activity() {

    private lateinit var dbHelper: UserDatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_users)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        dbHelper = UserDatabaseHelper(this)

        if (checkAdminAccess()) {
            loadUsers()
        }
    }

    override fun onResume() {
        super.onResume()
        if (checkAdminAccess()) {
            loadUsers()
        }
    }

    private fun checkAdminAccess(): Boolean {
        val session = SessionManager(this)

        if (session.hasAccess(this, "ADMIN")) {
            return true
        }

        session.clearSession()

        Toast.makeText(
            this,
            "Từ chối truy cập. Chỉ dành cho quản trị viên.",
            Toast.LENGTH_SHORT
        ).show()

        val loginIntent = Intent(
            this,
            LoginActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        startActivity(loginIntent)
        finish()
        return false
    }

    private fun loadUsers() {
        val lv = findViewById<ListView>(R.id.lvAdminUsers)
        val cursor = dbHelper.getAllUsers()
        val users = ArrayList<AdminUserAdapter.UserInfo>()

        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_ID))
            val username = cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_USERNAME))
            val role = cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_ROLE))
            val fullName = cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_FULL_NAME))
            val phone = cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_PHONE))
            val status = cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_STATUS))

            users.add(AdminUserAdapter.UserInfo(id, username, role, fullName, phone, status))
        }
        cursor.close()

        val adapter = AdminUserAdapter(this, users)
        lv.adapter = adapter

        lv.setOnItemClickListener { _, _, position, _ ->
            val user = users[position]
            AlertDialog.Builder(this)
                .setTitle("Thông tin tài khoản: ${user.username}")
                .setMessage("Tài khoản: ${user.username}\nHọ tên: ${user.fullName}\nSĐT: ${user.phone}\nVai trò: ${user.role}\nTrạng thái: ${user.status}\n\n(Lưu ý bảo mật: Mật khẩu được mã hóa an toàn bằng thuật toán PBKDF2, Admin quản lý thông tin tài khoản và cấp lại mật khẩu mới khi cần thiết thông qua chức năng Đặt lại mật khẩu).")
                .setPositiveButton("Đóng", null)
                .setNeutralButton("Sửa thông tin") { _, _ -> showEditUserDialog(user.id) }
                .setNegativeButton("Cấp lại MK / Xóa") { _, _ ->
                    AlertDialog.Builder(this)
                        .setTitle("Tùy chọn nâng cao")
                        .setItems(arrayOf("Đặt lại mật khẩu", "Xóa tài khoản")) { _, subWhich ->
                            if (subWhich == 0) showResetPasswordDialog(user.id)
                            else {
                                dbHelper.deleteUserAdmin(user.id)
                                Toast.makeText(this, "Đã xóa tài khoản", Toast.LENGTH_SHORT).show()
                                loadUsers()
                            }
                        }
                        .show()
                }
                .show()
        }
    }

    private fun showEditUserDialog(userId: Long) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        val etFullName = EditText(this).apply { hint = "Họ và tên" }
        val etPhone = EditText(this).apply { hint = "Số điện thoại"; inputType = android.text.InputType.TYPE_CLASS_PHONE }
        val etStatus = EditText(this).apply { hint = "Trạng thái (ACTIVE / LOCKED)" }

        layout.addView(etFullName)
        layout.addView(etPhone)
        layout.addView(etStatus)

        AlertDialog.Builder(this)
            .setTitle("Sửa Thông Tin Tài Khoản")
            .setView(layout)
            .setPositiveButton("Lưu") { _, _ ->
                val name = etFullName.text.toString().trim()
                val phone = etPhone.text.toString().trim()
                val status = etStatus.text.toString().trim().uppercase()

                if (name.isNotEmpty()) {
                    val success = dbHelper.updateUserAdmin(userId, name, phone, if (status == "LOCKED") "LOCKED" else "ACTIVE")
                    Toast.makeText(this, if (success) "Cập nhật thành công" else "Cập nhật thất bại", Toast.LENGTH_SHORT).show()
                    loadUsers()
                } else {
                    Toast.makeText(this, "Họ tên không được để trống", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showResetPasswordDialog(userId: Long) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 24, 32, 24)
        }

        val etPass = EditText(this).apply {
            hint = "Mật khẩu mới (≥12 ký tự, Chữ hoa, Thường, Số, Ký tự đặc biệt)"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
        }

        layout.addView(etPass)

        AlertDialog.Builder(this)
            .setTitle("Đặt Lại Mật Khẩu (Admin)")
            .setView(layout)
            .setPositiveButton("Xác nhận") { _, _ ->
                val newPass = etPass.text.toString()
                val success = dbHelper.resetUserPasswordAdmin(userId, newPass)
                if (success) {
                    Toast.makeText(this, "Đặt lại mật khẩu thành công!", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Mật khẩu mới không đạt yêu cầu bảo mật (≥12 ký tự, có chữ hoa, thường, số và ký tự đặc biệt).", Toast.LENGTH_LONG).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    override fun onDestroy() {
        dbHelper.close()
        super.onDestroy()
    }
}
