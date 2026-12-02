package com.example.quanlyphongtro

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import java.util.Calendar
import java.util.Locale

object Reminders {
    private const val CHANNEL_ID = "reminders"
    private const val NOTIFICATION_ID = 1001
    private const val ALARM_REQUEST = 2001

    data class Summary(
        val unpaidCount: Int,
        val unpaidTotal: Double,
        val contracts: List<RoomDbHelper.ExpiringContract>
    ) {
        val isEmpty: Boolean get() = unpaidCount == 0 && contracts.isEmpty()

        fun lines(): List<String> {
            val out = mutableListOf<String>()
            if (unpaidCount > 0) {
                val total = String.format(Locale.US, "%,.0f", unpaidTotal).replace(',', '.')
                out.add("💳 $unpaidCount hóa đơn chưa thu (tổng $total VNĐ)")
            }
            for (c in contracts.take(3)) {
                out.add(
                    if (c.daysLeft < 0) "⛔ HĐ ${c.number} (phòng ${c.roomNumber}) đã hết hạn ${-c.daysLeft} ngày"
                    else if (c.daysLeft == 0) "⏰ HĐ ${c.number} (phòng ${c.roomNumber}) hết hạn hôm nay"
                    else "⏰ HĐ ${c.number} (phòng ${c.roomNumber}) còn ${c.daysLeft} ngày"
                )
            }
            if (contracts.size > 3) out.add("… và ${contracts.size - 3} hợp đồng khác")
            return out
        }
    }

    fun build(context: Context, owner: String): Summary {
        val db = RoomDbHelper(context)
        val unpaid = db.getBillsWithDetails(owner, false)
            .filter { it.status.equals("Unpaid", ignoreCase = true) }
        return Summary(unpaid.size, unpaid.sumOf { it.totalAmount }, db.getExpiringContracts(owner, 30))
    }

    private fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= 33) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    fun notifyNow(context: Context, owner: String) {
        try {
            val summary = build(context, owner)
            if (summary.isEmpty || !canNotify(context)) return

            if (Build.VERSION.SDK_INT >= 26) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, "Nhắc việc nhà trọ", NotificationManager.IMPORTANCE_DEFAULT)
                )
            }

            val launch = context.packageManager.getLaunchIntentForPackage(context.packageName) ?: Intent()
            val pending = PendingIntent.getActivity(
                context, 0, launch, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val lines = summary.lines()
            val style = NotificationCompat.InboxStyle()
            lines.forEach { style.addLine(it) }

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("Nhắc việc quản lý nhà trọ")
                .setContentText(lines.first())
                .setStyle(style)
                .setContentIntent(pending)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: Exception) {
            // Never crash because of a reminder.
        }
    }

    /** Schedules a daily check around 08:00 (inexact, battery friendly). */
    fun scheduleDaily(context: Context) {
        try {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pending = PendingIntent.getBroadcast(
                context, ALARM_REQUEST, Intent(context, ReminderReceiver::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val first = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 8); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
                if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
            }
            am.setInexactRepeating(AlarmManager.RTC, first.timeInMillis, AlarmManager.INTERVAL_DAY, pending)
        } catch (e: Exception) {
            // Ignore scheduling failures.
        }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val session = SessionManager(context)
        val owner = session.getUsername()
        if (session.getRole() == "OWNER" && owner.isNotBlank()) {
            Reminders.notifyNow(context, owner)
        }
    }
}
