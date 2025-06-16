package com.example.mappccc.ui.base

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import com.example.mappccc.R
import com.example.mappccc.data.permission.PermissionManager
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.domain.model.Route
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.ui.home.model.MapConfig
import com.example.mappccc.ui.home.view.MainActivity
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.libraries.navigation.SupportNavigationFragment
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Abstract base fragment for displaying a Google Map and handling common map-related functionalities
 * and lifecycle events. It observes a [BaseMapViewModel] for map UI state and events.
 *
 * This fragment primarily focuses on UI rendering and user interactions related to the map,
 * delegating business logic and data fetching to the ViewModel.
 */
abstract class BaseMapFragment<B : ViewDataBinding>
    : BaseFragment<B>(),
    OnMapReadyCallback,
    NavigationManager.NavigationCallback,
    NavigationManager.RouteCallback,
    NavigationManager.LocationCallback {

    @Inject
    lateinit var permissionManager: PermissionManager

    protected abstract val viewModel: BaseMapViewModel<*, *>

    protected var googleMap: GoogleMap? = null
    private var navigationFragment: SupportNavigationFragment? = null

    protected open val mapConfig = MapConfig()

    private lateinit var requestLocationPermissionsLauncher: ActivityResultLauncher<Array<String>>
    protected lateinit var navigationManager: NavigationManager

    // Current route polyline displayed on the map
    private var currentRoutePolyline: Polyline? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupLocationPermissionLauncher()
        setupNavigationManager()
    }

    /**
     * Setup NavigationManager with callbacks
     */
    private fun setupNavigationManager() {
        navigationManager = NavigationManager.getInstance().apply {
            initialize(this@BaseMapFragment.requireActivity(), this@BaseMapFragment)
            setLocationCallback(this@BaseMapFragment)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = super.onCreateView(inflater, container, savedInstanceState)
        setupMapFragment()
        return rootView
    }

    /**
     * Sets up the [SupportNavigationFragment] which hosts the Google Map.
     */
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
                    initMapAndNavigatorDependentFeatures()
                } else {
                    Log.w(
                        TAG,
                        "Location permissions denied. Denied: $denied, Permanently: $permanentlyDenied"
                    )
                    handleLocationPermissionDenied(permanentlyDenied)
                    viewModel.onMapReady()
                }
            }
        )
    }

    @SuppressLint("MissingPermission")
    private fun initMapAndNavigatorDependentFeatures() {
        lifecycleScope.launch {
            try {
                navigationManager.navigatorReady.await()
                Log.d(TAG, "Navigator is ready. Proceeding with map setup.")

                googleMap?.let { map ->
                    enableMyLocationOnMap()
                    setupMapUISettings(map)
                    setupMapEventListeners(map)

                    navigationFragment?.let {
                        navigationManager.setNavigationFragment(it)
                        map.followMyLocation(GoogleMap.CameraPerspective.TOP_DOWN_HEADING_UP)
                    }

                    viewModel.onMapReady()
                } ?: run {
                    Log.e(TAG, "GoogleMap was null when Navigator became ready.")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for Navigator to be ready: ${e.message}", e)
                viewModel.onMapReady()
                showError("Navigation features could not be initialized: ${e.message}")
            }
        }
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

    override fun onMapReady(map: GoogleMap) {
        if (googleMap != null) return
        this.googleMap = map
        Log.d(TAG, "GoogleMap is ready.")

        if (permissionManager.hasLocationPermissions()) {
            Log.d(TAG, "Location permission already granted onMapReady.")
            initMapAndNavigatorDependentFeatures()
        } else {
            Log.d(TAG, "Requesting location permissions onMapReady.")
            requestLocationPermissions()
        }
    }

    override fun initObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collectLatest { event ->
                handleMapEvent(event)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            // Observe navigation state changes
            viewModel.navigationState.collectLatest { state ->
                onNavigationStateChanged(state)
            }
        }
    }

    override fun onRouteReady(duration: Int, distance: Int, bounds: LatLngBounds?) {
        Logger.d(TAG, "onRouteReady: Route ready. Duration: $duration, Distance: $distance")
        googleMap?.animateCamera(
            CameraUpdateFactory.newLatLngBounds(bounds, PADDING_100),
            DURATION_1500,
            null,
        )
    }

    override fun onRouteError(error: NavigationManager.NavigationError, message: String) {
        getRouterManager()?.showErrorNotification(getString(R.string.notify_cannot_find_direction))
    }

    private fun handleMapEvent(event: MapEvent) {
        when (event) {
            is MapEvent.LocationUpdated -> {
                val latLng = LatLng(event.location.latitude, event.location.longitude)
                moveToLocation(latLng, mapConfig.defaultZoomLevel)
            }

            is MapEvent.NavigationStarted -> {
                drawRoute(
                    event.route.points.map { LatLng(it.latitude, it.longitude) },
                    Color.BLUE,
                    WIDTH_10,
                )
                focusOnPath(event.route.points.map { LatLng(it.latitude, it.longitude) })
                onNavigationStarted(event.route)
            }

            is MapEvent.NavigationStopped -> {
                clearRoute()
                onNavigationStopped()
            }

            is MapEvent.Error -> {
                // do nothing
            }
        }
    }

    /**
     * Requests location permissions using the registered launcher.
     */
    private fun requestLocationPermissions() {
        val permissions = arrayOf(
            PermissionManager.ACCESS_FINE_LOCATION,
            PermissionManager.ACCESS_COARSE_LOCATION
        )
        val shouldShowRationale = permissions.any {
            shouldShowRequestPermissionRationale(it) && !permissionManager.hasPermissions(it)
        }

        if (shouldShowRationale) {
            permissionManager.showRationaleDialog(
                requireActivity(),
                title = getString(R.string.permission_location_dialog_title),
                message = getString(R.string.permission_location_dialog_message),
                onProceed = { requestLocationPermissionsLauncher.launch(permissions) }
            )
        } else {
            requestLocationPermissionsLauncher.launch(permissions)
        }
    }

    /**
     * Configures the UI settings of the Google Map based on [mapConfig].
     * @param map The [GoogleMap] instance.
     */
    @SuppressLint("MissingPermission")
    protected open fun setupMapUISettings(map: GoogleMap) {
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

    /**
     * Sets up various event listeners for the Google Map.
     * @param map The [GoogleMap] instance.
     */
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
        if (permissionManager.hasLocationPermissions()) {
            googleMap?.isMyLocationEnabled = true
        } else {
            Log.w(TAG, "Cannot enable MyLocation layer: Location permission missing.")
            googleMap?.isMyLocationEnabled = false
        }
    }

    /**
     * Moves the camera to a specific LatLng.
     * @param latLng The coordinates to move to.
     * @param zoomLevel The zoom level after moving.
     * @param animate Animate the camera movement.
     */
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

    /**
     * Draws a polyline on the map.
     * @param routePoints List of [LatLng] points to draw the polyline.
     * @param color The color of the polyline.
     * @param width The width of the polyline.
     * @return The [Polyline] object added to the map, or null if map is not ready.
     */
    fun drawRoute(
        routePoints: List<LatLng>,
        color: Int = Color.BLUE,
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

    /**
     * Clear the current route from map
     */
    fun clearRoute() {
        currentRoutePolyline?.remove()
        currentRoutePolyline = null
    }

    /**
     * Zooms the map to fit a given set of points within the view.
     * @param points List of [LatLng] points to include in the view.
     * @param padding The padding in pixels around the bounds.
     * @param animate If true, the camera movement will be animated.
     */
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

    /**
     * Changes the map type (e.g., normal, satellite).
     * @param mapType One of [GoogleMap.MAP_TYPE_NORMAL], [GoogleMap.MAP_TYPE_SATELLITE], etc.
     */
    fun setMapType(mapType: Int) {
        googleMap?.mapType = mapType
    }

    /**
     * Gets the current map type.
     * @return The current map type, or [GoogleMap.MAP_TYPE_NORMAL] if map is not ready.
     */
    fun getMapType(): Int = googleMap?.mapType ?: GoogleMap.MAP_TYPE_NORMAL

    override fun onDestroy() {
        super.onDestroy()
        googleMap = null
        navigationFragment = null
        navigationManager.cleanup()
    }

    /**
     * Returns the ID of the container view for the map fragment.
     */
    abstract fun getMapContainerId(): Int

    /**
     * Called when the current user location is updated.
     * Subclasses can override this to react to location changes (e.g., update a marker).
     * @param location The new current [Location].
     */
    protected open fun onLocationUpdated(location: Location) {
        Logger.d(TAG, "BaseMapFragment: Location updated: $location")
    }

    /**
     * Called when the navigation state changes (e.g., started, stopped, remaining distance updated).
     * @param state The current [NavigationState].
     */
    protected open fun onNavigationStateChanged(state: NavigationState) {
        Logger.d(TAG, "BaseMapFragment: Navigation state changed: $state")
    }

    /**
     * Called when navigation officially starts.
     * @param route The [Route] being navigated.
     */
    protected open fun onNavigationStarted(route: Route) {
        Logger.d(TAG, "BaseMapFragment: Navigation started for route: $route")
    }

    override fun onNavigationStopped() {
        Logger.d(TAG, "BaseMapFragment: Navigation stopped.")
    }

    /**
     * Called when a marker on the map is clicked.
     * @return `true` if the event is consumed (no default behavior), `false` otherwise.
     */
    protected open fun onMarkerClicked(marker: Marker): Boolean = false

    /**
     * Called when an empty area on the map is clicked.
     * @param location The [Location] where the map was clicked.
     */
    protected open fun onMapClicked(location: LatLng) {
        Logger.d(TAG, "BaseMapFragment: Map clicked at: $location")
        moveToLocation(location, mapConfig.defaultZoomLevel)
    }

    /**
     * Called when an empty area on the map is long-clicked.
     * @param location The [Location] where the map was long-clicked.
     */
    protected open fun onMapLongClicked(location: LatLng) {
        Logger.d(TAG, "BaseMapFragment: Map long clicked at: $location")
    }

    /**
     * Provides a custom info window for markers.
     * Return `null` to use the default info window.
     * @param marker The clicked [Marker].
     * @return The custom info window view, or null.
     */
    protected open fun getInfoContents(marker: Marker): View? {
        return null
    }

    /**
     * Called when an info window is clicked.
     * @param marker The clicked [Marker].
     */
    protected open fun onInfoWindowClicked(marker: Marker) {
        Logger.d(TAG, "BaseMapFragment: Info window clicked for: ${marker.title}")
    }

    /**
     * Called when the camera starts moving.
     * @param reason The reason for the camera movement (e.g., [GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE]).
     */
    protected open fun onCameraMoveStarted(reason: Int) {
        Logger.d(TAG, "BaseMapFragment: Camera move started. Reason: $reason")
    }

    /**
     * Called repeatedly as the camera continues to move.
     */
    protected open fun onCameraMove() {}

    /**
     * Called when the camera movement has ended.
     */
    protected open fun onCameraIdle() {
        googleMap?.cameraPosition?.target?.let {
            Logger.d(
                TAG,
                "BaseMapFragment: Camera idle at: $it, Zoom: ${googleMap?.cameraPosition?.zoom}"
            )
        }
    }

    /**
     * Shows a loading indicator.
     */
    protected open fun showLoading() {
        (activity as? MainActivity)?.showLoading()
    }

    /**
     * Hides the loading indicator.
     */
    protected open fun hideLoading() {
        (activity as? MainActivity)?.hideLoading()
    }

    /**
     * Displays an error message to the user.
     * @param message The error message to display.
     */
    protected open fun showError(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    protected abstract fun hasFirePointMarker(): Boolean

    protected abstract fun addFirePointMarker(position: LatLng): Boolean

    /**
     * Stop navigation and return to normal map mode
     */
    fun stopNavigationMode() {
        navigationManager.stopNavigationAndReturnToMapMode()

        // Clear any route polylines from the regular map
        clearRoute()

        // Reset map camera to normal behavior
        resetMapToNormalMode()
    }

    /**
     * Reset map camera behavior to normal mode
     */
    private fun resetMapToNormalMode() {
        // TODO: update to normal mode
    }

    companion object {
        const val DEFAULT_ZOOM_LEVEL = 15f
        const val MIN_ZOOM_PREFERENCE = 6.0f
        const val MAX_ZOOM_PREFERENCE = 20.0f
        const val PADDING_100 = 100
        const val WIDTH_10 = 10F
        const val DURATION_1500 = 1500
    }
}