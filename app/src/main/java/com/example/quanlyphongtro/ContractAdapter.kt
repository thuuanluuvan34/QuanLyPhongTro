package com.example.quanlyphongtro

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView

class ContractAdapter(private val context: Activity, private val contracts: List<ContractInfo>) : BaseAdapter() {
    data class ContractInfo(val id: Long, val number: String, val start: String, val end: String, val deposit: Double, val terms: String)

    override fun getCount(): Int = contracts.size
    override fun getItem(position: Int): Any = contracts[position]
    override fun getItemId(position: Int): Long = contracts[position].id

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: context.layoutInflater.inflate(R.layout.item_contract_row, parent, false)
        val contract = contracts[position]

        val txtContractNumber = view.findViewById<TextView>(R.id.txtContractNumber)
        val txtDeposit = view.findViewById<TextView>(R.id.txtDeposit)
        val txtDuration = view.findViewById<TextView>(R.id.txtDuration)
        val txtTerms = view.findViewById<TextView>(R.id.txtTerms)

        txtContractNumber.text = "HĐ: ${contract.number}"
        val fDeposit = String.format("%,.0f", contract.deposit).replace(',', '.')
        txtDeposit.text = "Cọc: $fDeposit VNĐ"
        txtDuration.text = "📅 Từ: ${contract.start}  →  Đến: ${contract.end}"
        txtTerms.text = "📝 ${contract.terms}"

        return view
    }
}
