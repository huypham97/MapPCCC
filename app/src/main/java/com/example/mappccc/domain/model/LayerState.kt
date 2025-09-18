package com.example.mappccc.domain.model

import com.example.mappccc.domain.entities.MapPointDomainEntity

/**
 * Domain model representing the state of a map layer
 */
data class LayerState(
    val isEnabled: Boolean = false,
    val points: List<MapPointDomainEntity> = emptyList(),
    val shouldClearMarkers: Boolean = false,
)

/**
 * Domain model representing navigation status
 */
enum class NavigationStatus {
    IDLE,
    CALCULATING_ROUTE,
    NAVIGATING,
    PAUSED,
    ARRIVED,
    ERROR
}

/**
 * Domain model for fire point management
 */
data class FirePoint(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val description: String? = null
)

/**
 * Domain model for selected location on map
 */
data class SelectedLocation(
    val latitude: Double,
    val longitude: Double,
    val title: String? = null,
    val description: String? = null
)