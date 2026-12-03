package com.example.zoomagazin

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView

class AnalyticsActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_analytics)

        findViewById<TextView>(R.id.tvTitle).text = "Аналитика"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
    }
}