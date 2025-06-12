package com.example.mappccc.data.model.request

data class DirectionsRequest(
    val originLat: String,
    val originLng: String,
    val destLng: String,
    val destLat: String,
)
