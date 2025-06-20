package com.example.mappccc.ui.home.view

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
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
import com.example.mappccc.ui.base.showSuccessNotification
import com.example.mappccc.ui.base.showWarningNotification
import com.example.mappccc.ui.common.BottomSheetBuilder
import com.example.mappccc.ui.common.BottomSheetController
import com.example.mappccc.ui.common.FilterDropdownHelper
import com.example.mappccc.ui.common.MapMarkerManager
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.ui.common.WaypointData
import com.example.mappccc.ui.custom.HorizontalSpacingItemDecoration
import com.example.mappccc.ui.detail_filter_marker.view.DetailFilterMarkerBottomSheetFragment
import com.example.mappccc.ui.detail_location.view.DetailLocationBottomSheetFragment
import com.example.mappccc.ui.direction.DirectionBottomSheetFragment
import com.example.mappccc.ui.firepoint.view.DetailFirePointBottomSheetFragment
import com.example.mappccc.ui.home.model.BottomSheetType
import com.example.mappccc.ui.home.model.LocationButtonState
import com.example.mappccc.ui.home.model.MarkerType
import com.example.mappccc.ui.home.viewmodel.MainEvent
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.ui.maptype.viewmodel.MapTypeBottomSheetViewModel
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.example.mappccc.utils.extentions.observe
import com.example.mappccc.utils.extentions.observeEvent
import com.example.mappccc.utils.extentions.orNull
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import com.example.mappccc.utils.system.ScreenUtils
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.Marker
import com.google.android.material.bottomsheet.BottomSheetBehavior
import dagger.hilt.android.AndroidEntryPoint
import kotlin.math.min

@AndroidEntryPoint
class MainFragment : BaseMapFragment<FragmentMainBinding>() {

    private var tempPos = 0F

    override val viewModel: MainViewModel by activityViewModels()

    private val mapTypeBottomSheetViewModel: MapTypeBottomSheetViewModel by activityViewModels()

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
            onDropdownShown = {
                refreshDropdownStates()
            }
            onDropdownDismissed = {
                resetAllChipsDim()
            }
        }
    }

    private lateinit var bottomSheetController: BottomSheetController

    private lateinit var mapMarkerManager: MapMarkerManager

    override fun getLayoutResId(): Int = R.layout.fragment_main

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mapMarkerManager = MapMarkerManager(requireContext())
    }

    override fun onLocationPermissionChanged(hasPermission: Boolean) {
        viewModel.updateUiState {
            copy(
                locationButtonState = LocationButtonState.fromPermissionStatus(
                    hasPermission,
                ),
            )
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        super.onMapReady(googleMap)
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
        binding.llTopContainer.updateLayoutParams<ViewGroup.MarginLayoutParams> {
            topMargin = ScreenUtils.getStatusBarHeight(requireContext())
        }

        setupFilterChips()
        setupBottomSheetController()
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

        // Build BottomSheetController using BottomSheetBuilder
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
                mapMarkerManager.resetSelectedMarker()
                // Clear selected location marker
                mapMarkerManager.clearMarkers(type = MarkerType.SELECTED_LOCATION)
                // Rebind the router manager.
                bindRouterManager()
                // Force to update navigation ui
                onChangeNavigationModeState(viewModel.uiState.value.isNavigationActive)
            }
            .setOnShownCallback {
                Logger.d(TAG, "Bottom sheet shown")
            }
            .setOnCollapsedCallback {
                Logger.d(TAG, "Bottom sheet collapsed")
            }
            .setOnExpandedCallback { bottomSheet, bottomSheetType ->
                // do nothing
            }
            .setOnSlideCallback { bottomSheet, _, bottomSheetType ->
                when (bottomSheetType) {
                    BottomSheetType.DETAIL_FIRE_POINT -> {
                        setupFooterForCurrentBottomSheet()
                    }

                    else -> {
                        // do nothing
                    }
                }
            }
            .build()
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
        if (bottomSheetVisibleHeight <= minVisibleHeight) {
            footer.y = tempPos
        } else {
            footer.y = (bottomSheetVisibleHeight - footer.height).toFloat()
            tempPos = footer.y
        }
    }

    /**
     * Hides the Bottom Sheet via BottomSheetController.
     */
    fun hideBottomSheet() {
        bottomSheetController.hide()
    }

    private fun setupFilterChips() {
        binding.rvFilterChip.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = filterChipAdapter
            addItemDecoration(
                HorizontalSpacingItemDecoration(
                    itemSpacing = context.resources.getDimension(R.dimen.et_dimen_8).toInt(),
                    firstItemStartSpacing = context.resources.getDimension(R.dimen.et_dimen_17)
                        .toInt(),
                    lastItemEndSpacing = context.resources.getDimension(R.dimen.et_dimen_17)
                        .toInt(),
                )
            )
        }
    }

    override fun initObserver() {
        super.initObserver()
        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.isLoading }
        ) { isLoading ->
            if (isLoading) {
                showLoading()
            } else {
                hideLoading()
            }
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.filterChips }
        ) {
            filterChipAdapter.refreshList(it)
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.isNavigationActive }
        ) { isNavigationActive ->
            onChangeNavigationModeState(isNavigationActive)
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.locationButtonState }
        ) { state ->
            binding.btnMyLocation.apply {
                setImageResource(state.iconRes)
                setColorFilter(CommonUtils.getColor(state.tintColorRes))
            }
        }

        mapTypeBottomSheetViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.mapType }
        ) { mapType ->
            setMapType(mapType)
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.layerStates }
        ) { layerStates ->
            Logger.d(TAG, "Layer states updated: ${layerStates.keys}")

            layerStates.forEach { (layerTypeId, layerState) ->
                when {
                    layerState.shouldClearMarkers -> {
                        Logger.d(TAG, "Clearing markers for layer: $layerTypeId")
                        mapMarkerManager.clearMarkersForLayer(layerTypeId)
                        viewModel.resetClearMarkersFlag(layerTypeId)
                    }

                    layerState.isEnabled && layerState.points.isNotEmpty() -> {
                        Logger.d(
                            TAG,
                            "Showing ${layerState.points.size} points for layer: $layerTypeId"
                        )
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

        viewModel.uiEvent.observeEvent(viewLifecycleOwner) { event ->
            when (event) {
                is MainEvent.SelectLocationEvent -> {
                    if (!event.isFromSearchBar) {
                        val latLng = LatLng(
                            event.location.latitude.orNull(),
                            event.location.longitude.orNull(),
                        )
                        navigationManager.navigateToDestination(WaypointData(latLng = latLng), this)
                        return@observeEvent
                    }
                    if (event.location.latitude != null && event.location.longitude != null) {
                        val location = LatLng(event.location.latitude, event.location.longitude)
                        moveToLocation(location)

                        // Add selected location marker using unified manager
                        mapMarkerManager.addMarker(
                            type = MarkerType.SELECTED_LOCATION,
                            position = location,
                            title = event.location.description,
                            googleMap = googleMap,
                        )

                        // Show bottom sheet
                        val bundle = Bundle().apply {
                            putParcelable("latLng", location)
                            putString("title", event.location.description)
                        }
                        bottomSheetController.show(BottomSheetType.DETAIL_LOCATION, bundle)
                    }
                }

                MainEvent.AddFirePointAtCurrentLocationEvent -> {
                    viewModel.currentLocation.value?.let { location ->
                        val currentLatLng = LatLng(location.latitude, location.longitude)
                        addFirePointAtSpecificLocation(currentLatLng)
                    }
                }

                MainEvent.ToggleFireHydrantEvent -> {
                    val fireHydrantState = viewModel.uiState.value.filterChips.find {
                        it is LayerTypeDomainEntity.FireHydrant
                    }
                    if (fireHydrantState != null) {
                        val position = viewModel.uiState.value.filterChips.indexOf(fireHydrantState)
                        handleFilterChipClick(fireHydrantState, position)
                    }
                }

                is MainEvent.AddFirePointAtSelectedLocationEvent -> {
                    viewModel.handleAddFirePointAtSelectedLocation(
                        event.latLng,
                        hasFirePointMarker()
                    )
                }

                is MainEvent.DirectToCurrentLocationEvent -> {
                    showLoading()
                    event.latLng?.let {
                        viewModel.updateUiState { copy(currentRoute = currentRoute.copy(destination = it)) }
                        navigationManager.navigateToDestination(WaypointData(latLng = it), this)
                    }
                }

                is MainEvent.ShowMarkFirePlaceDialogEvent -> {
                    viewModel.showMarkFirePlaceDialogForLocation(event.latLng)
                }

                is MainEvent.ConfirmAddFirePointEvent -> {
                    addFirePointAtSpecificLocation(event.latLng)
                }

                is MainEvent.DirectToFireLocationEvent -> {
                    bottomSheetController.hide()
                    viewModel.handleDirectUtilityToFireLocation(
                        utilityLocate = event.latLng,
                        firePointLocate = mapMarkerManager.getFirePointCoordinates(),
                    )
                }

                MainEvent.ExtinguishFireEvent -> {
                    bottomSheetController.hide()
                    mapMarkerManager.removeFirePointMarker()
                    filterChipAdapter.refreshChipStates()
                    viewModel.handleExtinguishFire()
                }

                is MainEvent.ShowDetailFilterDialogEvent -> {
                    val latLng = LatLng(event.mapPoint.latitude, event.mapPoint.longitude)
                    moveToLocation(latLng, zoomLevel = mapConfig.defaultZoomLevel)
                    showDetailFilterMarkerBottomSheet(event.mapPoint)
                    filterChipAdapter.refreshChipStates()
                }
            }
        }
    }

    private fun onChangeNavigationModeState(isNavigationActive: Boolean) {
        if (isNavigationActive) {
            startNavigationMode()
        } else {
            stopNavigationMode()
        }
    }

    override fun stopNavigationMode() {
        super.stopNavigationMode()
        viewModel.updateUiState { copy(isNavigationActive = false, isSimulationActive = false) }
        binding.groupViewNormalMode.isVisible = true
    }

    override fun startNavigationMode() {
        super.startNavigationMode()
        bottomSheetController.hide()
        binding.groupViewNormalMode.isVisible = false
        viewModel.updateUiState { copy(isSimulationActive = true) }
    }

    override fun onRouteReady(duration: Int, distance: Int, bounds: LatLngBounds?) {
        super.onRouteReady(duration, distance, bounds)
        hideLoading()
        clearRoute()
        mapMarkerManager.removeSelectedLocationMarker()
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
    }

    private fun showDirectBottomSheetFragment(
        duration: Int,
        distance: Int,
        type: String,
    ) {
        // Hide any existing bottom sheet first
        viewModel.updateUiState {
            copy(
                currentRoute = currentRoute.copy(
                    distance = distance,
                    duration = duration,
                ),
            )
        }
        val bundle = Bundle().apply {
            putString(
                DirectionBottomSheetFragment.DIRECTION_KEY,
                type,
            )
        }
        bottomSheetController.hide()
        bottomSheetController.show(BottomSheetType.DIRECTION, bundle)
    }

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
            viewModel.showMapTypeDialog(
                getMapType(),
                MAP_TYPE_KEY
            )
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

    private fun handleFilterChipClick(layerType: LayerTypeDomainEntity, position: Int) {
        when (layerType) {
            is LayerTypeDomainEntity.WaterSource,
            LayerTypeDomainEntity.FireHydrant -> {
                viewModel.toggleFilter(layerType)
                filterChipAdapter.refreshChipStates()
            }

            is LayerTypeDomainEntity.ManagementObject,
            is LayerTypeDomainEntity.Organization,
            is LayerTypeDomainEntity.Vehicle -> {
                // Show dropdown for these types
                val chipPosition = filterChipAdapter.getListItem().indexOf(layerType)

                if (chipPosition >= 0) {
                    val chipView = filterChipAdapter.getChipViewAt(position, binding.rvFilterChip)
                    val holder =
                        binding.rvFilterChip.findViewHolderForAdapterPosition(chipPosition) as BaseViewHolder<*>

                    chipView?.let { view ->
                        if (dropdownHelper.isDropdownShowing()) {
                            // Reset chip appearance
                            dropdownHelper.dismissDropdown()
                        } else {
                            resetAllChipsDim()
                            filterChipAdapter.setChipDimmed(holder, true)
                            dropdownHelper.showDropdown(view, layerType)
                        }
                    }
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
            val holder =
                binding.rvFilterChip.findViewHolderForAdapterPosition(i) as? BaseViewHolder<*>
            holder?.let {
                filterChipAdapter.setChipDimmed(it, false)
            }
        }
    }

    override fun onMarkerClicked(marker: Marker): Boolean {
        val handled = mapMarkerManager.handleMarkerClick(
            marker = marker,
            onLayerMarkerClicked = {
                showDetailFilterMarkerBottomSheet(it)
            },
            onFirePointMarkerClicked = {
                showFirePointDetailBottomSheet(it)
            },
        )
        return handled || super.onMarkerClicked(marker)
    }

    private fun showFirePointDetailBottomSheet(latLng: LatLng) {
        // Hide any existing bottom sheet first
        bottomSheetController.hide()

        val bundle = Bundle().apply {
            putParcelable(DetailFirePointBottomSheetFragment.DETAIL_FIRE_POINT_KEY, latLng)
        }

        bottomSheetController.show(BottomSheetType.DETAIL_FIRE_POINT, bundle)
    }

    private fun showDetailFilterMarkerBottomSheet(mapPoint: MapPointDomainEntity) {
        // Hide any existing bottom sheet first
        bottomSheetController.hide()

        // Prepare data for the DetailFilterMarker bottom sheet
        val bundle = Bundle().apply {
            putParcelable(DetailFilterMarkerBottomSheetFragment.DETAIL_FILTER_MARKER_KEY, mapPoint)
        }

        // Show the DetailFilterMarker bottom sheet
        bottomSheetController.show(BottomSheetType.DETAIL_FILTER_MARKER, bundle)
    }

    override fun onMapClicked(latLng: LatLng) {
        if (viewModel.uiState.value.isSimulationActive) {
            Logger.d(TAG, "Map click ignored - simulation is active")
            return
        }

        super.onMapClicked(latLng)

        // Prevent adding marker if the click is on the visible bottom sheet
        if (bottomSheetController.isShowing()) {
            val bottomSheetView = binding.persistentBottomSheetContainer
            val hitRect = android.graphics.Rect()
            bottomSheetView.getHitRect(hitRect)

            // Access the googleMap from BaseMapFragment
            googleMap?.let { map -> //
                val screenPoint = map.projection.toScreenLocation(latLng)
                val eventX = screenPoint.x
                val eventY = screenPoint.y

                // Check if the click occurred within the bounds of the bottom sheet
                if (hitRect.contains(eventX, eventY)) {
                    Logger.d(TAG, "Map click ignored, occurred on bottom sheet.")
                    return
                }
            } ?: run {
                Logger.e(
                    TAG,
                    "GoogleMap instance is not initialized, cannot check click location against bottom sheet."
                )
            }
        }

        // Reset any selected layer marker when clicking on empty map area
        mapMarkerManager.resetSelectedMarker()

        // Add selected location marker at clicked position
        mapMarkerManager.addMarker(
            type = MarkerType.SELECTED_LOCATION,
            position = latLng,
            googleMap = googleMap,
        )

        Logger.d(TAG, "Selected location marker created at: $latLng")

        viewModel.updateUiState {
            copy(currentRoute = currentRoute.copy(destinationName = null))
        }

        // Show bottom sheet
        val bundle = Bundle().apply {
            putParcelable("latLng", latLng)
            putString("title", getString(R.string.title_pinned_locate))
        }
        bottomSheetController.show(BottomSheetType.DETAIL_LOCATION, bundle)
    }

    override fun onRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {
        viewModel.updateUiState {
            copy(
                currentRoute = currentRoute.copy(
                    distance = distance,
                    duration = duration,
                ),
            )
        }
    }

    override fun onNavigationStarted(route: Route) {
        super.onNavigationStarted(route)
        showDirectBottomSheetFragment(
            duration = route.duration.toInt(),
            distance = route.distance.toInt(),
            type = DirectionBottomSheetFragment.DIRECT_FROM_FIRE_PLACE_TYPE,
        )
    }

    companion object {
        const val MAP_TYPE_KEY = "MAP_TYPE_KEY"
        const val DIM_95 = 0.95f
    }
}