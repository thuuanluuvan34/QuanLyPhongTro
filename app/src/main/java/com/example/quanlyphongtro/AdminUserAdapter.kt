package com.example.quanlyphongtro

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class AdminUserAdapter(private val context: Activity, private val users: List<UserInfo>) : BaseAdapter() {
    data class UserInfo(val id: Long, val username: String, val role: String, val fullName: String, val phone: String, val status: String)

    override fun getCount(): Int = users.size
    override fun getItem(position: Int): Any = users[position]
    override fun getItemId(position: Int): Long = users[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(R.layout.item_admin_user_row, parent, false)
        val user = users[position]

        val txtUsernameRole = view.findViewById<TextView>(R.id.txtUsernameRole)
        val txtStatus = view.findViewById<TextView>(R.id.txtStatus)
        val txtFullNamePhone = view.findViewById<TextView>(R.id.txtFullNamePhone)

        txtUsernameRole.text = "${user.username} (${user.role})"
        txtFullNamePhone.text = "👤 ${user.fullName}  |  📞 ${user.phone.ifEmpty { "Chưa có SĐT" }}"

        if (user.status == "ACTIVE") {
            txtStatus.text = "HOẠT ĐỘNG"
            txtStatus.setTextColor(Color.parseColor("#15803D"))
            txtStatus.setBackgroundResource(R.drawable.bg_chip_green)
        } else {
            txtStatus.text = "ĐÃ KHÓA"
            txtStatus.setTextColor(Color.parseColor("#B91C1C"))
            txtStatus.setBackgroundResource(R.drawable.bg_chip_red)
        }

        return view
    }
}
