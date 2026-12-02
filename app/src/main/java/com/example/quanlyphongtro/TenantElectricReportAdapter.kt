package com.example.quanlyphongtro

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class TenantElectricReportAdapter(
    private val context: Activity,
    private val reports: List<ReportInfo>
) : BaseAdapter() {

    data class ReportInfo(
        val id: Long,
        val roomNumber: String,
        val tenantName: String,
        val month: String,
        val oldIndex: Int,
        val newIndex: Int,
        val consumption: Int,
        val date: String,
        val imageUri: String
    )

    override fun getCount(): Int = reports.size
    override fun getItem(position: Int): Any = reports[position]
    override fun getItemId(position: Int): Long = reports[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(
            R.layout.item_tenant_electric_report_row,
            parent,
            false
        )
        val report = reports[position]

        val txtRoomTenant = view.findViewById<TextView>(R.id.txtRoomTenant)
        val txtMonth = view.findViewById<TextView>(R.id.txtMonth)
        val txtOldIndex = view.findViewById<TextView>(R.id.txtOldIndex)
        val txtNewIndex = view.findViewById<TextView>(R.id.txtNewIndex)
        val txtConsumption = view.findViewById<TextView>(R.id.txtConsumption)
        val txtDate = view.findViewById<TextView>(R.id.txtDate)

        txtRoomTenant.text = "🏠 Phòng ${report.roomNumber} - ${report.tenantName}"
        txtMonth.text = "Tháng ${report.month}"
        txtOldIndex.text = "${report.oldIndex} kWh"
        txtNewIndex.text = "${report.newIndex} kWh"
        txtConsumption.text = "${report.consumption} kWh"
        txtDate.text = "📅 Gửi lúc: ${report.date}"

        return view
    }
}
