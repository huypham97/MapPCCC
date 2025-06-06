package com.example.mappccc.ui.home.view

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import androidx.core.view.updateLayoutParams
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
import com.example.mappccc.ui.home.viewmodel.MainEvent
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.bitmapDescriptorFromVector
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

    override fun getLayoutResId(): Int = R.layout.fragment_main

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun onMapReadyAndPermissionsGranted(googleMap: GoogleMap) {
        // do nothing
    }

    override fun getMapContainerId(): Int = binding.map.id

    // Map to store markers for each layer type
    private val layerMarkers = mutableMapOf<String, MutableList<Marker>>()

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
                        clearMarkersForLayer(layerTypeId)
                        viewModel.resetClearMarkersFlag(layerTypeId)
                    }

                    layerState.isEnabled && layerState.points.isNotEmpty() -> {
                        Logger.d(
                            TAG,
                            "Showing ${layerState.points.size} points for layer: $layerTypeId"
                        )
                        showPointsForLayer(layerTypeId, layerState.points)
                    }

                    !layerState.isEnabled -> {
                        Logger.d(TAG, "Layer $layerTypeId is disabled")
                        if (layerMarkers[layerTypeId]?.isNotEmpty() == true) {
                            clearMarkersForLayer(layerTypeId)
                        }
                    }
                }
            }
        }

        viewModel.uiEvent.observeEvent(viewLifecycleOwner) { event ->
            when (event) {
                is MainEvent.SelectLocationEvent -> {
                    if (event.location.latitude != null && event.location.longitude != null) {
                        // Clear previous selected location marker
                        selectedLocationMarker?.remove()
                        selectedLocationMarker = null

                        val location = LatLng(event.location.latitude, event.location.longitude)
                        moveToLocation(location)
                        selectedLocationMarker = addMarker(
                            position = location,
                            title = event.location.description,
                        )

                        viewModel.goToDetailLocationScreen()
                    }
                }
            }
        }
    }

    private fun clearMarkersForLayer(layerTypeId: String) {
        layerMarkers[layerTypeId]?.let { markers ->
            if (markers.isNotEmpty()) {
                Logger.d(TAG, "Removing ${markers.size} markers for layer: $layerTypeId")
                markers.forEach { marker ->
                    marker.remove()
                }
                markers.clear()
            } else {
                Logger.d(TAG, "No markers to clear for layer: $layerTypeId")
            }
        } ?: Logger.d(TAG, "No marker list found for layer: $layerTypeId")
    }

    private fun showPointsForLayer(layerTypeId: String, points: List<MapPointDomainEntity>) {
        Logger.d(TAG, "Showing ${points.size} points for layer: $layerTypeId")

        // Clear existing markers for this layer
        clearMarkersForLayer(layerTypeId)

        // Initialize marker list for this layer if not exists
        if (layerMarkers[layerTypeId] == null) {
            layerMarkers[layerTypeId] = mutableListOf()
        }

        // Add new markers
        points.forEach { point ->
            val latLng = LatLng(point.latitude, point.longitude)
            val marker = addMarker(
                position = latLng,
                title = point.name ?: "",
                snippet = "Type: ${point.type}",
                icon = bitmapDescriptorFromVector(
                    requireContext(),
                    point.iconPoi,
                ),
                tag = point,
            )
            marker?.let { layerMarkers[layerTypeId]?.add(it) }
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
            viewModel.goToSearchScreen()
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

    override fun onMapClicked(latLng: LatLng) {
        super.onMapClicked(latLng)

        // Clear previous selected location marker
        selectedLocationMarker?.remove()
        selectedLocationMarker = null

        // Create new selected location marker at clicked position
        selectedLocationMarker = addMarker(position = latLng)

        Logger.d(TAG, "Selected location marker created at: $latLng")

        viewModel.goToDetailLocationScreen()
    }
}