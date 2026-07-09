package com.mochizou.spxtracker

import retrofit2.http.GET
import retrofit2.http.Query

interface SpxApi {

    @GET("shipment/order/open/order/get_order_info")
    suspend fun getTracking(
        @Query("spx_tn") trackingNumber: String,

        @Query("language_code") languageCode: String = "vi"
    ): TrackingResponse
}