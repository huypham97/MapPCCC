package com.example.mappccc.ui.home.view

import android.content.Context
import android.location.Location
import com.example.mappccc.R
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.bitmapDescriptorFromVector
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker

/**
 * Manages markers on Google Map, especially those related to data layers.
 * This class is responsible for adding, removing, and updating markers on the map without MainFragment needing to know the details.
 *
 * @param googleMap The instance of GoogleMap.
 * @param context The application context, needed to load marker icons.
 */
class MapMarkerManager(
    private val googleMap: GoogleMap,
    private val context: Context
) {
    // Map to store markers for each layer type.
    // Key is the layer ID, Value is the list of Markers belonging to that layer.
    private val layerMarkers = mutableMapOf<String, MutableList<Marker>>()

    // Map to store original icons for markers (for restoring after selection)
    private val markerOriginalIcons = mutableMapOf<Marker, BitmapDescriptor?>()

    // Currently selected layer marker
    private var selectedLayerMarker: Marker? = null

    private var firePointMarker: Marker? = null

    // Default marker icon for selected state
    private val defaultSelectedIcon: BitmapDescriptor? by lazy {
        null
    }

    private var onSelectedLocationMarkerShouldBeCleared: (() -> Unit)? = null

    fun setOnSelectedLocationMarkerShouldBeClearedCallback(callback: () -> Unit) {
        onSelectedLocationMarkerShouldBeCleared = callback
    }

    /**
     * Removes all existing markers for a specific layer type from the map.
     *
     * @param layerTypeId The ID of the layer type for which markers should be removed.
     */
    fun clearMarkersForLayer(layerTypeId: String) {
        // Get the list of markers for this layerTypeId.
        layerMarkers[layerTypeId]?.let { markers ->
            if (markers.isNotEmpty()) {
                Logger.d(TAG, "Removing ${markers.size} markers for layer: $layerTypeId")
                // Remove each marker from the map.
                markers.forEach { marker ->
                    // Clean up selected marker reference if it's being removed
                    if (marker == selectedLayerMarker) {
                        selectedLayerMarker = null
                    }
                    // Remove from original icons map
                    markerOriginalIcons.remove(marker)
                    marker.remove()
                }
                markers.clear() // Clear all marker references from the list.
            } else {
                Logger.d(TAG, "No markers to clear for layer: $layerTypeId")
            }
        } ?: Logger.d(TAG, "No marker list found for layer: $layerTypeId")
    }

    /**
     * Displays a list of data points on the map for a specific layer type.
     * This method will remove existing markers for that layerTypeId before adding new ones.
     *
     * @param layerTypeId The ID of the layer type for which the points should be displayed.
     * @param points The list of MapPointDomainEntity to be displayed as markers.
     */
    fun showPointsForLayer(layerTypeId: String, points: List<MapPointDomainEntity>) {
        Logger.d(TAG, "Showing ${points.size} points for layer: $layerTypeId")

        // Remove existing markers for this layer before adding new ones to avoid duplicates.
        clearMarkersForLayer(layerTypeId)

        // Initialize the marker list for this layer if it doesn't exist.
        if (layerMarkers[layerTypeId] == null) {
            layerMarkers[layerTypeId] = mutableListOf()
        }

        // Add new markers for each data point.
        points.forEach { point ->
            val latLng = LatLng(point.latitude, point.longitude)
            val originalIcon = bitmapDescriptorFromVector(context, point.iconPoi)
            val markerOptions = com.google.android.gms.maps.model.MarkerOptions()
                .position(latLng)
                .title(point.name ?: "")
                .snippet("Type: ${point.type}")
                .icon(originalIcon) // Use custom icon.

            // Add marker to the map and store the reference.
            val marker = googleMap.addMarker(markerOptions)
            marker?.let {
                layerMarkers[layerTypeId]?.add(it)
                markerOriginalIcons[it] = originalIcon
                it.tag = MarkerData(MARKER_TAG_LAYER_POINT, point)
            }
        }
    }

    /**
     * Adds a single marker to the map.
     *
     * @param position The LatLng coordinates of the marker.
     * @param title The title of the marker (displayed on click).
     * @param snippet The snippet of the marker (additional information).
     * @param icon Custom icon for the marker.
     * @param tag Any object to assign to the marker's tag.
     * @return The created Marker object, or null if it couldn't be added.
     */
    fun addSingleMarker(
        position: LatLng,
        title: String? = null,
        snippet: String? = null,
        icon: BitmapDescriptor? = null,
        tag: Any? = null
    ): Marker? {
        val markerOptions = com.google.android.gms.maps.model.MarkerOptions().position(position)
        title?.let { markerOptions.title(it) }
        snippet?.let { markerOptions.snippet(it) }
        icon?.let { markerOptions.icon(it) }

        val marker = googleMap.addMarker(markerOptions)
        marker?.tag = tag ?: MarkerData(MARKER_TAG_SELECTED_LOCATION, null)
        return marker
    }

    /**
     * Removes a specific marker from the map and from the management list.
     *
     * @param marker The Marker to remove.
     */
    fun removeMarker(marker: Marker?) {
        marker?.let {
            // Clean up selected marker reference if it's being removed
            if (it == selectedLayerMarker) {
                selectedLayerMarker = null
            }
            // Remove from original icons map
            markerOriginalIcons.remove(it)
            it.remove()
        }
    }

    /**
     * Handles marker click events. Returns true if the click was handled (for layer markers),
     * false otherwise to allow default behavior.
     *
     * @param marker The clicked marker
     * @param onLayerMarkerClicked Callback when a layer marker is clicked
     * @return true if handled, false for default behavior
     */
    fun handleMarkerClick(
        marker: Marker,
        onLayerMarkerClicked: (MapPointDomainEntity) -> Unit
    ): Boolean {
        val markerData = marker.tag as? MarkerData

        return when (markerData?.type) {
            MARKER_TAG_LAYER_POINT -> {
                markerData.mapPoint?.let { mapPoint ->
                    // Reset previously selected marker
                    resetSelectedMarker()

                    onSelectedLocationMarkerShouldBeCleared?.invoke()

                    // Set new selected marker
                    selectedLayerMarker = marker
                    marker.setIcon(defaultSelectedIcon) // Change to default icon

                    // Trigger callback
                    onLayerMarkerClicked(mapPoint)
                }
                true // Consume the click event
            }

            else -> false // Let default behavior handle it
        }
    }

    /**
     * Resets the currently selected layer marker to its original icon.
     */
    fun resetSelectedMarker() {
        selectedLayerMarker?.let { marker ->
            // Restore original icon
            markerOriginalIcons[marker]?.let { originalIcon ->
                marker.setIcon(originalIcon)
            }
            selectedLayerMarker = null
        }
    }

    /**
     * Data class to store marker metadata
     */
    private data class MarkerData(
        val type: String,
        val mapPoint: MapPointDomainEntity? = null
    )

    fun addFirePointMarker(position: LatLng): Boolean {
        // Check if fire point marker already exists
        if (firePointMarker != null) {
            return false // Fire point already exists
        }

        val fireIcon = bitmapDescriptorFromVector(context, R.drawable.ic_fire_point)
        val markerOptions = com.google.android.gms.maps.model.MarkerOptions()
            .position(position)
            .title("Điểm cháy")
            .snippet("Cần được dập tắt")
            .icon(fireIcon)

        firePointMarker = googleMap.addMarker(markerOptions)
        firePointMarker?.tag = MarkerData(MARKER_TAG_FIRE_POINT, null)

        return true
    }

    fun removeFirePointMarker() {
        firePointMarker?.remove()
        firePointMarker = null
    }

    /**
     * Checks if there's already a fire point marker at the given location
     * @param position The position to check
     * @param tolerance The tolerance distance in meters (default 50m)
     * @return true if a fire point exists within tolerance distance
     */
    fun hasFirePointNearLocation(position: LatLng, tolerance: Float = 50f): Boolean {
        firePointMarker?.let { marker ->
            val markerPos = marker.position
            val distance = FloatArray(1)
            Location.distanceBetween(
                position.latitude, position.longitude,
                markerPos.latitude, markerPos.longitude,
                distance,
            )
            return distance[0] <= tolerance
        }
        return false
    }

    fun hasFirePointMarker(): Boolean {
        return firePointMarker != null
    }

    companion object {
        private const val MARKER_TAG_LAYER_POINT = "layer_point"
        private const val MARKER_TAG_SELECTED_LOCATION = "selected_location"
        private const val MARKER_TAG_FIRE_POINT = "fire_point"
    }
}
