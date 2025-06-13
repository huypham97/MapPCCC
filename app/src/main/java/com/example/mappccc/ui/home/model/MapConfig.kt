package com.example.mappccc.ui.home.model

data class MapConfig(
    val isZoomControlsEnabled: Boolean = false,
    val isCompassEnabled: Boolean = false,
    val isMyLocationButtonEnabled: Boolean = false,
    val isMapToolbarEnabled: Boolean = false,
    val isScrollGesturesEnabled: Boolean = true,
    val isZoomGesturesEnabled: Boolean = true,
    val isTiltGesturesEnabled: Boolean = true,
    val isRotateGesturesEnabled: Boolean = true,
    val defaultZoomLevel: Float = 15f,
    val minZoomLevel: Float = 6.0f,
    val maxZoomLevel: Float = 20.0f,
)