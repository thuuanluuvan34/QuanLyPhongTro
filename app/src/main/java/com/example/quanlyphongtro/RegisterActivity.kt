package com.example.quanlyphongtro

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast

class RegisterActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val dbHelper = UserDatabaseHelper(this)

        val etUsername =
            findViewById<EditText>(R.id.etRegUsername)

        val etPassword =
            findViewById<EditText>(R.id.etRegPassword)

        val etFullName =
            findViewById<EditText>(R.id.etRegFullName)

        val etPhone =
            findViewById<EditText>(R.id.etRegPhone)

        val rgRole =
            findViewById<RadioGroup>(R.id.rgRole)

        val etLandlordUsername =
            findViewById<EditText>(R.id.etLandlordUsername)

        val btnSubmit =
            findViewById<Button>(R.id.btnRegisterSubmit)

        val btnBack =
            findViewById<Button>(R.id.btnBackLogin)

        rgRole.setOnCheckedChangeListener { _, checkedId ->
            if (checkedId == R.id.rbOwner) {
                etLandlordUsername.visibility = View.GONE
            } else {
                etLandlordUsername.visibility = View.VISIBLE
            }
        }

        btnSubmit.setOnClickListener {

            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()
            val fullName = etFullName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            val role = if (rgRole.checkedRadioButtonId == R.id.rbOwner) "OWNER" else "TENANT"
            val landlord = etLandlordUsername.text.toString().trim()

            if (
                username.isEmpty() ||
                password.isEmpty() ||
                fullName.isEmpty() ||
                phone.isEmpty()
            ) {
                Toast.makeText(
                    this,
                    "Vui lòng điền đầy đủ thông tin.",
                    Toast.LENGTH_SHORT
                ).show()

                return@setOnClickListener
            }

            if (role == "TENANT") {
                if (landlord.isEmpty()) {
                    etLandlordUsername.error = "Vui lòng nhập tên nhà trọ / chủ trọ."
                    return@setOnClickListener
                }
                val owners = dbHelper.getAllOwnerUsernames()
                if (!owners.contains(landlord)) {
                    etLandlordUsername.error = "Tên nhà trọ / chủ trọ không tồn tại trên hệ thống!"
                    Toast.makeText(this, "Tên nhà trọ / chủ trọ không tồn tại trên hệ thống!", Toast.LENGTH_LONG).show()
                    return@setOnClickListener
                }
            }

            if (username.length < 3) {
                etUsername.error =
                    "Tên đăng nhập phải có ít nhất 3 ký tự."
                return@setOnClickListener
            }

            val strongPassword =
                password.length >= 6 &&
                        password.any { it.isUpperCase() } &&
                        password.any { it.isLowerCase() } &&
                        password.any { !it.isLetterOrDigit() }

            if (!strongPassword) {
                etPassword.error =
                    "Mật khẩu phải có ít nhất 6 ký tự, gồm chữ hoa, chữ thường và ký tự đặc biệt."
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false

            try {
                val success = dbHelper.registerUser(
                    username,
                    password,
                    fullName,
                    phone,
                    role
                )

                if (success) {
                    Toast.makeText(
                        this,
                        "Đăng ký thành công! Vui lòng đăng nhập.",
                        Toast.LENGTH_LONG
                    ).show()

                    finish()
                } else {
                    Toast.makeText(
                        this,
                        "Đăng ký thất bại. Tên đăng nhập có thể đã tồn tại.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {
                Toast.makeText(
                    this,
                    "Không thể đăng ký. Vui lòng thử lại.",
                    Toast.LENGTH_LONG
                ).show()

            } finally {
                btnSubmit.isEnabled = true
            }
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
