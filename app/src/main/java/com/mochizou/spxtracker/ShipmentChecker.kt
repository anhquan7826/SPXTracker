package com.mochizou.spxtracker

import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class ShipmentChecker(
    private val repository: TrackingRepository, private val store: TrackingStore
) {

    suspend fun check(
        shipmentId: String
    ): TrackingRecord? {

        repeat(5) {

            try {

                val info = repository.getTracking(
                    shipmentId
                )

                val latestRecord = info.records.lastOrNull() ?: return null

                val oldTrackingCode = store.getLatestTrackingCode(
                    shipmentId
                )

                if (oldTrackingCode == null) {

                    store.saveLatestTrackingCode(
                        shipmentId, latestRecord.tracking_code
                    )

                    return latestRecord
                }

                if (oldTrackingCode != latestRecord.tracking_code) {

                    store.saveLatestTrackingCode(
                        shipmentId, latestRecord.tracking_code
                    )

                    return latestRecord
                }

                return null

            } catch (e: Exception) {

                e.printStackTrace()

                delay(1000.milliseconds)
            }
        }

        return null
    }
}