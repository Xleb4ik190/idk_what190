package com.example.zoomagazin

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class AddEditPetActivity : BaseActivity() {

    private lateinit var db: AppDatabase
    private var usersList = listOf<UserEntity>()
    private var selectedUserId: Int = -1
    private var petId: Int = -1

    companion object {
        const val EXTRA_ID = "extra_pet_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_pet)

        db = AppDatabase.getDatabase(this)
        petId = intent.getIntExtra(EXTRA_ID, -1)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        tvTitle.text = if (petId == -1) "Новый питомец" else "Редактировать"

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val etName = findViewById<EditText>(R.id.etName)
        val etSpecies = findViewById<EditText>(R.id.etSpecies)
        val etBreed = findViewById<EditText>(R.id.etBreed)
        val actvOwner = findViewById<AutoCompleteTextView>(R.id.actvOwner)
        val btnSave = findViewById<com.google.android.material.button.MaterialButton>(R.id.btnSave)

        // Загружаем клиентов из БД и настраиваем выпадающий список
        loadUsers(actvOwner)

        // При выборе клиента в списке — запоминаем его ID из БД
        actvOwner.setOnItemClickListener { _, _, position, _ ->
            if (position < usersList.size) {
                selectedUserId = usersList[position].id
            }
        }

        // Клик по полю открывает список
        actvOwner.setOnClickListener {
            actvOwner.showDropDown()
        }

        // Если редактируем — заполняем поля
        if (petId != -1) {
            loadPetData(petId, etName, etSpecies, etBreed, actvOwner)
        }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val species = etSpecies.text.toString().trim()
            val breed = etBreed.text.toString().trim()

            if (name.isEmpty() || species.isEmpty() || selectedUserId == -1) {
                Toast.makeText(this, "Заполните все поля и выберите владельца", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            savePet(name, species, breed, selectedUserId)
        }
    }

    private fun loadUsers(actvOwner: AutoCompleteTextView) {
        lifecycleScope.launch {
            var dbUsers = withContext(Dispatchers.IO) { db.shopDao().getAllUsers() }

            // Если в базе нет клиентов — создаем одного для теста
            if (dbUsers.isEmpty()) {
                withContext(Dispatchers.IO) {
                    db.shopDao().insertUser(UserEntity(name = "Иванов И.И.", phone = "+79990000000"))
                }
                dbUsers = withContext(Dispatchers.IO) { db.shopDao().getAllUsers() }
            }
            usersList = dbUsers

            // Берем ТОЛЬКО имена из базы данных
            val userNames = usersList.map { it.name }

            // Создаем адаптер и подключаем к полю
            val adapter = ArrayAdapter(this@AddEditPetActivity, android.R.layout.simple_dropdown_item_1line, userNames)
            actvOwner.setAdapter(adapter)

            // ВАЖНО: чтобы список открывался при клике, даже если поле пустое
            actvOwner.threshold = 0
        }
    }

    private fun loadPetData(id: Int, etName: EditText, etSpecies: EditText, etBreed: EditText, actvOwner: AutoCompleteTextView) {
        lifecycleScope.launch {
            val pet = withContext(Dispatchers.IO) { db.shopDao().getPetById(id) }
            if (pet != null) {
                etName.setText(pet.name)
                etSpecies.setText(pet.species)
                etBreed.setText(pet.breed)

                selectedUserId = pet.ownerId
                // Находим имя владельца в загруженном списке и ставим в поле
                val ownerName = usersList.find { it.id == pet.ownerId }?.name ?: ""
                actvOwner.setText(ownerName, false)
            }
        }
    }

    private fun savePet(name: String, species: String, breed: String, ownerId: Int) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (petId == -1) {
                    db.shopDao().insertPet(
                        PetEntity(name = name, species = species, breed = breed, ownerId = ownerId)
                    )
                } else {
                    db.shopDao().updatePet(
                        PetEntity(id = petId, name = name, species = species, breed = breed, ownerId = ownerId)
                    )
                }
            }
            Toast.makeText(this@AddEditPetActivity, "Сохранено", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}