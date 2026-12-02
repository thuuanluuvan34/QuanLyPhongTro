package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class TenantDashboardActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tenant_dashboard)

        val username = intent.getStringExtra("username") ?: SessionManager(this).getUsername()
        findViewById<TextView>(R.id.txtTenantWelcome).text = "Xin chào, $username!"

        findViewById<LinearLayout>(R.id.btnSubmitReportCard).setOnClickListener {
            startActivity(Intent(this, TenantReportActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnSubmitElectricReportCard).setOnClickListener {
            startActivity(Intent(this, TenantElectricReportActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnHouseRulesCard).setOnClickListener {
            startActivity(Intent(this, HouseRulesActivity::class.java))
        }

        findViewById<LinearLayout>(R.id.btnGeminiAdvisorCard).setOnClickListener {
            startActivity(Intent(this, GeminiAdvisorActivity::class.java))
        }

        findViewById<Button>(R.id.btnTenantLogout).setOnClickListener {
            SessionManager(this).clearSession()
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}
