package com.example.zoomagazin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AnalyticsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply { text = "📈 Экран Аналитики"; textSize = 20f; setPadding(50, 50, 50, 50) }
        setContentView(tv)
    }
}