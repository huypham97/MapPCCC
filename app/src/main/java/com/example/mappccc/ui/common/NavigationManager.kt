package com.example.mappccc.ui.common

import android.Manifest
import android.R.id.message
import android.annotation.SuppressLint
import android.app.Activity
import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.util.Log
import androidx.core.content.ContextCompat
import com.example.mappccc.utils.Logger
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.RoadSnappedLocationProvider
import com.google.android.libraries.navigation.SimulationOptions
import com.google.android.libraries.navigation.SupportNavigationFragment
import com.google.android.libraries.navigation.Waypoint
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Deferred

/**
 * NavigationManager - A centralized manager for Google Navigation SDK
 * Handles navigation initialization, route management, and listener registration
 */
class NavigationManager private constructor() {

    companion object {
        private const val TAG = "NavigationManager"

        @Volatile
        private var INSTANCE: NavigationManager? = null

        fun getInstance(): NavigationManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: NavigationManager().also { INSTANCE = it }
            }
        }
    }

    // Navigation components
    private var navigator: Navigator? = null
    private var roadSnappedLocationProvider: RoadSnappedLocationProvider? = null
    private var navigationFragment: SupportNavigationFragment? = null
    private var applicationContext: Application? = null

    private var _navigatorReadyDeferred = CompletableDeferred<Navigator>()
    val navigatorReady: Deferred<Navigator>
        get() = _navigatorReadyDeferred

    // State management
    var isNavigatorReady: Boolean = false
        private set
    var isJourneyInProgress: Boolean = false
        private set
    var isLocationPermissionGranted: Boolean = false
        set(value) {
            field = value
            if (value && !isNavigatorReady) {
                // Re-initialize if permission was just granted
                lastContext?.let { context ->
                    lastCallback?.let { callback ->
                        initializeNavigationSdk(context, callback)
                    }
                }
            }
        }

    // Listeners
    private var arrivalListener: Navigator.ArrivalListener? = null
    private var routeChangedListener: Navigator.RouteChangedListener? = null
    private var remainingTimeOrDistanceChangedListener: Navigator.RemainingTimeOrDistanceChangedListener? =
        null
    private var locationListener: RoadSnappedLocationProvider.LocationListener? = null

    // Callbacks
    private var navigationCallback: NavigationCallback? = null
    private var locationCallback: LocationCallback? = null
    private var routeCallback: RouteCallback? = null

    // Cache for re-initialization
    private var lastContext: Context? = null
    private var lastCallback: NavigationCallback? = null

    /**
     * Initialize NavigationManager with Activity
     */
    fun initialize(activity: Activity, callback: NavigationCallback) {
        this.navigationCallback = callback
        this.lastContext = activity
        this.lastCallback = callback
        this.applicationContext = activity.application
        initializeNavigationSdk(activity, callback)
    }

    /**
     * Initialize NavigationManager with Application
     */
    fun initialize(application: Application, callback: NavigationCallback) {
        this.navigationCallback = callback
        this.lastContext = application
        this.lastCallback = callback
        this.applicationContext = application
        initializeNavigationSdk(application, callback)
    }

    /**
     * Check location permission
     */
    private fun checkLocationPermission(context: Context) {
        isLocationPermissionGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Initialize Navigation SDK with Activity
     */
    private fun initializeNavigationSdk(activity: Activity, callback: NavigationCallback) {
        NavigationApi.getNavigator(activity, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                this@NavigationManager.navigator = navigator
                isNavigatorReady = true
                Log.d(TAG, "Navigator ready")
                callback.onNavigatorReady(navigator)
                _navigatorReadyDeferred.complete(navigator)
            }

            override fun onError(errorCode: Int) {
                val error = mapNavigationApiError(errorCode)
                val message = getErrorMessage(errorCode)
                Log.e(TAG, "Navigation SDK error: $message")
                callback.onError(error, message)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }
        })
    }

    /**
     * Initialize Navigation SDK with Application
     */
    private fun initializeNavigationSdk(application: Application, callback: NavigationCallback) {
        NavigationApi.getNavigator(application, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                this@NavigationManager.navigator = navigator
                isNavigatorReady = true
                Log.d(TAG, "Navigator ready")
                callback.onNavigatorReady(navigator)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }

            override fun onError(errorCode: Int) {
                val error = mapNavigationApiError(errorCode)
                val message = getErrorMessage(errorCode)
                Log.e(TAG, "Navigation SDK error: $message")
                callback.onError(error, message)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }
        })
    }

    /**
     * Generic initialization method that handles both Activity and Application
     */
    private fun initializeNavigationSdk(context: Context, callback: NavigationCallback) {
        when (context) {
            is Activity -> initializeNavigationSdkWithActivity(context, callback)
            is Application -> initializeNavigationSdkWithApplication(context, callback)
            else -> {
                // Try to get Application from context
                val application = context.applicationContext
                if (application is Application) {
                    initializeNavigationSdkWithApplication(application, callback)
                    _navigatorReadyDeferred.completeExceptionally(
                        RuntimeException("Navigation SDK initialization failed: $message")
                    )
                } else {
                    callback.onError(
                        NavigationError.INVALID_CONTEXT,
                        "Context must be an Activity or Application instance"
                    )
                    _navigatorReadyDeferred.completeExceptionally(
                        RuntimeException("Navigation SDK initialization failed: $message")
                    )
                }
            }
        }
    }

    /**
     * Helper method to initialize with Activity (to avoid method name collision)
     */
    private fun initializeNavigationSdkWithActivity(
        activity: Activity,
        callback: NavigationCallback
    ) {
        NavigationApi.getNavigator(activity, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                this@NavigationManager.navigator = navigator
                isNavigatorReady = true
                Log.d(TAG, "Navigator ready")
                callback.onNavigatorReady(navigator)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }

            override fun onError(errorCode: Int) {
                val error = mapNavigationApiError(errorCode)
                val message = getErrorMessage(errorCode)
                Log.e(TAG, "Navigation SDK error: $message")
                callback.onError(error, message)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }
        })
    }

    /**
     * Helper method to initialize with Application (to avoid method name collision)
     */
    private fun initializeNavigationSdkWithApplication(
        application: Application,
        callback: NavigationCallback
    ) {
        NavigationApi.getNavigator(application, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                this@NavigationManager.navigator = navigator
                isNavigatorReady = true
                Log.d(TAG, "Navigator ready")
                callback.onNavigatorReady(navigator)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }

            override fun onError(errorCode: Int) {
                val error = mapNavigationApiError(errorCode)
                val message = getErrorMessage(errorCode)
                Log.e(TAG, "Navigation SDK error: $message")
                callback.onError(error, message)
                _navigatorReadyDeferred.completeExceptionally(
                    RuntimeException("Navigation SDK initialization failed: $message")
                )
            }
        })
    }

    /**
     * Set navigation fragment
     */
    @SuppressLint("MissingPermission")
    fun setNavigationFragment(fragment: SupportNavigationFragment) {
        this.navigationFragment = fragment
        this.navigationFragment?.apply {
            setRecenterButtonEnabled(false)
        }
    }

    /**
     * Navigate to multiple destinations
     */
    fun navigateToDestinations(
        waypointDataList: List<WaypointData>,
        callback: RouteCallback
    ) {
        if (!isNavigatorReady) {
            callback.onRouteError(NavigationError.NAVIGATOR_NOT_READY, "Navigator not ready")
            return
        }

        this.routeCallback = callback
        val waypoints = createWaypoints(waypointDataList)

        if (waypoints.isEmpty()) {
            callback.onRouteError(NavigationError.INVALID_WAYPOINTS, "No valid waypoints created")
            return
        }

        navigator?.let { nav ->
            val pendingRoute = nav.setDestinations(waypoints)
            pendingRoute.setOnResultListener { code ->
                handleRouteResult(code)
            }
        }
    }

    /**
     * Navigate to single destination
     */
    fun navigateToDestination(waypointData: WaypointData, callback: RouteCallback) {
        navigateToDestinations(listOf(waypointData), callback)
    }

    /**
     * Create waypoints from waypoint data
     */
    private fun createWaypoints(waypointDataList: List<WaypointData>): List<Waypoint> {
        return waypointDataList.mapNotNull { data ->
            try {
                val builder = Waypoint.builder().setTitle(data.title)

                when {
                    data.placeId != null -> builder.setPlaceIdString(data.placeId)
                    data.latLng != null -> builder.setLatLng(
                        data.latLng.latitude,
                        data.latLng.longitude
                    )

                    else -> return@mapNotNull null
                }

                builder.build()
            } catch (e: Waypoint.UnsupportedPlaceIdException) {
                Log.e(TAG, "Unsupported place ID: ${data.placeId}", e)
                null
            }
        }
    }

    /**
     * Handle route calculation result
     */
    private fun handleRouteResult(code: Navigator.RouteStatus) {
        when (code) {
            Navigator.RouteStatus.OK -> {
                isJourneyInProgress = true
                registerNavigationListeners()

                // Enable audio guidance
                navigator?.setAudioGuidance(Navigator.AudioGuidance.SILENT)

                // Start guidance
//                navigator?.startGuidance()

                val boundsBuilder = LatLngBounds.Builder()
                navigator?.routeSegments?.forEach { segment ->
                    segment.latLngs?.forEach { latLng ->
                        boundsBuilder.include(latLng)
                    }
                }

                // Get times and distances
                navigator?.timeAndDistanceList?.first()?.let {
                    routeCallback?.onRouteReady(
                        distance = it.meters,
                        duration = it.seconds,
                        bounds = boundsBuilder.build(),
                    )
                } ?: run {
                    Logger.e(TAG, "No route found")
                }
            }

            Navigator.RouteStatus.NO_ROUTE_FOUND -> {
                routeCallback?.onRouteError(NavigationError.NO_ROUTE_FOUND, "No route found")
            }

            Navigator.RouteStatus.NETWORK_ERROR -> {
                routeCallback?.onRouteError(NavigationError.NETWORK_ERROR, "Network error")
            }

            Navigator.RouteStatus.ROUTE_CANCELED -> {
                routeCallback?.onRouteError(NavigationError.ROUTE_CANCELED, "Route canceled")
            }

            else -> {
                routeCallback?.onRouteError(NavigationError.UNKNOWN_ERROR, "Unknown error: $code")
            }
        }
    }

    /**
     * Register navigation listeners
     */
    private fun registerNavigationListeners() {
        navigator?.let { nav ->
            // Arrival listener
            arrivalListener = Navigator.ArrivalListener { arrivalEvent ->
                val waypointTitle = nav.currentRouteSegment?.destinationWaypoint?.title ?: "Unknown"

                navigationCallback?.onArrival(waypointTitle, arrivalEvent.isFinalDestination)

                if (!arrivalEvent.isFinalDestination) {
                    nav.continueToNextDestination()
                    nav.startGuidance()
                } else {
                    isJourneyInProgress = false
                }
            }
            nav.addArrivalListener(arrivalListener)

            // Route changed listener
            routeChangedListener = Navigator.RouteChangedListener {
                val currentWaypoint =
                    nav.currentRouteSegment?.destinationWaypoint?.title ?: "Unknown"
                val timeAndDistanceList = nav.timeAndDistanceList
                if (timeAndDistanceList.isNotEmpty()) {
                    val firstTimeAndDistance = timeAndDistanceList.first()
                    navigationCallback?.onRouteChanged(
                        currentWaypoint = currentWaypoint,
                        duration = firstTimeAndDistance.seconds,
                        distance = firstTimeAndDistance.meters,
                    )
                } else {
                    Log.w(TAG, "TimeAndDistanceList is empty, using default values")
                    navigationCallback?.onRouteChanged(
                        currentWaypoint = currentWaypoint,
                        duration = 0,
                        distance = 0,
                    )
                }
            }
            nav.addRouteChangedListener(routeChangedListener)

            // Time/Distance changed listener
            remainingTimeOrDistanceChangedListener =
                Navigator.RemainingTimeOrDistanceChangedListener {
                    navigationCallback?.onRemainingTimeOrDistanceChanged()
                }
            nav.addRemainingTimeOrDistanceChangedListener(
                60, 100, remainingTimeOrDistanceChangedListener
            )
            Navigator.ReroutingListener {
                Log.d(TAG, "Rerouting triggered")
            }

            // Location listener
            setupLocationListener()
        }
    }

    /**
     * Setup location listener
     */
    private fun setupLocationListener() {
        applicationContext?.let { app ->
            roadSnappedLocationProvider = NavigationApi.getRoadSnappedLocationProvider(app)

            roadSnappedLocationProvider?.let { provider ->
                locationListener = object : RoadSnappedLocationProvider.LocationListener {
                    override fun onLocationChanged(location: Location) {
                        locationCallback?.onRoadSnappedLocationChanged(location)
                    }

                    override fun onRawLocationUpdate(location: Location) {
                        locationCallback?.onRawLocationChanged(location)
                    }
                }
                provider.addLocationListener(locationListener)
            }
        }
    }

    /**
     * Enable simulation for testing
     */
    fun enableSimulation(speedMultiplier: Float = 5.0f) {
        if (isJourneyInProgress) {
            navigator?.simulator?.simulateLocationsAlongExistingRoute(
                SimulationOptions().speedMultiplier(speedMultiplier)
            )
        }
    }

    /**
     * Stop navigation and cleanup
     */
    fun stopNavigation() {
        if (isJourneyInProgress || navigator?.isGuidanceRunning == true) {
            navigator?.let { nav ->
                // Stop guidance
                nav.stopGuidance()

                // Clear destinations to remove route from map
                nav.clearDestinations()

                // Remove listeners
                removeListeners()

                // Update state
                isJourneyInProgress = false

                Log.d(TAG, "Navigation stopped and cleaned up")
            }
        }


    }

    fun stopNavigationAndReturnToMapMode() {
        navigator?.let { nav ->
            Log.d(TAG, "Navigation stopped and returned to map mode")
            // Stop guidance
            nav.stopGuidance()

            // Clear the route
            nav.clearDestinations()

            // Remove listeners
            removeListeners()

            // Update state
            isJourneyInProgress = false

            navigationCallback?.onNavigationStopped()
        }
    }

    fun stopGuidanceOnly() {
        navigator?.let { nav ->
            nav.stopGuidance()
            isJourneyInProgress = false
            Log.d(TAG, "Guidance stopped, route still visible")
        }
    }

    fun clearRoute() {
        navigator?.let { nav ->
            nav.clearDestinations()
            Log.d(TAG, "Route cleared from map")
        }
    }

    fun isNavigationActive(): Boolean {
        return isJourneyInProgress && navigator?.isGuidanceRunning == true
    }

    /**
     * Remove all listeners
     */
    private fun removeListeners() {
        navigator?.let { nav ->
            arrivalListener?.let { nav.removeArrivalListener(it) }
            routeChangedListener?.let { nav.removeRouteChangedListener(it) }
            remainingTimeOrDistanceChangedListener?.let {
                nav.removeRemainingTimeOrDistanceChangedListener(it)
            }
        }

        roadSnappedLocationProvider?.let { provider ->
            locationListener?.let { provider.removeLocationListener(it) }
        }
    }

    /**
     * Set location callback
     */
    fun setLocationCallback(callback: LocationCallback?) {
        this.locationCallback = callback
    }

    /**
     * Get navigator instance
     */
    fun getNavigator(): Navigator? = navigator

    /**
     * Cleanup resources
     */
    fun cleanup() {
        stopNavigation()
        removeListeners()
        navigator = null
        roadSnappedLocationProvider = null
        navigationFragment = null
        applicationContext = null
        navigationCallback = null
        locationCallback = null
        routeCallback = null
        lastContext = null
        lastCallback = null
        isNavigatorReady = false
        isJourneyInProgress = false
    }

    /**
     * Map NavigationApi error codes to custom errors
     */
    private fun mapNavigationApiError(errorCode: Int): NavigationError {
        return when (errorCode) {
            NavigationApi.ErrorCode.NOT_AUTHORIZED -> NavigationError.NOT_AUTHORIZED
            NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED -> NavigationError.TERMS_NOT_ACCEPTED
            NavigationApi.ErrorCode.NETWORK_ERROR -> NavigationError.NETWORK_ERROR
            NavigationApi.ErrorCode.LOCATION_PERMISSION_MISSING -> NavigationError.LOCATION_PERMISSION_MISSING
            else -> NavigationError.UNKNOWN_ERROR
        }
    }

    /**
     * Get error message for error code
     */
    private fun getErrorMessage(errorCode: Int): String {
        return when (errorCode) {
            NavigationApi.ErrorCode.NOT_AUTHORIZED ->
                "API key is invalid or not authorized to use Navigation SDK"

            NavigationApi.ErrorCode.TERMS_NOT_ACCEPTED ->
                "User did not accept the Navigation Terms of Use"

            NavigationApi.ErrorCode.NETWORK_ERROR ->
                "Network error occurred"

            NavigationApi.ErrorCode.LOCATION_PERMISSION_MISSING ->
                "Location permission is missing"

            else -> "Unknown error: $errorCode"
        }
    }

    // Callback Interfaces

    /**
     * Main navigation callback interface
     */
    interface NavigationCallback {
        fun onNavigatorReady(navigator: Navigator)
        fun onError(error: NavigationError, message: String)
        fun onArrival(waypointTitle: String, isFinalDestination: Boolean)
        fun onRouteChanged(currentWaypoint: String, duration: Int, distance: Int)
        fun onRemainingTimeOrDistanceChanged()
        fun onNavigationStopped()
    }

    /**
     * Route callback interface
     */
    interface RouteCallback {
        fun onRouteReady(duration: Int, distance: Int, bounds: LatLngBounds? = null)
        fun onRouteError(error: NavigationError, message: String)
    }

    /**
     * Location callback interface
     */
    interface LocationCallback {
        fun onRoadSnappedLocationChanged(location: Location)
        fun onRawLocationChanged(location: Location)
    }

    /**
     * Custom navigation error enum
     */
    enum class NavigationError {
        NOT_AUTHORIZED,
        TERMS_NOT_ACCEPTED,
        NETWORK_ERROR,
        LOCATION_PERMISSION_MISSING,
        NAVIGATOR_NOT_READY,
        INVALID_WAYPOINTS,
        NO_ROUTE_FOUND,
        ROUTE_CANCELED,
        INVALID_CONTEXT,
        UNKNOWN_ERROR
    }
}

/**
 * WaypointData - Data class for representing waypoint information
 */
data class WaypointData(
    val placeId: String? = null,
    val title: String? = null,
    val latLng: LatLng? = null,
    val address: String? = null
) {
    companion object {
        /**
         * Create waypoint from Place ID
         */
        fun fromPlaceId(placeId: String, title: String): WaypointData {
            return WaypointData(placeId = placeId, title = title)
        }

        /**
         * Create waypoint from LatLng
         */
        fun fromLatLng(latLng: LatLng, title: String): WaypointData {
            return WaypointData(latLng = latLng, title = title)
        }

        /**
         * Create waypoint with full data
         */
        fun create(
            placeId: String? = null,
            title: String,
            latLng: LatLng? = null,
            address: String? = null
        ): WaypointData {
            return WaypointData(placeId, title, latLng, address)
        }
    }
}