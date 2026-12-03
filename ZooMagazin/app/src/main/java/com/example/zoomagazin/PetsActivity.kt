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

class PetsActivity : BaseActivity(), PetAdapter.OnPetClick {

    private lateinit var repo: PetCareRepository
    private lateinit var adapter: PetAdapter

    private val pets = mutableListOf<Pet>()
    companion object {
        const val EXTRA_ID = "extra_pet_id"
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pets)

        repo = PetCareRepository(this)

        findViewById<TextView>(R.id.tvTitle).text = "Питомцы"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvPets)
        rv.layoutManager = LinearLayoutManager(this)
        adapter = PetAdapter(pets, this)
        rv.adapter = adapter

        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditPetActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        pets.clear()
        pets.addAll(repo.getAllPets())
        adapter.notifyDataSetChanged()
    }

    override fun onClick(p: Pet) {

        startActivity(Intent(this, AddEditPetActivity::class.java).apply {
            putExtra(AddEditPetActivity.EXTRA_ID, p.id)
        })
    }

    override fun onLongClick(p: Pet) {
        AlertDialog.Builder(this)
            .setTitle("Удалить питомца?")
            .setMessage("Удалить ${p.name}?")
            .setPositiveButton("Удалить") { _, _ ->
                repo.deletePet(p.id)
                refresh()
                Toast.makeText(this, "Удалено", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}