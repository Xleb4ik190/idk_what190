package com.example.zoomagazin

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class PetCareRepository(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "petcare.db"
        private const val DB_VERSION = 1

        // Таблица клиентов
        const val TABLE_CLIENTS = "pet_owners"
        const val COL_CLIENT_ID = "id"
        const val COL_CLIENT_FIRST = "first_name"
        const val COL_CLIENT_LAST = "last_name"
        const val COL_CLIENT_PATRONYMIC = "patronymic"
        const val COL_CLIENT_PHONE = "phone_number"
        const val COL_CLIENT_ADDRESS = "address"

        // Таблица питомцев (для следующего шага)
        const val TABLE_PETS = "pets"
        const val COL_PET_ID = "id"
        const val COL_PET_NAME = "name"
        const val COL_PET_TYPE = "type"
        const val COL_PET_BREED = "breed"
        const val COL_PET_OWNER_ID = "owner_id"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            "CREATE TABLE $TABLE_CLIENTS (" +
                    "$COL_CLIENT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_CLIENT_FIRST TEXT NOT NULL, " +
                    "$COL_CLIENT_LAST TEXT NOT NULL, " +
                    "$COL_CLIENT_PATRONYMIC TEXT, " +
                    "$COL_CLIENT_PHONE TEXT NOT NULL, " +
                    "$COL_CLIENT_ADDRESS TEXT)"
        )

        db?.execSQL(
            "CREATE TABLE $TABLE_PETS (" +
                    "$COL_PET_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_PET_NAME TEXT NOT NULL, " +
                    "$COL_PET_TYPE TEXT NOT NULL, " +
                    "$COL_PET_BREED TEXT, " +
                    "$COL_PET_OWNER_ID INTEGER NOT NULL, " +
                    "FOREIGN KEY($COL_PET_OWNER_ID) REFERENCES $TABLE_CLIENTS($COL_CLIENT_ID) ON DELETE CASCADE)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PETS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CLIENTS")
        onCreate(db)
    }

    // --- Клиенты (CRUD) ---

    fun insertClient(c: Client): Long {
        val cv = ContentValues().apply {
            put(COL_CLIENT_FIRST, c.firstName)
            put(COL_CLIENT_LAST, c.lastName)
            put(COL_CLIENT_PATRONYMIC, c.patronymic)
            put(COL_CLIENT_PHONE, c.phoneNumber)
            put(COL_CLIENT_ADDRESS, c.address)
        }
        return writableDatabase.insert(TABLE_CLIENTS, null, cv)
    }

    fun getAllClients(): MutableList<Client> {
        val list = mutableListOf<Client>()
        val c = readableDatabase.query(
            TABLE_CLIENTS, null, null, null, null, null,
            "$COL_CLIENT_LAST ASC, $COL_CLIENT_FIRST ASC"
        )
        c.use { cursor ->
            while (cursor.moveToNext()) list.add(mapClient(cursor))
        }
        return list
    }

    fun getClientById(id: Long): Client? {
        val c = readableDatabase.query(
            TABLE_CLIENTS, null, "$COL_CLIENT_ID = ?", arrayOf(id.toString()), null, null, null
        )
        return c.use { cursor ->
            if (cursor.moveToFirst()) mapClient(cursor) else null
        }
    }

    fun updateClient(c: Client): Int {
        val cv = ContentValues().apply {
            put(COL_CLIENT_FIRST, c.firstName)
            put(COL_CLIENT_LAST, c.lastName)
            put(COL_CLIENT_PATRONYMIC, c.patronymic)
            put(COL_CLIENT_PHONE, c.phoneNumber)
            put(COL_CLIENT_ADDRESS, c.address)
        }
        return writableDatabase.update(
            TABLE_CLIENTS, cv, "$COL_CLIENT_ID = ?", arrayOf(c.id.toString())
        )
    }

    fun deleteClient(id: Long): Int =
        writableDatabase.delete(TABLE_CLIENTS, "$COL_CLIENT_ID = ?", arrayOf(id.toString()))

    fun getClientsCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_CLIENTS", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
    fun getPetsCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_PETS", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }
    private fun mapClient(c: Cursor): Client = Client(
        id = c.getLong(c.getColumnIndexOrThrow(COL_CLIENT_ID)),
        firstName = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_FIRST)),
        lastName = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_LAST)),
        patronymic = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_PATRONYMIC)),
        phoneNumber = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_PHONE)),
        address = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_ADDRESS))
    )
}