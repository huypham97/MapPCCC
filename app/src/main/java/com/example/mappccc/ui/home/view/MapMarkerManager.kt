package com.example.mappccc.ui.home.view

import android.content.Context
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.bitmapDescriptorFromVector
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.GoogleMap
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
            val markerOptions = com.google.android.gms.maps.model.MarkerOptions()
                .position(latLng)
                .title(point.name ?: "")
                .snippet("Type: ${point.type}")
                .icon(bitmapDescriptorFromVector(context, point.iconPoi)) // Use custom icon.

            // Add marker to the map and store the reference.
            val marker = googleMap.addMarker(markerOptions)
            marker?.let { layerMarkers[layerTypeId]?.add(it) }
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
        icon: com.google.android.gms.maps.model.BitmapDescriptor? = null,
        tag: Any? = null
    ): Marker? {
        val markerOptions = com.google.android.gms.maps.model.MarkerOptions().position(position)
        title?.let { markerOptions.title(it) }
        snippet?.let { markerOptions.snippet(it) }
        icon?.let { markerOptions.icon(it) }

        val marker = googleMap.addMarker(markerOptions)
        marker?.tag = tag
        return marker
    }

    /**
     * Removes a specific marker from the map and from the management list.
     *
     * @param marker The Marker to remove.
     */
    fun removeMarker(marker: Marker?) {
        marker?.remove()
        // Need to remove the marker from layerMarkers if it's managed there.
        // However, for selectedLocationMarker, it doesn't belong to layerMarkers.
        // This logic can be more complex if a marker can belong to multiple layers.
        // Currently, we just call remove() on the marker.
    }
}
