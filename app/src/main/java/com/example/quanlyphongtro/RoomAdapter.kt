package com.example.quanlyphongtro

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class RoomAdapter(private val context: Activity, private val rooms: List<RoomInfo>) : BaseAdapter() {
    data class RoomInfo(val id: Long, val number: String, val price: Double, val area: Double, val status: String, val desc: String)

    override fun getCount(): Int = rooms.size
    override fun getItem(position: Int): Any = rooms[position]
    override fun getItemId(position: Int): Long = rooms[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(R.layout.item_room_row, parent, false)
        val room = rooms[position]

        val txtRoomNumber = view.findViewById<TextView>(R.id.txtRoomNumber)
        val txtRoomStatus = view.findViewById<TextView>(R.id.txtRoomStatus)
        val txtRoomDetails = view.findViewById<TextView>(R.id.txtRoomDetails)
        val txtRoomDesc = view.findViewById<TextView>(R.id.txtRoomDesc)

        txtRoomNumber.text = "Phòng ${room.number}"
        val fPrice = String.format("%,.0f", room.price).replace(',', '.')
        txtRoomDetails.text = "💵 Giá: $fPrice VNĐ  |  📐 Diện tích: ${room.area}m²"
        txtRoomDesc.text = if (room.desc.isNotEmpty()) "📝 ${room.desc}" else "📝 Không có mô tả"

        if (room.status == "Occupied") {
            txtRoomStatus.text = "ĐANG THUÊ"
            txtRoomStatus.setTextColor(Color.parseColor("#15803D"))
            txtRoomStatus.setBackgroundResource(R.drawable.bg_chip_green)
        } else {
            txtRoomStatus.text = "TRỐNG"
            txtRoomStatus.setTextColor(Color.parseColor("#1D4ED8"))
            txtRoomStatus.setBackgroundResource(R.drawable.bg_chip_blue)
        }

        return view
    }
}
