package com.example.chargingev.data

import com.squareup.moshi.Json

data class OcmPoiDto(
    @Json(name = "ID") val id: Long,
    @Json(name = "AddressInfo") val address: AddressInfo,
    @Json(name = "Connections") val connections: List<Connection> = emptyList()
) {
    data class AddressInfo(
        @Json(name = "Title") val title: String?,
        @Json(name = "Latitude") val lat: Double,
        @Json(name = "Longitude") val lon: Double
    )
    data class Connection(@Json(name = "PowerKW") val powerKw: Double?)
}