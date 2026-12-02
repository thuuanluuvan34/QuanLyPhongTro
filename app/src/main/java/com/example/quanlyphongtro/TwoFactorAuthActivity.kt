package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast

class TwoFactorAuthActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_two_factor_auth)

        val username = intent.getStringExtra("username") ?: "admin"
        val etPin = findViewById<EditText>(R.id.etSecurityPin)
        val btnVerify = findViewById<Button>(R.id.btnVerifyPin)
        val btnBack = findViewById<Button>(R.id.btnTwoFactorBack)

        btnVerify.setOnClickListener {
            Toast.makeText(this, "Xác thực 2 lớp chưa khả dụng cho đến khi cấu hình bộ xác thực an toàn.", Toast.LENGTH_LONG).show()
        }

        btnBack.setOnClickListener {
            finish()
        }
    }
}
