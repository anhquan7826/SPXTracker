package com.mochizou.spxtracker

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.mochizou.spxtracker.ui.theme.SPXTrackerTheme

class MainActivity : ComponentActivity() {
    companion object {
        val TAG = MainActivity::class.simpleName
    }

    private val requestNotificationPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        Log.i(TAG, "Permission granted: $granted")
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }
        if (ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    fun onStartTracking(shippingId: String, minutes: Int) {
        val intent = Intent(
            this, TrackingService::class.java
        ).apply {
            putExtra(
                TrackingService.EXTRA_SHIPMENT_ID, shippingId
            )
            putExtra(
                TrackingService.EXTRA_INTERVAL_MINUTES, minutes
            )
        }
        ContextCompat.startForegroundService(this, intent)
        Log.i(TAG, "Started tracking service")
    }

    fun onStopTracking() {
        stopService(
            Intent(
                this, TrackingService::class.java
            )
        )
        Log.i(TAG, "Stopped tracking service")
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestNotificationPermissionIfNeeded()
        enableEdgeToEdge()
        setContent {
            SPXTrackerTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        TrackingScreen(
                            { shippingId, minutes ->
                                onStartTracking(
                                    shippingId,
                                    minutes
                                )
                            },
                            { onStopTracking() })
                    }
                }
            }
        }
    }
}

@Composable
fun TrackingScreen(
    onStartTracking: (shippingId: String, intervalMinutes: Int) -> Unit, onStopTracking: () -> Unit
) {
    var shippingId by rememberSaveable {
        mutableStateOf("")
    }

    var intervalMinutes by rememberSaveable {
        mutableStateOf("5")
    }

    var refreshTrigger by remember {
        mutableIntStateOf(0)
    }

    val isRunning by TrackingService.TrackingState.isRunning.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        OutlinedTextField(
            value = shippingId,
            onValueChange = {
                shippingId = it
            },
            enabled = !isRunning,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text("Enter SPX shipping ID")
            })

        Row(
            modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Check every", modifier = Modifier.padding(end = 8.dp)
            )

            OutlinedTextField(
                value = intervalMinutes,
                enabled = !isRunning,
                onValueChange = { value ->

                    if (value.all { it.isDigit() }) {
                        intervalMinutes = value
                    }

                },
                modifier = Modifier.width(140.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                trailingIcon = {
                    Text("minutes")
                })
        }

        Button(
            onClick = {

                if (isRunning) {

                    onStopTracking()

                } else {

                    val minutes = intervalMinutes.toIntOrNull() ?: 5

                    onStartTracking(
                        shippingId, minutes
                    )
                }

                refreshTrigger++

            }) {
            Text(
                if (isRunning) "Stop"
                else "Start"
            )
        }
    }
}