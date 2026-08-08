package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FarmDao {
    // ChickenItems (Catalog)
    @Query("SELECT * FROM chicken_items")
    fun getAllCatalogItems(): Flow<List<ChickenItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCatalogItem(item: ChickenItem)

    @Update
    suspend fun updateCatalogItem(item: ChickenItem)

    @Query("UPDATE chicken_items SET stockQuantity = :quantity WHERE id = :id")
    suspend fun updateStock(id: String, quantity: Int)

    @Query("DELETE FROM chicken_items WHERE id NOT IN ('fresh_eggs', 'brown_eggs', 'white_eggs', 'hatching_eggs', 'broiler_chicken', 'day_old_chicks')")
    suspend fun cleanOldCatalogItems()

    // ChickenBatches (Farm Monitor)
    @Query("SELECT * FROM chicken_batches ORDER BY id DESC")
    fun getAllBatches(): Flow<List<ChickenBatch>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBatch(batch: ChickenBatch)

    @Update
    suspend fun updateBatch(batch: ChickenBatch)

    @Query("UPDATE chicken_batches SET totalMortality = totalMortality + :increment WHERE id = :id")
    suspend fun recordMortality(id: Int, increment: Int)

    @Query("DELETE FROM chicken_batches WHERE id = :id")
    suspend fun deleteBatch(id: Int)

    // Orders (Payment system & Admin)
    @Query("SELECT * FROM orders ORDER BY timestamp DESC")
    fun getAllOrders(): Flow<List<OrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: OrderEntity)

    @Query("UPDATE orders SET paymentStatus = :status WHERE id = :id")
    suspend fun updateOrderStatus(id: String, status: String)

    @Query("DELETE FROM orders WHERE id = :id")
    suspend fun deleteOrder(id: String)

    @Query("DELETE FROM chicken_items")
    suspend fun clearCatalogItems()

    @Query("DELETE FROM chicken_batches")
    suspend fun clearBatches()

    @Query("DELETE FROM orders")
    suspend fun clearOrders()
}
