package com.example.mappccc.ui.base

import android.annotation.SuppressLint
import android.location.Location
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.databinding.ViewDataBinding
import com.example.mappccc.R
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.material.snackbar.Snackbar
import javax.inject.Inject

abstract class BaseMapFragment<B : ViewDataBinding> : BaseFragment<B>(), OnMapReadyCallback {

    @Inject
    lateinit var permissionManager: PermissionManager

    protected var googleMap: GoogleMap? = null
    private var mapFragment: SupportMapFragment? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var requestLocationPermissionsLauncher: ActivityResultLauncher<Array<String>>

    open var isZoomControlsEnabled: Boolean = false
    open var isCompassEnabled: Boolean = false
    open var isMyLocationButtonEnabled: Boolean = false
    open var isMapToolbarEnabled: Boolean = false
    open var isScrollGesturesEnabled: Boolean = true
    open var isZoomGesturesEnabled: Boolean = true
    open var isTiltGesturesEnabled: Boolean = true
    open var isRotateGesturesEnabled: Boolean = true

    /**
     * Called when the map is ready and location permission is granted.
     * Subclasses should implement this to perform initial map setup like adding markers,
     * moving camera to initial position, etc.
     */
    abstract fun onMapReadyAndPermissionsGranted(googleMap: GoogleMap)

    /**
     * Called when a marker is clicked.
     * @return true if the listener has consumed the event (i.e., you don't want the default behavior to occur),
     *         false otherwise (i.e., the default behavior should occur). The default behavior is
     *         for the camera to move to the marker and an info window to appear.
     */
    open fun onMarkerClicked(marker: Marker): Boolean {
        Log.d(TAG, "Marker clicked: ${marker.title}")
        return false // Default behavior
    }

    /**
     * Called when the map is clicked.
     */
    open fun onMapClicked(latLng: LatLng) {
        Log.d(TAG, "Map clicked at: $latLng")
    }

    /**
     * Called when the map is long clicked.
     */
    open fun onMapLongClicked(latLng: LatLng) {
        Log.d(TAG, "Map long clicked at: $latLng")
    }

    /**
     * Override to provide a custom info window for markers.
     * Return null to use the default info window.
     */
    open fun getInfoContents(marker: Marker): View? {
        return null
    }

    /**
     * Called when an info window is clicked.
     */
    open fun onInfoWindowClicked(marker: Marker) {
        Log.d(TAG, "Info window clicked for: ${marker.title}")
    }

    /**
     * Called when the camera starts moving.
     * @param reason The reason for the camera movement (e.g., GESTURE, API_ANIMATION, DEVELOPER_ANIMATION).
     */
    open fun onCameraMoveStarted(reason: Int) {
        Log.d(TAG, "Camera move started. Reason: $reason")
    }

    /**
     * Called repeatedly as the camera continues to move.
     */
    open fun onCameraMove() {
    }

    /**
     * Called when the camera movement has ended.
     */
    open fun onCameraIdle() {
        googleMap?.cameraPosition?.target?.let {
            Log.d(TAG, "Camera idle at: $it, Zoom: ${googleMap?.cameraPosition?.zoom}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())
        setupLocationPermissionLauncher()
    }

    abstract fun getMapContainerId(): Int

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView =
            super.onCreateView(inflater, container, savedInstanceState) // This sets up binding

        val mapContainerId = getMapContainerId()
        var tempMapFragment =
            childFragmentManager.findFragmentById(mapContainerId) as? SupportMapFragment
        if (tempMapFragment == null) {
            tempMapFragment = SupportMapFragment.newInstance()
            childFragmentManager.beginTransaction()
                .replace(mapContainerId, tempMapFragment) // Ensure this ID exists in your layout
                .commit()
        }
        mapFragment = tempMapFragment
        mapFragment?.getMapAsync(this)

        return rootView
    }


    private fun setupLocationPermissionLauncher() {
        requestLocationPermissionsLauncher = permissionManager.registerForMultiplePermissions(
            this,
            onResult = { granted, denied, permanentlyDenied ->
                if (granted.contains(PermissionManager.ACCESS_FINE_LOCATION) || granted.contains(
                        PermissionManager.ACCESS_COARSE_LOCATION
                    )
                ) {
                    Log.d(TAG, "Location permissions granted.")
                    initMap() // Or a more specific action
                    enableMyLocationOnMap()
                    moveToUserCurrentLocation(false) // Optionally move to current location
                } else {
                    Log.w(
                        TAG,
                        "Location permissions denied. Denied: $denied, Permanently: $permanentlyDenied"
                    )
                    if (permanentlyDenied.isNotEmpty()) {
                        permissionManager.showPermanentlyDeniedDialog(
                            requireActivity(),
                            permanentlyDenied,
                            messagePrefix = "Location permission is required to show your position on the map and provide location-based features."
                        )
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Location permission is needed to show the map centered on you.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    // Handle map state when permissions are denied (e.g., show a default location)
                    googleMap?.let { onMapReadyAndPermissionsGranted(it) } // Still call this to allow subclasses to set up non-location things
                }
            }
        )
    }

    private fun initMap() {
        mapFragment?.getMapAsync(this)
    }

    override fun onMapReady(map: GoogleMap) {
        this.googleMap = map
        Log.d(TAG, "GoogleMap is ready.")
        setupMapUISettings(map)
        setupMapEventListeners(map)

        if (permissionManager.hasLocationPermissions(requireContext())) {
            Log.d(TAG, "Location permission already granted onMapReady.")
            enableMyLocationOnMap()
            onMapReadyAndPermissionsGranted(map)
        } else {
            Log.d(TAG, "Requesting location permissions onMapReady.")
            requestLocationPermissions()
            onMapReadyAndPermissionsGranted(map)
        }
    }

    private fun requestLocationPermissions() {
        val permissions = arrayOf(
            PermissionManager.ACCESS_FINE_LOCATION,
            PermissionManager.ACCESS_COARSE_LOCATION
        )
        val shouldShowRationale = permissions.any {
            shouldShowRequestPermissionRationale(it) && !permissionManager.hasPermissions(
                requireContext(),
                it
            )
        }

        if (shouldShowRationale) {
            permissionManager.showRationaleDialog(
                requireActivity(),
                title = "Location Permission Needed",
                message = "This app needs location access to show your current position on the map and for navigation features.",
                onProceed = { requestLocationPermissionsLauncher.launch(permissions) }
            )
        } else {
            requestLocationPermissionsLauncher.launch(permissions)
        }
    }

    protected open fun setupMapUISettings(map: GoogleMap) {
        map.uiSettings.apply {
            isZoomControlsEnabled =
                this@BaseMapFragment.isZoomControlsEnabled // Show +/- zoom buttons
            isCompassEnabled = this@BaseMapFragment.isCompassEnabled
            isMyLocationButtonEnabled =
                this@BaseMapFragment.isMyLocationButtonEnabled // Will only work if location permission is granted and layer enabled
            isMapToolbarEnabled =
                this@BaseMapFragment.isMapToolbarEnabled // Toolbar for navigation/opening in Google Maps app
            isScrollGesturesEnabled = this@BaseMapFragment.isScrollGesturesEnabled
            isZoomGesturesEnabled = this@BaseMapFragment.isZoomGesturesEnabled
            isTiltGesturesEnabled = this@BaseMapFragment.isTiltGesturesEnabled
            isRotateGesturesEnabled = this@BaseMapFragment.isRotateGesturesEnabled
        }
//        map.setMinZoomPreference(MIN_ZOOM_PREFERENCE) // Min zoom
//        map.setMaxZoomPreference(MAX_ZOOM_PREFERENCE) // Max zoom
    }

    protected open fun setupMapEventListeners(map: GoogleMap) {
        map.setOnMarkerClickListener { marker -> onMarkerClicked(marker) }
        map.setOnMapClickListener { latLng -> onMapClicked(latLng) }
        map.setOnMapLongClickListener { latLng -> onMapLongClicked(latLng) }
        map.setInfoWindowAdapter(object : GoogleMap.InfoWindowAdapter {
            override fun getInfoWindow(marker: Marker): View? = null // Use default frame
            override fun getInfoContents(marker: Marker): View? =
                this@BaseMapFragment.getInfoContents(marker)
        })
        map.setOnInfoWindowClickListener { marker -> onInfoWindowClicked(marker) }
        map.setOnCameraMoveStartedListener { reason -> onCameraMoveStarted(reason) }
        map.setOnCameraMoveListener { onCameraMove() }
        map.setOnCameraIdleListener { onCameraIdle() }
    }

    @SuppressLint("MissingPermission")
    protected fun enableMyLocationOnMap() {
        if (permissionManager.hasLocationPermissions(requireContext())) {
            googleMap?.isMyLocationEnabled = true
        } else {
            googleMap?.isMyLocationEnabled = false
            Log.w(TAG, "Cannot enable MyLocation layer: Location permission missing.")
        }
    }

    @SuppressLint("MissingPermission")
    fun moveToUserCurrentLocation(animate: Boolean = true) {
        if (!permissionManager.hasLocationPermissions(requireContext())) {
            Toast.makeText(
                requireContext(),
                "Location permission needed to find your current location.",
                Toast.LENGTH_SHORT
            ).show()
            requestLocationPermissions() // Prompt again if not already showing rationale
            return
        }
        fusedLocationClient.lastLocation.addOnSuccessListener(requireActivity()) { location: Location? ->
            if (location != null) {
                val currentLatLng = LatLng(location.latitude, location.longitude)
                val cameraUpdate =
                    CameraUpdateFactory.newLatLngZoom(currentLatLng, DEFAULT_ZOOM_LEVEL)
                if (animate) {
                    googleMap?.animateCamera(cameraUpdate)
                } else {
                    googleMap?.moveCamera(cameraUpdate)
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "Unable to get current location. Make sure location is ON.",
                    Toast.LENGTH_LONG
                ).show()
                Log.w(TAG, "Current location is null.")
            }
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Failed to get current location.", Toast.LENGTH_SHORT)
                .show()
            Log.e(TAG, "Failed to get current location", it)
        }
    }

    /**
     * Smoothly zooms the map in by one level.
     */
    fun zoomIn() {
        googleMap?.animateCamera(CameraUpdateFactory.zoomIn())
    }

    /**
     * Smoothly zooms the map out by one level.
     */
    fun zoomOut() {
        googleMap?.animateCamera(CameraUpdateFactory.zoomOut())
    }

    /**
     * Sets the map zoom level with animation.
     * @param zoomLevel The desired zoom level.
     */
    fun setZoomLevel(zoomLevel: Float, animate: Boolean = true) {
        val cameraUpdate =
            CameraUpdateFactory.zoomTo(zoomLevel.coerceIn(MIN_ZOOM_PREFERENCE, MAX_ZOOM_PREFERENCE))
        if (animate) googleMap?.animateCamera(cameraUpdate) else googleMap?.moveCamera(cameraUpdate)
    }

    /**
     * Moves the camera to a specific LatLng.
     * @param latLng The coordinates to move to.
     * @param zoomLevel The zoom level after moving.
     * @param animate Animate the camera movement.
     */
    fun moveToLocation(
        latLng: LatLng,
        zoomLevel: Float = googleMap?.cameraPosition?.zoom ?: DEFAULT_ZOOM_LEVEL,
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

    /**
     * Adds a marker to the map.
     * @param position The LatLng for the marker.
     * @param title The title for the marker's info window.
     * @param snippet Optional snippet text for the info window.
     * @param icon Optional custom marker icon. If null, default icon is used.
     * @param draggable If the marker should be draggable.
     * @param tag Optional tag to associate with the marker.
     * @return The added Marker object, or null if the map is not ready.
     */
    fun addMarker(
        position: LatLng,
        title: String? = CommonUtils.getString(R.string.title_default_marker),
        snippet: String? = null,
        icon: BitmapDescriptor? = null, // You can create BitmapDescriptor using BitmapDescriptorFactory
        draggable: Boolean = false,
        tag: Any? = null
    ): Marker? {
        val markerOptions = MarkerOptions()
            .position(position)
            .title(title)
            .draggable(draggable)
        snippet?.let { markerOptions.snippet(it) }
        icon?.let { markerOptions.icon(it) }

        val marker = googleMap?.addMarker(markerOptions)
        marker?.tag = tag
        return marker
    }

    /**
     * Clears all markers, polylines, polygons, etc., from the map.
     */
    fun clearMap() {
        googleMap?.clear()
    }

    /**
     * Changes the map type.
     * @param mapType One of GoogleMap.MAP_TYPE_NORMAL, GoogleMap.MAP_TYPE_SATELLITE,
     *                GoogleMap.MAP_TYPE_TERRAIN, GoogleMap.MAP_TYPE_HYBRID.
     */
    fun setMapType(mapType: Int) {
        googleMap?.mapType = mapType
    }

    /**
     * Gets the current map type.
     */
    fun getMapType(): Int = googleMap?.mapType ?: GoogleMap.MAP_TYPE_NORMAL

    /**
     * Gets the coordinates of the current map center.
     * @return LatLng of the map center, or null if map not ready.
     */
    fun getMapCenterCoordinates(): LatLng? {
        return googleMap?.cameraPosition?.target
    }

    fun drawPolyline(pathPoints: List<LatLng>, color: Int, width: Float = 10f): Polyline? {
        if (googleMap == null) return null
        val polylineOptions = PolylineOptions()
            .addAll(pathPoints)
            .color(color)
            .width(width)
            .clickable(true)
        return googleMap?.addPolyline(polylineOptions)
    }

    fun focusOnPath(points: List<LatLng>, padding: Int = 100, animate: Boolean = true) {
        if (points.isEmpty() || googleMap == null) return

        val builder = LatLngBounds.Builder()
        for (point in points) {
            builder.include(point)
        }
        val bounds = builder.build()
        val cameraUpdate = CameraUpdateFactory.newLatLngBounds(bounds, padding)
        if (animate) googleMap?.animateCamera(cameraUpdate) else googleMap?.moveCamera(cameraUpdate)
    }

    override fun onDestroy() {
        super.onDestroy()
        googleMap = null
        mapFragment = null
    }

    /**
     * Adds a fire point marker at current user location
     * Shows appropriate notifications based on success/failure
     */
    @SuppressLint("MissingPermission")
    protected fun addFirePointAtCurrentLocation() {
        if (!permissionManager.hasLocationPermissions(requireContext())) {
            showTopNotification("Không thể xác định vị trí hiện tại")
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener(requireActivity()) { location: Location? ->
            if (location != null) {
                val currentLatLng = LatLng(location.latitude, location.longitude)

                // Check if fire point already exists (assuming you have access to MapMarkerManager)
                // This part depends on how you integrate MapMarkerManager in your fragment
                if (hasFirePointMarker()) {
                    showTopNotification("Vui lòng dập đám cháy trước khi thêm điểm mới")
                } else {
                    // Add fire point marker
                    if (addFirePointMarker(currentLatLng)) {
                        showTopNotification("Đã đánh dấu điểm cháy")
                    } else {
                        showTopNotification("Không thể thêm điểm cháy")
                    }
                }
            } else {
                showTopNotification("Không thể xác định vị trí hiện tại")
            }
        }.addOnFailureListener {
            showTopNotification("Không thể xác định vị trí hiện tại")
        }
    }

    /**
     * Shows a notification at the top of the screen that auto-dismisses
     */
    private fun showTopNotification(message: String) {
        // Using Snackbar for top notification
        val snackbar = Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
        val view = snackbar.view
        val params = view.layoutParams as ViewGroup.MarginLayoutParams
        params.setMargins(16, 16, 16, 0)
        view.layoutParams = params
        snackbar.setAnchorView(null) // Remove anchor to show at top
        snackbar.show()

        // Auto dismiss after 2 seconds
        view.postDelayed({
            snackbar.dismiss()
        }, 2000)
    }

    // Abstract methods that need to be implemented by MainFragment
    protected abstract fun hasFirePointMarker(): Boolean
    protected abstract fun addFirePointMarker(position: LatLng): Boolean

    companion object {
        const val DEFAULT_ZOOM_LEVEL = 15f
        const val MIN_ZOOM_PREFERENCE = 6.0f
        const val MAX_ZOOM_PREFERENCE = 20.0f
    }
}