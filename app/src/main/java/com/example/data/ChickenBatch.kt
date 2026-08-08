package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chicken_batches")
data class ChickenBatch(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val breed: String,
    val count: Int,
    val ageWeeks: Int,
    val dailyFeedKg: Double,
    val healthStatus: String, // health_good, health_monitoring, health_critical
    val vaccinationDate: String, // formatted date string
    val totalMortality: Int = 0
)
