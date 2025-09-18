package com.example.mappccc.ui.common

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.core.graphics.createBitmap
import com.example.mappccc.R
import com.example.mappccc.domain.model.Route
import com.example.mappccc.ui.home.model.MapConfig
import com.example.mappccc.utils.StringUtils.toFormattedDistance
import com.example.mappccc.utils.StringUtils.toFormattedDuration
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions

/**
 * Controller responsible for all map interactions and UI operations
 * Separates map logic from Fragment/ViewModel
 */
class MapController(
    private val context: Context,
    private val mapConfig: MapConfig = MapConfig()
) {

    private var googleMap: GoogleMap? = null
    private var currentRoutePolyline: Polyline? = null
    private var routeInfoMarker: Marker? = null

    fun initializeMap(map: GoogleMap, hasLocationPermission: Boolean) {
        this.googleMap = map
        setupMapUISettings(map)
        setupMapEventListeners(map)

        if (hasLocationPermission) {
            enableMyLocationOnMap()
        }
    }

    @SuppressLint("MissingPermission")
    private fun setupMapUISettings(map: GoogleMap) {
        map.uiSettings.apply {
            isZoomControlsEnabled = mapConfig.isZoomControlsEnabled
            isCompassEnabled = mapConfig.isCompassEnabled
            isMyLocationButtonEnabled = mapConfig.isMyLocationButtonEnabled
            isMapToolbarEnabled = mapConfig.isMapToolbarEnabled
            isScrollGesturesEnabled = mapConfig.isScrollGesturesEnabled
            isZoomGesturesEnabled = mapConfig.isZoomGesturesEnabled
            isTiltGesturesEnabled = mapConfig.isTiltGesturesEnabled
            isRotateGesturesEnabled = mapConfig.isRotateGesturesEnabled
        }
    }

    private fun setupMapEventListeners(map: GoogleMap) {
        map.setOnMarkerClickListener { marker -> onMarkerClicked?.invoke(marker) ?: false }
        map.setOnMapClickListener { latLng -> onMapClicked?.invoke(latLng) }
        map.setOnMapLongClickListener { latLng -> onMapLongClicked?.invoke(latLng) }
        map.setInfoWindowAdapter(object : GoogleMap.InfoWindowAdapter {
            override fun getInfoWindow(marker: Marker): View? = null
            override fun getInfoContents(marker: Marker): View? = getInfoContents?.invoke(marker)
        })
        map.setOnInfoWindowClickListener { marker -> onInfoWindowClicked?.invoke(marker) }
        map.setOnCameraMoveStartedListener { reason -> onCameraMoveStarted?.invoke(reason) }
        map.setOnCameraMoveListener { onCameraMove?.invoke() }
        map.setOnCameraIdleListener { onCameraIdle?.invoke() }
    }

    @SuppressLint("MissingPermission")
    fun enableMyLocationOnMap() {
        googleMap?.isMyLocationEnabled = true
    }

    @SuppressLint("MissingPermission")
    fun disableMyLocationOnMap() {
        googleMap?.isMyLocationEnabled = false
    }

    fun moveToLocation(
        latLng: LatLng,
        zoomLevel: Float = googleMap?.cameraPosition?.zoom ?: mapConfig.defaultZoomLevel,
        animate: Boolean = true
    ) {
        val cameraUpdate = CameraUpdateFactory.newLatLngZoom(
            latLng,
            zoomLevel.coerceIn(MIN_ZOOM_PREFERENCE, MAX_ZOOM_PREFERENCE)
        )
        if (animate) {
            googleMap?.animateCamera(cameraUpdate)
        } else {
            googleMap?.moveCamera(cameraUpdate)
        }
    }

    fun drawRouteWithInfo(
        route: Route,
        color: Int = Color.RED,
        width: Float = WIDTH_10,
    ): Polyline? {
        val routePoints = route.points.map { LatLng(it.latitude, it.longitude) }
        val polyline = drawRoute(routePoints, color, width)

        if (routePoints.isNotEmpty()) {
            addRouteInfoMarker(routePoints, route.duration.toInt(), route.distance.toInt())
        }

        return polyline
    }

    fun drawRoute(
        routePoints: List<LatLng>,
        color: Int = Color.RED,
        width: Float = WIDTH_10,
    ): Polyline? {
        clearRoute()
        if (googleMap == null || routePoints.isEmpty()) return null

        val polylineOptions = PolylineOptions()
            .addAll(routePoints)
            .color(color)
            .width(width)
            .clickable(true)
        currentRoutePolyline = googleMap?.addPolyline(polylineOptions)
        return currentRoutePolyline
    }

    fun clearRoute() {
        currentRoutePolyline?.remove()
        currentRoutePolyline = null
        routeInfoMarker?.remove()
        routeInfoMarker = null
    }

    fun focusOnPath(points: List<LatLng>, padding: Int = PADDING_100, animate: Boolean = true) {
        if (points.isEmpty() || googleMap == null) return

        val builder = LatLngBounds.Builder()
        for (point in points) {
            builder.include(point)
        }
        val bounds = builder.build()
        val cameraUpdate = CameraUpdateFactory.newLatLngBounds(bounds, padding)
        if (animate) googleMap?.animateCamera(cameraUpdate) else googleMap?.moveCamera(cameraUpdate)
    }

    fun setMapType(mapType: Int) {
        googleMap?.mapType = mapType
    }

    fun getMapType(): Int = googleMap?.mapType ?: GoogleMap.MAP_TYPE_NORMAL

    @SuppressLint("MissingPermission")
    fun followMyLocation(cameraPerspective: Int) {
        googleMap?.followMyLocation(cameraPerspective)
    }

    private fun addRouteInfoMarker(routePoints: List<LatLng>, duration: Int?, distance: Int?) {
        if (routePoints.isEmpty()) return

        val middleIndex = routePoints.size / 2
        val middlePoint = routePoints[middleIndex]

        val routeInfo = "${duration.toFormattedDuration()} - ${distance.toFormattedDistance()}"

        routeInfoMarker = googleMap?.addMarker(
            MarkerOptions()
                .position(middlePoint)
                .icon(createRouteInfoMarkerIcon(routeInfo))
                .title(routeInfo)
                .anchor(0.5f, 0.5f)
        )

        routeInfoMarker?.showInfoWindow()
    }

    private fun createRouteInfoMarkerIcon(routeInfo: String): BitmapDescriptor {
        val markerView = LayoutInflater.from(context)
            .inflate(R.layout.view_route_info_marker, null)

        val tvRouteInfo = markerView.findViewById<TextView>(R.id.tv_route_info)
        tvRouteInfo.text = routeInfo

        markerView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        markerView.layout(0, 0, markerView.measuredWidth, markerView.measuredHeight)

        val bitmap = createBitmap(markerView.measuredWidth, markerView.measuredHeight)
        val canvas = Canvas(bitmap)
        markerView.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
    }

    // Event callbacks
    var onMarkerClicked: ((Marker) -> Boolean)? = null
    var onMapClicked: ((LatLng) -> Unit)? = null
    var onMapLongClicked: ((LatLng) -> Unit)? = null
    var getInfoContents: ((Marker) -> View?)? = null
    var onInfoWindowClicked: ((Marker) -> Unit)? = null
    var onCameraMoveStarted: ((Int) -> Unit)? = null
    var onCameraMove: (() -> Unit)? = null
    var onCameraIdle: (() -> Unit)? = null

    companion object {
        const val MIN_ZOOM_PREFERENCE = 6.0f
        const val MAX_ZOOM_PREFERENCE = 20.0f
        const val PADDING_100 = 100
        const val WIDTH_10 = 10F
    }
}