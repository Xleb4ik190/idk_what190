package com.example.zoomagazin

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import com.google.android.material.button.MaterialButton

class MainActivity : BaseActivity() {

    private lateinit var repo: PetCareRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repo = PetCareRepository(this)

        findViewById<MaterialButton>(R.id.btnClients).setOnClickListener {
            startActivity(Intent(this, ClientsActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnPets).setOnClickListener {
            startActivity(Intent(this, PetsActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnAppointments).setOnClickListener {
            startActivity(Intent(this, AppointmentsActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnShop).setOnClickListener {
            startActivity(Intent(this, ShopActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnOrders).setOnClickListener {
            startActivity(Intent(this, OrdersActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnWarehouse).setOnClickListener {
            startActivity(Intent(this, WarehouseActivity::class.java))
        }
        findViewById<MaterialButton>(R.id.btnAnalytics).setOnClickListener {
            startActivity(Intent(this, AnalyticsActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        findViewById<TextView>(R.id.tvClientsCount).text = repo.getClientsCount().toString()
        findViewById<TextView>(R.id.tvPetsCount).text = repo.getPetsCount().toString()
    }
}