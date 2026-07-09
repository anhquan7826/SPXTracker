package com.mochizou.spxtracker

import android.content.Context

class TrackingStore(
    context: Context
) {

    companion object {
        private const val PREF_NAME = "tracking_store"
    }

    private val prefs = context.getSharedPreferences(
        PREF_NAME, Context.MODE_PRIVATE
    )

    fun getLatestTrackingCode(
        shipmentId: String
    ): String? {

        return prefs.getString(
            shipmentId, null
        )
    }

    fun saveLatestTrackingCode(
        shipmentId: String, trackingCode: String
    ) {

        prefs.edit().putString(
                shipmentId, trackingCode
            ).apply()
    }
}