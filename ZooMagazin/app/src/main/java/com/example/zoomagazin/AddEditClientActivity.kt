package com.example.zoomagazin

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
class AddEditClientActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        private const val STATE_EDIT_ID = "state_edit_id"
        private const val STATE_DIRTY = "state_dirty"
    }

    private lateinit var etFirstName: TextInputEditText
    private lateinit var etLastName: TextInputEditText
    private lateinit var etPatronymic: TextInputEditText
    private lateinit var etPhone: TextInputEditText
    private lateinit var etAddress: TextInputEditText
    private lateinit var btnDelete: MaterialButton
    private lateinit var repo: PetCareRepository
    private var editId = -1L
    private var isDirty = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit_client)
        val rootView = findViewById<View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(rootView) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, systemBars.top, 0, systemBars.bottom)
            insets
        }
        repo = PetCareRepository(this)

        etFirstName = findViewById(R.id.etFirstName)
        etLastName = findViewById(R.id.etLastName)
        etPatronymic = findViewById(R.id.etPatronymic)
        etPhone = findViewById(R.id.etPhone)
        etAddress = findViewById(R.id.etAddress)
        btnDelete = findViewById(R.id.btnDelete)

        editId = savedInstanceState?.getLong(STATE_EDIT_ID)
            ?: intent.getLongExtra(EXTRA_ID, -1L)

        val tvTitle = findViewById<TextView>(R.id.tvTitle)
        if (editId != -1L) {
            tvTitle.setText(R.string.title_edit_client)
            if (savedInstanceState == null) loadClient(editId)
            btnDelete.visibility = View.VISIBLE
        } else {
            tvTitle.setText(R.string.title_new_client)
            btnDelete.visibility = View.GONE
        }

        setupDirtyTracking()
        setupBackConfirmation()
        isDirty = savedInstanceState?.getBoolean(STATE_DIRTY) ?: false

        findViewById<TextView>(R.id.btnBack).setOnClickListener { confirmExit() }
        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { save() }
        findViewById<MaterialButton>(R.id.btnCancel).setOnClickListener { confirmExit() }
        btnDelete.setOnClickListener { showDeleteConfirmation() }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putLong(STATE_EDIT_ID, editId)
        outState.putBoolean(STATE_DIRTY, isDirty)
    }

    private fun setupDirtyTracking() {
        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                isDirty = true
            }
            override fun afterTextChanged(s: Editable?) {}
        }
        etFirstName.addTextChangedListener(watcher)
        etLastName.addTextChangedListener(watcher)
        etPatronymic.addTextChangedListener(watcher)
        etPhone.addTextChangedListener(watcher)
        etAddress.addTextChangedListener(watcher)
    }

    private fun setupBackConfirmation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() { confirmExit() }
        })
    }

    private fun confirmExit() {
        if (!isDirty) { finish(); return }
        AlertDialog.Builder(this)
            .setTitle(R.string.exit_title)
            .setMessage(R.string.exit_message)
            .setPositiveButton(R.string.exit_positive) { _, _ -> finish() }
            .setNegativeButton(R.string.exit_negative, null)
            .show()
    }

    private fun showDeleteConfirmation() {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(R.string.delete_message)
            .setPositiveButton(R.string.delete_positive) { _, _ ->
                repo.deleteClient(editId)
                Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                finish()
            }
            .setNegativeButton(R.string.delete_negative, null)
            .show()
    }

    private fun loadClient(id: Long) {
        val c = repo.getClientById(id) ?: return
        etFirstName.setText(c.firstName)
        etLastName.setText(c.lastName)
        etPatronymic.setText(c.patronymic ?: "")
        etPhone.setText(c.phoneNumber)
        etAddress.setText(c.address ?: "")
        isDirty = false
    }

    private fun save() {
        val firstName = etFirstName.text.toString().trim()
        val lastName = etLastName.text.toString().trim()
        val patronymic = etPatronymic.text.toString().trim().ifEmpty { null }
        val phone = etPhone.text.toString().trim()
        val address = etAddress.text.toString().trim().ifEmpty { null }

        if (lastName.isEmpty()) { etLastName.error = getString(R.string.err_last_name); return }
        if (firstName.isEmpty()) { etFirstName.error = getString(R.string.err_first_name); return }
        if (phone.isEmpty()) { etPhone.error = getString(R.string.err_phone); return }

        val c = Client(editId, firstName, lastName, patronymic, phone, address)

        if (editId == -1L) {
            repo.insertClient(c)
            Toast.makeText(this, R.string.msg_added, Toast.LENGTH_SHORT).show()
        } else {
            repo.updateClient(c)
            Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show()
        }
        isDirty = false
        finish()
    }
}