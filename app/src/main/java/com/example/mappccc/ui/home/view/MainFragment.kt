package com.example.mappccc.ui.home.view

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mappccc.R
import com.example.mappccc.databinding.FragmentMainBinding
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.domain.model.Route
import com.example.mappccc.ui.base.BaseMapFragment
import com.example.mappccc.ui.base.BaseViewHolder
import com.example.mappccc.ui.base.showErrorNotification
import com.example.mappccc.ui.base.showSuccessNotification
import com.example.mappccc.ui.base.showWarningNotification
import com.example.mappccc.ui.common.BottomSheetBuilder
import com.example.mappccc.ui.common.BottomSheetController
import com.example.mappccc.ui.common.FilterDropdownHelper
import com.example.mappccc.ui.common.MapController
import com.example.mappccc.ui.common.MapMarkerManager
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.ui.common.NavigationModeManager
import com.example.mappccc.ui.common.WaypointData
import com.example.mappccc.ui.custom.HorizontalSpacingItemDecoration
import com.example.mappccc.ui.detail_filter_marker.view.DetailFilterMarkerBottomSheetFragment
import com.example.mappccc.ui.detail_location.view.DetailLocationBottomSheetFragment
import com.example.mappccc.ui.direction.DirectionBottomSheetFragment
import com.example.mappccc.ui.firepoint.view.DetailFirePointBottomSheetFragment
import com.example.mappccc.ui.home.model.BottomSheetType
import com.example.mappccc.ui.home.model.MarkerType
import com.example.mappccc.ui.home.viewmodel.MainEvent
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.ui.maptype.viewmodel.MapTypeBottomSheetViewModel
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.example.mappccc.utils.extentions.observe
import com.example.mappccc.utils.extentions.observeEvent
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import com.example.mappccc.utils.system.ScreenUtils
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.material.bottomsheet.BottomSheetBehavior
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.min

/**
 * Main fragment responsible only for:
 * - UI setup and event delegation
 * - Coordinating between components
 * - Handling UI state changes
 */
@AndroidEntryPoint
class MainFragment : BaseMapFragment<FragmentMainBinding>() {

    private var tempPos = 0F

    override val viewModel: MainViewModel by activityViewModels()
    private val mapTypeBottomSheetViewModel: MapTypeBottomSheetViewModel by activityViewModels()

    // UI Components - Each with single responsibility
    private val filterChipAdapter: FilterChipAdapter by lazy {
        FilterChipAdapter().apply {
            isLayerEnabledChecker = { layerType ->
                viewModel.isLayerEnabled(layerType)
            }
        }
    }

    private val dropdownHelper: FilterDropdownHelper by lazy {
        FilterDropdownHelper(requireContext()) { selectedSubType ->
            handleLayerSelection(selectedSubType)
        }.apply {
            onDropdownShown = { refreshDropdownStates() }
            onDropdownDismissed = { resetAllChipsDim() }
        }
    }

    // Core Controllers - Clean separation of concerns
    private lateinit var bottomSheetController: BottomSheetController
    private lateinit var mapMarkerManager: MapMarkerManager
    private lateinit var mapController: MapController
    private lateinit var navigationModeManager: NavigationModeManager

    override fun getLayoutResId(): Int = R.layout.fragment_main
    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        initializeControllers()
        setupMapControllerCallbacks()
    }

    private fun initializeControllers() {
        mapMarkerManager = MapMarkerManager(requireContext())
        mapController = MapController(requireContext(), mapConfig)
    }

    private fun setupMapControllerCallbacks() {
        mapController.apply {
            onMarkerClicked = { marker -> handleMarkerClick(marker) }
            onMapClicked = { latLng -> handleMapClick(latLng) }
            onMapLongClicked = { latLng -> handleMapLongClick(latLng) }
            getInfoContents = { marker -> getInfoContents(marker) }
            onInfoWindowClicked = { marker -> handleInfoWindowClick(marker) }
            onCameraMoveStarted = { reason -> Logger.d(TAG, "Camera move started: $reason") }
            onCameraMove = { /* Handle camera move if needed */ }
            onCameraIdle = { /* Handle camera idle if needed */ }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        super.onMapReady(googleMap)

        // Initialize map controller with GoogleMap instance
        mapController.initializeMap(googleMap, viewModel.checkLocationPermissions())

        // Initialize navigation mode manager
        initializeNavigationModeManager()

        // Setup marker manager callbacks
        setupMarkerManagerCallbacks()
    }

    private fun initializeNavigationModeManager() {
        navigationModeManager = NavigationModeManager(this, navigationFragment, mapController)
        navigationModeManager.setOnStopNavigationCallback {
            viewModel.stopNavigation()
        }
    }

    private fun setupMarkerManagerCallbacks() {
        mapMarkerManager.setOnSelectedLocationMarkerShouldBeClearedCallback {
            Logger.d(TAG, "Selected location marker cleared due to layer marker selection")
            mapMarkerManager.clearMarkers(type = MarkerType.SELECTED_LOCATION)
        }
    }

    override fun getMapContainerId(): Int = binding.map.id

    override fun onResume() {
        super.onResume()
        baseActivity?.setStatusBarAppearance(
            statusBarColor = Color.TRANSPARENT,
            isLightStatusBarIcons = true,
        )
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        setupTopContainer()
        setupFilterChips()
        setupBottomSheetController()
    }

    private fun setupTopContainer() {
        binding.llTopContainer.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            topMargin = ScreenUtils.getStatusBarHeight(requireContext())
        }
    }

    private fun setupBottomSheetController() {
        val fragmentFactoryMap = mapOf(
            BottomSheetType.DETAIL_LOCATION to { bundle: Bundle? ->
                DetailLocationBottomSheetFragment().apply { arguments = bundle }
            },
            BottomSheetType.DETAIL_FILTER_MARKER to { bundle: Bundle? ->
                DetailFilterMarkerBottomSheetFragment().apply { arguments = bundle }
            },
            BottomSheetType.DETAIL_FIRE_POINT to { bundle: Bundle? ->
                DetailFirePointBottomSheetFragment().apply { arguments = bundle }
            },
            BottomSheetType.DIRECTION to { bundle: Bundle? ->
                DirectionBottomSheetFragment().apply { arguments = bundle }
            }
        )

        bottomSheetController = BottomSheetBuilder.create()
            .setFragmentManager(childFragmentManager)
            .setBottomSheetContainer(binding.persistentBottomSheetContainer)
            .setContentContainerId(binding.bottomSheetContentFragmentContainer.id)
            .setFragmentFactory(fragmentFactoryMap)
            .setInitialState(BottomSheetBehavior.STATE_HIDDEN)
            .setHideable(true)
            .setFitToContents(true)
            .setPeekHeight(BottomSheetBehavior.PEEK_HEIGHT_AUTO)
            .setSkipCollapsed(false)
            .setMaxHeightPercentage(DIM_95, requireContext())
            .setOnHiddenCallback {
                handleBottomSheetHidden()
            }
            .setOnShownCallback {
                Logger.d(TAG, "Bottom sheet shown")
            }
            .setOnCollapsedCallback {
                Logger.d(TAG, "Bottom sheet collapsed")
            }
            .setOnExpandedCallback { _, _ ->
                Logger.d(TAG, "Bottom sheet expanded")
            }
            .setOnSlideCallback { _, _, bottomSheetType ->
                handleBottomSheetSlide(bottomSheetType)
            }
            .build()
    }

    private fun handleBottomSheetHidden() {
        mapMarkerManager.resetSelectedMarker()
        mapMarkerManager.clearMarkers(type = MarkerType.SELECTED_LOCATION)
        bindRouterManager()
        onChangeNavigationModeState(viewModel.uiState.value.isNavigationActive)
    }

    private fun handleBottomSheetSlide(bottomSheetType: BottomSheetType?) {
        when (bottomSheetType) {
            BottomSheetType.DETAIL_FIRE_POINT -> {
                setupFooterForCurrentBottomSheet()
            }
            else -> {
                // Handle other bottom sheet types if needed
            }
        }
    }

    private fun setupFilterChips() {
        binding.rvFilterChip.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = filterChipAdapter
            addItemDecoration(
                HorizontalSpacingItemDecoration(
                    itemSpacing = context.resources.getDimension(R.dimen.et_dimen_8).toInt(),
                    firstItemStartSpacing = context.resources.getDimension(R.dimen.et_dimen_17).toInt(),
                    lastItemEndSpacing = context.resources.getDimension(R.dimen.et_dimen_17).toInt(),
                )
            )
        }
    }

    override fun initObserver() {
        super.initObserver()
        observeUiState()
        observeEvents()
    }

    private fun observeUiState() {
        // Loading state
        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.isLoading }
        ) { isLoading ->
            if (isLoading) showLoading() else hideLoading()
        }

        // Filter chips
        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.filterChips }
        ) { filterChips ->
            filterChipAdapter.refreshList(filterChips)
        }

        // Navigation state
        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.isNavigationActive }
        ) { isNavigationActive ->
            onChangeNavigationModeState(isNavigationActive)
        }

        // Location button state
        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.locationButtonState }
        ) { state ->
            updateLocationButton(state)
        }

        // Map type
        mapTypeBottomSheetViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.mapType }
        ) { mapType ->
            mapController.setMapType(mapType)
        }

        // Layer states
        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.layerStates }
        ) { layerStates ->
            handleLayerStatesChange(layerStates)
        }
    }

    private fun observeEvents() {
        viewModel.uiEvent.observeEvent(viewLifecycleOwner) { event ->
            handleViewModelEvent(event)
        }
    }

    private fun updateLocationButton(state: com.example.mappccc.ui.home.model.LocationButtonState) {
        binding.btnMyLocation.apply {
            setImageResource(state.iconRes)
            setColorFilter(CommonUtils.getColor(state.tintColorRes))
        }
    }

    private fun handleLayerStatesChange(layerStates: Map<String, com.example.mappccc.domain.model.LayerState>) {
        Logger.d(TAG, "Layer states updated: ${layerStates.keys}")

        layerStates.forEach { (layerTypeId, layerState) ->
            when {
                layerState.shouldClearMarkers -> {
                    Logger.d(TAG, "Clearing markers for layer: $layerTypeId")
                    mapMarkerManager.clearMarkersForLayer(layerTypeId)
                    // Reset the flag after clearing - logic from original
                    viewModel.resetClearMarkersFlag(layerTypeId)
                }

                layerState.isEnabled && layerState.points.isNotEmpty() -> {
                    Logger.d(TAG, "Showing ${layerState.points.size} points for layer: $layerTypeId")
                    mapMarkerManager.showPointsForLayer(
                        googleMap = googleMap,
                        layerTypeId = layerTypeId,
                        points = layerState.points,
                    )
                }

                !layerState.isEnabled -> {
                    Logger.d(TAG, "Layer $layerTypeId is disabled")
                    mapMarkerManager.clearMarkersForLayer(layerTypeId)
                }
            }
        }
    }

    private fun handleViewModelEvent(event: MainEvent) {
        when (event) {
            is MainEvent.LocationUpdated -> {
                mapController.moveToLocation(event.latLng)
            }

            is MainEvent.NavigationStarted -> {
                handleNavigationStartedEvent(event.route)
            }

            MainEvent.NavigationStopped -> {
                handleNavigationStoppedEvent()
            }

            is MainEvent.MapClicked -> {
                handleMapClickedEvent(event.latLng)
            }

            is MainEvent.MarkerClicked -> {
                showDetailFilterMarkerBottomSheet(event.mapPoint)
            }

            is MainEvent.SelectLocationEvent -> {
                handleSelectLocationEvent(event)
            }

            MainEvent.AddFirePointAtCurrentLocationEvent -> {
                handleAddFirePointAtCurrentLocationEvent()
            }

            MainEvent.ToggleFireHydrantEvent -> {
                handleToggleFireHydrantEvent()
            }

            is MainEvent.AddFirePointAtSelectedLocationEvent -> {
                viewModel.handleAddFirePointAtSelectedLocation(
                    event.latLng,
                    hasFirePointMarker()
                )
            }

            is MainEvent.DirectToCurrentLocationEvent -> {
                handleDirectToCurrentLocationEvent(event.latLng)
            }

            is MainEvent.ShowMarkFirePlaceDialogEvent -> {
                viewModel.showMarkFirePlaceDialogForLocation(event.latLng)
            }

            is MainEvent.ConfirmAddFirePointEvent -> {
                addFirePointAtSpecificLocation(event.latLng)
            }

            is MainEvent.DirectToFireLocationEvent -> {
                handleDirectToFireLocationEvent(event.latLng)
            }

            MainEvent.ExtinguishFireEvent -> {
                handleExtinguishFireEvent()
            }

            is MainEvent.ShowDetailFilterDialogEvent -> {
                handleShowDetailFilterDialogEvent(event.mapPoint)
            }
        }
    }

    private fun handleNavigationStartedEvent(route: Route) {
        mapController.drawRouteWithInfo(route)
        mapController.focusOnPath(route.points.map { LatLng(it.latitude, it.longitude) })
        showDirectBottomSheetFragment(
            duration = route.duration.toInt(),
            distance = route.distance.toInt(),
            type = DirectionBottomSheetFragment.DIRECT_FROM_FIRE_PLACE_TYPE,
        )
    }

    private fun handleNavigationStoppedEvent() {
        mapController.clearRoute()
        hideBottomSheet()
    }

    private fun handleAddFirePointAtCurrentLocationEvent() {
        viewModel.currentLocation.value?.let { location ->
            val currentLatLng = LatLng(location.latitude, location.longitude)
            addFirePointAtSpecificLocation(currentLatLng)
        }
    }

    private fun handleToggleFireHydrantEvent() {
        val fireHydrantState = viewModel.uiState.value.filterChips.find {
            it is LayerTypeDomainEntity.FireHydrant
        }
        if (fireHydrantState != null) {
            val position = viewModel.uiState.value.filterChips.indexOf(fireHydrantState)
            handleFilterChipClick(fireHydrantState, position)
        }
    }

    private fun handleDirectToCurrentLocationEvent(latLng: LatLng?) {
        showLoading()
        latLng?.let {
            viewModel.updateUiState { copy(currentRoute = currentRoute.copy(destination = it)) }
            navigationManager.navigateToDestination(WaypointData(latLng = it), this)
        }
    }

    private fun handleDirectToFireLocationEvent(latLng: LatLng?) {
        bottomSheetController.hide()
        viewModel.handleDirectUtilityToFireLocation(
            utilityLocate = latLng,
            firePointLocate = mapMarkerManager.getFirePointCoordinates(),
        )
    }

    private fun handleExtinguishFireEvent() {
        bottomSheetController.hide()
        mapMarkerManager.removeFirePointMarker()
        filterChipAdapter.refreshChipStates()
        viewModel.handleExtinguishFire()
    }

    private fun handleShowDetailFilterDialogEvent(mapPoint: MapPointDomainEntity) {
        val latLng = LatLng(mapPoint.latitude, mapPoint.longitude)
        mapController.moveToLocation(latLng, zoomLevel = mapConfig.defaultZoomLevel)
        showDetailFilterMarkerBottomSheet(mapPoint)
        filterChipAdapter.refreshChipStates()
    }

    /**
     * Event Handlers - Clean delegation pattern
     */
    private fun handleMapClick(latLng: LatLng): Boolean {
        if (shouldIgnoreMapClick(latLng)) {
            return true
        }
        viewModel.onMapClicked(latLng)
        return true
    }

    private fun shouldIgnoreMapClick(latLng: LatLng): Boolean {
        if (viewModel.uiState.value.isSimulationActive) {
            Logger.d(TAG, "Map click ignored - simulation is active")
            return true
        }

        if (bottomSheetController.isShowing() && isClickOnBottomSheet(latLng)) {
            Logger.d(TAG, "Map click ignored, occurred on bottom sheet.")
            return true
        }

        return false
    }

    private fun isClickOnBottomSheet(latLng: LatLng): Boolean {
        val bottomSheetView = binding.persistentBottomSheetContainer
        val hitRect = android.graphics.Rect()
        bottomSheetView.getHitRect(hitRect)

        return googleMap?.let { map ->
            val screenPoint = map.projection.toScreenLocation(latLng)
            hitRect.contains(screenPoint.x, screenPoint.y)
        } ?: false
    }

    private fun handleMapClickedEvent(latLng: LatLng) {
        mapMarkerManager.resetSelectedMarker()
        mapMarkerManager.addMarker(
            type = MarkerType.SELECTED_LOCATION,
            position = latLng,
            googleMap = googleMap,
        )

        Logger.d(TAG, "Selected location marker created at: $latLng")

        viewModel.updateCurrentRouteDestination(latLng, null)

        showLocationDetailBottomSheet(latLng, getString(R.string.title_pinned_locate))
    }

    private fun handleMarkerClick(marker: Marker): Boolean {
        return mapMarkerManager.handleMarkerClick(
            marker = marker,
            onLayerMarkerClicked = { mapPoint ->
                viewModel.onMarkerClicked(mapPoint)
            },
            onFirePointMarkerClicked = { latLng ->
                showFirePointDetailBottomSheet(latLng)
            },
        )
    }

    private fun handleSelectLocationEvent(event: MainEvent.SelectLocationEvent) {
        if (!event.isFromSearchBar) {
            handleNonSearchBarLocationEvent(event)
            return
        }

        handleSearchBarLocationEvent(event)
    }

    private fun handleNonSearchBarLocationEvent(event: MainEvent.SelectLocationEvent) {
        val latLng = LatLng(
            event.location.latitude ?: return,
            event.location.longitude ?: return,
        )
        navigationManager.navigateToDestination(WaypointData(latLng = latLng), this)
    }

    private fun handleSearchBarLocationEvent(event: MainEvent.SelectLocationEvent) {
        if (event.location.latitude != null && event.location.longitude != null) {
            val location = LatLng(event.location.latitude, event.location.longitude)
            mapController.moveToLocation(location)

            mapMarkerManager.addMarker(
                type = MarkerType.SELECTED_LOCATION,
                position = location,
                title = event.location.description,
                googleMap = googleMap,
            )

            showLocationDetailBottomSheet(location, event.location.description)
        }
    }

    private fun handleMapLongClick(latLng: LatLng) {
        Logger.d(TAG, "Map long clicked at: $latLng")
        // Could add functionality for long press actions
    }

    private fun handleInfoWindowClick(marker: Marker) {
        Logger.d(TAG, "Info window clicked for: ${marker.title}")
        // Handle info window clicks if needed
    }

    /**
     * Navigation Management - Delegated to NavigationModeManager
     */
    private fun onChangeNavigationModeState(isNavigationActive: Boolean) {
        if (isNavigationActive) {
            startNavigationMode()
        } else {
            stopNavigationMode()
        }
    }

    override fun startNavigationMode() {
        super.startNavigationMode()
        bottomSheetController.hide()
        binding.groupViewNormalMode.isVisible = false

        // Use NavigationModeManager for navigation mode setup
        if (::navigationModeManager.isInitialized) {
            navigationModeManager.enterNavigationMode()
        }

        viewModel.updateUiState { copy(isSimulationActive = true, isNavigationActive = true) }

        // Enable navigation audio and simulation for debug
        viewModel.setNavigationMode(
            enableAudio = true,
            enableSimulation = true,
            speedMultiplier = 5.0f
        )
    }

    override fun stopNavigationMode() {
        super.stopNavigationMode()
        viewModel.updateUiState { copy(isNavigationActive = false, isSimulationActive = false) }
        binding.groupViewNormalMode.isVisible = true

        // Use NavigationModeManager for navigation mode cleanup
        if (::navigationModeManager.isInitialized) {
            navigationModeManager.exitNavigationMode()
        }

        // Stop navigation through ViewModel
        viewModel.stopNavigation()
    }

    /**
     * BaseMapFragment Callback Overrides
     */
    override fun onRouteReady(duration: Int, distance: Int, bounds: LatLngBounds?) {
        super.onRouteReady(duration, distance, bounds)
        hideLoading()
        mapController.clearRoute()
        mapMarkerManager.removeSelectedLocationMarker()

        // Use MapController for camera animation
        bounds?.let {
            mapController.focusOnPath(
                points = listOf(bounds.northeast, bounds.southwest),
                padding = PADDING_100,
                animate = true
            )
        }

        showDirectBottomSheetFragment(
            duration = duration,
            distance = distance,
            type = DirectionBottomSheetFragment.DIRECT_FROM_CURRENT_LOCATION_TYPE,
        )
    }

    override fun onRouteError(error: NavigationManager.NavigationError, message: String) {
        super.onRouteError(error, message)
        hideLoading()
        hideBottomSheet()
        getRouterManager()?.showErrorNotification(getString(R.string.notify_cannot_find_direction))
    }

    override fun onRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {
        super.onRouteChanged(currentWaypoint, duration, distance)
        viewModel.updateUiState {
            copy(
                currentRoute = currentRoute.copy(
                    distance = distance,
                    duration = duration,
                ),
            )
        }
    }

    override fun onArrival(waypointTitle: String, isFinalDestination: Boolean) {
        super.onArrival(waypointTitle, isFinalDestination)
        Logger.d(TAG, "Arrived at waypoint: $waypointTitle")
        if (isFinalDestination) {
            stopNavigationMode()
            getRouterManager()?.showSuccessNotification("You have arrived at your destination!")
        }
    }

    override fun onNavigationStopped() {
        super.onNavigationStopped()
        stopNavigationMode()
    }

    override fun onRemainingTimeOrDistanceChanged() {
        super.onRemainingTimeOrDistanceChanged()
        // Update navigation info if needed
        Logger.d(TAG, "Remaining time/distance changed")
    }

    override fun onRoadSnappedLocationChanged(location: android.location.Location) {
        super.onRoadSnappedLocationChanged(location)
        // Handle road snapped location updates during navigation
    }

    override fun onRawLocationChanged(location: android.location.Location) {
        super.onRawLocationChanged(location)
        // Handle raw location updates
    }

    /**
     * Permission and Location Handling
     */
    override fun onLocationPermissionChanged(hasPermission: Boolean) {
        super.onLocationPermissionChanged(hasPermission)
        viewModel.updateLocationButtonState(hasPermission)

        if (hasPermission) {
            // Re-initialize map controller with permission
            if (::mapController.isInitialized && googleMap != null) {
                mapController.initializeMap(googleMap!!, true)
            }
        }
    }

    /**
     * Bottom Sheet Management
     */
    fun hideBottomSheet() {
        bottomSheetController.hide()
    }

    private fun showLocationDetailBottomSheet(latLng: LatLng, title: String?) {
        val bundle = Bundle().apply {
            putParcelable("latLng", latLng)
            putString("title", title)
        }
        bottomSheetController.show(BottomSheetType.DETAIL_LOCATION, bundle)
    }

    private fun showDirectBottomSheetFragment(duration: Int, distance: Int, type: String) {
        viewModel.updateUiState {
            copy(
                currentRoute = currentRoute.copy(
                    distance = distance,
                    duration = duration,
                ),
            )
        }
        val bundle = Bundle().apply {
            putString(DirectionBottomSheetFragment.DIRECTION_KEY, type)
        }
        bottomSheetController.hide()
        bottomSheetController.show(BottomSheetType.DIRECTION, bundle)
    }

    private fun showFirePointDetailBottomSheet(latLng: LatLng) {
        bottomSheetController.hide()
        val bundle = Bundle().apply {
            putParcelable(DetailFirePointBottomSheetFragment.DETAIL_FIRE_POINT_KEY, latLng)
        }
        bottomSheetController.show(BottomSheetType.DETAIL_FIRE_POINT, bundle)
    }

    private fun showDetailFilterMarkerBottomSheet(mapPoint: MapPointDomainEntity) {
        bottomSheetController.hide()
        val bundle = Bundle().apply {
            putParcelable(DetailFilterMarkerBottomSheetFragment.DETAIL_FILTER_MARKER_KEY, mapPoint)
        }
        bottomSheetController.show(BottomSheetType.DETAIL_FILTER_MARKER, bundle)
    }

    fun setupFooterForCurrentBottomSheet() {
        if (bottomSheetController.getCurrentBottomSheetType() == BottomSheetType.DETAIL_FIRE_POINT) {
            val bottomSheetView = binding.persistentBottomSheetContainer
            setupFooter(bottomSheetView)
        }
    }

    private fun setupFooter(bottomSheet: View) {
        Logger.d(TAG, "bottom sheet setup footer")
        val bottomSheetVisibleHeight = min(
            bottomSheet.height,
            ScreenUtils.getScreenHeight(requireContext()) - ScreenUtils.getNavigationBarHeight(
                requireContext()
            ) - bottomSheet.top
        )
        val footer = bottomSheet.findViewById<LinearLayout>(R.id.ll_container_button)
        val minVisibleHeight =
            bottomSheet.height - bottomSheet.findViewById<FrameLayout>(R.id.fl_container_list).height
        if (bottomSheetVisibleHeight < minVisibleHeight) {
            footer.y = tempPos
        } else {
            footer.y = (bottomSheetVisibleHeight - footer.height).toFloat()
            tempPos = footer.y
        }
    }

    /**
     * Fire Point Management
     */
    private fun addFirePointAtSpecificLocation(lng: LatLng?) {
        if (lng == null) {
            Logger.e(TAG, "LatLng is null for adding fire point.")
            return
        }
        if (hasFirePointMarker()) {
            getRouterManager()?.showWarningNotification(getString(R.string.notify_remove_old_fire_point))
        } else {
            if (addFirePointMarker(lng)) {
                getRouterManager()?.showSuccessNotification(getString(R.string.notify_marked_burning_point))
                hideBottomSheet()
            } else {
                getRouterManager()?.showWarningNotification(getString(R.string.notify_cannot_add_more))
            }
        }
    }

    override fun hasFirePointMarker(): Boolean {
        return ::mapMarkerManager.isInitialized && mapMarkerManager.hasFirePointMarker()
    }

    override fun addFirePointMarker(position: LatLng): Boolean {
        return if (::mapMarkerManager.isInitialized) {
            mapMarkerManager.addFirePointMarker(position, googleMap)
        } else {
            false
        }
    }

    /**
     * Filter Management - Handles layer filtering logic
     */
    private fun handleFilterChipClick(layerType: LayerTypeDomainEntity, position: Int) {
        when (layerType) {
            is LayerTypeDomainEntity.WaterSource,
            LayerTypeDomainEntity.FireHydrant -> {
                toggleSimpleLayer(layerType)
            }

            is LayerTypeDomainEntity.ManagementObject,
            is LayerTypeDomainEntity.Organization,
            is LayerTypeDomainEntity.Vehicle -> {
                handleComplexLayerType(layerType, position)
            }
        }
    }

    private fun toggleSimpleLayer(layerType: LayerTypeDomainEntity) {
        viewModel.toggleFilter(layerType)
        filterChipAdapter.refreshChipStates()
    }

    private fun handleComplexLayerType(layerType: LayerTypeDomainEntity, position: Int) {
        val chipPosition = filterChipAdapter.getListItem().indexOf(layerType)
        if (chipPosition >= 0) {
            val chipView = filterChipAdapter.getChipViewAt(position, binding.rvFilterChip)
            val holder = binding.rvFilterChip.findViewHolderForAdapterPosition(chipPosition) as BaseViewHolder<*>

            chipView?.let { view ->
                if (dropdownHelper.isDropdownShowing()) {
                    dropdownHelper.dismissDropdown()
                } else {
                    resetAllChipsDim()
                    filterChipAdapter.setChipDimmed(holder, true)
                    dropdownHelper.showDropdown(view, layerType)
                }
            }
        }
    }

    private fun handleLayerSelection(subType: LayerLevel2TypeDomainEntity) {
        viewModel.toggleFilter(subType)
        dropdownHelper.dismissDropdown()
    }

    private fun refreshDropdownStates() {
        dropdownHelper.refreshItemStates { subType ->
            val layerKey = viewModel.getLayerKey(subType)
            val layerState = viewModel.uiState.value.layerStates[layerKey]
            layerState?.isEnabled == true && layerState.points.isNotEmpty()
        }
    }

    private fun resetAllChipsDim() {
        for (i in 0 until filterChipAdapter.itemCount) {
            val holder = binding.rvFilterChip.findViewHolderForAdapterPosition(i) as? BaseViewHolder<*>
            holder?.let {
                filterChipAdapter.setChipDimmed(it, false)
            }
        }
    }

    /**
     * UI Actions Setup - Clean event handling
     */
    override fun initActions() {
        super.initActions()

        filterChipAdapter.onSelectItemListener = { selectedLayer, position ->
            handleFilterChipClick(selectedLayer, position)
        }

        binding.btnMyLocation.setOnSafeClickListener {
            handleMyLocationButtonClick()
        }

        binding.rlSearchContainer.setOnSafeClickListener {
            bottomSheetController.hide()
            viewModel.goToSearchScreen(isFromSearchBar = true)
        }

        binding.btnLayerStack.setOnSafeClickListener {
            viewModel.showMapTypeDialog(mapController.getMapType(), MAP_TYPE_KEY)
        }

        binding.btnMarkFirePlace.setOnSafeClickListener {
            viewModel.handleClickMarkFirePlace(hasFirePointMarker())
        }

        binding.btnDirection.setOnSafeClickListener {
            showDirectBottomSheetFragment(
                duration = -1,
                distance = -1,
                type = DirectionBottomSheetFragment.DIRECT_FROM_CURRENT_LOCATION_TYPE,
            )
        }

        binding.btnSetting.setOnSafeClickListener {
            viewModel.handleSettingClicked()
        }
    }

    /**
     * Utility Methods
     */
    private fun isMapControllerReady(): Boolean {
        return ::mapController.isInitialized && googleMap != null
    }

    private fun isMarkerManagerReady(): Boolean {
        return ::mapMarkerManager.isInitialized
    }

    private fun isNavigationModeManagerReady(): Boolean {
        return ::navigationModeManager.isInitialized
    }

    /**
     * Debug and Logging Methods
     */
    private fun logComponentStates() {
        Logger.d(TAG, "=== Component States ===")
        Logger.d(TAG, "MapController ready: ${isMapControllerReady()}")
        Logger.d(TAG, "MarkerManager ready: ${isMarkerManagerReady()}")
        Logger.d(TAG, "NavigationModeManager ready: ${isNavigationModeManagerReady()}")
        Logger.d(TAG, "GoogleMap ready: ${googleMap != null}")
        Logger.d(TAG, "Location permission: ${viewModel.checkLocationPermissions()}")
        Logger.d(TAG, "Navigation active: ${viewModel.uiState.value.isNavigationActive}")
        Logger.d(TAG, "========================")
    }

    /**
     * Error Handling
     */
    private fun handleComponentInitializationError(componentName: String, error: Throwable) {
        Logger.e(TAG, "Failed to initialize $componentName: ${error.message}")
        getRouterManager()?.showErrorNotification("Failed to initialize $componentName")
    }

    /**
     * Lifecycle Management
     */
    override fun onStart() {
        super.onStart()
        Logger.d(TAG, "MainFragment onStart")
    }

    override fun onStop() {
        super.onStop()
        Logger.d(TAG, "MainFragment onStop")
    }

    override fun onDestroy() {
        super.onDestroy()
        Logger.d(TAG, "MainFragment onDestroy")

        // Clean up controllers in reverse order of initialization
        try {
            if (::navigationModeManager.isInitialized) {
                navigationModeManager.exitNavigationMode()
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error cleaning up NavigationModeManager: ${e.message}")
        }

        try {
            if (::bottomSheetController.isInitialized) {
                bottomSheetController.hide()
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error cleaning up BottomSheetController: ${e.message}")
        }

        try {
            if (::mapMarkerManager.isInitialized) {
                mapMarkerManager.clearMarkers()
            }
        } catch (e: Exception) {
            Logger.e(TAG, "Error cleaning up MapMarkerManager: ${e.message}")
        }

        Logger.d(TAG, "MainFragment cleanup completed")
    }

    /**
     * Legacy method overrides for info window handling
     */
    private fun getInfoContents(marker: Marker): View? {
        // Custom info window for route info marker
        if (marker.title?.contains("-") == true) {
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
     * Public methods for external access (if needed)
     */
    fun getMapController(): MapController? {
        return if (::mapController.isInitialized) mapController else null
    }

    fun getMarkerManager(): MapMarkerManager? {
        return if (::mapMarkerManager.isInitialized) mapMarkerManager else null
    }

    fun getCurrentBottomSheetType(): BottomSheetType? {
        return if (::bottomSheetController.isInitialized) {
            bottomSheetController.getCurrentBottomSheetType()
        } else null
    }

    fun isBottomSheetShowing(): Boolean {
        return if (::bottomSheetController.isInitialized) {
            bottomSheetController.isShowing()
        } else false
    }

    /**
     * Constants
     */
    companion object {
        const val MAP_TYPE_KEY = "MAP_TYPE_KEY"
        const val DIM_95 = 0.95f
        const val PADDING_100 = 100

        // Request codes
        const val REQUEST_SEARCH = 1001
        const val REQUEST_SETTINGS = 1002

        // Bundle keys
        const val KEY_MAP_STATE = "map_state"
        const val KEY_NAVIGATION_STATE = "navigation_state"
        const val KEY_LAYER_STATE = "layer_state"
    }
}