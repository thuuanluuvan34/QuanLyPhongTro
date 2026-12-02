package com.example.quanlyphongtro

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class ProfileActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }

        val session = SessionManager(this)
        val username = session.getUsername()
        val dbHelper = UserDatabaseHelper(this)

        val txtUsername = findViewById<TextView>(R.id.txtProfileUsername)
        val etFullName = findViewById<EditText>(R.id.etProfileFullName)
        val etPhone = findViewById<EditText>(R.id.etProfilePhone)
        val btnUpdate = findViewById<Button>(R.id.btnUpdateProfile)

        val etOldPass = findViewById<EditText>(R.id.etOldPassword)
        val etNewPass = findViewById<EditText>(R.id.etNewPassword)
        val btnChangePass = findViewById<Button>(R.id.btnChangePassword)

        txtUsername.text = username

        // Load existing profile info
        val cursor = dbHelper.getAllUsers()
        while (cursor.moveToNext()) {
            val uname = cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_USERNAME))
            if (uname == username) {
                etFullName.setText(cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_FULL_NAME)))
                etPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_PHONE)))
                break
            }
        }
        cursor.close()

        btnUpdate.setOnClickListener {
            val name = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()

            if (name.isEmpty() || phone.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ họ tên và số điện thoại.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            var userId = -1L
            dbHelper.getAllUsers().use { c ->
                while (c.moveToNext()) {
                    if (c.getString(c.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_USERNAME)) == username) {
                        userId = c.getLong(c.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_ID))
                        break
                    }
                }
            }

            if (userId != -1L) {
                val success = dbHelper.updateUserAdmin(userId, name, phone, "ACTIVE")
                Toast.makeText(this, if (success) "Cập nhật hồ sơ thành công!" else "Lỗi cập nhật hồ sơ", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Không tìm thấy tài khoản.", Toast.LENGTH_SHORT).show()
            }
        }

        btnChangePass.setOnClickListener {
            val oldPass = etOldPass.text.toString()
            val newPass = etNewPass.text.toString()

            if (oldPass.isEmpty() || newPass.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập mật khẩu hiện tại và mật khẩu mới.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val auth = dbHelper.authenticateUser(username, oldPass)
            if (auth is LoginResult.Success) {
                var userId = -1L
                dbHelper.getAllUsers().use { c ->
                    while (c.moveToNext()) {
                        if (c.getString(c.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_USERNAME)) == username) {
                            userId = c.getLong(c.getColumnIndexOrThrow(UserDatabaseHelper.COLUMN_ID))
                            break
                        }
                    }
                }

                val success = dbHelper.resetUserPasswordAdmin(userId, newPass)
                if (success) {
                    Toast.makeText(this, "Đổi mật khẩu thành công!", Toast.LENGTH_LONG).show()
                    etOldPass.setText("")
                    etNewPass.setText("")
                } else {
                    Toast.makeText(this, "Mật khẩu mới chưa đạt yêu cầu (≥6 ký tự, gồm chữ hoa, thường và ký tự đặc biệt).", Toast.LENGTH_LONG).show()
                }
            } else {
                Toast.makeText(this, "Mật khẩu hiện tại không chính xác.", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
