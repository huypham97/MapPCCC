package com.example.mappccc.ui.base

import android.R.attr.duration
import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.activity.result.ActivityResultLauncher
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import androidx.viewpager2.widget.ViewPager2
import com.example.mappccc.R
import com.example.mappccc.data.permission.PermissionManager
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.domain.model.Route
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.ui.home.model.MapConfig
import com.example.mappccc.ui.home.view.MainActivity
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.StringUtils.toFormattedDistance
import com.example.mappccc.utils.StringUtils.toFormattedDuration
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.BitmapDescriptor
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.maps.model.Polyline
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.libraries.navigation.CustomControlPosition
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.SupportNavigationFragment
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.core.graphics.createBitmap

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
    protected lateinit var navigationFragment: SupportNavigationFragment

    protected open val mapConfig = MapConfig()

    private lateinit var requestLocationPermissionsLauncher: ActivityResultLauncher<Array<String>>
    protected lateinit var navigationManager: NavigationManager

    // Current route polyline displayed on the map
    private var currentRoutePolyline: Polyline? = null

    // Location permission granted flag
    private var locationPermissionGranted = false

    private var cancelNavigationControl: View? = null

    private var isFirstTimeInitialization = true

    private var routeInfoMarker: Marker? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupLocationPermissionLauncher()
        initNavFragment()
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

    private fun initNavFragment() {
        navigationFragment = SupportNavigationFragment.newInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = super.onCreateView(inflater, container, savedInstanceState)
        initializeAppWithLocationCheck()
        return rootView
    }

    private fun initializeAppWithLocationCheck() {
        locationPermissionGranted = permissionManager.hasLocationPermissions()
        onLocationPermissionChanged(locationPermissionGranted)

        if (locationPermissionGranted) {
            Log.d(TAG, "Location permission already granted")
            handleLocationPermissionGranted()
        } else {
            Log.d(TAG, "Requesting location permissions")
            requestLocationPermissions()
        }
    }

    protected abstract fun onLocationPermissionChanged(hasPermission: Boolean)

    private fun handleLocationPermissionGranted() {
        // Initialize map first
        setupMapFragment()

        // Get current location and move to it
        if (isFirstTimeInitialization) {
            viewModel.getCurrentLocation()
            isFirstTimeInitialization = false
        }

        // Initialize Navigation SDK
        initializeNavigationSdk()
    }

    private fun handleLocationPermissionDenied() {
        setupMapFragment()
    }

    private fun initializeNavigationSdk() {
        if (!locationPermissionGranted) {
            return
        }

        // Update NavigationManager permission state
        navigationManager.checkLocationPermission(requireContext())
    }

    /**
     * Sets up the [SupportNavigationFragment] which hosts the Google Map.
     */
    private fun setupMapFragment() {
        val mapContainerId = getMapContainerId()
        if (!navigationFragment.isAdded) {
            childFragmentManager.beginTransaction()
                .replace(mapContainerId, navigationFragment)
                .commitAllowingStateLoss()
            navigationFragment.getMapAsync(this)
        }
    }

    private fun setupLocationPermissionLauncher() {
        requestLocationPermissionsLauncher = permissionManager.registerForMultiplePermissions(
            this,
            onResult = { granted, denied, permanentlyDenied ->
                val wasLocationGranted =
                    granted.contains(PermissionManager.ACCESS_FINE_LOCATION) ||
                            granted.contains(PermissionManager.ACCESS_COARSE_LOCATION)

                locationPermissionGranted = wasLocationGranted
                onLocationPermissionChanged(locationPermissionGranted)

                if (wasLocationGranted) {
                    Log.d(TAG, "Location permissions granted.")
                    handleLocationPermissionGranted()
                } else {
                    Log.w(
                        TAG,
                        "Location permissions denied. Denied: $denied, Permanently: $permanentlyDenied",
                    )
                    handleLocationPermissionDenied()
                    handleLocationPermissionDeniedDialog(permanentlyDenied)
                }
            }
        )
    }

    private fun handleLocationPermissionDeniedDialog(permanentlyDenied: List<String>) {
        if (permanentlyDenied.isNotEmpty()) {
            permissionManager.showPermanentlyDeniedDialog(
                requireActivity(),
                permanentlyDenied,
                message = getString(R.string.message_permission_grant),
            )
        } else {
            displayMessage("Location permission needed to show the map centered on you.")
        }
    }

    protected fun handleMyLocationButtonClick() {
        if (locationPermissionGranted) {
            Log.d(TAG, "My location button clicked - getting current location")
            viewModel.getCurrentLocation()
        } else {
            Log.d(TAG, "My location button clicked - no permission, showing settings dialog")
            permissionManager.showPermanentlyDeniedDialog(
                requireActivity(),
                listOf(
                    PermissionManager.ACCESS_FINE_LOCATION,
                    PermissionManager.ACCESS_COARSE_LOCATION,
                ),
                message = getString(R.string.message_permission_grant),
            )
        }
    }

    override fun onMapReady(map: GoogleMap) {
        if (googleMap != null) return
        this.googleMap = map
        Log.d(TAG, "GoogleMap is ready.")

        if (locationPermissionGranted) {
            Log.d(TAG, "Location permission already granted onMapReady.")
            initMapAndNavigatorDependentFeatures()
        } else {
            Log.d(TAG, "Requesting location permissions onMapReady.")
            setupBasicMapFeatures(map)
        }
    }

    private fun setupBasicMapFeatures(map: GoogleMap) {
        setupMapUISettings(map)
        setupMapEventListeners(map)
    }

    @SuppressLint("MissingPermission")
    private fun initMapAndNavigatorDependentFeatures() {
        lifecycleScope.launch {
            try {
                navigationManager.navigatorReady.await()
                Log.d(TAG, "Navigator is ready. Proceeding with map setup.")

                googleMap?.let { map ->
                    enableMyLocationOnMap()
                    setupBasicMapFeatures(map)

                    navigationFragment.let { navFragment ->
                        navigationManager.setNavigationFragment(navFragment)
                        map.followMyLocation(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
                        navFragment.isNavigationUiEnabled = false
                        setupNavigationControls()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error waiting for Navigator to be ready: ${e.message}", e)
            }
        }
    }

    private fun setupNavigationControls() {
        cancelNavigationControl = createCancelNavigationControl()
    }

    private fun createCancelNavigationControl(): View {
        val controlView = LayoutInflater.from(requireContext())
            .inflate(R.layout.view_cancel_navigation_control, null)

        controlView.setOnClickListener {
            stopNavigationMode()
        }

        return controlView
    }

    override fun initObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collectLatest { event ->
                handleMapEvent(event)
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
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
                drawRouteWithInfo(event.route)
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
        requestLocationPermissionsLauncher.launch(permissions)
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
        if (locationPermissionGranted && permissionManager.hasLocationPermissions()) {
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
        val markerView = LayoutInflater.from(requireContext())
            .inflate(R.layout.view_route_info_marker, null)

        val tvRouteInfo = markerView.findViewById<TextView>(R.id.tv_route_info)
        tvRouteInfo.text = routeInfo

        // Measure and layout the view
        markerView.measure(View.MeasureSpec.UNSPECIFIED, View.MeasureSpec.UNSPECIFIED)
        markerView.layout(0, 0, markerView.measuredWidth, markerView.measuredHeight)

        // Create bitmap from view
        val bitmap = createBitmap(markerView.measuredWidth, markerView.measuredHeight)
        val canvas = Canvas(bitmap)
        markerView.draw(canvas)

        return BitmapDescriptorFactory.fromBitmap(bitmap)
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

    /**
     * Clear the current route from map
     */
    fun clearRoute() {
        currentRoutePolyline?.remove()
        currentRoutePolyline = null
        routeInfoMarker?.remove()
        routeInfoMarker = null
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

    override fun onResume() {
        super.onResume()
        checkPermissionStatusOnResume()
    }

    private fun checkPermissionStatusOnResume() {
        val currentPermissionStatus = permissionManager.hasLocationPermissions()

        if (!locationPermissionGranted && currentPermissionStatus) {
            // Permission was granted while app was in background
            Log.d(TAG, "Location permission granted via Settings - initializing location features")
            locationPermissionGranted = true
            onLocationPermissionChanged(locationPermissionGranted)

            // Initialize location features that were previously unavailable
            handleLocationPermissionGrantedFromSettings()
        } else if (locationPermissionGranted && !currentPermissionStatus) {
            // Permission was revoked while app was in background (rare case)
            Log.d(TAG, "Location permission revoked via Settings")
            locationPermissionGranted = false
            onLocationPermissionChanged(locationPermissionGranted)
            handleLocationPermissionRevoked()
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleLocationPermissionGrantedFromSettings() {
        lifecycleScope.launch {
            try {
                // Enable location features on existing map
                googleMap?.let { map ->
                    enableMyLocationOnMap()

                    // Initialize Navigation SDK if not already done
                    initializeNavigationSdk()

                    // Setup navigation features if Navigator is ready
                    if (::navigationManager.isInitialized) {
                        navigationManager.navigatorReady.await()
                        navigationFragment.let { navFragment ->
                            navigationManager.setNavigationFragment(navFragment)
                            map.followMyLocation(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
                            navFragment.isNavigationUiEnabled = false
                            setupNavigationControls()
                        }
                    }
                }

                // Get current location and move camera
                viewModel.getCurrentLocation()

                Log.d(
                    TAG,
                    "Location features successfully initialized after permission grant via Settings",
                )
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Error initializing location features after Settings permission grant: ${e.message}",
                    e,
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleLocationPermissionRevoked() {
        // Disable location features
        googleMap?.isMyLocationEnabled = false

        // Stop any ongoing location updates
        viewModel.stopLocationUpdates()

        Log.d(TAG, "Location features disabled due to permission revocation")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (navigationManager.getNavigator() != null) {
            navigationManager.getNavigator()?.stopGuidance()
        }
        navigationManager.cleanup()
        googleMap = null
    }

    /**
     * Returns the ID of the container view for the map fragment.
     */
    abstract fun getMapContainerId(): Int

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
        navigationManager.stopNavigation()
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
        if (marker == routeInfoMarker) {
            val infoView = LayoutInflater
                .from(requireContext())
                .inflate(R.layout.view_route_info_marker, null)

            val tvRouteInfo = infoView.findViewById<TextView>(R.id.tv_route_info)
            tvRouteInfo.text = marker.title

            return infoView
        }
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

    private fun displayMessage(message: String) {
        Log.d(TAG, message)
    }

    protected abstract fun hasFirePointMarker(): Boolean

    protected abstract fun addFirePointMarker(position: LatLng): Boolean

    /**
     * Stop navigation and return to normal map mode
     */
    @SuppressLint("MissingPermission")
    protected open fun stopNavigationMode() {
        if (navigationManager.isNavigatorReady && locationPermissionGranted) {
            navigationManager.getNavigator()?.let { navigator ->
                navigator.stopGuidance()
                navigator.clearDestinations()
                navigator.simulator?.unsetUserLocation()
            }

            // Clear any route polylines from the regular map
            clearRoute()

            try {
                googleMap?.followMyLocation(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
            } catch (e: Exception) {
                Logger.e(TAG, "Error following my location: ${e.message}")
            }
            navigationManager.apply {
                setAudioGuidance(false)
                stopNavigationAndReturnToMapMode()
            }
        } else {
            clearRoute()
        }

        // Reset navigation fragment UI to disabled state
        if (::navigationFragment.isInitialized && navigationFragment.isAdded) {
            navigationFragment.apply {
                isNavigationUiEnabled = false
                setupNavigationModeInsets(false)
            }
        }
    }

    @SuppressLint("MissingPermission")
    protected open fun startNavigationMode() {
        if (!locationPermissionGranted || !navigationManager.isNavigatorReady) {
            return
        }
        googleMap?.followMyLocation(GoogleMap.CameraPerspective.TILTED)
        navigationManager.setAudioGuidance(true)
        navigationFragment.apply {
            isNavigationUiEnabled = true
            setCustomControl(cancelNavigationControl, CustomControlPosition.BOTTOM_END_BELOW)
            setupNavigationModeInsets(true)
        }

        // For debug purposes
        navigationManager.enableSimulation()
    }

    private fun setupNavigationModeInsets(isNavigation: Boolean) {
        navigationFragment.view?.let { navView ->
            ViewCompat.setOnApplyWindowInsetsListener(navView) { view, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                if (isNavigation) {
                    applyHeaderPadding(view, systemBars.top)
                }
                insets
            }
            ViewCompat.requestApplyInsets(navView)
        }
    }

    private fun applyHeaderPadding(navView: View, statusBarHeight: Int) {
        // Tìm và apply padding cho các navigation UI components
        findAndPaddingNavigationHeader(navView, statusBarHeight)
    }

    private fun findAndPaddingNavigationHeader(view: View, statusBarHeight: Int) {
        when (view) {
            is ViewGroup -> {
                // Tìm header container trong navigation UI
                if (isNavigationHeaderContainer(view)) {
                    view.updatePadding(top = statusBarHeight)
                    return
                }

                // Recursively check children
                for (i in 0 until view.childCount) {
                    findAndPaddingNavigationHeader(view.getChildAt(i), statusBarHeight)
                }
            }
        }
    }

    private fun isNavigationHeaderContainer(view: ViewGroup): Boolean {
        return view is ViewPager2
    }

    override fun onError(error: NavigationManager.NavigationError, message: String) {
        when (error) {
            NavigationManager.NavigationError.NOT_AUTHORIZED -> displayMessage(
                "Error loading Navigation SDK: API key invalid or not authorized to use Navigation SDK."
            )

            NavigationManager.NavigationError.TERMS_NOT_ACCEPTED -> displayMessage(
                "Error loading Navigation SDK: User did not accept Navigation Terms of Use."
            )

            NavigationManager.NavigationError.LOCATION_PERMISSION_MISSING -> displayMessage(
                "Error loading Navigation SDK: Missing location permission."
            )

            else -> displayMessage("Error loading Navigation SDK: $message")
        }
    }

    override fun onNavigatorReady(navigator: Navigator) {
        // do nothing
    }

    override fun onArrival(waypointTitle: String, isFinalDestination: Boolean) {
        Log.d(TAG, "Arrived at waypoint: $waypointTitle")
        if (isFinalDestination) {
            stopNavigationMode()
        }
    }

    override fun onRemainingTimeOrDistanceChanged() {
        // do nothing
    }

    override fun onRoadSnappedLocationChanged(location: android.location.Location) {
        // do nothing
    }

    override fun onRawLocationChanged(location: android.location.Location) {
        // do nothing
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