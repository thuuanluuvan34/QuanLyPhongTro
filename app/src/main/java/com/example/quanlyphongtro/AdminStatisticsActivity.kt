
package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import java.util.concurrent.Executors

class AdminStatisticsActivity : Activity() {

    private val executor = Executors.newSingleThreadExecutor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_statistics)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }
    }

    override fun onResume() {
        super.onResume()

        if (checkAdminAccess()) {
            loadStatistics()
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

    private fun loadStatistics() {
        executor.execute {
            try {
                var totalUsers = 0
                var ownerCount = 0
                var tenantCount = 0
                val ownerUsernames = mutableListOf<String>()

                UserDatabaseHelper(this).use { db ->
                    totalUsers = db.getTotalUsers()
                    ownerUsernames.addAll(db.getAllOwnerUsernames())
                    ownerCount = ownerUsernames.size
                    db.getAllUsers().use { cursor ->
                        val roleIdx = cursor.getColumnIndex("role")
                        while (cursor.moveToNext()) {
                            if (roleIdx != -1 && cursor.getString(roleIdx) == "TENANT") {
                                tenantCount++
                            }
                        }
                    }
                }

                var totalRooms = 0
                var occupiedRooms = 0
                var totalRevenue = 0.0

                RoomDbHelper(this).use { roomDb ->
                    for (owner in ownerUsernames) {
                        roomDb.getRooms(owner).use { c ->
                            val statusIdx = c.getColumnIndex(RoomDbHelper.COL_ROOM_STATUS)
                            while (c.moveToNext()) {
                                totalRooms++
                                if (statusIdx != -1 && c.getString(statusIdx) == "Occupied") {
                                    occupiedRooms++
                                }
                            }
                        }
                        totalRevenue += roomDb.getTotalRevenue(owner)
                    }
                }

                val formattedRevenue = java.text.NumberFormat.getInstance(java.util.Locale.forLanguageTag("vi-VN")).format(totalRevenue)

                val statsText = """
                    👥 Tổng số người dùng hệ thống: $totalUsers
                    🏠 Số lượng chủ trọ (Owners): $ownerCount
                    👤 Số lượng khách thuê (Tenants): $tenantCount
                    
                    🏢 Tổng số phòng trọ: $totalRooms
                    🟢 Phòng đang cho thuê: $occupiedRooms
                    🔴 Phòng trống: ${totalRooms - occupiedRooms}
                    
                    💰 Tổng doanh thu toàn hệ thống: $formattedRevenue VNĐ
                """.trimIndent()

                runOnUiThread {
                    if (isFinishing || isDestroyed) {
                        return@runOnUiThread
                    }

                    if (SessionManager(this).hasAccess(this, "ADMIN")) {
                        findViewById<TextView>(
                            R.id.txtSystemStats
                        ).text = statsText
                    }
                }

            } catch (e: Exception) {
                runOnUiThread {
                    if (!isFinishing && !isDestroyed) {
                        Toast.makeText(
                            this,
                            "Không thể tải thống kê hệ thống.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        executor.shutdown()
        super.onDestroy()
    }
}
