package com.example.quanlyphongtro

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class ForgotPasswordActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        val dbHelper = UserDatabaseHelper(this)

        val etUsername = findViewById<EditText>(R.id.etResetUsername)
        val etFullName = findViewById<EditText>(R.id.etResetFullName)
        val etPhone = findViewById<EditText>(R.id.etResetPhone)
        val etNewPassword = findViewById<EditText>(R.id.etNewPassword)
        val btnSubmit = findViewById<Button>(R.id.btnResetSubmit)
        val btnBack = findViewById<Button>(R.id.btnResetBack)

        btnSubmit.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val fullName = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val newPassword = etNewPassword.text.toString()

            if (username.isEmpty() || fullName.isEmpty() || phone.isEmpty() || newPassword.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ tất cả các trường xác thực thông tin.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val success = dbHelper.verifyAndResetPassword(username, fullName, phone, newPassword)
            if (success) {
                Toast.makeText(this, "Đặt lại mật khẩu thành công! Mời bạn đăng nhập lại.", Toast.LENGTH_LONG).show()
                finish()
            } else {
                Toast.makeText(this, "Xác thực thất bại! Tên đăng nhập, Họ tên hoặc Số điện thoại không khớp, hoặc mật khẩu mới chưa đủ mạnh (≥6 ký tự, gồm chữ hoa, thường & ký tự đặc biệt).", Toast.LENGTH_LONG).show()
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
