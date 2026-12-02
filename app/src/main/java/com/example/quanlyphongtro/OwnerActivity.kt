
package com.example.quanlyphongtro

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class OwnerActivity : Activity() {

    private lateinit var owner: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_owner)

        val username = intent.getStringExtra("username")

        if (username.isNullOrBlank()) {
            Toast.makeText(
                this,
                "Không tìm thấy thông tin đăng nhập",
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }

        owner = username

        // Ask for notification permission (Android 13+) and schedule the daily reminder.
        if (android.os.Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) !=
            android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 3001)
        }
        Reminders.scheduleDaily(this)

        findViewById<TextView>(R.id.txtOwnerWelcome).text =
            "Xin chào, $owner!"

        // Dashboard cards
        val btnRooms = findViewById<LinearLayout>(R.id.btnRooms)
        val btnTenants = findViewById<LinearLayout>(R.id.btnTenants)
        val btnElectric = findViewById<LinearLayout>(R.id.btnElectric)
        val btnBills = findViewById<LinearLayout>(R.id.btnBills)
        val btnContracts = findViewById<LinearLayout>(R.id.btnContracts)
        val btnStatistics = findViewById<LinearLayout>(R.id.btnStatistics)
        val btnFutureReserves = findViewById<LinearLayout>(R.id.btnFutureReserves)
        val btnViewTenantReports = findViewById<LinearLayout>(R.id.btnViewTenantReports)
        val btnViewTenantElectrics = findViewById<LinearLayout>(R.id.btnViewTenantElectrics)
        val btnHouseRules = findViewById<LinearLayout>(R.id.btnHouseRules)
        val btnGeminiAdvisor = findViewById<LinearLayout>(R.id.btnGeminiAdvisor)
        val btnProfile = findViewById<LinearLayout>(R.id.btnProfile)

        // Logout remains a Button
        val btnLogout = findViewById<Button>(R.id.btnOwnerLogout)

        // Header
        val header = findViewById<View>(R.id.dashboardHeader)

        // Entrance animations
        animateEntrance(header, 0)
        animateEntrance(findViewById<View>(R.id.statsRow), 60)
        animateEntrance(btnRooms, 100)
        animateEntrance(btnTenants, 150)
        animateEntrance(btnElectric, 200)
        animateEntrance(btnBills, 250)
        animateEntrance(btnContracts, 300)
        animateEntrance(btnStatistics, 350)
        animateEntrance(btnFutureReserves, 375)
        animateEntrance(btnViewTenantReports, 400)
        animateEntrance(btnViewTenantElectrics, 425)
        animateEntrance(btnHouseRules, 450)
        animateEntrance(btnGeminiAdvisor, 475)
        animateEntrance(btnProfile, 500)
        animateEntrance(btnLogout, 540)

        // Navigation
        setupNavigation(btnRooms, RoomsActivity::class.java)
        setupNavigation(btnTenants, TenantsActivity::class.java)
        setupNavigation(btnElectric, ElectricActivity::class.java)
        setupNavigation(btnBills, BillsActivity::class.java)
        setupNavigation(btnContracts, ContractsActivity::class.java)
        setupNavigation(btnStatistics, StatisticsActivity::class.java)
        setupNavigation(btnFutureReserves, FutureReservesActivity::class.java)
        setupNavigation(btnViewTenantReports, TenantReportsListActivity::class.java)
        setupNavigation(btnViewTenantElectrics, TenantElectricReportsListActivity::class.java)
        setupNavigation(btnHouseRules, HouseRulesActivity::class.java)
        setupNavigation(btnGeminiAdvisor, GeminiAdvisorActivity::class.java)
        setupNavigation(btnProfile, ProfileActivity::class.java)

        // Logout
        btnLogout.setOnClickListener {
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

    override fun onResume() {
        super.onResume()
        if (!::owner.isInitialized) return
        try {
            val db = RoomDbHelper(this)
            var total = 0
            var occupied = 0
            db.getRooms(owner).use { c ->
                val statusIdx = c.getColumnIndexOrThrow(RoomDbHelper.COL_ROOM_STATUS)
                while (c.moveToNext()) {
                    total++
                    if (c.getString(statusIdx) == "Occupied") occupied++
                }
            }
            val unpaid = db.getBillsWithDetails(owner, false)
                .count { it.status.equals("Unpaid", ignoreCase = true) }
            findViewById<TextView>(R.id.txtStatRooms).text = total.toString()
            findViewById<TextView>(R.id.txtStatOccupied).text = occupied.toString()
            findViewById<TextView>(R.id.txtStatUnpaid).text = unpaid.toString()

            val summary = Reminders.build(this, owner)
            val card = findViewById<View>(R.id.cardReminders)
            if (summary.isEmpty) {
                card.visibility = View.GONE
            } else {
                findViewById<TextView>(R.id.txtReminders).text = summary.lines().joinToString("\n")
                card.visibility = View.VISIBLE
            }
        } catch (e: Exception) {
            // Leave default values if the database cannot be read
        }
    }

    private fun setupNavigation(
        view: View,
        target: Class<out Activity>
    ) {
        view.setOnClickListener {
            animateClick(view)

            val screenIntent = Intent(this, target)
            screenIntent.putExtra("owner", owner)

            startActivity(screenIntent)
        }
    }

    private fun animateEntrance(view: View, delay: Long) {
        view.alpha = 0f
        view.translationY = 45f

        view.animate()
            .alpha(1f)
            .translationY(0f)
            .setStartDelay(delay)
            .setDuration(500)
            .start()
    }

    private fun animateClick(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(100)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(150)
                    .start()
            }
            .start()
    }
}
