package com.example.quanlyphongtro

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class ElectricAdapter(private val context: Activity, private val records: List<ElectricInfo>) : BaseAdapter() {
    data class ElectricInfo(val id: Long, val month: String, val oldIdx: Int, val newIdx: Int, val consumption: Int, val totalCost: Double)

    override fun getCount(): Int = records.size
    override fun getItem(position: Int): Any = records[position]
    override fun getItemId(position: Int): Long = records[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(R.layout.item_electric_row, parent, false)
        val record = records[position]

        val txtMonth = view.findViewById<TextView>(R.id.txtMonth)
        val txtConsumption = view.findViewById<TextView>(R.id.txtConsumption)
        val txtIndexes = view.findViewById<TextView>(R.id.txtIndexes)
        val txtTotalCost = view.findViewById<TextView>(R.id.txtTotalCost)

        txtMonth.text = "📅 Tháng: ${record.month}"
        txtConsumption.text = "${record.consumption} kWh"
        txtIndexes.text = "⚡ Chỉ số cũ: ${record.oldIdx}  →  Chỉ số mới: ${record.newIdx}"
        val fTotal = String.format("%,.0f", record.totalCost).replace(',', '.')
        txtTotalCost.text = "Tổng tiền điện: $fTotal VNĐ"

        return view
    }
}
