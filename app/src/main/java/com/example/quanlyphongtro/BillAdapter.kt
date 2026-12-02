package com.example.quanlyphongtro

import android.app.Activity
import android.graphics.Color
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class BillAdapter(private val context: Activity, private val bills: List<RoomDbHelper.BillInfo>) : BaseAdapter() {
    override fun getCount(): Int = bills.size
    override fun getItem(position: Int): Any = bills[position]
    override fun getItemId(position: Int): Long = bills[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(R.layout.item_bill_row, parent, false)
        val bill = bills[position]

        val txtRoomTenant = view.findViewById<TextView>(R.id.txtRoomTenant)
        val txtMonth = view.findViewById<TextView>(R.id.txtMonth)
        val txtBreakdown = view.findViewById<TextView>(R.id.txtBreakdown)
        val txtTotal = view.findViewById<TextView>(R.id.txtTotal)
        val txtStatus = view.findViewById<TextView>(R.id.txtStatus)

        txtRoomTenant.text = "Phòng ${bill.roomNumber} - ${bill.tenantName}"
        txtMonth.text = "📅 Tháng: ${bill.month}"

        val fRent = String.format("%,.0f", bill.rent).replace(',', '.')
        val fElec = String.format("%,.0f", bill.electric).replace(',', '.')
        val fWater = String.format("%,.0f", bill.water).replace(',', '.')
        val fOther = String.format("%,.0f", bill.other).replace(',', '.')
        txtBreakdown.text = "Tiền phòng: ${fRent}đ | Điện: ${fElec}đ | Nước: ${fWater}đ | Khác: ${fOther}đ"

        val fTotal = String.format("%,.0f", bill.totalAmount).replace(',', '.')
        txtTotal.text = "Tổng: $fTotal VNĐ"

        if (bill.status == "Unpaid") {
            txtStatus.text = "⚠️ CHƯA TRẢ (NỢ)"
            txtStatus.setTextColor(Color.parseColor("#B91C1C"))
            txtStatus.setBackgroundResource(R.drawable.bg_chip_red)
        } else {
            txtStatus.text = "✅ ĐÃ TRẢ"
            txtStatus.setTextColor(Color.parseColor("#15803D"))
            txtStatus.setBackgroundResource(R.drawable.bg_chip_green)
        }

        return view
    }
}
