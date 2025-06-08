package com.example.mappccc.ui.home.model

import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.Marker

data class MarkerInfo(
    val type: MarkerType,
    val marker: Marker,
    val originalIcon: BitmapDescriptor? = null,
    val mapPoint: MapPointDomainEntity? = null,
    val layerId: String? = null // For layer markers
) {
    fun updateIcon(icon: BitmapDescriptor?) {
        marker.setIcon(icon)
    }

    fun restoreOriginalIcon() {
        originalIcon?.let { marker.setIcon(it) }
    }
}