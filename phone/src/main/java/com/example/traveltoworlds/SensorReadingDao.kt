package com.example.traveltoworlds

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface SensorReadingDao {
    @Insert
    suspend fun insert(reading: SensorReading)

    @Query("SELECT * FROM sensor_readings ORDER BY timestamp DESC")
    suspend fun getAll(): List<SensorReading>
}