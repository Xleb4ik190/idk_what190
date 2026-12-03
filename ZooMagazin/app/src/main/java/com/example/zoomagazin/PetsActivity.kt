package com.example.zoomagazin

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class PetsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Создадим простой текстовый экран программно, чтобы не делать XML
        val tv = TextView(this).apply {
            text = "🐶 Экран Питомцев (в разработке)"
            textSize = 20f
            setPadding(50, 50, 50, 50)
        }
        setContentView(tv)
    }
}