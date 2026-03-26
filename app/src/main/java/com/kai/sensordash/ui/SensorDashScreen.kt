package com.kai.sensordash.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.kai.sensordash.SensorData
import com.kai.sensordash.SensorReading
import com.kai.sensordash.SensorViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorDashScreen(viewModel: SensorViewModel) {
    val data by viewModel.sensorData.collectAsState()
    val context = LocalContext.current
    var exportMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("SensorDash") })
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                RecordingControls(
                    isRecording = data.isRecording,
                    onStart = { viewModel.startRecording() },
                    onStop = {
                        val file = viewModel.stopRecordingAndExport(context)
                        exportMessage = if (file != null) "Exportiert: ${file.name}" else "Keine Daten"
                    }
                )
                exportMessage?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
                }
            }
            item { SensorCard("Gyroskop (rad/s)", data.gyro) { it.values.getOrElse(0) { 0f } } }
            item { SensorCard("Beschleunigung (m/s²)", data.accel) { it.values.getOrElse(0) { 0f } } }
            item { SensorCard("Licht (lux)", data.light) { it.values.getOrElse(0) { 0f } } }
            item { SensorCard("Luftdruck (hPa)", data.pressure) { it.values.getOrElse(0) { 0f } } }
            item { SensorCard("Magnetfeld (µT)", data.magnetic) { it.values.getOrElse(0) { 0f } } }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun RecordingControls(
    isRecording: Boolean,
    onStart: () -> Unit,
    onStop: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isRecording) {
            Button(
                onClick = onStop,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text("Stop & Export CSV")
            }
            Text("Aufnahme laeuft...", color = MaterialTheme.colorScheme.error)
        } else {
            Button(onClick = onStart) {
                Text("Aufnahme starten")
            }
        }
    }
}

@Composable
private fun SensorCard(
    title: String,
    readings: List<SensorReading>,
    valueSelector: (SensorReading) -> Float
) {
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(readings) {
        if (readings.isNotEmpty()) {
            modelProducer.runTransaction {
                lineSeries { series(readings.map { valueSelector(it).toDouble() }) }
            }
        }
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(4.dp))
            if (readings.isEmpty()) {
                Text(
                    "Sensor nicht verfuegbar",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            } else {
                val latest = valueSelector(readings.last())
                Text(
                    "Aktuell: ${"%.3f".format(latest)}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(8.dp))
                CartesianChartHost(
                    chart = rememberCartesianChart(rememberLineCartesianLayer()),
                    modelProducer = modelProducer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                )
            }
        }
    }
}
