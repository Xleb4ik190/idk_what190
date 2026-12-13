package com.example.expensegunchinpr5

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ExpenseRepository(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "expenses.db"
        private const val DB_VERSION = 1
        const val TABLE = "expenses"
        const val COL_ID = "id"
        const val COL_CATEGORY = "category"
        const val COL_AMOUNT = "amount"
        const val COL_DATE = "date"
        const val COL_COMMENT = "comment"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            "CREATE TABLE $TABLE (" +
                    "$COL_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_CATEGORY TEXT NOT NULL, " +
                    "$COL_AMOUNT REAL NOT NULL, " +
                    "$COL_DATE TEXT NOT NULL, " +
                    "$COL_COMMENT TEXT)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    fun insert(e: Expense): Long {
        val cv = ContentValues().apply {
            put(COL_CATEGORY, e.category)
            put(COL_AMOUNT, e.amount)
            put(COL_DATE, e.date)
            put(COL_COMMENT, e.comment)
        }
        return writableDatabase.insert(TABLE, null, cv)
    }

    fun getAll(): MutableList<Expense> {
        val list = mutableListOf<Expense>()
        val c = readableDatabase.query(
            TABLE, null, null, null, null, null,
            "$COL_DATE DESC, $COL_ID DESC"
        )
        c.use { cursor ->
            while (cursor.moveToNext()) {
                list.add(mapCursor(cursor))
            }
        }
        return list
    }

    fun getById(id: Long): Expense? {
        val c = readableDatabase.query(
            TABLE, null, "$COL_ID = ?", arrayOf(id.toString()), null, null, null
        )
        return c.use { cursor ->
            if (cursor.moveToFirst()) mapCursor(cursor) else null
        }
    }

    fun update(e: Expense): Int {
        val cv = ContentValues().apply {
            put(COL_CATEGORY, e.category)
            put(COL_AMOUNT, e.amount)
            put(COL_DATE, e.date)
            put(COL_COMMENT, e.comment)
        }
        return writableDatabase.update(TABLE, cv, "$COL_ID = ?", arrayOf(e.id.toString()))
    }

    fun delete(id: Long): Int =
        writableDatabase.delete(TABLE, "$COL_ID = ?", arrayOf(id.toString()))

    fun getTotal(): Double {
        val c = readableDatabase.rawQuery("SELECT SUM($COL_AMOUNT) FROM $TABLE", null)
        return c.use { cursor ->
            if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        }
    }

    private fun mapCursor(c: Cursor): Expense {
        return Expense(
            id = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
            category = c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
            amount = c.getDouble(c.getColumnIndexOrThrow(COL_AMOUNT)),
            date = c.getString(c.getColumnIndexOrThrow(COL_DATE)),
            comment = c.getString(c.getColumnIndexOrThrow(COL_COMMENT))
        )
    }
}