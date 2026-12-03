package com.example.zoomagazin

import android.app.AlertDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import com.google.android.material.button.MaterialButton

class AddEditPetActivity : BaseActivity() {

    companion object {
        const val EXTRA_ID = "extra_pet_id"
    }

    private lateinit var repo: PetCareRepository
    private var editId = -1L

    private lateinit var etName: EditText
    private lateinit var etType: EditText
    private lateinit var etBreed: EditText
    private lateinit var etOwnerId: EditText
    private lateinit var btnDelete: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_pet)

        repo = PetCareRepository(this)
        editId = intent.getLongExtra(EXTRA_ID, -1L)

        etName = findViewById(R.id.etName)
        etType = findViewById(R.id.etType)
        etBreed = findViewById(R.id.etBreed)
        etOwnerId = findViewById(R.id.etOwnerId)
        btnDelete = findViewById(R.id.btnDelete)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        if (editId != -1L) {
            tvTitle.text = "Редактировать питомца"
            btnDelete.visibility = android.view.View.VISIBLE
            loadPet()
        } else {
            tvTitle.text = "Новый питомец"
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { save() }
        btnDelete.setOnClickListener { showDeleteConfirmation() }
    }

    private fun loadPet() {
        val p = repo.getPetById(editId) ?: return
        etName.setText(p.name)
        etType.setText(p.type)
        etBreed.setText(p.breed ?: "")
        etOwnerId.setText(p.ownerId.toString())
    }

    private fun save() {
        val name = etName.text.toString().trim()
        val type = etType.text.toString().trim()
        val breed = etBreed.text.toString().trim().ifEmpty { null }
        val ownerIdStr = etOwnerId.text.toString().trim()

        if (name.isEmpty()) { etName.error = "Введите кличку"; return }
        if (type.isEmpty()) { etType.error = "Введите вид"; return }
        if (ownerIdStr.isEmpty()) { etOwnerId.error = "Введите ID владельца"; return }

        val ownerId = ownerIdStr.toLongOrNull()
        if (ownerId == null) { etOwnerId.error = "Некорректный ID"; return }

        val p = Pet(editId, name, type, breed, ownerId)

        if (editId == -1L) {
            repo.insertPet(p)
            Toast.makeText(this, "Питомец добавлен", Toast.LENGTH_SHORT).show()
        } else {
            repo.updatePet(p)
            Toast.makeText(this, "Питомец обновлён", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Удалить питомца?")
            .setMessage("Это действие нельзя отменить.")
            .setPositiveButton("Удалить") { _, _ ->
                repo.deletePet(editId)
                Toast.makeText(this, "Питомец удалён", Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}