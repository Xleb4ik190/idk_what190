package com.example.zoomagazin

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AddEditAppointmentActivity : BaseActivity() {

    companion object {
        const val EXTRA_ID = "extra_appointment_id"
    }

    private lateinit var repo: PetCareRepository
    private var editId = -1L

    private lateinit var spinnerPetName: Spinner
    private lateinit var spinnerService: Spinner
    private lateinit var etDate: EditText
    private lateinit var spinnerStatus: Spinner
    private lateinit var btnDelete: MaterialButton

    private var petsList: List<Pet> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_appointment)

        repo = PetCareRepository(this)
        editId = intent.getLongExtra(EXTRA_ID, -1L)

        spinnerPetName = findViewById(R.id.spinnerPetName)
        spinnerService = findViewById(R.id.spinnerService)
        etDate = findViewById(R.id.etDate)
        spinnerStatus = findViewById(R.id.spinnerStatus)
        btnDelete = findViewById(R.id.btnDelete)

        loadPetsToSpinner()

        val services = arrayOf("Вакцинация", "Осмотр", "Стрижка", "УЗИ")
        spinnerService.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, services)

        val statuses = arrayOf("Запланировано", "В процессе", "Завершён")
        spinnerStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statuses)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        if (editId != -1L) {
            tvTitle.text = "Редактировать запись"
            btnDelete.visibility = View.VISIBLE
            loadAppointment()
        } else {
            tvTitle.text = "Новая запись"
            btnDelete.visibility = View.GONE

            // АВТОЗАПОЛНЕНИЕ ДАТЫ: ставим текущую дату и время при создании новой записи
            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            etDate.setText(sdf.format(Date()))
        }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { save() }
        btnDelete.setOnClickListener { showDeleteConfirmation() }
    }

    private fun loadPetsToSpinner() {
        petsList = repo.getAllPets()

        val petNames = if (petsList.isEmpty()) {
            listOf("Сначала добавьте питомца!")
        } else {
            petsList.map { it.name }
        }

        val petAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, petNames)
        spinnerPetName.adapter = petAdapter
    }

    private fun loadAppointment() {
        val a = repo.getAppointmentById(editId) ?: return
        etDate.setText(a.date)

        val petAdapter = spinnerPetName.adapter as ArrayAdapter<String>
        val petPos = petAdapter.getPosition(a.petName)
        if (petPos >= 0) {
            spinnerPetName.setSelection(petPos)
        }

        val servicesAdapter = spinnerService.adapter as ArrayAdapter<String>
        spinnerService.setSelection(servicesAdapter.getPosition(a.service))

        val statusAdapter = spinnerStatus.adapter as ArrayAdapter<String>
        spinnerStatus.setSelection(statusAdapter.getPosition(a.status))
    }

    private fun save() {
        if (petsList.isEmpty()) {
            Toast.makeText(this, "Добавьте хотя бы одного питомца!", Toast.LENGTH_SHORT).show()
            return
        }

        val petName = spinnerPetName.selectedItem.toString()
        val service = spinnerService.selectedItem.toString()
        var date = etDate.text.toString().trim()
        val status = spinnerStatus.selectedItem.toString()

        // Если по какой-то причине поле пустое, подставляем текущую дату
        if (date.isEmpty()) {
            val sdf = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            date = sdf.format(Date())
            etDate.setText(date)
        }

        val a = Appointment(editId, petName, service, date, status)

        if (editId == -1L) {
            repo.insertAppointment(a)
            Toast.makeText(this, "Запись добавлена", Toast.LENGTH_SHORT).show()
        } else {
            repo.updateAppointment(a)
            Toast.makeText(this, "Запись обновлена", Toast.LENGTH_SHORT).show()
        }
        finish()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle("Удалить запись?")
            .setMessage("Это действие нельзя отменить.")
            .setPositiveButton("Удалить") { _, _ ->
                repo.deleteAppointment(editId)
                Toast.makeText(this, "Запись удалена", Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}