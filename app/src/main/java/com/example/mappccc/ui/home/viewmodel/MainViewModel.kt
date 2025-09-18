package com.example.mappccc.ui.home.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.mappccc.data.network.common.NoConnectivityException
import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.domain.model.LayerState
import com.example.mappccc.domain.model.Route
import com.example.mappccc.domain.usecase.AddFirePointAtCurrentLocationUseCase
import com.example.mappccc.domain.usecase.AddFirePointUseCase
import com.example.mappccc.domain.usecase.AddPointToLayerUseCase
import com.example.mappccc.domain.usecase.ClearAllLayersUseCase
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCase
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCase
import com.example.mappccc.domain.usecase.GetFirePointUseCase
import com.example.mappccc.domain.usecase.HasFirePointNearLocationUseCase
import com.example.mappccc.domain.usecase.HasFirePointUseCase
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCase
import com.example.mappccc.domain.usecase.IsLayerEnabledUseCase
import com.example.mappccc.domain.usecase.IsLoggedInUseCase
import com.example.mappccc.domain.usecase.ObserveFirePointUseCase
import com.example.mappccc.domain.usecase.ObserveLayerStatesUseCase
import com.example.mappccc.domain.usecase.ObserveNavigationStatusUseCase
import com.example.mappccc.domain.usecase.RemoveFirePointUseCase
import com.example.mappccc.domain.usecase.SetNavigationModeUseCase
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StartNavigationToLocationUseCase
import com.example.mappccc.domain.usecase.StartNavigationUseCase
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StopNavigationUseCase
import com.example.mappccc.domain.usecase.ToggleLayerUseCase
import com.example.mappccc.ui.base.BaseMapViewModel
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.ui.home.model.DirectionsResult
import com.example.mappccc.ui.home.model.LocationButtonState
import com.example.mappccc.ui.home.router.MainRouter
import com.example.mappccc.ui.search.view.SearchFragment.Companion.SEARCH_RESULT_KEY
import com.example.mappccc.ui.search.view.SearchFragment.Companion.SEARCH_SCREEN_KEY
import com.example.mappccc.utils.FacilityType
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.example.mappccc.utils.extentions.getParcelableCompat
import com.example.mappccc.utils.extentions.toLocation
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainViewState(
    val filterChips: List<LayerTypeDomainEntity> = emptyList(),
    val isLoading: Boolean = false,
    val layerStates: Map<String, LayerState> = emptyMap(),
    val route: Route? = null,
    val currentRoute: DirectionsResult = DirectionsResult(),
    val isNavigationActive: Boolean = false,
    val isSimulationActive: Boolean = false,
    val isLoggedIn: Boolean = false,
    val locationButtonState: LocationButtonState = LocationButtonState.fromPermissionStatus(false),
)

sealed class MainEvent {
    data class SelectLocationEvent(
        val isFromSearchBar: Boolean,
        val location: LocationSuggestionDomainEntity,
    ) : MainEvent()

    object AddFirePointAtCurrentLocationEvent : MainEvent()
    object ToggleFireHydrantEvent : MainEvent()
    object ExtinguishFireEvent : MainEvent()
    data class DirectToCurrentLocationEvent(val latLng: LatLng?) : MainEvent()
    data class DirectToFireLocationEvent(val latLng: LatLng?) : MainEvent()
    data class AddFirePointAtSelectedLocationEvent(val latLng: LatLng?) : MainEvent()
    data class ShowMarkFirePlaceDialogEvent(val latLng: LatLng?) : MainEvent()
    data class ConfirmAddFirePointEvent(val latLng: LatLng?) : MainEvent()
    data class ShowDetailFilterDialogEvent(val mapPoint: MapPointDomainEntity) : MainEvent()

    // Map events
    data class LocationUpdated(val latLng: LatLng) : MainEvent()
    data class NavigationStarted(val route: Route) : MainEvent()
    object NavigationStopped : MainEvent()
    data class MapClicked(val latLng: LatLng) : MainEvent()
    data class MarkerClicked(val mapPoint: MapPointDomainEntity) : MainEvent()
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val mainRouter: MainRouter,
    private val getAllLayerMapUseCase: GetAllLayerMapUseCase,
    private val toggleLayerUseCase: ToggleLayerUseCase,
    private val clearAllLayersUseCase: ClearAllLayersUseCase,
    private val observeLayerStatesUseCase: ObserveLayerStatesUseCase,
    private val isLayerEnabledUseCase: IsLayerEnabledUseCase,
    private val addPointToLayerUseCase: AddPointToLayerUseCase,
    private val startNavigationToLocationUseCase: StartNavigationToLocationUseCase,
    private val isLoggedInUseCase: IsLoggedInUseCase,
    private val addFirePointUseCase: AddFirePointUseCase,
    private val addFirePointAtCurrentLocationUseCase: AddFirePointAtCurrentLocationUseCase,
    private val removeFirePointUseCase: RemoveFirePointUseCase,
    private val hasFirePointUseCase: HasFirePointUseCase,
    private val getFirePointUseCase: GetFirePointUseCase,
    private val observeFirePointUseCase: ObserveFirePointUseCase,
    private val hasFirePointNearLocationUseCase: HasFirePointNearLocationUseCase,
    private val stopNavigationUseCase: StopNavigationUseCase,
    private val observeNavigationStatusUseCase: ObserveNavigationStatusUseCase,
    private val setNavigationModeUseCase: SetNavigationModeUseCase,
    getCurrentLocationUseCase: GetCurrentLocationUseCase,
    startLocationUpdatesUseCase: StartLocationUpdatesUseCase,
    stopLocationUpdatesUseCase: StopLocationUpdatesUseCase,
    initNavigationSdkUseCase: InitNavigationSdkUseCase,
    startNavigationUseCase: StartNavigationUseCase,
) : BaseMapViewModel<MainViewState, MainEvent>(
    getCurrentLocationUseCase,
    startLocationUpdatesUseCase,
    stopLocationUpdatesUseCase,
    initNavigationSdkUseCase,
) {

    override val initialUiState: MainViewState
        get() = MainViewState()

    init {
        loadFilterList()
        observeLayerStates()
        observeFirePointChanges()
        observeNavigationStatus()
    }

    /**
     * Layer Management
     */
    private fun loadFilterList() {
        viewModelScope.launch {
            getAllLayerMapUseCase.invoke(Unit).onSuccess {
                Logger.d(TAG, "getAllLayerMapUseCase called success")
                _uiState.update { currentState ->
                    currentState.copy(filterChips = it)
                }
            }
        }
    }

    private fun observeLayerStates() {
        viewModelScope.launch {
            observeLayerStatesUseCase.invoke(Unit).onSuccess { flow ->
                flow.collectLatest { layerStates ->
                    _uiState.update { currentState ->
                        currentState.copy(layerStates = layerStates)
                    }
                }
            }
        }
    }

    private fun observeFirePointChanges() {
        viewModelScope.launch {
            observeFirePointUseCase.invoke(Unit).onSuccess { flow ->
                flow.collectLatest { firePoint ->
                    // Update UI state based on fire point changes
                    Logger.d(TAG, "Fire point changed: $firePoint")
                }
            }
        }
    }

    private fun observeNavigationStatus() {
        viewModelScope.launch {
            observeNavigationStatusUseCase.invoke(Unit).onSuccess { flow ->
                flow.collectLatest { status ->
                    val isNavigationActive =
                        status == com.example.mappccc.domain.model.NavigationStatus.NAVIGATING
                    _uiState.update { currentState ->
                        currentState.copy(isNavigationActive = isNavigationActive)
                    }
                    Logger.d(TAG, "Navigation status changed: $status")
                }
            }
        }
    }

    fun toggleFilter(type: LayerTypeDomainEntity) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            toggleLayerUseCase.invoke(ToggleLayerUseCase.Params(type))
                .onSuccess { layerState ->
                    Logger.d(TAG, "Layer toggled successfully: ${type.id}")
                    _uiState.update { it.copy(isLoading = false) }
                }
                .onFailure { error ->
                    Logger.e(TAG, "Failed to toggle layer: ${type.id}, error: ${error.message}")
                    _uiState.update { it.copy(isLoading = false) }

                    when (error) {
                        is NoConnectivityException -> {
                            mainRouter.showNetworkConnectionError()
                        }
                    }
                }
        }
    }

    fun isLayerEnabled(type: LayerTypeDomainEntity): Boolean {
        viewModelScope.launch {
            isLayerEnabledUseCase.invoke(IsLayerEnabledUseCase.Params(type))
        }
        // For immediate UI feedback, check current state
        val layerKey = getLayerKey(type)
        return _uiState.value.layerStates[layerKey]?.isEnabled == true
    }

    fun getLayerKey(type: LayerTypeDomainEntity): String {
        return type.id
    }

    /**
     * Fire Point Management
     */
    fun handleExtinguishFire() {
        viewModelScope.launch {
            Logger.d(TAG, "Handling ExtinguishFireEvent - clearing all layers")
            clearAllLayersUseCase.invoke(Unit).onSuccess {
                removeFirePointUseCase.invoke(Unit).onSuccess {
                    mainRouter.showSuccessFireExtinguishNotification()
                }
            }
        }
    }

    fun handleClickMarkFirePlace(hasFirePointMarker: Boolean) {
        viewModelScope.launch {
            val hasFirePoint = hasFirePointUseCase.invoke(Unit).getOrDefault(false)

            if (hasFirePoint || hasFirePointMarker) {
                mainRouter.showWarningNotification()
            } else if (!_uiState.value.locationButtonState.isEnabled) {
                mainRouter.showErrorNotFindMyLocation()
            } else {
                mainRouter.showMarkFirePlaceDialog(
                    onPositiveClick = {
                        handleAddFirePointAtCurrentLocation()
                    },
                    onNegativeClick = { /* do nothing */ },
                )
            }
        }
    }

    private fun handleAddFirePointAtCurrentLocation() {
        viewModelScope.launch {
            addFirePointAtCurrentLocationUseCase.invoke(Unit).onSuccess {
                emitEvent(MainEvent.AddFirePointAtCurrentLocationEvent)
                autoEnableFireHydrantLayer()
            }.onFailure { error ->
                Logger.e(TAG, "Failed to add fire point at current location: ${error.message}")
            }
        }
    }

    fun handleAddFirePointAtSelectedLocation(latLng: LatLng?, hasFirePointMarker: Boolean) {
        viewModelScope.launch {
            val hasFirePoint = hasFirePointUseCase.invoke(Unit).getOrDefault(false)

            if (hasFirePoint || hasFirePointMarker) {
                mainRouter.showWarningNotification()
            } else {
                emitEvent(MainEvent.ShowMarkFirePlaceDialogEvent(latLng))
            }
        }
    }

    fun showMarkFirePlaceDialogForLocation(latLng: LatLng?) {
        mainRouter.showMarkFirePlaceDialog(
            onPositiveClick = {
                handleConfirmAddFirePoint(latLng)
            },
            onNegativeClick = { /* do nothing */ },
        )
    }

    private fun handleConfirmAddFirePoint(latLng: LatLng?) {
        if (latLng == null) return

        viewModelScope.launch {
            addFirePointUseCase.invoke(
                AddFirePointUseCase.Params(
                    latitude = latLng.latitude,
                    longitude = latLng.longitude,
                    description = "Manual fire point"
                )
            ).onSuccess {
                emitEvent(MainEvent.ConfirmAddFirePointEvent(latLng))
                autoEnableFireHydrantLayer()
            }.onFailure { error ->
                Logger.e(TAG, "Failed to add fire point: ${error.message}")
            }
        }
    }

    private fun autoEnableFireHydrantLayer() {
        val fireHydrantType =
            _uiState.value.filterChips.find { it is LayerTypeDomainEntity.FireHydrant }
        if (fireHydrantType != null && !isLayerEnabled(fireHydrantType)) {
            emitEvent(MainEvent.ToggleFireHydrantEvent)
        }
    }

    fun getFirePointCoordinates(): LatLng? {
        var coordinates: LatLng? = null
        viewModelScope.launch {
            getFirePointUseCase.invoke(Unit).onSuccess { firePoint ->
                coordinates = firePoint?.let { LatLng(it.latitude, it.longitude) }
            }
        }
        return coordinates
    }

    fun hasFirePointNearLocation(latLng: LatLng, toleranceMeters: Float = 50f): Boolean {
        var hasNearbyFirePoint = false
        viewModelScope.launch {
            hasFirePointNearLocationUseCase.invoke(
                HasFirePointNearLocationUseCase.Params(
                    latitude = latLng.latitude,
                    longitude = latLng.longitude,
                    toleranceMeters = toleranceMeters
                )
            ).onSuccess { result ->
                hasNearbyFirePoint = result
            }
        }
        return hasNearbyFirePoint
    }

    /**
     * Navigation Management
     */
    fun handleDirectUtilityToFireLocation(utilityLocate: LatLng?, firePointLocate: LatLng?) {
        if (utilityLocate != null && firePointLocate != null) {
            calculateRouteAndNavigate(origin = utilityLocate, destination = firePointLocate)
        } else {
            viewModelScope.launch {
                getFirePointUseCase.invoke(Unit).onSuccess { firePoint ->
                    if (firePoint != null && utilityLocate != null) {
                        val firePointLatLng = LatLng(firePoint.latitude, firePoint.longitude)
                        calculateRouteAndNavigate(
                            origin = utilityLocate,
                            destination = firePointLatLng
                        )
                    } else {
                        mainRouter.showNoFiresMessageAlertDialog()
                    }
                }.onFailure {
                    mainRouter.showNoFiresMessageAlertDialog()
                }
            }
        }
    }

    private fun calculateRouteAndNavigate(origin: LatLng?, destination: LatLng?) {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }

            destination?.toLocation()?.let { destinationLocation ->
                startNavigationToLocationUseCase.invoke(
                    StartNavigationToLocationUseCase.Params(destinationLocation)
                ).onSuccess { route ->
                    Logger.d(TAG, "Navigation started: $route")
                    updateUiState { copy(isLoading = false) }
                    onNavigationStarted(route)
                }.onFailure { error ->
                    Logger.e(TAG, "Failed to start navigation: ${error.message}")
                    updateUiState { copy(isLoading = false) }
                }
            }
        }
    }

    fun stopNavigation() {
        viewModelScope.launch {
            stopNavigationUseCase.invoke(Unit).onSuccess {
                Logger.d(TAG, "Navigation stopped successfully")
            }.onFailure { error ->
                Logger.e(TAG, "Failed to stop navigation: ${error.message}")
            }
        }
    }

    fun setNavigationMode(
        enableAudio: Boolean,
        enableSimulation: Boolean = false,
        speedMultiplier: Float = 1.0f
    ) {
        viewModelScope.launch {
            setNavigationModeUseCase.invoke(
                SetNavigationModeUseCase.Params(
                    enableAudioGuidance = enableAudio,
                    enableSimulation = enableSimulation,
                    speedMultiplier = speedMultiplier
                )
            ).onSuccess {
                Logger.d(
                    TAG,
                    "Navigation mode set: audio=$enableAudio, simulation=$enableSimulation"
                )
            }.onFailure { error ->
                Logger.e(TAG, "Failed to set navigation mode: ${error.message}")
            }
        }
    }

    /**
     * Search and Location Management
     */
    fun goToSearchScreen(isFromSearchBar: Boolean) {
        viewModelScope.launch {
            mainRouter.goToSearchScreen(SEARCH_SCREEN_KEY).let { bundle ->
                val result: LocationSuggestionDomainEntity? =
                    bundle.getParcelableCompat(SEARCH_RESULT_KEY)
                Logger.d(TAG, "Search result: $result")
                updateUiState {
                    copy(
                        currentRoute = currentRoute.copy(
                            destinationName = result?.description,
                        ),
                    )
                }
                emitEvent(MainEvent.SelectLocationEvent(isFromSearchBar, result ?: return@launch))
            }
        }
    }

    /**
     * Facility Management
     */
    fun handleShowDetailFilterMarkerFromFacility(
        destinationNearby: DestinationNearbyDomainEntity,
        facilityType: FacilityType,
    ) {
        viewModelScope.launch {
            val property = destinationNearby.property
            if (property?.lat == null || property.lng == null) return@launch

            val mapPoint = MapPointDomainEntity(
                latitude = property.lat,
                longitude = property.lng,
                type = facilityType.value,
                name = property.name,
                id = property.id,
                iconPoi = facilityType.iconPoi,
            )

            addPointToLayerUseCase.invoke(
                AddPointToLayerUseCase.Params(facilityType.layerTypeId, mapPoint)
            ).onSuccess {
                Logger.d(
                    TAG,
                    "Added facility point ${mapPoint.id} to layer ${facilityType.layerTypeId}"
                )
                emitEvent(MainEvent.ShowDetailFilterDialogEvent(mapPoint))
            }
        }
    }

    /**
     * UI Management
     */
    fun showMapTypeDialog(mapType: Int, key: String) {
        mainRouter.showMapTypeDialog(mapType, key)
    }

    fun handleSettingClicked() {
        mainRouter.showSettingDialog()
    }

    fun checkLoggedInSession() {
        viewModelScope.launch {
            isLoggedInUseCase.invoke(Unit).onSuccess {
                if (!it) {
                    mainRouter.goToLoginScreen()
                    return@launch
                }
                _uiState.update { currentState ->
                    currentState.copy(isLoggedIn = it)
                }
            }
        }
    }

    fun resetClearMarkersFlag(type: LayerTypeDomainEntity) {
        val layerKey = getLayerKey(type)
        resetClearMarkersFlag(layerKey)
    }

    fun resetClearMarkersFlag(typeId: String) {
        viewModelScope.launch {
            val currentLayerStates = _uiState.value.layerStates.toMutableMap()
            val currentLayerState = currentLayerStates[typeId]
            if (currentLayerState != null) {
                currentLayerStates[typeId] = currentLayerState.copy(shouldClearMarkers = false)
                updateUiState { copy(layerStates = currentLayerStates) }
            }
        }
    }

    override fun handleNavigationToDestination(
        origin: com.example.mappccc.domain.model.Location,
        destination: com.example.mappccc.domain.model.Location
    ) {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }

            startNavigationToLocationUseCase.invoke(
                StartNavigationToLocationUseCase.Params(destination)
            ).onSuccess { route ->
                Logger.d(TAG, "Navigation route calculated: $route")
                updateUiState { copy(isLoading = false) }
                onNavigationStarted(route)
            }.onFailure { error ->
                Logger.e(TAG, "Failed to calculate navigation route: ${error.message}")
                updateUiState { copy(isLoading = false) }
            }
        }
    }

    override fun handleLocationPermissionChange(hasPermission: Boolean) {
        _hasLocationPermission.value = hasPermission
        updateUiState {
            copy(locationButtonState = LocationButtonState.fromPermissionStatus(hasPermission))
        }
    }

    override fun onLocationUpdated(location: com.example.mappccc.domain.model.Location) {
        val latLng = LatLng(location.latitude, location.longitude)
        emitEvent(MainEvent.LocationUpdated(latLng))
    }

    override fun handleNavigationStopped() {
        updateUiState {
            copy(isNavigationActive = false, isSimulationActive = false)
        }
        emitEvent(MainEvent.NavigationStopped)
    }

    override fun handleMapReady(map: GoogleMap, hasLocationPermission: Boolean) {
        Logger.d(TAG, "Map ready - permission: $hasLocationPermission")
        // Initialize any map-specific configurations if needed
    }

    override fun handleRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {
        updateUiState {
            copy(
                currentRoute = currentRoute.copy(
                    distance = distance,
                    duration = duration,
                ),
            )
        }
    }

    override fun handleNavigatorReady() {
        Logger.d(TAG, "Navigator ready - enabling navigation features")
        // Navigator is ready, can now use navigation features
    }

    override fun handleNavigationError(error: NavigationManager.NavigationError, message: String) {
        Logger.e(TAG, "Navigation error: $error - $message")
        updateUiState { copy(isLoading = false, isNavigationActive = false) }

        when (error) {
            NavigationManager.NavigationError.NOT_AUTHORIZED -> {
            }

            NavigationManager.NavigationError.NETWORK_ERROR -> {
                mainRouter.showNetworkConnectionError()
            }

            NavigationManager.NavigationError.LOCATION_PERMISSION_MISSING -> {
                mainRouter.showErrorNotFindMyLocation()
            }

            else -> {
            }
        }
    }

    override fun handleArrival(waypointTitle: String, isFinalDestination: Boolean) {
        Logger.d(TAG, "Arrived at: $waypointTitle, final destination: $isFinalDestination")

        if (isFinalDestination) {
            stopNavigation()
        }
    }

    /**
     * Event handlers for UI interactions
     */
    fun onMapClicked(latLng: LatLng) {
        emitEvent(MainEvent.MapClicked(latLng))
    }

    fun onMarkerClicked(mapPoint: MapPointDomainEntity) {
        emitEvent(MainEvent.MarkerClicked(mapPoint))
    }

    fun onNavigationStarted(route: Route) {
        updateUiState {
            copy(
                isNavigationActive = true,
                currentRoute = currentRoute.copy(
                    distance = route.distance.toInt(),
                    duration = route.duration.toInt()
                )
            )
        }
        emitEvent(MainEvent.NavigationStarted(route))
    }

    /**
     * Permission and Location Management
     */
    fun requestCurrentLocation() {
        getCurrentLocation()
    }

    fun checkLocationPermissions(): Boolean {
        return _hasLocationPermission.value
    }

    fun updateLocationButtonState(isEnabled: Boolean) {
        updateUiState {
            copy(locationButtonState = LocationButtonState.fromPermissionStatus(isEnabled))
        }
    }

    /**
     * UI State Management
     */
    fun setLoadingState(isLoading: Boolean) {
        updateUiState { copy(isLoading = isLoading) }
    }

    fun updateCurrentRouteDestination(latLng: LatLng?, destinationName: String? = null) {
        updateUiState {
            copy(
                currentRoute = currentRoute.copy(
                    destination = latLng,
                    destinationName = destinationName
                )
            )
        }
    }

    /**
     * Validation Methods
     */
    fun canNavigate(): Boolean {
        return _hasLocationPermission.value && currentLocation.value != null
    }

    fun canAddFirePoint(): Boolean {
        return _hasLocationPermission.value && _uiState.value.locationButtonState.isEnabled
    }

    /**
     * Cleanup
     */
    override fun onCleared() {
        super.onCleared()
        stopLocationUpdates()
        Logger.d(TAG, "MainViewModel cleared")
    }
}