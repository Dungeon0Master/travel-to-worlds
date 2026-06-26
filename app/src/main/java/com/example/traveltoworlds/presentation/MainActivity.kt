package com.example.traveltoworlds.presentation

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material3.AppScaffold
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import com.example.traveltoworlds.presentation.theme.TravelToWorldsTheme
import com.google.android.gms.tasks.Tasks
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager

    private var heartRateSensor: Sensor? = null
    private var accelSensor: Sensor? = null
    private var gyroSensor: Sensor? = null

    // Estados que se muestran en pantalla, se actualizan automáticamente
    private var heartRateValue = mutableStateOf("--")
    private var accelValue = mutableStateOf("--")
    private var gyroValue = mutableStateOf("--")

    // Comunicación con el celular
    private val PAYLOAD_PATH = "/SENSOR_DATA"
    private var nodeID: String? = null
    private val scope = CoroutineScope(Dispatchers.Default)
    private var lastSentTime = 0L
    private val SEND_INTERVAL_MS = 2000L // enviar cada 2 segundos máximo

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        heartRateSensor = sensorManager.getDefaultSensor(Sensor.TYPE_HEART_RATE)
        accelSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        gyroSensor = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

        getConnectedNode()

        setContent {
            WearApp(
                heartRate = heartRateValue.value,
                accel = accelValue.value,
                gyro = gyroValue.value
            )
        }
    }

    override fun onResume() {
        super.onResume()
        heartRateSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        accelSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        gyroSensor?.also {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return
        when (event.sensor?.type) {
            Sensor.TYPE_HEART_RATE -> {
                heartRateValue.value = event.values[0].toString()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                accelValue.value = "x:%.1f y:%.1f z:%.1f".format(x, y, z)
            }
            Sensor.TYPE_GYROSCOPE -> {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                gyroValue.value = "x:%.1f y:%.1f z:%.1f".format(x, y, z)
            }
        }
        maybeSendData()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // No se necesita por ahora
    }

    // Busca el celular conectado y guarda su nodeID
    private fun getConnectedNode() {
        scope.launch {
            try {
                val nodes = Tasks.await(Wearable.getNodeClient(this@MainActivity).connectedNodes)
                for (node in nodes) {
                    nodeID = node.id
                    Log.d("WEAR", "Nodo conectado: ${node.id} - ${node.displayName}")
                }
            } catch (e: Exception) {
                Log.d("WEAR", "Error obteniendo nodos: ${e.message}")
            }
        }
    }

    // Envía las lecturas actuales al celular, con un mínimo de tiempo entre envíos
    private fun maybeSendData() {
        val now = System.currentTimeMillis()
        if (now - lastSentTime < SEND_INTERVAL_MS) return
        lastSentTime = now

        val node = nodeID
        if (node == null) {
            getConnectedNode()
            return
        }

        val payload = "BPM:${heartRateValue.value}|ACCEL:${accelValue.value}|GYRO:${gyroValue.value}"

        Wearable.getMessageClient(this)
            .sendMessage(node, PAYLOAD_PATH, payload.toByteArray())
            .addOnSuccessListener {
                Log.d("WEAR", "Datos enviados: $payload")
            }
            .addOnFailureListener { e ->
                Log.d("WEAR", "Error al enviar: ${e.message}")
            }
    }
}

@Composable
fun WearApp(heartRate: String, accel: String, gyro: String) {
    TravelToWorldsTheme {
        AppScaffold {
            ScreenScaffold { contentPadding ->
                Column(
                    modifier = Modifier.fillMaxSize().padding(top = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("BPM: $heartRate")
                    Text("Accel: $accel")
                    Text("Gyro: $gyro")
                }
            }
        }
    }
}