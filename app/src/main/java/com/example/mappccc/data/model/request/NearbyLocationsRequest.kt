package com.example.mappccc.data.model.request

import com.google.gson.annotations.SerializedName

data class NearbyLocationsRequest(
    @SerializedName("latitude")
    val latitude: Double,
    @SerializedName("longitude")
    val longitude: Double,
    @SerializedName("pageSize")
    val pageSize: Int,
    @SerializedName("type")
    val type: Int,
    @SerializedName("pageNumber")
    val pageNumber: Int,
)