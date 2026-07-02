package com.example.traveltoworlds


import android.util.Log
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WearDataService : WearableListenerService() {

    private val scope = CoroutineScope(Dispatchers.IO)

    override fun onMessageReceived(messageEvent: MessageEvent) {
        if (messageEvent.path == "/SENSOR_DATA") {
            val raw = String(messageEvent.data, Charsets.UTF_8)
            Log.d("PHONE", "Mensaje recibido: $raw")

            // Parsear el formato "BPM:xx|ACCEL:xx|GYRO:xx"
            val parts = raw.split("|")
            val bpm   = parts.getOrNull(0)?.removePrefix("BPM:")  ?: "--"
            val accel = parts.getOrNull(1)?.removePrefix("ACCEL:") ?: "--"
            val gyro  = parts.getOrNull(2)?.removePrefix("GYRO:")  ?: "--"

            val reading = SensorReading(
                heartRate = bpm,
                accel = accel,
                gyro = gyro
            )

            scope.launch {
                val db = AppDatabase.getInstance(applicationContext)
                db.sensorReadingDao().insert(reading)
                Log.d("PHONE", "Guardado en BD: $reading")
            }
        }
    }
}