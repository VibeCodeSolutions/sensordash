package com.kai.sensordash

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import com.kai.sensordash.ui.SensorDashScreen
import com.kai.sensordash.ui.theme.SensorDashTheme

class MainActivity : ComponentActivity() {

    private val viewModel: SensorViewModel by viewModels()

    private val notificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* Permission granted or denied, app works either way */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            SensorDashTheme {
                SensorDashScreen(viewModel = viewModel)
            }
        }
    }

    fun startRecordingService() {
        startForegroundService(Intent(this, RecordingService::class.java))
    }

    fun stopRecordingService() {
        stopService(Intent(this, RecordingService::class.java))
    }
}
