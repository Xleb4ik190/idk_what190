package com.example.zoomagazin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class AppointmentsActivity : BaseActivity(), AppointmentAdapter.OnAppointmentClick {

    private lateinit var repo: PetCareRepository
    private lateinit var adapter: AppointmentAdapter
    private val appointments = mutableListOf<Appointment>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appointments)

        repo = PetCareRepository(this)

        findViewById<TextView>(R.id.tvTitle).text = "Записи на приём"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvAppointments)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = AppointmentAdapter(appointments, this)
        rv.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditAppointmentActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        appointments.clear()
        appointments.addAll(repo.getAllAppointments())
        adapter.notifyDataSetChanged()
    }

    override fun onClick(a: Appointment) {
        startActivity(Intent(this, AddEditAppointmentActivity::class.java).apply {
            putExtra(AddEditAppointmentActivity.EXTRA_ID, a.id)
        })
    }

    override fun onLongClick(a: Appointment) {
        AlertDialog.Builder(this)
            .setTitle("Удалить запись?")
            .setMessage("Удалить запись для ${a.petName}?")
            .setPositiveButton("Удалить") { _, _ ->
                repo.deleteAppointment(a.id)
                refresh()
                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}