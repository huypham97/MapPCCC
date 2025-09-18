package com.example.mappccc.ui.base

import androidx.lifecycle.viewModelScope
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCase
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCase
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCase
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Base ViewModel for map-related functionality
 * Handles only core map business logic:
 * - Location management
 * - Navigation state
 * - Basic navigation callbacks
 */
abstract class BaseMapViewModel<S, E>(
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val startLocationUpdatesUseCase: StartLocationUpdatesUseCase,
    private val stopLocationUpdatesUseCase: StopLocationUpdatesUseCase,
    private val initNavigationSdkUseCase: InitNavigationSdkUseCase,
) : BaseViewModel<S, E>() {

    // Location state
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()

    // Navigation state
    private val _navigationState = MutableStateFlow(NavigationState())
    val navigationState: StateFlow<NavigationState> = _navigationState.asStateFlow()

    // Permission state
    protected val _hasLocationPermission = MutableStateFlow(false)
    val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

    private var locationUpdatesJob: Job? = null

    /**
     * Location Management
     */
    fun getCurrentLocation() {
        Logger.d(TAG, "Getting current location")
        viewModelScope.launch {
            getCurrentLocationUseCase.invoke(Unit)
                .onSuccess { location ->
                    _currentLocation.value = location
                    onLocationUpdated(location)
                }
                .onFailure { error ->
                    Logger.e(TAG, "getCurrentLocation failed: ${error.message}")
                    onLocationError(error)
                }
        }
    }

    private fun startObservingLocationUpdates() {
        locationUpdatesJob?.cancel()

        locationUpdatesJob = viewModelScope.launch {
            startLocationUpdatesUseCase.invoke(null)
                .onSuccess { flow ->
                    flow.catch { error ->
                        Logger.e(TAG, "Location updates failed: ${error.message}")
                        onLocationError(error)
                    }.collectLatest { location ->
                        _currentLocation.value = location
                        onLocationUpdated(location)
                    }
                }
                .onFailure { error ->
                    Logger.e(TAG, "Failed to start location updates: ${error.message}")
                    onLocationError(error)
                }
        }
    }

    fun stopLocationUpdates() {
        viewModelScope.launch {
            locationUpdatesJob?.cancel()
            locationUpdatesJob = null
            stopLocationUpdatesUseCase.invoke(Unit)
            Logger.d(TAG, "Stopped location updates.")
        }
    }

    /**
     * Permission Management
     */
    fun onLocationPermissionChanged(hasPermission: Boolean) {
        _hasLocationPermission.value = hasPermission

        if (hasPermission) {
            startObservingLocationUpdates()
        } else {
            stopLocationUpdates()
        }

        handleLocationPermissionChange(hasPermission)
    }

    /**
     * Map Management
     */
    fun onMapReady(map: GoogleMap, hasLocationPermission: Boolean) {
        Logger.d(TAG, "Map ready with permission: $hasLocationPermission")
        handleMapReady(map, hasLocationPermission)
    }

    /**
     * Navigation SDK Management
     */
    fun initializeNavigationSdk() {
        viewModelScope.launch {
            initNavigationSdkUseCase.invoke(Unit)
        }
    }

    /**
     * Navigation Callbacks
     */
    fun onNavigatorReady() {
        Logger.d(TAG, "Navigator ready")
        handleNavigatorReady()
    }

    fun onNavigationError(error: NavigationManager.NavigationError, message: String) {
        Logger.e(TAG, "Navigation error: $error - $message")
        handleNavigationError(error, message)
    }

    fun onArrival(waypointTitle: String, isFinalDestination: Boolean) {
        Logger.d(TAG, "Arrived at: $waypointTitle, final: $isFinalDestination")
        handleArrival(waypointTitle, isFinalDestination)
    }

    fun onRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {
        Logger.d(
            TAG,
            "Route changed - waypoint: $currentWaypoint, duration: $duration, distance: $distance"
        )
        handleRouteChanged(currentWaypoint, duration, distance)
    }

    fun onRemainingTimeOrDistanceChanged() {
        Logger.d(TAG, "Remaining time/distance changed")
        handleRemainingTimeOrDistanceChanged()
    }

    fun onNavigationStopped() {
        Logger.d(TAG, "Navigation stopped")
        _navigationState.value = NavigationState()
        handleNavigationStopped()
    }

    fun onRoadSnappedLocationChanged(location: android.location.Location) {
        handleRoadSnappedLocationChanged(location)
    }

    fun onRawLocationChanged(location: android.location.Location) {
        handleRawLocationChanged(location)
    }

    /**
     * Navigation to destination - Logic from original ViewModel
     */
    fun navigateToLocation(destination: Location) {
        viewModelScope.launch {
            // Ensure we have a current location as origin
            val origin = _currentLocation.value
            if (origin == null) {
                val errorMessage = "Current location not available to start navigation."
                Logger.e(TAG, errorMessage)
                onLocationError(Exception(errorMessage))
                return@launch
            }

            // This would use GetDirectionsUseCase - but keeping original logic structure
            Logger.d(TAG, "Navigation to destination: $destination from origin: $origin")
            handleNavigationToDestination(origin, destination)
        }
    }

    /**
     * Start navigation with LatLng - Original legacy method
     */
    fun startNavigation(latLng: LatLng) {
        viewModelScope.launch {
            val destination = Location(latLng.latitude, latLng.longitude)
            navigateToLocation(destination)
        }
    }

    /**
     * Abstract method for concrete implementation
     */
    protected open fun handleNavigationToDestination(origin: Location, destination: Location) {
        // To be implemented by concrete ViewModels
    }

    protected open fun onLocationUpdated(location: Location) {}
    protected open fun onLocationError(error: Throwable) {}
    protected open fun handleLocationPermissionChange(hasPermission: Boolean) {}
    protected open fun handleMapReady(map: GoogleMap, hasLocationPermission: Boolean) {}
    protected open fun handleNavigatorReady() {}
    protected open fun handleNavigationError(
        error: NavigationManager.NavigationError,
        message: String
    ) {
    }

    protected open fun handleArrival(waypointTitle: String, isFinalDestination: Boolean) {}
    protected open fun handleRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {}
    protected open fun handleRemainingTimeOrDistanceChanged() {}
    protected open fun handleNavigationStopped() {}
    protected open fun handleRoadSnappedLocationChanged(location: android.location.Location) {}
    protected open fun handleRawLocationChanged(location: android.location.Location) {}
}