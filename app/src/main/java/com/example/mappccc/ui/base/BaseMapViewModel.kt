package com.example.mappccc.ui.base

import androidx.lifecycle.viewModelScope
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.domain.model.Route
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCase
import com.example.mappccc.domain.usecase.GetDirectionsUseCase
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCase
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StartNavigationUseCase
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCase
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

sealed class MapEvent {
    data class LocationUpdated(val location: Location) : MapEvent()

    data class NavigationStarted(val route: Route) : MapEvent()

    object NavigationStopped : MapEvent()

    data class Error(val message: String) : MapEvent()
}

abstract class BaseMapViewModel<S, E>(
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase,
    private val getDirectionsUseCase: GetDirectionsUseCase,
    private val startLocationUpdatesUseCase: StartLocationUpdatesUseCase, // Added for continuous updates
    private val stopLocationUpdatesUseCase: StopLocationUpdatesUseCase,
    private val initNavigationSdkUseCase: InitNavigationSdkUseCase,
    private val startNavigationUseCase: StartNavigationUseCase,
) : BaseViewModel<S, E>() {

    // Current geographical location of the user.
    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()

    // State related to active navigation.
    private val _navigationState = MutableStateFlow(NavigationState())
    val navigationState: StateFlow<NavigationState> = _navigationState.asStateFlow()

    protected val _events = Channel<MapEvent>()
    val events = _events.receiveAsFlow()

    private var locationUpdatesJob: Job? = null

    init {
//        startObservingLocationUpdates()
    }

    /**
     * Called when the map is ready to be interacted with.
     * Triggers initial current location fetch and sets UI state to Ready.
     */
    fun onMapReady() {
        getCurrentLocation()
    }

    /**
     * Fetches the current location once.
     * Updates [_currentLocation] and sends [MapEvent.LocationUpdated] or [MapEvent.Error].
     */
    fun getCurrentLocation() {
        viewModelScope.launch {
            getCurrentLocationUseCase.invoke(Unit)
                .onSuccess { location ->
                    _currentLocation.value = location
                    _events.send(MapEvent.LocationUpdated(location))
                }
                .onFailure { error ->
                    Logger.e(TAG, "getCurrentLocation failed: ${error.message}")
                }
        }
    }

    /**
     * Starts continuous observation of location updates.
     * This method collects from the flow provided by [startLocationUpdatesUseCase].
     * The updates are then reflected in [_currentLocation] and emitted as [MapEvent.LocationUpdated].
     */
    private fun startObservingLocationUpdates() {
        locationUpdatesJob?.cancel()

        locationUpdatesJob = viewModelScope.launch {
            startLocationUpdatesUseCase.invoke(null)
                .onSuccess { flow ->
                    flow.catch { error ->
                        Logger.e(TAG, "Location updates failed: ${error.message}")
                    }.collectLatest { location ->
                        _currentLocation.value = location
                        _events.send(MapEvent.LocationUpdated(location))
                    }
                }
                .onFailure { error ->
                    Logger.e(TAG, "Failed to start location updates: ${error.message}")
                }
        }
    }

    /**
     * Stops continuous location updates.
     * Should be called when location updates are no longer needed (e.g., on Fragment pause/destroy).
     */
    fun stopLocationUpdates() {
        locationUpdatesJob?.cancel()
        locationUpdatesJob = null
        stopLocationUpdatesUseCase.invoke(Unit)
        Logger.d(TAG, "Stopped location updates.")
    }

    /**
     * Initiates navigation to a specified destination.
     * First calculates the route, then starts navigation if successful.
     * Updates [mapUiState] and [navigationState], and sends [MapEvent.NavigationStarted] or [MapEvent.Error].
     * @param destination The target location for navigation.
     */
    fun navigateToLocation(destination: Location) {
        viewModelScope.launch {
            // Ensure we have a current location as origin
            val origin = _currentLocation.value
            if (origin == null) {
                val errorMessage = "Current location not available to start navigation."
                Logger.e(TAG, errorMessage)
                return@launch
            }

            getDirectionsUseCase.invoke(GetDirectionsUseCase.Params(origin, destination))
                .onSuccess { route ->
                    // do something
                }
                .onFailure { error ->
                    val errorMessage = error.message ?: "Failed to calculate route"
                    Logger.e(TAG, errorMessage)
                }
        }
    }

    fun initNavigationSdk() {
        initNavigationSdkUseCase.invoke(Unit)
    }

    fun startNavigation(latLng: LatLng) {
        viewModelScope.launch {
            startNavigationUseCase.invoke(latLng).onSuccess {
                Logger.d(TAG, "Navigation started")
            }.onFailure {
                Logger.e(TAG, "Navigation failed ${it}")
            }
        }
    }
}