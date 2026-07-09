package com.mochizou.spxtracker

data class TrackingResponse(
    val data: TrackingData?
)

data class TrackingData(
    val sls_tracking_info: TrackingInfoDto?
)

data class TrackingInfoDto(
    val sls_tn: String?,
    val client_order_id: String?,
    val receiver_name: String?,
    val receiver_type_name: String?,
    val records: List<TrackingRecord>?,

    val is_instant_order: Boolean?,
    val is_shopee_market_order: Boolean?
)