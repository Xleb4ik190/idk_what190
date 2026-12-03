package com.example.zoomagazin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AppointmentsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this).apply { text = "📅 Экран Записей"; textSize = 20f; setPadding(50, 50, 50, 50) }
        setContentView(tv)
    }
}