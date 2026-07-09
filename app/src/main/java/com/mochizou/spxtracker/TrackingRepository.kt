package com.mochizou.spxtracker

class TrackingRepository(
    private val api: SpxApi
) {

    suspend fun getTracking(
        trackingNumber: String
    ): TrackingInfo {

        val response = api.getTracking(trackingNumber)

        val info = response.data?.sls_tracking_info ?: throw Exception(
            "No tracking info"
        )

        return TrackingInfo(
            sls_tn = info.sls_tn,
            client_order_id = info.client_order_id,
            receiver_name = info.receiver_name,
            receiver_type_name = info.receiver_type_name,

            records = info.records?.sortedBy {
                    it.actual_time
                } ?: emptyList(),

            isInstant_order = info.is_instant_order ?: false,

            is_shopee_market_order = info.is_shopee_market_order ?: false)
    }
}