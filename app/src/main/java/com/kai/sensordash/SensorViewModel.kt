package com.kai.sensordash

import android.app.Application
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.AndroidViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.ArrayDeque

data class SensorReading(val timestamp: Long, val values: FloatArray)

data class SensorData(
    val gyro: List<SensorReading> = emptyList(),
    val accel: List<SensorReading> = emptyList(),
    val light: List<SensorReading> = emptyList(),
    val pressure: List<SensorReading> = emptyList(),
    val magnetic: List<SensorReading> = emptyList(),
    val isRecording: Boolean = false
)

class SensorViewModel(application: Application) : AndroidViewModel(application), SensorEventListener {

    private val sensorManager = application.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    private val _sensorData = MutableStateFlow(SensorData())
    val sensorData: StateFlow<SensorData> = _sensorData.asStateFlow()

    // Ringbuffer: letzte 60 Messwerte pro Sensor
    private val maxReadings = 60
    private val gyroBuffer = ArrayDeque<SensorReading>(maxReadings)
    private val accelBuffer = ArrayDeque<SensorReading>(maxReadings)
    private val lightBuffer = ArrayDeque<SensorReading>(maxReadings)
    private val pressureBuffer = ArrayDeque<SensorReading>(maxReadings)
    private val magneticBuffer = ArrayDeque<SensorReading>(maxReadings)

    private val recordingBuffer = mutableListOf<Pair<String, SensorReading>>()

    init {
        registerSensors()
    }

    private fun registerSensors() {
        listOf(
            Sensor.TYPE_GYROSCOPE,
            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_LIGHT,
            Sensor.TYPE_PRESSURE,
            Sensor.TYPE_MAGNETIC_FIELD
        ).forEach { type ->
            sensorManager.getDefaultSensor(type)?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
            }
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val reading = SensorReading(System.currentTimeMillis(), event.values.copyOf())

        val buffer = when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> gyroBuffer
            Sensor.TYPE_ACCELEROMETER -> accelBuffer
            Sensor.TYPE_LIGHT -> lightBuffer
            Sensor.TYPE_PRESSURE -> pressureBuffer
            Sensor.TYPE_MAGNETIC_FIELD -> magneticBuffer
            else -> return
        }

        if (buffer.size >= maxReadings) buffer.pollFirst()
        buffer.addLast(reading)

        if (_sensorData.value.isRecording) {
            val sensorName = when (event.sensor.type) {
                Sensor.TYPE_GYROSCOPE -> "gyro"
                Sensor.TYPE_ACCELEROMETER -> "accel"
                Sensor.TYPE_LIGHT -> "light"
                Sensor.TYPE_PRESSURE -> "pressure"
                Sensor.TYPE_MAGNETIC_FIELD -> "magnetic"
                else -> "unknown"
            }
            recordingBuffer.add(sensorName to reading)
        }

        _sensorData.value = _sensorData.value.copy(
            gyro = gyroBuffer.toList(),
            accel = accelBuffer.toList(),
            light = lightBuffer.toList(),
            pressure = pressureBuffer.toList(),
            magnetic = magneticBuffer.toList()
        )
    }

    override fun onAccuracyChanged(sensor: Sensor, accuracy: Int) {}

    fun startRecording() {
        recordingBuffer.clear()
        _sensorData.value = _sensorData.value.copy(isRecording = true)
    }

    fun stopRecordingAndExport(context: Context): File? {
        _sensorData.value = _sensorData.value.copy(isRecording = false)
        if (recordingBuffer.isEmpty()) return null

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(context.getExternalFilesDir(null), "sensordash_$timestamp.csv")

        file.bufferedWriter().use { writer ->
            writer.write("timestamp,sensor,x,y,z\n")
            recordingBuffer.forEach { (name, reading) ->
                val vals = reading.values
                val x = vals.getOrElse(0) { 0f }
                val y = vals.getOrElse(1) { 0f }
                val z = vals.getOrElse(2) { 0f }
                writer.write("${reading.timestamp},$name,$x,$y,$z\n")
            }
        }
        return file
    }

    override fun onCleared() {
        sensorManager.unregisterListener(this)
        super.onCleared()
    }
}
