
package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast

class AdminActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (!checkAdminAccess()) return

        setContentView(R.layout.activity_admin)

        val username = SessionManager(this).getUsername()
            .ifBlank { "Admin" }

        findViewById<TextView>(R.id.txtAdminWelcome).text =
            "Xin chào, $username (Quản trị viên)"

        findViewById<View>(R.id.btnManageUsers).setOnClickListener {
            if (checkAdminAccess()) {
                startActivity(
                    Intent(this, AdminUsersActivity::class.java)
                )
            }
        }

        findViewById<View>(R.id.btnAdminStats).setOnClickListener {
            if (checkAdminAccess()) {
                startActivity(
                    Intent(this, AdminStatisticsActivity::class.java)
                )
            }
        }

        findViewById<View>(R.id.btnAdminLogout).setOnClickListener {
            SessionManager(this).clearSession()
            goToLogin()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!isFinishing) {
            checkAdminAccess()
        }
    }

    private fun checkAdminAccess(): Boolean {
        val session = SessionManager(this)

        if (!session.hasAccess(this, "ADMIN")) {
            session.clearSession()

            Toast.makeText(
                this,
                "Từ chối truy cập. Chỉ dành cho quản trị viên.",
                Toast.LENGTH_SHORT
            ).show()

            goToLogin()
            return false
        }

        return true
    }

    private fun goToLogin() {
        val loginIntent = Intent(
            this,
            LoginActivity::class.java
        )

        loginIntent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(loginIntent)
        finish()
    }
}
