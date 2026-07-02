package com.example.traveltoworlds

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_readings")
data class SensorReading(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val heartRate: String,
    val accel: String,
    val gyro: String,
    val timestamp: Long = System.currentTimeMillis()
)
