package com.example.zoomagazin

import android.content.Context
import androidx.room.*

// ================= СУЩНОСТИ (ТАБЛИЦЫ) =================

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String,
    val price: Int
)

@Entity(tableName = "warehouse")
data class WarehouseEntity(
    @PrimaryKey val productId: Int, // Связь 1 к 1 с товаром
    var quantity: Int
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customerName: String,
    val totalPrice: Int,
    val status: String,
    val date: Long = System.currentTimeMillis()
)

// ================= DAO (ЗАПРОСЫ) =================

@Dao
interface ShopDao {
    // ТОВАРЫ
    @Query("SELECT * FROM products")
    suspend fun getAllProducts(): List<ProductEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    // СКЛАД
    @Query("SELECT * FROM warehouse")
    suspend fun getAllWarehouseItems(): List<WarehouseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWarehouseItem(item: WarehouseEntity)

    @Query("SELECT quantity FROM warehouse WHERE productId = :productId")
    suspend fun getQuantity(productId: Int): Int?

    @Query("UPDATE warehouse SET quantity = :newQuantity WHERE productId = :productId")
    suspend fun updateQuantity(productId: Int, newQuantity: Int)

    // ЗАКАЗЫ
    @Query("SELECT * FROM orders ORDER BY date DESC")
    suspend fun getAllOrders(): List<OrderEntity>

    @Insert
    suspend fun insertOrder(order: OrderEntity): Long

    @Query("UPDATE orders SET status = :newStatus WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Int, newStatus: String)


}

// ================= БАЗА ДАННЫХ =================

@Database(
    entities = [ProductEntity::class, WarehouseEntity::class, OrderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun shopDao(): ShopDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "zoomagazin_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}