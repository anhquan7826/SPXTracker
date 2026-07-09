package com.mochizou.spxtracker

import android.Manifest
import android.app.Notification
import android.app.Service
import android.content.Intent
import android.content.pm.PackageManager
import android.os.IBinder
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class TrackingService : Service() {

    companion object {
        const val FOREGROUND_CHANNEL_ID = "tracking_foreground"

        const val EVENT_CHANNEL_ID = "tracking_events"

        const val EXTRA_SHIPMENT_ID = "shipment_id"

        const val EXTRA_INTERVAL_MINUTES = "interval_minutes"
    }

    object TrackingState {

        private val _isRunning =
            MutableStateFlow(false)

        val isRunning: StateFlow<Boolean> =
            _isRunning

        fun setRunning(running: Boolean) {
            _isRunning.value = running
        }
    }

    private val serviceScope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO
    )

    private var checkJob: Job? = null

    private lateinit var repository: TrackingRepository
    private lateinit var store: TrackingStore
    private lateinit var checker: ShipmentChecker

    override fun onCreate() {
        super.onCreate()

        TrackingState.setRunning(true)

        repository = TrackingRepository(
            RetrofitProvider.api
        )

        store = TrackingStore(this)

        checker = ShipmentChecker(
            repository, store
        )
        Log.i("TrackingService", "service created")
    }

    override fun onDestroy() {

        checkJob?.cancel()

        serviceScope.cancel()

        TrackingState.setRunning(false)

        super.onDestroy()
        Log.i("TrackingService", "service destroyed")
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? = null

    override fun onStartCommand(
        intent: Intent?, flags: Int, startId: Int
    ): Int {

        val shipmentId = intent?.getStringExtra(
            EXTRA_SHIPMENT_ID
        ) ?: return START_NOT_STICKY

        val intervalMinutes = intent.getIntExtra(
            EXTRA_INTERVAL_MINUTES, 5
        )

        startForeground(
            1, createForegroundNotification(
                shipmentId
            )
        )

        checkJob?.cancel()

        checkJob = serviceScope.launch {

            while (isActive) {

                try {
                    Log.i("TrackingService", "checking...")
                    val record = checker.check(
                        shipmentId
                    )

                    if (record != null) {
                        Log.i("TrackingService", "found new record")
                        showNotification(
                            title = record.tracking_name,

                            message = record.description.ifBlank {
                                record.tracking_code
                            }
                        )
                    } else {
                        Log.i("TrackingService", "no new record found")
                    }

                } catch (e: Exception) {

                    Log.e(
                        "TrackingService", "Check failed", e
                    )
                }

                delay(
                    (intervalMinutes * 60_000L).milliseconds
                )
            }
        }
        Log.i("TrackingService", "service started")
        return START_STICKY
    }

    private fun createForegroundNotification(
        shipmentId: String
    ): Notification {

        return NotificationCompat.Builder(
            this, FOREGROUND_CHANNEL_ID
        ).setSmallIcon(
            android.R.drawable.ic_popup_sync
        ).setContentTitle(
            "SPX Tracker"
        ).setContentText(
            "Tracking $shipmentId"
        ).setOngoing(true).build()
    }

    private fun showNotification(
        title: String, message: String
    ) {

        val notification = NotificationCompat.Builder(
            this, EVENT_CHANNEL_ID
        ).setSmallIcon(
            android.R.drawable.ic_dialog_info
        ).setContentTitle(title).setContentText(message).setStyle(
            NotificationCompat.BigTextStyle().bigText(message)
        ).setAutoCancel(true).build()

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e("TrackingService", "No permission")
            return
        }
        NotificationManagerCompat.from(this).notify(
            System.currentTimeMillis().toInt(), notification
        )
    }
}
