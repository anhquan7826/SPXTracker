package com.mochizou.spxtracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.annotation.RequiresApi

class MainApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            createNotificationChannels()
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun createNotificationChannels() {

        val foregroundChannel =
            NotificationChannel(
                TrackingService.FOREGROUND_CHANNEL_ID,
                "Tracking Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Background shipment tracking service"
            }

        val eventChannel =
            NotificationChannel(
                TrackingService.EVENT_CHANNEL_ID,
                "Shipment Updates",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description =
                    "Shipment status updates"
            }

        val manager =
            getSystemService(
                NotificationManager::class.java
            )

        manager.createNotificationChannel(
            foregroundChannel
        )

        manager.createNotificationChannel(
            eventChannel
        )
    }
}