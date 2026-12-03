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
        // ВАЖНО: Мы изменили структуру БД, поэтому версию нужно поднять до 2
        private const val DB_VERSION = 2

        // --- Таблица клиентов ---
        const val TABLE_CLIENTS = "pet_owners"
        const val COL_CLIENT_ID = "id"
        const val COL_CLIENT_FIRST = "first_name"
        const val COL_CLIENT_LAST = "last_name"
        const val COL_CLIENT_PATRONYMIC = "patronymic"
        const val COL_CLIENT_PHONE = "phone_number"
        const val COL_CLIENT_ADDRESS = "address"

        // --- Таблица питомцев ---
        const val TABLE_PETS = "pets"
        const val COL_PET_ID = "id"
        const val COL_PET_NAME = "name"
        const val COL_PET_TYPE = "type"
        const val COL_PET_BREED = "breed"
        const val COL_PET_OWNER_ID = "owner_id"

        // --- Таблица записей ---
        const val TABLE_APPOINTMENTS = "appointments"
        const val COL_APP_ID = "id"
        const val COL_APP_PET_NAME = "pet_name"
        const val COL_APP_SERVICE = "service"
        const val COL_APP_DATE = "date"
        const val COL_APP_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        // Включаем поддержку внешних ключей
        db?.execSQL("PRAGMA foreign_keys=ON;")

        // Создание таблицы клиентов
        db?.execSQL(
            "CREATE TABLE $TABLE_CLIENTS (" +
                    "$COL_CLIENT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_CLIENT_FIRST TEXT NOT NULL, " +
                    "$COL_CLIENT_LAST TEXT NOT NULL, " +
                    "$COL_CLIENT_PATRONYMIC TEXT, " +
                    "$COL_CLIENT_PHONE TEXT NOT NULL, " +
                    "$COL_CLIENT_ADDRESS TEXT)"
        )

        // Создание таблицы питомцев
        db?.execSQL(
            "CREATE TABLE $TABLE_PETS (" +
                    "$COL_PET_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_PET_NAME TEXT NOT NULL, " +
                    "$COL_PET_TYPE TEXT NOT NULL, " +
                    "$COL_PET_BREED TEXT, " +
                    "$COL_PET_OWNER_ID INTEGER NOT NULL, " +
                    "FOREIGN KEY($COL_PET_OWNER_ID) REFERENCES $TABLE_CLIENTS($COL_CLIENT_ID) ON DELETE CASCADE)"
        )

        // Создание таблицы записей
        db?.execSQL(
            "CREATE TABLE $TABLE_APPOINTMENTS (" +
                    "$COL_APP_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "$COL_APP_PET_NAME TEXT NOT NULL, " +
                    "$COL_APP_SERVICE TEXT NOT NULL, " +
                    "$COL_APP_DATE TEXT NOT NULL, " +
                    "$COL_APP_STATUS TEXT NOT NULL)"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_APPOINTMENTS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PETS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_CLIENTS")
        onCreate(db)
    }

    // ==========================================
    // --- КЛИЕНТЫ (CRUD) ---
    // ==========================================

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

    private fun mapClient(c: Cursor): Client = Client(
        id = c.getLong(c.getColumnIndexOrThrow(COL_CLIENT_ID)),
        firstName = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_FIRST)),
        lastName = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_LAST)),
        patronymic = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_PATRONYMIC)),
        phoneNumber = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_PHONE)),
        address = c.getString(c.getColumnIndexOrThrow(COL_CLIENT_ADDRESS))
    )


    // ==========================================
    // --- ПИТОМЦЫ (CRUD) ---
    // ==========================================

    fun insertPet(p: Pet): Long {
        val cv = ContentValues().apply {
            put(COL_PET_NAME, p.name)
            put(COL_PET_TYPE, p.type)
            put(COL_PET_BREED, p.breed)
            put(COL_PET_OWNER_ID, p.ownerId)
        }
        return writableDatabase.insert(TABLE_PETS, null, cv)
    }

    fun getAllPets(): MutableList<Pet> {
        val list = mutableListOf<Pet>()
        val c = readableDatabase.query(
            TABLE_PETS, null, null, null, null, null,
            "$COL_PET_NAME ASC"
        )
        c.use { cursor ->
            while (cursor.moveToNext()) list.add(mapPet(cursor))
        }
        return list
    }

    fun getPetById(id: Long): Pet? {
        val c = readableDatabase.query(
            TABLE_PETS, null, "$COL_PET_ID = ?", arrayOf(id.toString()), null, null, null
        )
        return c.use { cursor ->
            if (cursor.moveToFirst()) mapPet(cursor) else null
        }
    }

    fun updatePet(p: Pet): Int {
        val cv = ContentValues().apply {
            put(COL_PET_NAME, p.name)
            put(COL_PET_TYPE, p.type)
            put(COL_PET_BREED, p.breed)
            put(COL_PET_OWNER_ID, p.ownerId)
        }
        return writableDatabase.update(
            TABLE_PETS, cv, "$COL_PET_ID = ?", arrayOf(p.id.toString())
        )
    }

    fun deletePet(id: Long): Int =
        writableDatabase.delete(TABLE_PETS, "$COL_PET_ID = ?", arrayOf(id.toString()))

    fun getPetsCount(): Int {
        val c = readableDatabase.rawQuery("SELECT COUNT(*) FROM $TABLE_PETS", null)
        return c.use { if (it.moveToFirst()) it.getInt(0) else 0 }
    }

    private fun mapPet(c: Cursor): Pet = Pet(
        id = c.getLong(c.getColumnIndexOrThrow(COL_PET_ID)),
        name = c.getString(c.getColumnIndexOrThrow(COL_PET_NAME)),
        type = c.getString(c.getColumnIndexOrThrow(COL_PET_TYPE)),
        breed = c.getString(c.getColumnIndexOrThrow(COL_PET_BREED)),
        ownerId = c.getLong(c.getColumnIndexOrThrow(COL_PET_OWNER_ID))
    )


    // ==========================================
    // --- ЗАПИСИ НА ПРИЁМ (CRUD) ---
    // ==========================================

    fun insertAppointment(a: Appointment): Long {
        val cv = ContentValues().apply {
            put(COL_APP_PET_NAME, a.petName)
            put(COL_APP_SERVICE, a.service)
            put(COL_APP_DATE, a.date)
            put(COL_APP_STATUS, a.status)
        }
        return writableDatabase.insert(TABLE_APPOINTMENTS, null, cv)
    }

    fun getAllAppointments(): MutableList<Appointment> {
        val list = mutableListOf<Appointment>()
        val c = readableDatabase.query(
            TABLE_APPOINTMENTS, null, null, null, null, null,
            "$COL_APP_DATE ASC"
        )
        c.use { cursor ->
            while (cursor.moveToNext()) list.add(mapAppointment(cursor))
        }
        return list
    }

    fun getAppointmentById(id: Long): Appointment? {
        val c = readableDatabase.query(
            TABLE_APPOINTMENTS, null, "$COL_APP_ID = ?", arrayOf(id.toString()), null, null, null
        )
        return c.use { cursor ->
            if (cursor.moveToFirst()) mapAppointment(cursor) else null
        }
    }

    fun updateAppointment(a: Appointment): Int {
        val cv = ContentValues().apply {
            put(COL_APP_PET_NAME, a.petName)
            put(COL_APP_SERVICE, a.service)
            put(COL_APP_DATE, a.date)
            put(COL_APP_STATUS, a.status)
        }
        return writableDatabase.update(
            TABLE_APPOINTMENTS, cv, "$COL_APP_ID = ?", arrayOf(a.id.toString())
        )
    }

    fun deleteAppointment(id: Long): Int =
        writableDatabase.delete(TABLE_APPOINTMENTS, "$COL_APP_ID = ?", arrayOf(id.toString()))

    private fun mapAppointment(c: Cursor): Appointment = Appointment(
        id = c.getLong(c.getColumnIndexOrThrow(COL_APP_ID)),
        petName = c.getString(c.getColumnIndexOrThrow(COL_APP_PET_NAME)),
        service = c.getString(c.getColumnIndexOrThrow(COL_APP_SERVICE)),
        date = c.getString(c.getColumnIndexOrThrow(COL_APP_DATE)),
        status = c.getString(c.getColumnIndexOrThrow(COL_APP_STATUS))
    )
}