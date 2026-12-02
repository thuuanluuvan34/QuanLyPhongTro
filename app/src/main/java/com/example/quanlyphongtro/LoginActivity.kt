package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast

class LoginActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val dbHelper = UserDatabaseHelper(this)
        val sessionManager = SessionManager(this)

        val etUsername = findViewById<EditText>(R.id.etUsername)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val cbShowPassword = findViewById<CheckBox>(R.id.cbShowPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val btnRegister = findViewById<Button>(R.id.btnRegister)
        val btnForgotPassword = findViewById<Button>(R.id.btnForgotPassword)

        cbShowPassword.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            } else {
                etPassword.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            }
            etPassword.setSelection(etPassword.text.length)
        }

        btnLogin.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Vui lòng nhập tên đăng nhập và mật khẩu.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val result = dbHelper.authenticateUser(username, password)

            when (result) {
                is LoginResult.Success -> {
                    val destination = when (result.role) {
                        "ADMIN" -> AdminActivity::class.java
                        "OWNER" -> OwnerActivity::class.java
                        "TENANT" -> TenantDashboardActivity::class.java
                        else -> {
                            Toast.makeText(
                                this,
                                "Loại tài khoản không được hỗ trợ.",
                                Toast.LENGTH_SHORT
                            ).show()
                            return@setOnClickListener
                        }
                    }

                    sessionManager.saveSession(
                        result.userId,
                        result.username,
                        result.role
                    )

                    Toast.makeText(
                        this,
                        "Đăng nhập thành công!",
                        Toast.LENGTH_SHORT
                    ).show()

                    val intent = Intent(this, destination)
                    intent.putExtra("username", result.username)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()
                }

                is LoginResult.Locked -> {
                    Toast.makeText(
                        this,
                        "Tài khoản đang bị khóa. Vui lòng thử lại sau ${result.seconds} giây.",
                        Toast.LENGTH_LONG
                    ).show()
                }

                LoginResult.Invalid -> {
                    Toast.makeText(
                        this,
                        "Sai tên đăng nhập hoặc mật khẩu.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

        btnRegister.setOnClickListener {
            startActivity(
                Intent(this, RegisterActivity::class.java)
            )
        }

        btnForgotPassword.setOnClickListener {
            startActivity(
                Intent(this, ForgotPasswordActivity::class.java)
            )
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }
}
