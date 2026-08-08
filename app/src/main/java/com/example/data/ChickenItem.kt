package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chicken_items")
data class ChickenItem(
    @PrimaryKey val id: String,
    val breedKey: String, // references localization keys
    val descKey: String,
    val price: Double,
    val stockQuantity: Int,
    val ageWeeks: Int,
    val weightKg: Double
)
