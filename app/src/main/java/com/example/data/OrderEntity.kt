package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val customerPhone: String,
    val deliveryAddress: String,
    val itemsDescription: String,
    val totalAmount: Double,
    val paymentMethod: String, // telebirr, cbe_birr, cash_on_delivery
    val transactionId: String,
    val paymentStatus: String, // pending, approved, rejected
    val timestamp: Long = System.currentTimeMillis()
)
