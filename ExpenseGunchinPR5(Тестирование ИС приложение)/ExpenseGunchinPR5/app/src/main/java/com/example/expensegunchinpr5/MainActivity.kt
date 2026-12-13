package com.example.expensegunchinpr5

import android.app.AlertDialog
import android.content.Intent
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity(), ExpenseAdapter.OnItemClick {

    companion object {
        private const val TAG = "MainActivity"
    }

    private lateinit var repo: ExpenseRepository
    private lateinit var adapter: ExpenseAdapter
    private val expenses = mutableListOf<Expense>()
    private lateinit var tvTotal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        repo = ExpenseRepository(this)
        tvTotal = findViewById(R.id.tvTotal)
        val rv = findViewById<RecyclerView>(R.id.rvExpenses)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = ExpenseAdapter(expenses, this)
        rv.adapter = adapter
        findViewById<FloatingActionButton>(R.id.fabAdd).setOnClickListener {
            startActivity(Intent(this, AddEditActivity::class.java))
        }

    }

    override fun onResume() {
        super.onResume()
        refresh()
    }

    private fun refresh() {
        expenses.clear()
        expenses.addAll(repo.getAll())
        adapter.notifyDataSetChanged()
        updateTotal()
    }

    private fun updateTotal() {
        val total = repo.getTotal()   // актуальная сумма из БД
        tvTotal.text = getString(R.string.total_format, total)
    }

    override fun onClick(e: Expense) {
        startActivity(Intent(this, AddEditActivity::class.java).apply {
            putExtra(AddEditActivity.EXTRA_ID, e.id)
        })
    }

    override fun onLongClick(e: Expense) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_title)
            .setMessage(getString(R.string.delete_message, e.category, e.amount.toString()))
            .setPositiveButton(R.string.delete_positive) { _, _ ->
                try {
                    repo.delete(e.id)
                    refresh()
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                } catch (ex: SQLiteException) {
                    Log.e(TAG, "Ошибка удаления id=${e.id}", ex)
                    Toast.makeText(this, R.string.msg_save_failed, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.delete_negative, null)
            .show()
    }
}