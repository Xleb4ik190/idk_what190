package com.example.expensegunchinpr5

import android.app.AlertDialog
import android.app.DatePickerDialog
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddEditActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_ID = "extra_id"
        private const val STATE_EDIT_ID = "state_edit_id"
        private const val STATE_DIRTY = "state_dirty"
        private const val TAG = "AddEditActivity"
        private const val MAX_COMMENT_LENGTH = 200
        private const val DATE_FORMAT = "yyyy-MM-dd"
    }

    private lateinit var etAmount: EditText
    private lateinit var etDate: EditText
    private lateinit var etComment: EditText
    private lateinit var spCategory: Spinner
    private lateinit var btnDelete: Button
    private lateinit var repo: ExpenseRepository
    private var editId = -1L
    private var isDirty = false
    private lateinit var categories: Array<String>

    private val dateFormatter = SimpleDateFormat(DATE_FORMAT, Locale.getDefault()).apply {
        isLenient = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_edit)

        repo = ExpenseRepository(this)
        categories = resources.getStringArray(R.array.categories)

        spCategory = findViewById(R.id.spCategory)
        etAmount = findViewById(R.id.etAmount)
        etDate = findViewById(R.id.etDate)
        etComment = findViewById(R.id.etComment)
        val btnSave = findViewById<Button>(R.id.btnSave)
        val btnCancel = findViewById<Button>(R.id.btnCancel)
        btnDelete = findViewById(R.id.btnDelete)

        val catAdapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_item, categories
        )
        catAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spCategory.adapter = catAdapter

        etDate.setOnClickListener { showDatePicker() }

        // Восстанавливаем editId из saved state (при повороте), иначе — из intent
        editId = savedInstanceState?.getLong(STATE_EDIT_ID)
            ?: intent.getLongExtra(EXTRA_ID, -1L)

        if (editId != -1L) {
            title = getString(R.string.title_edit)
            // При повороте НЕ перезагружаем поля из БД — сохраняем введённое пользователем
            if (savedInstanceState == null) loadExpense(editId)
            btnDelete.visibility = View.VISIBLE
        } else {
            title = getString(R.string.title_new)
            // При повороте НЕ перезатираем выбранную пользователем дату
            if (savedInstanceState == null) etDate.setText(today())
            btnDelete.visibility = View.GONE
        }

        setupDirtyTracking()
        setupBackConfirmation()

        // Восстанавливаем флаг «несохранённые изменения»
        isDirty = savedInstanceState?.getBoolean(STATE_DIRTY) ?: false

        btnSave.setOnClickListener { save() }
        btnCancel.setOnClickListener { confirmExit() }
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
        etAmount.addTextChangedListener(watcher)
        etComment.addTextChangedListener(watcher)
    }

    private fun setupBackConfirmation() {
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                confirmExit()
            }
        })
    }

    private fun confirmExit() {
        if (!isDirty) {
            finish()
            return
        }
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
            .setMessage(R.string.msg_delete_confirm)
            .setPositiveButton(R.string.delete_positive) { _, _ ->
                try {
                    repo.delete(editId)
                    Toast.makeText(this, R.string.msg_deleted_record, Toast.LENGTH_SHORT).show()
                    finish()
                } catch (ex: SQLiteException) {
                    Log.e(TAG, "Ошибка удаления id=$editId", ex)
                    Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.delete_negative, null)
            .show()
    }

    private fun today(): String = dateFormatter.format(Calendar.getInstance().time)

    private fun showDatePicker() {
        val c = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _, y, m, d ->
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, y)
                    set(Calendar.MONTH, m)
                    set(Calendar.DAY_OF_MONTH, d)
                }
                etDate.setText(dateFormatter.format(cal.time))
                isDirty = true
            },
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH),
            c.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun loadExpense(id: Long) {
        val e = repo.getById(id) ?: return
        etAmount.setText(e.amount.toString())
        etDate.setText(e.date)
        etComment.setText(e.comment ?: "")
        for (i in categories.indices) {
            if (categories[i] == e.category) {
                spCategory.setSelection(i)
                break
            }
        }
        isDirty = false
    }

    private fun save() {
        val amountStr = etAmount.text.toString().trim()
        val dateStr = etDate.text.toString().trim()
        val comment = etComment.text.toString().trim()
        val category = spCategory.selectedItem.toString()

        if (amountStr.isEmpty()) {
            etAmount.error = getString(R.string.err_amount_empty); return
        }
        val amount = amountStr.toDoubleOrNull()
        if (amount == null) {
            etAmount.error = getString(R.string.err_amount_invalid); return
        }
        if (amount <= 0) {
            etAmount.error = getString(R.string.err_amount_positive); return
        }

        if (dateStr.isEmpty()) {
            etDate.error = getString(R.string.err_date_empty); return
        }
        try {
            dateFormatter.parse(dateStr)
        } catch (e: Exception) {
            etDate.error = getString(R.string.err_date_invalid); return
        }

        if (comment.length > MAX_COMMENT_LENGTH) {
            etComment.error = getString(R.string.err_comment_too_long); return
        }

        val e = Expense(
            id = editId,
            category = category,
            amount = amount,
            date = dateStr,
            comment = comment.ifEmpty { null }
        )

        try {
            if (editId == -1L) {
                repo.insert(e)
                Toast.makeText(this, R.string.msg_added, Toast.LENGTH_SHORT).show()
            } else {
                repo.update(e)
                Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show()
            }
            isDirty = false
            finish()
        } catch (ex: SQLiteException) {
            Log.e(TAG, "Ошибка сохранения: $e", ex)
            Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show()
        }
    }
}