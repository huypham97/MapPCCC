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
import androidx.lifecycle.lifecycleScope
import com.example.mappccc.BuildConfig
import com.example.mappccc.R
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.libraries.navigation.ArrivalEvent
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.RoadSnappedLocationProvider
import com.google.android.libraries.navigation.SimulationOptions
import com.google.android.libraries.navigation.SupportNavigationFragment
import com.google.android.libraries.navigation.Waypoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

abstract class BaseMapFragment<B : ViewDataBinding> : BaseFragment<B>(), OnMapReadyCallback {

    @Inject
    lateinit var permissionManager: PermissionManager

    protected var googleMap: GoogleMap? = null
    private var navigationFragment: SupportNavigationFragment? = null
    private var navigator: Navigator? = null

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var requestLocationPermissionsLauncher: ActivityResultLauncher<Array<String>>
    private var arrivalListener: Navigator.ArrivalListener? = null
    private var routeChangedListener: Navigator.RouteChangedListener? = null
    private var remainingTimeOrDistanceChangedListener: Navigator.RemainingTimeOrDistanceChangedListener? =
        null
    private var locationListener: RoadSnappedLocationProvider.LocationListener? = null
    private var roadSnappedLocationProvider: RoadSnappedLocationProvider? = null

    open var isZoomControlsEnabled: Boolean = false
    open var isCompassEnabled: Boolean = false
    open var isMyLocationButtonEnabled: Boolean = false
    open var isMapToolbarEnabled: Boolean = false
    open var isScrollGesturesEnabled: Boolean = true
    open var isZoomGesturesEnabled: Boolean = true
    open var isTiltGesturesEnabled: Boolean = true
    open var isRotateGesturesEnabled: Boolean = true

    // Navigation state
    private var isNavigationMode = false
    private var currentRoute: Polyline? = null

    /**
     * Called when the map is ready and location permission is granted.
     * Subclasses should implement this to perform initial map setup like adding markers,
     * moving camera to initial position, etc.
     */
    abstract fun onMapReadyAndPermissionsGranted(googleMap: GoogleMap)

    open fun onNavigationStarted() {
        Log.d(TAG, "Navigation started")
    }

    open fun onNavigationStopped() {
        Log.d(TAG, "Navigation stopped")
    }

    open fun onRouteCalculationFailed(error: String) {
        Log.e(TAG, "Route calculation failed: $error")
        Toast.makeText(requireContext(), "Failed to calculate route: $error", Toast.LENGTH_SHORT)
            .show()
    }

    open fun onRouteCalculated(route: List<LatLng>) {
        Log.d(TAG, "Route calculated with ${route.size} points")
    }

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
    open fun onCameraMove() {}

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
        initializeNavigation()
    }

    private fun initializeNavigation() {
        try {
            NavigationApi.getNavigator(activity, object : NavigationApi.NavigatorListener {
                override fun onError(errorCode: Int) {
                    Logger.e(TAG, "Failed to initialize Navigation API $errorCode")
                }

                override fun onNavigatorReady(navigator: Navigator?) {
                    Log.d(TAG, "Navigation API initialized successfully")
                    this@BaseMapFragment.navigator = navigator
                    roadSnappedLocationProvider =
                        NavigationApi.getRoadSnappedLocationProvider(requireActivity().application)
                    setupMapFragment()
                }

            })
        } catch (e: Exception) {
            Log.e(TAG, "Navigation SDK not available", e)
        }
    }

    abstract fun getMapContainerId(): Int

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView =
            super.onCreateView(inflater, container, savedInstanceState) // This sets up binding
        return rootView
    }

    private fun setupMapFragment() {
        val mapContainerId = getMapContainerId()
        var tempNavigationFragment =
            childFragmentManager.findFragmentById(mapContainerId) as? SupportNavigationFragment

        when {
            tempNavigationFragment != null -> {
                navigationFragment = tempNavigationFragment
                navigationFragment?.getMapAsync(this)
            }

            else -> {
                tempNavigationFragment = SupportNavigationFragment.newInstance()
                childFragmentManager.beginTransaction()
                    .replace(mapContainerId, tempNavigationFragment)
                    .commit()
                navigationFragment = tempNavigationFragment
                navigationFragment?.getMapAsync(this)
            }
        }
    }

    private fun setupLocationPermissionLauncher() {
        requestLocationPermissionsLauncher = permissionManager.registerForMultiplePermissions(
            this,
            onResult = { granted, denied, permanentlyDenied ->
                if (granted.contains(PermissionManager.ACCESS_FINE_LOCATION) ||
                    granted.contains(PermissionManager.ACCESS_COARSE_LOCATION)
                ) {
                    Log.d(TAG, "Location permissions granted.")
                    initMap()
                    enableMyLocationOnMap()
                    moveToUserCurrentLocation(false)
                } else {
                    Log.w(
                        TAG,
                        "Location permissions denied. Denied: $denied, Permanently: $permanentlyDenied"
                    )
                    handleLocationPermissionDenied(permanentlyDenied)
                    googleMap?.let { onMapReadyAndPermissionsGranted(it) }
                }
            }
        )
    }

    private fun handleLocationPermissionDenied(permanentlyDenied: List<String>) {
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
    }

    private fun initMap() {
        navigationFragment?.getMapAsync(this)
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
            shouldShowRequestPermissionRationale(it) &&
                    !permissionManager.hasPermissions(requireContext(), it)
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
            isZoomControlsEnabled = this@BaseMapFragment.isZoomControlsEnabled
            isCompassEnabled = this@BaseMapFragment.isCompassEnabled
            isMyLocationButtonEnabled = this@BaseMapFragment.isMyLocationButtonEnabled
            isMapToolbarEnabled = this@BaseMapFragment.isMapToolbarEnabled
            isScrollGesturesEnabled = this@BaseMapFragment.isScrollGesturesEnabled
            isZoomGesturesEnabled = this@BaseMapFragment.isZoomGesturesEnabled
            isTiltGesturesEnabled = this@BaseMapFragment.isTiltGesturesEnabled
            isRotateGesturesEnabled = this@BaseMapFragment.isRotateGesturesEnabled
        }
    }

    protected open fun setupMapEventListeners(map: GoogleMap) {
        map.setOnMarkerClickListener { marker -> onMarkerClicked(marker) }
        map.setOnMapClickListener { latLng -> onMapClicked(latLng) }
        map.setOnMapLongClickListener { latLng -> onMapLongClicked(latLng) }
        map.setInfoWindowAdapter(object : GoogleMap.InfoWindowAdapter {
            override fun getInfoWindow(marker: Marker): View? = null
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
            Log.w(TAG, "Cannot enable MyLocation layer: Location permission missing.")
            googleMap?.isMyLocationEnabled = false
        }
    }

    /**
     * Start turn-by-turn navigation to destination
     */
    fun navigateToPlace(destination: LatLng) {
        if (!isNavigationAvailable()) {
            onRouteCalculationFailed("Navigation not available")
            return
        }

        if (!permissionManager.hasLocationPermissions(requireContext())) {
            onRouteCalculationFailed("Location permission required")
            return
        }

        lifecycleScope.launch {
            try {
                val waypoint = Waypoint.builder()
                    .setLatLng(destination.latitude, destination.longitude)
                    .build()

                navigateToWaypoints(listOf(waypoint))
            } catch (e: Exception) {
                Log.e(TAG, "Failed to create waypoint", e)
                onRouteCalculationFailed("Failed to create destination waypoint")
            }
        }
    }

    /**
     * Start turn-by-turn navigation to multiple waypoints
     */
    fun navigateToWaypoints(waypoints: List<Waypoint>) {
        val navigator = this.navigator ?: run {
            onRouteCalculationFailed("Navigator not initialized")
            return
        }

        if (waypoints.isEmpty()) {
            onRouteCalculationFailed("No waypoints provided")
            return
        }

        Log.d(TAG, "Setting destinations for ${waypoints.size} waypoints")

        val pendingRoute = navigator.setDestinations(waypoints)
        pendingRoute.setOnResultListener { routeStatus ->
            handleRouteResult(routeStatus, waypoints)
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleRouteResult(routeStatus: Navigator.RouteStatus, waypoints: List<Waypoint>) {
        when (routeStatus) {
            Navigator.RouteStatus.OK -> {
                Log.d(TAG, "Route calculated successfully")
                isNavigationMode = true

                // Register navigation listeners
                registerNavigationListeners()

                // Display route information
                displayRouteInformation()

                // Enable audio guidance
                navigator?.setAudioGuidance(Navigator.AudioGuidance.VOICE_ALERTS_AND_GUIDANCE)

                // Set camera to follow location
                navigationFragment?.getMapAsync { googleMap ->
                    googleMap.followMyLocation(GoogleMap.CameraPerspective.TILTED)
                }

                // Start guidance
                navigator?.startGuidance()
                onNavigationStarted()

                // Simulate for debug builds
                if (BuildConfig.DEBUG) {
                    navigator?.simulator?.simulateLocationsAlongExistingRoute(
                        SimulationOptions().speedMultiplier(5.0f)
                    )
                }
            }

            Navigator.RouteStatus.NO_ROUTE_FOUND -> {
                onRouteCalculationFailed("No route found")
            }

            Navigator.RouteStatus.NETWORK_ERROR -> {
                onRouteCalculationFailed("Network error")
            }

            Navigator.RouteStatus.ROUTE_CANCELED -> {
                onRouteCalculationFailed("Route canceled")
            }

            else -> {
                onRouteCalculationFailed("Route calculation failed: $routeStatus")
            }
        }
    }

    private fun displayRouteInformation() {
        val navigator = this.navigator ?: return

        try {
            val timesAndDistances = navigator.timeAndDistanceList
            var message = "Navigation started!"

            timesAndDistances.forEachIndexed { index, timeAndDistance ->
                message += "\nLeg ${index + 1}: ${timeAndDistance.seconds}s, ${timeAndDistance.meters}m"
            }

            Log.d(TAG, message)
            Toast.makeText(requireContext(), "Navigation started", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get route information", e)
        }
    }

    private fun registerNavigationListeners() {
        val navigator = this.navigator ?: return

        // Arrival listener
        arrivalListener = Navigator.ArrivalListener { arrivalEvent ->
            onArrivalAtWaypoint(arrivalEvent)
            if (!arrivalEvent.isFinalDestination) {
                navigator.continueToNextDestination()
                navigator.startGuidance()
            }
        }
        navigator.addArrivalListener(arrivalListener)

        // Route changed listener
        routeChangedListener = Navigator.RouteChangedListener {
            onRouteChanged()
        }
        navigator.addRouteChangedListener(routeChangedListener)

        // Remaining time/distance listener
        remainingTimeOrDistanceChangedListener = Navigator.RemainingTimeOrDistanceChangedListener {
            onRemainingTimeOrDistanceChanged()
        }
        navigator.addRemainingTimeOrDistanceChangedListener(
            60, // seconds
            100, // meters
            remainingTimeOrDistanceChangedListener
        )

        // Location listener
        locationListener = object : RoadSnappedLocationProvider.LocationListener {
            override fun onLocationChanged(location: Location) {
                onLocationUpdated(location)
            }

            override fun onRawLocationUpdate(location: Location) {
                // Handle raw location updates if needed
            }
        }
        roadSnappedLocationProvider?.addLocationListener(locationListener)
    }

    /**
     * Stop navigation and clear route
     */
    fun stopNavigation() {
        try {
            arrivalListener?.let { navigator?.removeArrivalListener(it) }
            routeChangedListener?.let { navigator?.removeRouteChangedListener(it) }
            remainingTimeOrDistanceChangedListener?.let {
                navigator?.removeRemainingTimeOrDistanceChangedListener(it)
            }
            locationListener?.let {
                roadSnappedLocationProvider?.removeLocationListener(it)
            }

            // Stop guidance
            navigator?.stopGuidance()

            // Clear route
            clearRoute()

            onNavigationStopped()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to stop navigation", e)
        }
    }

    /**
     * Called when route changes
     */
    open fun onRouteChanged() {
        Log.d(TAG, "Route changed")
    }

    /**
     * Called when location updates
     */
    open fun onLocationUpdated(location: Location) {
        Log.d(TAG, "Location updated: ${location.latitude}, ${location.longitude}")
    }

    /**
     * Called when remaining time or distance changes
     */
    open fun onRemainingTimeOrDistanceChanged() {
        Log.d(TAG, "Remaining time or distance changed")
    }

    /**
     * Called when arrived at a waypoint
     */
    open fun onArrivalAtWaypoint(arrivalEvent: ArrivalEvent) {
        Log.d(TAG, "Arrived at waypoint")
        if (arrivalEvent.isFinalDestination) {
            onNavigationStopped()
        }
    }

    /**
     * Draw a route on the map
     */
    fun drawRoute(
        routePoints: List<LatLng>,
        color: Int = android.graphics.Color.BLUE,
        width: Float = 8f
    ): Polyline? {
        clearRoute()
        currentRoute = drawPolyline(routePoints, color, width)
        return currentRoute
    }

    /**
     * Clear the current route from map
     */
    fun clearRoute() {
        currentRoute?.remove()
        currentRoute = null
    }

    fun isNavigationAvailable(): Boolean = navigator != null

    fun isInNavigationMode(): Boolean = isNavigationMode

    @SuppressLint("MissingPermission")
    fun moveToUserCurrentLocation(animate: Boolean = true) {
        if (!permissionManager.hasLocationPermissions(requireContext())) {
            Toast.makeText(
                requireContext(),
                "Location permission needed to find your current location.",
                Toast.LENGTH_SHORT
            ).show()
            requestLocationPermissions()
            return
        }
        getCurrentPositionInternal { location ->
            location?.let {
                val cameraUpdate = CameraUpdateFactory.newLatLngZoom(it, DEFAULT_ZOOM_LEVEL)
                if (animate) {
                    googleMap?.animateCamera(cameraUpdate)
                } else {
                    googleMap?.moveCamera(cameraUpdate)
                }
            } ?: run {
                Toast.makeText(
                    requireContext(),
                    "Unable to get current location. Make sure location is ON.",
                    Toast.LENGTH_LONG
                ).show()
                Log.w(TAG, "Current location is null.")
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun getCurrentPositionInternal(callback: (LatLng?) -> Unit) {
        if (!permissionManager.hasLocationPermissions(requireContext())) {
            callback(null)
            return
        }

        fusedLocationClient.lastLocation.addOnSuccessListener(requireActivity()) { location: Location? ->
            val latLng = location?.let { LatLng(it.latitude, it.longitude) }
            callback(latLng)
        }.addOnFailureListener {
            Log.e(TAG, "Failed to get current location", it)
            callback(null)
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

    /**
     * Adds a fire point marker at current user location
     * Shows appropriate notifications based on success/failure
     */
    @SuppressLint("MissingPermission")
    protected fun addFirePointAtCurrentLocation() {
        if (!permissionManager.hasLocationPermissions(requireContext())) {
            getRouterManager()?.showErrorNotification(getString(R.string.notify_cannot_determine_current_location))
            return
        }

        getCurrentPositionInternal { currentLatLng ->
            currentLatLng?.let { location ->
                if (hasFirePointMarker()) {
                    getRouterManager()?.showWarningNotification(getString(R.string.notify_remove_old_fire_point))
                } else {
                    if (addFirePointMarker(location)) {
                        moveToLocation(location)
                        getRouterManager()?.showSuccessNotification(getString(R.string.notify_marked_burning_point))
                    } else {
                        getRouterManager()?.showWarningNotification(getString(R.string.notify_cannot_add_more))
                    }
                }
            } ?: run {
                getRouterManager()?.showErrorNotification(getString(R.string.notify_cannot_determine_current_location))
            }
        }
    }

    @SuppressLint("MissingPermission")
    protected suspend fun getCurrentPosition(): LatLng? {
        if (!permissionManager.hasLocationPermissions(requireContext())) {
            return null
        }

        return try {
            val location = fusedLocationClient.lastLocation.await()
            location?.let { LatLng(it.latitude, it.longitude) }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to get current location", e)
            null
        }
    }

    // Abstract methods that need to be implemented by MainFragment
    protected abstract fun hasFirePointMarker(): Boolean
    protected abstract fun addFirePointMarker(position: LatLng): Boolean

    override fun onDestroy() {
        super.onDestroy()
        googleMap = null
        navigationFragment = null
        navigator = null
    }

    companion object {
        const val DEFAULT_ZOOM_LEVEL = 15f
        const val MIN_ZOOM_PREFERENCE = 6.0f
        const val MAX_ZOOM_PREFERENCE = 20.0f
    }
}