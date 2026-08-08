package com.example.repository

import com.example.data.ChickenBatch
import com.example.data.ChickenItem
import com.example.data.FarmDao
import com.example.data.OrderEntity
import kotlinx.coroutines.flow.Flow

class FarmRepository(private val farmDao: FarmDao) {

    val allCatalogItems: Flow<List<ChickenItem>> = farmDao.getAllCatalogItems()
    val allBatches: Flow<List<ChickenBatch>> = farmDao.getAllBatches()
    val allOrders: Flow<List<OrderEntity>> = farmDao.getAllOrders()

    suspend fun insertCatalogItem(item: ChickenItem) {
        farmDao.insertCatalogItem(item)
    }

    suspend fun updateCatalogItem(item: ChickenItem) {
        farmDao.updateCatalogItem(item)
    }

    suspend fun updateStock(id: String, quantity: Int) {
        farmDao.updateStock(id, quantity)
    }

    suspend fun cleanOldCatalogItems() {
        farmDao.cleanOldCatalogItems()
    }

    suspend fun insertBatch(batch: ChickenBatch) {
        farmDao.insertBatch(batch)
    }

    suspend fun updateBatch(batch: ChickenBatch) {
        farmDao.updateBatch(batch)
    }

    suspend fun recordMortality(id: Int, increment: Int) {
        farmDao.recordMortality(id, increment)
    }

    suspend fun deleteBatch(id: Int) {
        farmDao.deleteBatch(id)
    }

    suspend fun insertOrder(order: OrderEntity) {
        farmDao.insertOrder(order)
    }

    suspend fun updateOrderStatus(id: String, status: String) {
        farmDao.updateOrderStatus(id, status)
    }

    suspend fun deleteOrder(id: String) {
        farmDao.deleteOrder(id)
    }

    suspend fun clearAllData() {
        farmDao.clearCatalogItems()
        farmDao.clearBatches()
        farmDao.clearOrders()
    }
}
