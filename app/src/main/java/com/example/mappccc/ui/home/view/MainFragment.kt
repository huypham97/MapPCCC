package com.example.mappccc.ui.home.view

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mappccc.R
import com.example.mappccc.databinding.FragmentMainBinding
import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.ui.base.BaseMapFragment
import com.example.mappccc.ui.base.BaseViewHolder
import com.example.mappccc.ui.custom.HorizontalSpacingItemDecoration
import com.example.mappccc.ui.home.model.BottomSheetType
import com.example.mappccc.ui.home.viewmodel.MainEvent
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.ui.maptype.viewmodel.MapTypeBottomSheetViewModel
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.example.mappccc.utils.extentions.observe
import com.example.mappccc.utils.extentions.observeEvent
import com.example.mappccc.utils.system.ScreenUtils
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainFragment : BaseMapFragment<FragmentMainBinding>() {

    private val viewModel: MainViewModel by viewModels()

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

    // Store the selected location marker separately
    private var selectedLocationMarker: Marker? = null

    private lateinit var bottomSheetHelper: BottomSheetHelper

    private lateinit var mapMarkerManager: MapMarkerManager

    override fun getLayoutResId(): Int = R.layout.fragment_main

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun onMapReadyAndPermissionsGranted(googleMap: GoogleMap) {
        mapMarkerManager = MapMarkerManager(googleMap, requireContext())

        mapMarkerManager.setOnSelectedLocationMarkerShouldBeClearedCallback {
            selectedLocationMarker?.let { marker ->
                mapMarkerManager.removeMarker(marker)
                selectedLocationMarker = null
                Logger.d(TAG, "Selected location marker cleared due to layer marker selection")
            }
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
        viewModel.loadFilterList()
        setupBottomSheetHelper()
    }

    private fun setupBottomSheetHelper() {
        // Define a map factory so BottomSheetHelper doesn't depend on a specific class.
        val fragmentFactoryMap = mapOf(
            BottomSheetType.DETAIL_LOCATION to { bundle: Bundle? ->
                DetailLocationBottomSheetFragment().apply { arguments = bundle }
            },
            BottomSheetType.DETAIL_FILTER_MARKER to { bundle: Bundle? ->
                DetailFilterMarkerBottomSheetFragment().apply { arguments = bundle }
            },
        )
        bottomSheetHelper = BottomSheetHelper(
            fragmentManager = childFragmentManager,
            bottomSheetContainer = binding.persistentBottomSheetContainer,
            bottomSheetContentContainerId = binding.bottomSheetContentFragmentContainer.id,
            fragmentFactoryMap = fragmentFactoryMap,
            onBottomSheetHidden = {
                mapMarkerManager.resetSelectedMarker()
                mapMarkerManager.removeMarker(selectedLocationMarker)
                selectedLocationMarker = null // Reset the marker reference.
                bindRouterManager() // Rebind the router manager.
            }
        )
    }

    /**
     * Hides the Bottom Sheet via BottomSheetHelper.
     */
    fun hideBottomSheet() {
        bottomSheetHelper.hideBottomSheet()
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
                (activity as? MainActivity)?.showLoading()
            } else {
                (activity as? MainActivity)?.hideLoading()
            }
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            state = Lifecycle.State.CREATED,
            mapper = { it.filterChips }
        ) {
            filterChipAdapter.refreshList(it)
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
                        mapMarkerManager.showPointsForLayer(layerTypeId, layerState.points)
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
                    if (event.location.latitude != null && event.location.longitude != null) {
                        // Clear previous selected location marker
                        selectedLocationMarker?.let { mapMarkerManager.removeMarker(it) }
                        selectedLocationMarker = null

                        val location = LatLng(event.location.latitude, event.location.longitude)
                        moveToLocation(location)
                        selectedLocationMarker = mapMarkerManager.addSingleMarker(
                            position = location,
                            title = event.location.description,
                        )

                        // Prepare data for the bottom sheet
                        val bundle = Bundle().apply {
                            putParcelable("latLng", location)
                            putString("title", event.location.description)
                        }
                        // Show the DetailLocation bottom sheet
                        bottomSheetHelper.showBottomSheet(BottomSheetType.DETAIL_LOCATION, bundle)
                    }
                }
            }
        }
    }

    override fun initActions() {
        super.initActions()
        filterChipAdapter.onSelectItemListener = { selectedLayer, position ->
            handleFilterChipClick(selectedLayer, position)
        }

        binding.btnMyLocation.setOnSafeClickListener {
            moveToUserCurrentLocation(animate = true)
        }

        binding.rlSearchContainer.setOnSafeClickListener {
            bottomSheetHelper.hideBottomSheet()
            viewModel.goToSearchScreen()
        }

        binding.btnLayerStack.setOnSafeClickListener {
            viewModel.showMapTypeDialog(
                getMapType(),
                MAP_TYPE_KEY
            )
        }

        binding.btnMarkFirePlace.setOnSafeClickListener {
            addFirePointAtCurrentLocation()
        }
    }

    override fun hasFirePointMarker(): Boolean {
        return ::mapMarkerManager.isInitialized && mapMarkerManager.hasFirePointMarker()
    }

    override fun addFirePointMarker(position: LatLng): Boolean {
        return if (::mapMarkerManager.isInitialized) {
            mapMarkerManager.addFirePointMarker(position)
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
        val handled = mapMarkerManager.handleMarkerClick(marker) { mapPoint ->
            showDetailFilterMarkerBottomSheet(mapPoint)
        }
        return handled
    }

    private fun showDetailFilterMarkerBottomSheet(mapPoint: MapPointDomainEntity) {
        // Hide any existing bottom sheet first
        bottomSheetHelper.hideBottomSheet()

        // Prepare data for the DetailFilterMarker bottom sheet
        val bundle = Bundle().apply {
            putParcelable(DetailFilterMarkerBottomSheetFragment.DETAIL_FILTER_MARKER_KEY, mapPoint)
        }

        // Show the DetailFilterMarker bottom sheet
        bottomSheetHelper.showBottomSheet(BottomSheetType.DETAIL_FILTER_MARKER, bundle)
    }

    override fun onMapClicked(latLng: LatLng) {
        super.onMapClicked(latLng)

        // Prevent adding marker if the click is on the visible bottom sheet
        if (bottomSheetHelper.isBottomSheetShowing()) { //
            val bottomSheetView = binding.persistentBottomSheetContainer //
            val hitRect = android.graphics.Rect() //
            bottomSheetView.getHitRect(hitRect) //

            // Access the googleMap from BaseMapFragment
            googleMap?.let { map -> //
                val screenPoint = map.projection.toScreenLocation(latLng) //
                val eventX = screenPoint.x //
                val eventY = screenPoint.y //

                // Check if the click occurred within the bounds of the bottom sheet
                if (hitRect.contains(eventX, eventY)) { //
                    Logger.d(TAG, "Map click ignored, occurred on bottom sheet.") //
                    return //
                }
            } ?: run {
                Logger.e(
                    TAG,
                    "GoogleMap instance is not initialized, cannot check click location against bottom sheet."
                ) //
                // Decide how to handle this. For now, it will proceed to add the marker if map is null.
            }
        }

        // Reset any selected layer marker when clicking on empty map area
        mapMarkerManager.resetSelectedMarker()

        // Clear previous selected location marker
        selectedLocationMarker?.let { mapMarkerManager.removeMarker(it) }
        selectedLocationMarker = null

        // Create new selected location marker at clicked position
        selectedLocationMarker = mapMarkerManager.addSingleMarker(position = latLng)

        Logger.d(TAG, "Selected location marker created at: $latLng") //

        // Prepare data for the DetailLocation bottom sheet
        val bundle = Bundle().apply { //
            putParcelable("latLng", latLng) //
            putString("title", getString(R.string.title_pinned_locate)) //
        }
        // Show the DetailLocation bottom sheet
        bottomSheetHelper.showBottomSheet(BottomSheetType.DETAIL_LOCATION, bundle)
    }

    companion object {
        const val MAP_TYPE_KEY = "MAP_TYPE_KEY"
    }
}