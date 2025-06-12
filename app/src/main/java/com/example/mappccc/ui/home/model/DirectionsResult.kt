package com.example.mappccc.ui.home.model

import com.google.android.gms.maps.model.LatLng

data class DirectionsResult(
    val routePoints: List<LatLng>,
    val distance: String,
    val duration: String,
)