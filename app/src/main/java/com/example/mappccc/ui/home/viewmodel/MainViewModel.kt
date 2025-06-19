package com.example.mappccc.ui.home.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.mappccc.data.network.common.NoConnectivityException
import com.example.mappccc.domain.entities.DestinationNearbyDomainEntity
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.LocationSuggestionDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.domain.model.Route
import com.example.mappccc.domain.usecase.GetAllLayerMapUseCase
import com.example.mappccc.domain.usecase.GetCurrentLocationUseCase
import com.example.mappccc.domain.usecase.GetDirectionsUseCase
import com.example.mappccc.domain.usecase.InitNavigationSdkUseCase
import com.example.mappccc.domain.usecase.IsLoggedInUseCase
import com.example.mappccc.domain.usecase.RequestGeoJsonUseCase
import com.example.mappccc.domain.usecase.StartLocationUpdatesUseCase
import com.example.mappccc.domain.usecase.StartNavigationUseCase
import com.example.mappccc.domain.usecase.StopLocationUpdatesUseCase
import com.example.mappccc.ui.base.BaseMapViewModel
import com.example.mappccc.ui.base.MapEvent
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
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LayerState(
    val isEnabled: Boolean = false,
    val points: List<MapPointDomainEntity> = emptyList(),
    val shouldClearMarkers: Boolean = false,
)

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
}

@HiltViewModel
class MainViewModel @Inject constructor(
    private val mainRouter: MainRouter,
    private val getAllLayerMapUseCase: GetAllLayerMapUseCase,
    private val requestGeoJsonUseCase: RequestGeoJsonUseCase,
    private val getDirectionsUseCase: GetDirectionsUseCase,
    private val isLoggedInUseCase: IsLoggedInUseCase,
    getCurrentLocationUseCase: GetCurrentLocationUseCase,
    startLocationUpdatesUseCase: StartLocationUpdatesUseCase,
    stopLocationUpdatesUseCase: StopLocationUpdatesUseCase,
    initNavigationSdkUseCase: InitNavigationSdkUseCase,
    startNavigationUseCase: StartNavigationUseCase,
) : BaseMapViewModel<MainViewState, MainEvent>(
    getCurrentLocationUseCase,
    getDirectionsUseCase,
    startLocationUpdatesUseCase,
    stopLocationUpdatesUseCase,
    initNavigationSdkUseCase,
    startNavigationUseCase,
) {

    override val initialUiState: MainViewState
        get() = MainViewState()

    init {
        loadFilterList()
    }

    fun loadFilterList() {
        viewModelScope.launch {
            getAllLayerMapUseCase.invoke(Unit).onSuccess {
                Logger.d(this@MainViewModel.TAG, "getAllLayerMapUseCase called success")
                _uiState.update { currentState ->
                    currentState.copy(filterChips = it)
                }
            }
        }
    }

    fun toggleFilter(type: LayerTypeDomainEntity) {
        viewModelScope.launch {
            val layerKey = getLayerKey(type)
            val currentLayerState = _uiState.value.layerStates[layerKey] ?: LayerState()
            if (currentLayerState.isEnabled) {
                // Disable layer - clear data and markers
                _uiState.update { currentState ->
                    val updatedLayerStates = currentState.layerStates.toMutableMap()
                    updatedLayerStates[layerKey] = LayerState(
                        isEnabled = false,
                        points = emptyList(),
                        shouldClearMarkers = true,
                    )
                    currentState.copy(
                        layerStates = updatedLayerStates,
                        isLoading = false,
                    )
                }
            } else {
                // Enable layer - start loading
                _uiState.update { currentState ->
                    val updatedLayerStates = currentState.layerStates.toMutableMap()
                    updatedLayerStates[layerKey] = LayerState(
                        isEnabled = true,
                        points = emptyList(),
                        shouldClearMarkers = false,
                    )
                    currentState.copy(
                        layerStates = updatedLayerStates,
                        isLoading = true,
                    )
                }

                // Request data
                requestGeoJsonUseCase.invoke(type).onSuccess { mapPoints ->
                    Logger.d(
                        this@MainViewModel.TAG,
                        "Successfully loaded ${mapPoints.size} points for layer: $layerKey",
                    )
                    _uiState.update { currentState ->
                        val updatedLayerStates = currentState.layerStates.toMutableMap()
                        updatedLayerStates[layerKey] = LayerState(
                            isEnabled = true,
                            points = mapPoints,
                            shouldClearMarkers = false,
                        )
                        currentState.copy(
                            layerStates = updatedLayerStates,
                            isLoading = false,
                        )
                    }
                }.onFailure {
                    Logger.e(
                        this@MainViewModel.TAG,
                        "Failed to load data for layer: $layerKey, error: ${it.message}",
                    )

                    _uiState.update { currentState ->
                        val updatedLayerStates = currentState.layerStates.toMutableMap()
                        updatedLayerStates[layerKey] = LayerState(
                            isEnabled = false,
                            points = emptyList(),
                            shouldClearMarkers = true,
                        )
                        currentState.copy(
                            layerStates = updatedLayerStates,
                            isLoading = false,
                        )
                    }

                    when (it) {
                        is NoConnectivityException -> {
                            mainRouter.showNetworkConnectionError()
                        }
                    }
                }
            }
        }
    }

    fun handleExtinguishFire() {
        viewModelScope.launch {
            Logger.d(TAG, "Handling ExtinguishFireEvent - clearing all layers")

            // Get all current layer keys
            val currentLayerStates = _uiState.value.layerStates.toMutableMap()
            val allLayerKeys = currentLayerStates.keys.toSet()

            val filterChipSets = _uiState.value.filterChips.map { getLayerKey(it) }.toSet()
            val combinedKey = allLayerKeys + filterChipSets

            val updateLayerStates = combinedKey.associateWith { layerKey ->
                LayerState(
                    isEnabled = false,
                    points = emptyList(),
                    shouldClearMarkers = true,
                )
            }

            updateUiState {
                copy(
                    layerStates = updateLayerStates,
                    isLoading = false,
                )
            }
        }
        mainRouter.showSuccessFireExtinguishNotification()
    }

    fun getLayerKey(type: LayerTypeDomainEntity): String {
        return when (type) {
            is LayerLevel2TypeDomainEntity -> type.id
            else -> type.id
        }
    }

    fun isLayerEnabled(type: LayerTypeDomainEntity): Boolean {
        val layerKey = getLayerKey(type)
        return _uiState.value.layerStates[layerKey]?.isEnabled == true
    }

    fun resetClearMarkersFlag(type: LayerTypeDomainEntity) {
        val layerKey = getLayerKey(type)
        resetClearMarkersFlag(layerKey)
    }

    fun resetClearMarkersFlag(typeId: String) {
        viewModelScope.launch {
            val updatedLayerStates = _uiState.value.layerStates.toMutableMap()
            val currentLayerState = updatedLayerStates[typeId]
            if (currentLayerState != null) {
                updatedLayerStates[typeId] = currentLayerState.copy(shouldClearMarkers = false)
            }
            updateUiState { copy(layerStates = updatedLayerStates) }
        }
    }

    fun goToSearchScreen(isFromSearchBar: Boolean) {
        viewModelScope.launch {
            mainRouter.goToSearchScreen(SEARCH_SCREEN_KEY).let { bundle ->
                val result: LocationSuggestionDomainEntity? =
                    bundle.getParcelableCompat(SEARCH_RESULT_KEY)
                Logger.d(this@MainViewModel.TAG, "Search result: $result")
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

    fun showMapTypeDialog(mapType: Int, key: String) {
        mainRouter.showMapTypeDialog(mapType, key)
    }

    fun handleClickMarkFirePlace(hasFirePointMarker: Boolean) {
        if (hasFirePointMarker) {
            mainRouter.showWarningNotification()
        } else if (!_uiState.value.locationButtonState.isEnabled) {
            mainRouter.showErrorNotFindMyLocation()
        } else {
            mainRouter.showMarkFirePlaceDialog(
                onPositiveClick = {
                    emitEvent(MainEvent.AddFirePointAtCurrentLocationEvent)
                    val fireHydrantType =
                        _uiState.value.filterChips.find { it is LayerTypeDomainEntity.FireHydrant }
                    if (fireHydrantType != null && !isLayerEnabled(fireHydrantType)) {
                        emitEvent(MainEvent.ToggleFireHydrantEvent)
                    }
                },
                onNegativeClick = {
                    // do nothing
                },
            )
        }
    }

    fun handleAddFirePointAtSelectedLocation(latLng: LatLng?, hasFirePointMarker: Boolean) {
        if (hasFirePointMarker) {
            mainRouter.showWarningNotification()
        } else {
            emitEvent(MainEvent.ShowMarkFirePlaceDialogEvent(latLng))
        }
    }

    fun showMarkFirePlaceDialogForLocation(latLng: LatLng?) {
        mainRouter.showMarkFirePlaceDialog(
            onPositiveClick = {
                emitEvent(MainEvent.ConfirmAddFirePointEvent(latLng))
                // Auto-enable fire hydrant layer if not already enabled
                val fireHydrantType =
                    _uiState.value.filterChips.find { it is LayerTypeDomainEntity.FireHydrant }
                if (fireHydrantType != null && !isLayerEnabled(fireHydrantType)) {
                    emitEvent(MainEvent.ToggleFireHydrantEvent)
                }
            },
            onNegativeClick = {
                // do nothing
            },
        )
    }

    fun handleDirectUtilityToFireLocation(utilityLocate: LatLng?, firePointLocate: LatLng?) {
        if (utilityLocate != null && firePointLocate != null) {
            calculateRouteAndNavigate(origin = utilityLocate, destination = firePointLocate)
        } else {
            mainRouter.showNoFiresMessageAlertDialog()
        }
    }

    private fun calculateRouteAndNavigate(origin: LatLng?, destination: LatLng?) {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            getDirectionsUseCase.invoke(
                GetDirectionsUseCase.Params(
                    origin?.toLocation() ?: return@launch,
                    destination?.toLocation() ?: return@launch,
                )
            ).onSuccess { result ->
                Logger.d(this@MainViewModel.TAG, "Directions: $result")
                updateUiState { copy(isLoading = false) }
                _events.send(MapEvent.NavigationStarted(result))
            }.onFailure {
                Logger.e(this@MainViewModel.TAG, "Failed to get directions: ${it.message}")
                updateUiState { copy(isLoading = false) }
            }
        }
    }

    fun handleShowDetailFilterMarkerFromFacility(
        destinationNearby: DestinationNearbyDomainEntity,
        facilityType: FacilityType,
    ) {
        viewModelScope.launch {
            val property = destinationNearby.property
            if (property == null || property.lat == null || property.lng == null) {
                return@launch
            }
            val mapPoint = MapPointDomainEntity(
                latitude = property.lat,
                longitude = property.lng,
                type = facilityType.value,
                name = property.name,
                id = property.id,
                iconPoi = facilityType.iconPoi,
            )

            val layerKey = facilityType.layerTypeId
            val currentLayerState = _uiState.value.layerStates[layerKey] ?: LayerState()
            val pointExists = currentLayerState.points.any {
                it.id == mapPoint.id &&
                        it.latitude == mapPoint.latitude &&
                        it.longitude == mapPoint.longitude
            }

            if (!pointExists) {
                val updatedPoints = currentLayerState.points.toMutableList().apply {
                    add(mapPoint)
                }

                val updatedLayerState = currentLayerState.copy(
                    points = updatedPoints,
                    isEnabled = true,
                )

                _uiState.update { currentState ->
                    val updatedLayerStates = currentState.layerStates.toMutableMap()
                    updatedLayerStates[layerKey] = updatedLayerState
                    currentState.copy(layerStates = updatedLayerStates)
                }

                Logger.d(TAG, "Added single facility point ${mapPoint.id} to layer $layerKey")
            } else {
                Logger.d(TAG, "Facility point ${mapPoint.id} already exists in layer $layerKey")
            }

            emitEvent(MainEvent.ShowDetailFilterDialogEvent(mapPoint))
        }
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

    fun handleSettingClicked() {
        mainRouter.showSettingDialog()
    }
}