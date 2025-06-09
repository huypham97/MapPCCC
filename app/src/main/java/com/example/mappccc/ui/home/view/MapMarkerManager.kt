package com.example.mappccc.ui.home.view

import android.R.attr.type
import android.content.Context
import android.location.Location
import com.example.mappccc.R
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.ui.home.model.MarkerInfo
import com.example.mappccc.ui.home.model.MarkerType
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.bitmapDescriptorFromVector
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions

/**
 * Manages markers on Google Map, especially those related to data layers.
 * This class is responsible for adding, removing, and updating markers on the map without MainFragment needing to know the details.
 *
 * @param context The application context, needed to load marker icons.
 */
class MapMarkerManager(
    private val context: Context
) {
    // Single source of truth for ALL markers - organized by type and ID
    private val allMarkers = mutableMapOf<String, MarkerInfo>()

    // Quick access maps for efficient lookups
    private val layerMarkers =
        mutableMapOf<String, MutableSet<String>>() // layerId -> set of marker keys
    private var selectedLayerMarkerId: String? = null
    private var selectedLocationMarkerId: String? = null
    private var firePointMarkerId: String? = null

    // Default selected icon
    private val defaultSelectedIcon: BitmapDescriptor? by lazy { null }

    private var onSelectedLocationMarkerShouldBeCleared: (() -> Unit)? = null

    fun setOnSelectedLocationMarkerShouldBeClearedCallback(callback: () -> Unit) {
        onSelectedLocationMarkerShouldBeCleared = callback
    }

    /**
     * Generates unique marker key
     */
    private fun generateMarkerKey(type: MarkerType, identifier: String = ""): String {
        return "${type.tag}_${identifier}_${System.currentTimeMillis()}"
    }

    /**
     * Removes all markers of a specific type, optionally filtered by layer
     */
    fun clearMarkers(type: MarkerType? = null, layerId: String? = null) {
        val keysToRemove = when {
            type != null && layerId != null -> {
                // Clear specific layer markers
                layerMarkers[layerId]?.filter {
                    allMarkers[it]?.type == type
                }?.toSet() ?: emptySet()
            }

            type != null -> {
                // Clear all markers of specific type
                allMarkers.filterValues { it.type == type }.keys
            }

            layerId != null -> {
                // Clear all markers of specific layer
                layerMarkers[layerId] ?: emptySet()
            }

            else -> {
                // Clear all markers
                allMarkers.keys.toSet()
            }
        }

        keysToRemove.forEach { key ->
            removeMarkerByKey(key)
        }

        // Clean up layer reference if clearing specific layer
        layerId?.let { layerMarkers.remove(it) }

        Logger.d(TAG, "Cleared ${keysToRemove.size} markers (type: $type, layerId: $layerId)")
    }

    /**
     * Removes specific marker by key
     */
    private fun removeMarkerByKey(key: String) {
        allMarkers[key]?.let { markerInfo ->
            // Clean up references
            when (markerInfo.type) {
                MarkerType.LAYER_POINT -> {
                    if (selectedLayerMarkerId == key) selectedLayerMarkerId = null
                    markerInfo.layerId?.let { layerId ->
                        layerMarkers[layerId]?.remove(key)
                    }
                }

                MarkerType.SELECTED_LOCATION -> {
                    if (selectedLocationMarkerId == key) selectedLocationMarkerId = null
                }

                MarkerType.FIRE_POINT -> {
                    if (firePointMarkerId == key) firePointMarkerId = null
                }
            }

            // Remove from map
            markerInfo.marker.remove()
            allMarkers.remove(key)
        }
    }

    /**
     * Legacy method - clears markers for specific layer
     */
    fun clearMarkersForLayer(layerTypeId: String) {
        clearMarkers(type = MarkerType.LAYER_POINT, layerId = layerTypeId)
    }

    /**
     * Shows points for a specific layer
     */
    fun showPointsForLayer(
        googleMap: GoogleMap?,
        layerTypeId: String,
        points: List<MapPointDomainEntity>,
    ) {
        Logger.d(TAG, "Showing ${points.size} points for layer: $layerTypeId")

        // Clear existing markers for this layer
        clearMarkersForLayer(layerTypeId)

        // Initialize layer marker set
        layerMarkers[layerTypeId] = mutableSetOf()

        // Add new markers
        points.forEach { point ->
            val latLng = LatLng(point.latitude, point.longitude)
            val originalIcon = bitmapDescriptorFromVector(context, point.iconPoi)

            val markerKey =
                generateMarkerKey(MarkerType.LAYER_POINT, "${layerTypeId}_${point.name}")

            val markerOptions = com.google.android.gms.maps.model.MarkerOptions()
                .position(latLng)
                .title(point.name ?: "")
                .snippet("Type: ${point.type}")
                .icon(originalIcon)

            googleMap?.addMarker(markerOptions)?.let { marker ->
                marker.tag = markerKey // Use key as tag for quick lookup

                val markerInfo = MarkerInfo(
                    type = MarkerType.LAYER_POINT,
                    marker = marker,
                    originalIcon = originalIcon,
                    mapPoint = point,
                    layerId = layerTypeId
                )

                allMarkers[markerKey] = markerInfo
                layerMarkers[layerTypeId]?.add(markerKey)
            }
        }
    }

    /**
     * Adds a single marker of any type
     */
    fun addMarker(
        type: MarkerType,
        position: LatLng,
        title: String? = null,
        snippet: String? = null,
        icon: BitmapDescriptor? = null,
        mapPoint: MapPointDomainEntity? = null,
        layerId: String? = null,
        googleMap: GoogleMap?,
    ): String? {
        // Check constraints
        when (type) {
            MarkerType.FIRE_POINT -> {
                if (hasFirePointMarker()) return null // Only one fire point allowed
            }

            MarkerType.SELECTED_LOCATION -> {
                // Remove existing selected location marker
                selectedLocationMarkerId?.let { removeMarkerByKey(it) }
            }

            MarkerType.LAYER_POINT -> {
                // Layer markers should use showPointsForLayer method
            }
        }

        val markerKey = generateMarkerKey(type, layerId ?: "")

        val markerOptions = MarkerOptions()
            .position(position)

        title?.let { markerOptions.title(it) }
        snippet?.let { markerOptions.snippet(it) }
        icon?.let { markerOptions.icon(it) }

        return googleMap?.addMarker(markerOptions)?.let { marker ->
            marker.tag = markerKey

            val markerInfo = MarkerInfo(
                type = type,
                marker = marker,
                originalIcon = icon,
                mapPoint = mapPoint,
                layerId = layerId
            )

            allMarkers[markerKey] = markerInfo

            // Update type-specific references
            when (type) {
                MarkerType.SELECTED_LOCATION -> selectedLocationMarkerId = markerKey
                MarkerType.FIRE_POINT -> firePointMarkerId = markerKey
                MarkerType.LAYER_POINT -> {
                    layerId?.let { id ->
                        layerMarkers.getOrPut(id) { mutableSetOf() }.add(markerKey)
                    }
                }
            }

            markerKey
        }
    }

    /**
     * Legacy method - removes specific marker
     */
    fun removeMarker(marker: Marker?) {
        if (marker == null) return

        val markerKey = marker.tag as? String ?: return
        removeMarkerByKey(markerKey)
    }

    /**
     * Handles marker click events with unified approach
     */
    fun handleMarkerClick(
        marker: Marker,
        onLayerMarkerClicked: (MapPointDomainEntity) -> Unit,
        onFirePointMarkerClicked: (LatLng) -> Unit,
    ): Boolean {
        val markerKey = marker.tag as? String ?: return false
        val markerInfo = allMarkers[markerKey] ?: return false

        return when (markerInfo.type) {
            MarkerType.LAYER_POINT -> {
                markerInfo.mapPoint?.let { mapPoint ->
                    // Reset previously selected marker
                    resetSelectedMarker()
                    onSelectedLocationMarkerShouldBeCleared?.invoke()

                    // Set new selected marker
                    selectedLayerMarkerId = markerKey
                    markerInfo.updateIcon(defaultSelectedIcon)

                    onLayerMarkerClicked(mapPoint)
                }
                true
            }

            MarkerType.FIRE_POINT -> {
                // Reset previously selected marker
                resetSelectedMarker()
                onSelectedLocationMarkerShouldBeCleared?.invoke()

                // Get fire point information
                val position = marker.position

                Logger.d(TAG, "Fire point marker clicked at: $position")
                onFirePointMarkerClicked(position)
                true
            }

            else -> false
        }
    }

    /**
     * Resets the currently selected layer marker
     */
    fun resetSelectedMarker() {
        selectedLayerMarkerId?.let { key ->
            allMarkers[key]?.restoreOriginalIcon()
            selectedLayerMarkerId = null
        }
    }

    /**
     * Fire point specific methods
     */
    fun addFirePointMarker(position: LatLng, googleMap: GoogleMap?): Boolean {
        val fireIcon = bitmapDescriptorFromVector(context, R.drawable.ic_fire_point)

        return addMarker(
            type = MarkerType.FIRE_POINT,
            position = position,
            title = "Điểm cháy",
            snippet = "Cần được dập tắt",
            icon = fireIcon,
            googleMap = googleMap,
        ) != null
    }

    fun removeFirePointMarker() {
        firePointMarkerId?.let { removeMarkerByKey(it) }
    }

    fun hasFirePointNearLocation(position: LatLng, tolerance: Float = 50f): Boolean {
        return firePointMarkerId?.let { key ->
            allMarkers[key]?.marker?.let { marker ->
                val markerPos = marker.position
                val distance = FloatArray(1)
                Location.distanceBetween(
                    position.latitude, position.longitude,
                    markerPos.latitude, markerPos.longitude,
                    distance
                )
                distance[0] <= tolerance
            }
        } == true
    }

    fun hasFirePointMarker(): Boolean = firePointMarkerId != null

    /**
     * Utility methods for getting marker information
     */
    fun getMarkerInfo(markerKey: String): MarkerInfo? = allMarkers[markerKey]

    fun getMarkersByType(type: MarkerType): List<MarkerInfo> {
        return allMarkers.values.filter { it.type == type }
    }

    fun getMarkersByLayer(layerId: String): List<MarkerInfo> {
        return layerMarkers[layerId]?.mapNotNull { allMarkers[it] } ?: emptyList()
    }

    fun getTotalMarkerCount(): Int = allMarkers.size

    fun getMarkerCountByType(type: MarkerType): Int {
        return allMarkers.values.count { it.type == type }
    }

    /**
     * Debug method to log current marker state
     */
    fun logMarkerState() {
        Logger.d(TAG, "=== Marker State ===")
        Logger.d(TAG, "Total markers: ${allMarkers.size}")
        MarkerType.values().forEach { type ->
            val count = getMarkerCountByType(type)
            Logger.d(TAG, "${type.name}: $count markers")
        }
        Logger.d(TAG, "Layer markers: ${layerMarkers.keys}")
        Logger.d(TAG, "Selected layer: $selectedLayerMarkerId")
        Logger.d(TAG, "Selected location: $selectedLocationMarkerId")
        Logger.d(TAG, "Fire point: $firePointMarkerId")
        Logger.d(TAG, "==================")
    }
}