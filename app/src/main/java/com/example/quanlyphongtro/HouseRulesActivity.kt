package com.example.quanlyphongtro

import android.app.Activity
import android.os.Bundle
import android.view.View

class HouseRulesActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_house_rules)

        findViewById<View>(R.id.btnBack)?.setOnClickListener {
            finish()
        }
    }
}
