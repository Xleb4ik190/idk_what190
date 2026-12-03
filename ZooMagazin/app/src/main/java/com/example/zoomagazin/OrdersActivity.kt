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

class OrdersActivity : BaseActivity() {

    private lateinit var db: AppDatabase
    private val orders = mutableListOf<Order>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_orders)

        db = AppDatabase.getDatabase(this)
        findViewById<TextView>(R.id.tvTitle).text = "Заказы"
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        val rv = findViewById<RecyclerView>(R.id.rvOrders)
        rv.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        loadOrdersFromDb()
    }

    private fun loadOrdersFromDb() {
        lifecycleScope.launch {
            // Используем новый метод с JOIN, который сразу отдает имя клиента
            val dbOrders = withContext(Dispatchers.IO) { db.shopDao().getAllOrdersWithUserNames() }

            orders.clear()
            for (o in dbOrders) {
                // Безопасно конвертируем строку из БД в наш enum
                val statusEnum = try { OrderStatus.valueOf(o.status) } catch (e: Exception) { OrderStatus.PROCESSING }

                // Передаем userName, полученный из таблицы users
                orders.add(Order(o.id, o.userName, o.totalPrice, statusEnum, "Заказ из БД"))
            }

            val adapter = OrderAdapter(orders) { showOrderDetails(it) }
            findViewById<RecyclerView>(R.id.rvOrders).adapter = adapter
        }
    }

    private fun showOrderDetails(order: Order) {
        AlertDialog.Builder(this)
            .setTitle("Заказ #${order.id}")
            // Здесь order.customerName теперь содержит реальное имя пользователя из БД
            .setMessage("Клиент: ${order.customerName}\nСумма: ${order.totalPrice} ₽\nСтатус: ${order.status.title}")
            .setPositiveButton("Завершить") { _, _ ->
                updateStatusInDb(order.id, OrderStatus.COMPLETED)
            }
            .setNegativeButton("Отменить") { _, _ ->
                updateStatusInDb(order.id, OrderStatus.CANCELLED)
            }
            .setNeutralButton("Закрыть", null)
            .show()
    }

    private fun updateStatusInDb(orderId: Int, status: OrderStatus) {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) { db.shopDao().updateOrderStatus(orderId, status.name) }
            Toast.makeText(this@OrdersActivity, "Статус обновлен", Toast.LENGTH_SHORT).show()
            loadOrdersFromDb()
        }
    }
}