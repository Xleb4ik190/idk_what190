package com.example.zoomagazin

import android.app.AlertDialog
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.widget.*
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class WarehouseActivity : BaseActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: WarehouseAdapter
    private val items = mutableListOf<WarehouseItem>()
    private lateinit var etSearch: EditText
    private var currentSearchQuery = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_warehouse)

        db = AppDatabase.getDatabase(this)
        findViewById<TextView>(R.id.tvTitle).text = "Склад"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        etSearch = findViewById(R.id.etSearch)
        val rv = findViewById<RecyclerView>(R.id.rvWarehouse)
        rv.layoutManager = LinearLayoutManager(this)

        adapter = WarehouseAdapter(items) { showManageItemDialog(it) }
        rv.adapter = adapter

        // Обработчик нажатия на кнопку "Добавить товар"
        findViewById<FloatingActionButton>(R.id.fabAddProduct).setOnClickListener {
            showAddProductDialog()
        }

        setupSearch()
    }

    override fun onResume() {
        super.onResume()
        loadDataFromDb() // Обновляем данные при возврате на экран
    }

    private fun loadDataFromDb() {
        lifecycleScope.launch {
            val dbProducts = withContext(Dispatchers.IO) { db.shopDao().getAllProducts() }
            val dbWarehouse = withContext(Dispatchers.IO) { db.shopDao().getAllWarehouseItems() }

            items.clear()
            for (prod in dbProducts) {
                val qty = dbWarehouse.find { it.productId == prod.id }?.quantity ?: 0
                items.add(WarehouseItem(prod.id, prod.name, "Товар", prod.price, qty))
            }
            filterList()
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchQuery = s.toString().trim()
                filterList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterList() {
        val filtered = if (currentSearchQuery.isEmpty()) items else items.filter { it.name.contains(currentSearchQuery, ignoreCase = true) }
        adapter = WarehouseAdapter(filtered) { showManageItemDialog(it) }
        findViewById<RecyclerView>(R.id.rvWarehouse).adapter = adapter
    }

    // --- ДИАЛОГ ДОБАВЛЕНИЯ НОВОГО ТОВАРА ---
    private fun showAddProductDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
        }

        // Поле: Название
        val etName = EditText(this).apply { hint = "Название товара"; inputType = InputType.TYPE_CLASS_TEXT }
        container.addView(etName)

        // Поле: Описание
        val etDesc = EditText(this).apply { hint = "Описание"; inputType = InputType.TYPE_CLASS_TEXT }
        container.addView(etDesc)

        // Поле: Цена
        val etPrice = EditText(this).apply { hint = "Цена (₽)"; inputType = InputType.TYPE_CLASS_NUMBER }
        container.addView(etPrice)

        // Поле: Количество
        val etQty = EditText(this).apply { hint = "Количество на складе"; inputType = InputType.TYPE_CLASS_NUMBER }
        container.addView(etQty)

        AlertDialog.Builder(this)
            .setTitle("Новый товар")
            .setView(container)
            .setPositiveButton("Сохранить") { _, _ ->
                val name = etName.text.toString().trim()
                val desc = etDesc.text.toString().trim()
                val priceStr = etPrice.text.toString()
                val qtyStr = etQty.text.toString()

                if (name.isEmpty() || priceStr.isEmpty() || qtyStr.isEmpty()) {
                    Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                val price = priceStr.toIntOrNull() ?: 0
                val qty = qtyStr.toIntOrNull() ?: 0

                saveNewProduct(name, desc, price, qty)
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    private fun saveNewProduct(name: String, desc: String, price: Int, qty: Int) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                // 1. Сохраняем товар в БД и получаем его новый ID
                val productId = db.shopDao().insertProduct(
                    ProductEntity(name = name, description = desc, price = price)
                )
                // 2. Сразу добавляем количество на склад для этого ID
                db.shopDao().insertWarehouseItem(
                    WarehouseEntity(productId = productId.toInt(), quantity = qty)
                )
            }
            Toast.makeText(this@WarehouseActivity, "Товар добавлен в БД", Toast.LENGTH_SHORT).show()
            loadDataFromDb() // Обновляем список на экране
        }
    }

    // --- УПРАВЛЕНИЕ ОСТАТКАМИ (Приход/Расход) ---
    private fun showManageItemDialog(item: WarehouseItem) {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 32, 48, 32)
        }

        val tvInfo = TextView(this).apply {
            text = "Товар: ${item.name}\nТекущий остаток: ${item.quantity} шт."
            textSize = 16f
        }
        container.addView(tvInfo)

        val etAmount = EditText(this).apply {
            hint = "Введите количество"
            inputType = InputType.TYPE_CLASS_NUMBER
            gravity = Gravity.CENTER_HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = 32 }
        }
        container.addView(etAmount)

        AlertDialog.Builder(this)
            .setTitle("Управление складом")
            .setView(container)
            .setPositiveButton("Приход (+)") { _, _ ->
                val amount = etAmount.text.toString().toIntOrNull()
                if (amount != null && amount > 0) {
                    updateQuantityInDb(item.id, item.quantity + amount)
                }
            }
            .setNegativeButton("Расход (-)") { _, _ ->
                val amount = etAmount.text.toString().toIntOrNull()
                if (amount != null && amount > 0) {
                    val newQty = (item.quantity - amount).coerceAtLeast(0)
                    updateQuantityInDb(item.id, newQty)
                }
            }
            .setNeutralButton("Отмена", null)
            .show()
    }

    private fun updateQuantityInDb(productId: Int, newQuantity: Int) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { db.shopDao().updateQuantity(productId, newQuantity) }
            loadDataFromDb()
        }
    }
}