package com.example.mappccc.data.repository.navigation

import android.app.Application
import android.content.Context
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationStatus
import com.example.mappccc.domain.model.Route
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NavigationRepository using NavigationManager
 * Manages navigation state and delegates to NavigationManager for actual operations
 */
@Singleton
class NavigationRepositoryImpl @Inject constructor(
    private val locationRepository: com.example.mappccc.data.repository.location.LocationRepository,
    @ApplicationContext private val context: Context
) : NavigationRepository {

    private val navigationManager = NavigationManager.getInstance()
    private val _navigationStatus = MutableStateFlow(NavigationStatus.IDLE)
    private var isInitialized = false

    override suspend fun getCurrentLocation(): Location {
        return locationRepository.getCurrentLocation()
    }

    override suspend fun initializeNavigationSdk() {
        if (isInitialized) {
            Logger.d(TAG, "Navigation SDK already initialized")
            return
        }

        try {
            when (context) {
                is Application -> {
                    navigationManager.initialize(context, createNavigationCallback())
                }

                else -> {
                    val application = context.applicationContext as? Application
                    if (application != null) {
                        navigationManager.initialize(application, createNavigationCallback())
                    } else {
                        throw IllegalStateException("Context must be Application or provide Application context")
                    }
                }
            }
            isInitialized = true
            Logger.d(TAG, "Navigation SDK initialization started")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to initialize Navigation SDK: ${e.message}")
            _navigationStatus.value = NavigationStatus.ERROR
            throw NavigationInitializationException("Failed to initialize Navigation SDK", e)
        }
    }

    private fun createNavigationCallback() = object : NavigationManager.NavigationCallback {
        override fun onNavigatorReady(navigator: com.google.android.libraries.navigation.Navigator) {
            Logger.d(TAG, "Navigator ready in repository")
            _navigationStatus.value = NavigationStatus.IDLE
        }

        override fun onError(error: NavigationManager.NavigationError, message: String) {
            Logger.e(TAG, "Navigation error in repository: $error - $message")
            _navigationStatus.value = NavigationStatus.ERROR
        }

        override fun onArrival(waypointTitle: String, isFinalDestination: Boolean) {
            Logger.d(TAG, "Arrival event: $waypointTitle, final: $isFinalDestination")
            if (isFinalDestination) {
                _navigationStatus.value = NavigationStatus.ARRIVED
            }
        }

        override fun onRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {
            Logger.d(TAG, "Route changed: $currentWaypoint")
        }

        override fun onRemainingTimeOrDistanceChanged() {
            // Navigation is active if we're getting time/distance updates
            if (_navigationStatus.value != NavigationStatus.NAVIGATING) {
                _navigationStatus.value = NavigationStatus.NAVIGATING
            }
        }

        override fun onNavigationStopped() {
            Logger.d(TAG, "Navigation stopped in repository")
            _navigationStatus.value = NavigationStatus.IDLE
        }
    }

    override suspend fun isNavigatorReady(): Boolean {
        return try {
            navigationManager.isNavigatorReady
        } catch (e: Exception) {
            Logger.e(TAG, "Error checking navigator ready state: ${e.message}")
            false
        }
    }

    override suspend fun startNavigation(route: Route) {
        if (!isInitialized) {
            throw NavigationNotInitializedException("Navigation SDK not initialized")
        }

        try {
            _navigationStatus.value = NavigationStatus.CALCULATING_ROUTE

            // Convert route to waypoints and start navigation
            val waypoints = route.points.map { point ->
                com.example.mappccc.ui.common.WaypointData.fromLatLng(
                    com.google.android.gms.maps.model.LatLng(point.latitude, point.longitude),
                    "Waypoint"
                )
            }

            if (waypoints.isNotEmpty()) {
                navigationManager.navigateToDestinations(
                    waypoints,
                    object : NavigationManager.RouteCallback {
                        override fun onRouteReady(
                            duration: Int,
                            distance: Int,
                            bounds: com.google.android.gms.maps.model.LatLngBounds?
                        ) {
                            _navigationStatus.value = NavigationStatus.NAVIGATING
                            Logger.d(TAG, "Route ready, starting navigation")
                        }

                        override fun onRouteError(
                            error: NavigationManager.NavigationError,
                            message: String
                        ) {
                            _navigationStatus.value = NavigationStatus.ERROR
                            Logger.e(TAG, "Route error: $error - $message")
                        }
                    })
            } else {
                throw IllegalArgumentException("No waypoints provided for navigation")
            }
        } catch (e: Exception) {
            _navigationStatus.value = NavigationStatus.ERROR
            Logger.e(TAG, "Failed to start navigation: ${e.message}")
            throw NavigationException("Failed to start navigation", e)
        }
    }

    override suspend fun stopNavigation() {
        try {
            navigationManager.stopNavigationAndReturnToMapMode()
            _navigationStatus.value = NavigationStatus.IDLE
            Logger.d(TAG, "Navigation stopped successfully")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to stop navigation: ${e.message}")
            throw NavigationException("Failed to stop navigation", e)
        }
    }

    override suspend fun setAudioGuidance(enabled: Boolean) {
        try {
            navigationManager.setAudioGuidance(enabled)
            Logger.d(TAG, "Audio guidance set to: $enabled")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to set audio guidance: ${e.message}")
            throw NavigationException("Failed to set audio guidance", e)
        }
    }

    override suspend fun enableSimulation(speedMultiplier: Float) {
        try {
            navigationManager.enableSimulation(speedMultiplier)
            Logger.d(TAG, "Simulation enabled with speed multiplier: $speedMultiplier")
        } catch (e: Exception) {
            Logger.e(TAG, "Failed to enable simulation: ${e.message}")
            throw NavigationException("Failed to enable simulation", e)
        }
    }

    override fun observeNavigationStatus(): Flow<NavigationStatus> {
        return _navigationStatus.asStateFlow()
    }

    override fun isNavigationActive(): Boolean {
        return try {
            navigationManager.isNavigationActive() || _navigationStatus.value == NavigationStatus.NAVIGATING
        } catch (e: Exception) {
            Logger.e(TAG, "Error checking navigation active state: ${e.message}")
            false
        }
    }

    /**
     * Custom exceptions for navigation operations
     */
    class NavigationInitializationException(message: String, cause: Throwable? = null) :
        Exception(message, cause)

    class NavigationNotInitializedException(message: String) : Exception(message)
    class NavigationException(message: String, cause: Throwable? = null) : Exception(message, cause)
}