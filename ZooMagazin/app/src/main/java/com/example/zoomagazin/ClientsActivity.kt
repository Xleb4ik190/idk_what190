package com.example.zoomagazin

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ClientsActivity : AppCompatActivity(), ClientAdapter.OnItemClick {

    private lateinit var repo: PetCareRepository
    private lateinit var adapter: ClientAdapter
    private val clients = mutableListOf<Client>()
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_clients)

        repo = PetCareRepository(this)
        tvTotal = findViewById(R.id.tvTotal)

        findViewById<TextView>(R.id.btnBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvClients)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = ClientAdapter(clients, this)
        rv.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditClientActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        clients.clear()
        clients.addAll(repo.getAllClients())
        adapter.notifyDataSetChanged()
        tvTotal.text = getString(R.string.total_clients, clients.size)
    }

    override fun onClick(c: Client) {
        startActivity(Intent(this, AddEditClientActivity::class.java).apply {
            putExtra(AddEditClientActivity.EXTRA_ID, c.id)
        })
    }

    override fun onLongClick(c: Client) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message) + "\n${c.lastName} ${c.firstName}")
            .setPositiveButton(R.string.delete_positive) { _, _ ->
                repo.deleteClient(c.id)
                refresh()
                Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.delete_negative, null)
            .show()
    }
}