package com.example.mappccc.ui.firepoint.view

import android.os.Bundle
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailFirePointBinding
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.firepoint.viewmodel.DetailFirePointEvent
import com.example.mappccc.ui.firepoint.viewmodel.DetailFirePointViewModel
import com.example.mappccc.ui.home.view.MainFragment
import com.example.mappccc.ui.home.viewmodel.MainEvent
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.example.mappccc.utils.extentions.getParcelableCompat
import com.example.mappccc.utils.extentions.observe
import com.example.mappccc.utils.extentions.observeEvent
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import com.google.android.gms.maps.model.LatLng
import com.google.android.material.tabs.TabLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class DetailFirePointBottomSheetFragment :
    BaseFragment<BottomSheetDialogFragmentDetailFirePointBinding>() {

    private val viewModel: DetailFirePointViewModel by viewModels()

    private val mainViewModel: MainViewModel by activityViewModels()

    private var facilitiesCollectionJob: Job? = null

    private val facilitiesPagingAdapter by lazy {
        FacilitiesPagingAdapter().apply {
            onSelectItemListener = { item, position ->
                Logger.d(
                    this@DetailFirePointBottomSheetFragment.TAG,
                    "Selected facility: ${item.property?.name} at position: $position",
                )
                mainViewModel.handleShowDetailFilterMarkerFromFacility(
                    item,
                    viewModel.uiState.value.type
                )
            }
        }
    }

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_detail_fire_point

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun initData() {
        super.initData()
        val latLng = arguments?.getParcelableCompat<LatLng>(DETAIL_FIRE_POINT_KEY)
        viewModel.updateUiState {
            copy(latLng = latLng)
        }
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        binding.rvFacilityList.apply {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.VERTICAL, false)
            adapter = facilitiesPagingAdapter
            viewTreeObserver.addOnGlobalLayoutListener {
                notifyMainFragmentSizeChanged()
            }
        }
    }

    private fun notifyMainFragmentSizeChanged() {
        val mainFragment = parentFragment as? MainFragment
        mainFragment?.setupFooterForCurrentBottomSheet()
    }

    override fun initActions() {
        super.initActions()
        binding.ivClose.setOnSafeClickListener {
            // Close the bottom sheet by calling the parent fragment's method
            (parentFragment as? MainFragment)?.hideBottomSheet()
        }

        binding.btnExtinguished.setOnSafeClickListener {
            viewModel.showFireExtinguishDialog()
        }

        binding.btnDirections.setOnSafeClickListener {
            mainViewModel.emitEvent(MainEvent.DirectToCurrentLocationEvent(viewModel.uiState.value.latLng))
        }

        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                tab?.let { viewModel.updateFacilityTypeByPosition(it.position) }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {
                // do nothing
            }

            override fun onTabReselected(tab: TabLayout.Tab?) {
                onTabSelected(tab)
            }

        })
    }

    override fun initObserver() {
        super.initObserver()

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.latLng },
        ) { latLng ->
            binding.tvCoordinatesData.text =
                getString(R.string.text_lat_long, latLng?.latitude, latLng?.longitude)
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.type },
        ) { type ->
            viewModel.uiState.value.latLng?.let {
                facilitiesCollectionJob?.cancel()
                viewModel.fetchNearbyFacilities(it, type.value)
            }
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.facilities },
        ) { facilities ->
            facilitiesCollectionJob?.cancel()
            facilitiesCollectionJob = viewLifecycleOwner.lifecycleScope.launch {
                try {
                    facilities.collectLatest { pagingData ->
                        Logger.d(TAG, "Facilities data received")
                        viewModel.updateUiState { copy(isLoading = false) }
                        facilitiesPagingAdapter.submitData(pagingData)
                    }
                } catch (e: Exception) {
                    Logger.e(TAG, "Error collecting facilities: ${e.message}")
                    viewModel.updateUiState { copy(isLoading = false) }
                }
            }
        }

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.isLoading },
        ) { isLoading ->
            binding.flLoading.isVisible = isLoading
        }

        viewModel.uiEvent.observeEvent(viewLifecycleOwner) { event ->
            when (event) {
                DetailFirePointEvent.ExtinguishFireEvent -> {
                    mainViewModel.emitEvent(MainEvent.ExtinguishFireEvent)
                }
            }
        }
    }

    override fun onDestroyView() {
        facilitiesCollectionJob?.cancel()
        super.onDestroyView()
    }

    companion object {
        const val DETAIL_FIRE_POINT_KEY = "DETAIL_FIRE_POINT_KEY"
    }
}