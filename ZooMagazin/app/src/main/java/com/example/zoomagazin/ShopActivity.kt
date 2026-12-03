package com.example.zoomagazin

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ShopActivity : BaseActivity() {

    private lateinit var db: AppDatabase
    private lateinit var adapter: ProductAdapter
    private val products = mutableListOf<Product>()
    private val cartItems = mutableListOf<CartItem>()
    private lateinit var btnOpenCart: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shop)

        db = AppDatabase.getDatabase(this)

        findViewById<TextView>(R.id.tvTitle).text = "Магазин"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnOpenCart = findViewById(R.id.btnOpenCart)
        val rv = findViewById<RecyclerView>(R.id.rvProducts)
        rv.layoutManager = LinearLayoutManager(this)

        // Загружаем товары из БД
        lifecycleScope.launch {
            val dbProducts = withContext(Dispatchers.IO) { db.shopDao().getAllProducts() }

            // Если БД пуста, заполняем тестовыми данными
            if (dbProducts.isEmpty()) {
                withContext(Dispatchers.IO) {
                    val p1 = db.shopDao().insertProduct(ProductEntity(name = "Корм Royal Canin", description = "2 кг", price = 1200))
                    val p2 = db.shopDao().insertProduct(ProductEntity(name = "Игрушка \"Мяч\"", description = "Резиновый", price = 450))
                    db.shopDao().insertWarehouseItem(WarehouseEntity(p1.toInt(), 10))
                    db.shopDao().insertWarehouseItem(WarehouseEntity(p2.toInt(), 5))
                }
                // Перезапрашиваем после заполнения
                val newProducts = withContext(Dispatchers.IO) { db.shopDao().getAllProducts() }
                updateProductList(newProducts)
            } else {
                updateProductList(dbProducts)
            }
        }

        adapter = ProductAdapter(products) { addToCart(it) }
        rv.adapter = adapter

        btnOpenCart.setOnClickListener { showCartDialog() }
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCheckoutBottom).setOnClickListener { checkout() }
    }

    private fun updateProductList(dbProducts: List<ProductEntity>) {
        products.clear()
        products.addAll(dbProducts.map { Product(it.id, it.name, it.description, it.price) })
        adapter.notifyDataSetChanged()
    }

    private fun addToCart(product: Product) {
        val existing = cartItems.find { it.product.id == product.id }
        if (existing != null) existing.quantity++ else cartItems.add(CartItem(product, 1))
        updateCartText()
    }

    private fun updateCartText() {
        btnOpenCart.text = "Корзина (${cartItems.sumOf { it.quantity }})"
    }

    private fun showCartDialog() {
        if (cartItems.isEmpty()) return
        val itemsText = StringBuilder()
        var total = 0
        for (item in cartItems) {
            val sum = item.product.price * item.quantity
            total += sum
            itemsText.append("${item.product.name} x${item.quantity} = $sum ₽\n")
        }
        AlertDialog.Builder(this).setTitle("Корзина").setMessage("$itemsText\nИТОГО: $total ₽")
            .setPositiveButton("Очистить") { _, _ -> cartItems.clear(); updateCartText() }
            .setNegativeButton("Закрыть", null).show()
    }

    private fun checkout() {
        if (cartItems.isEmpty()) return
        val total = cartItems.sumOf { it.product.price * it.quantity }

        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                // 1. Создаем пользователя (или берем существующего).
                // Для примера создаем клиента "Иванов И.И." и получаем его ID из БД.
                val userId = db.shopDao().insertUser(
                    UserEntity(name = "Иванов И.И.", phone = "+79990000000")
                )

                // 2. Создаем заказ с привязкой к пользователю (userId)
                db.shopDao().insertOrder(
                    OrderEntity(
                        userId = userId.toInt(), // Передаем ID пользователя
                        totalPrice = total,
                        status = "PROCESSING" // Статус должен совпадать с enum (PROCESSING)
                    )
                )

                // 3. Списываем товары со склада
                for (item in cartItems) {
                    val currentQty = db.shopDao().getQuantity(item.product.id) ?: 0
                    val newQty = (currentQty - item.quantity).coerceAtLeast(0)
                    db.shopDao().updateQuantity(item.product.id, newQty)
                }
            }

            AlertDialog.Builder(this@ShopActivity)
                .setTitle("Успешно!")
                .setMessage("Заказ оформлен на $total ₽.\nТовары списаны со склада.")
                .setPositiveButton("ОК") { _, _ ->
                    cartItems.clear()
                    updateCartText()
                    finish()
                }.show()
        }
    }
}