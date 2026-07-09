package com.mochizou.spxtracker

data class Location(
    val location_name: String? = null,
    val location_type_name: String? = null,
    val lng: String? = null,
    val lat: String? = null,
    val full_address: String? = null
)

data class TrackingRecord(
    val tracking_code: String,
    val tracking_name: String,
    val description: String,
    val display_flag: Int,
    val actual_time: Long,
    val reason_code: String? = null,
    val reason_desc: String? = null,
    val epod: String? = null,
    val current_location: Location? = null,
    val next_location: Location? = null,
    val display_flag_v2: Int? = null,
    val buyer_description: String? = null,
    val seller_description: String? = null,
    val milestone_code: Int? = null,
    val milestone_name: String? = null
)

data class TrackingInfo(
    val sls_tn: String? = null,
    val client_order_id: String? = null,
    val receiver_name: String? = null,
    val receiver_type_name: String? = null,
    val records: List<TrackingRecord> = emptyList(),
    val isInstant_order: Boolean = false,
    val is_shopee_market_order: Boolean = false,
)