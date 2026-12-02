package com.example.quanlyphongtro

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class TenantAdapter(private val context: Activity, private val tenants: List<TenantInfo>) : BaseAdapter() {
    data class TenantInfo(val id: Long, val roomId: Long, val name: String, val phone: String, val idCard: String, val gender: String, val startDate: String)

    override fun getCount(): Int = tenants.size
    override fun getItem(position: Int): Any = tenants[position]
    override fun getItemId(position: Int): Long = tenants[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(R.layout.item_tenant_row, parent, false)
        val tenant = tenants[position]

        val txtTenantName = view.findViewById<TextView>(R.id.txtTenantName)
        val txtTenantGender = view.findViewById<TextView>(R.id.txtTenantGender)
        val txtTenantPhone = view.findViewById<TextView>(R.id.txtTenantPhone)
        val txtTenantIdCard = view.findViewById<TextView>(R.id.txtTenantIdCard)
        val txtTenantDate = view.findViewById<TextView>(R.id.txtTenantDate)

        txtTenantName.text = "👤 ${tenant.name}"
        txtTenantGender.text = tenant.gender.uppercase()
        txtTenantPhone.text = tenant.phone
        txtTenantIdCard.text = tenant.idCard
        txtTenantDate.text = "📅 Ngày vào ở: ${tenant.startDate}"

        return view
    }
}
