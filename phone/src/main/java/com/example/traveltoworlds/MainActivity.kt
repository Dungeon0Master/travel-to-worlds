package com.example.traveltoworlds

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.traveltoworlds.ui.theme.TravelToWorldsTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            TravelToWorldsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SensorScreen(
                        modifier = Modifier.padding(innerPadding),
                        context = this
                    )
                }
            }
        }
    }
}

@Composable
fun SensorScreen(modifier: Modifier = Modifier, context: android.content.Context) {
    var readings by remember { mutableStateOf(listOf<SensorReading>()) }

    // Refresca la lista de la BD cada 3 segundos
    LaunchedEffect(Unit) {
        while (true) {
            val db = AppDatabase.getInstance(context)
            readings = db.sensorReadingDao().getAll()
            delay(3000)
        }
    }

    Column(modifier = modifier.padding(16.dp)) {
        Text("Lecturas recibidas del reloj:", fontSize = 16.sp)
        Text("Total guardadas: ${readings.size}")
        readings.take(5).forEach { r ->
            Text("BPM: ${r.heartRate} | ${r.accel} | ${r.gyro}")
        }
    }
}