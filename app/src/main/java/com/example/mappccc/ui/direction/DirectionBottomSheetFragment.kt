package com.example.mappccc.ui.direction

import android.os.Bundle
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.LifecycleOwner
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogDirectionBinding
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.home.view.MainFragment
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.mappccc.utils.StringUtils.toFormattedDistanceKm
import com.example.mappccc.utils.StringUtils.toFormattedDurationMin
import com.example.mappccc.utils.extentions.observe
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DirectionBottomSheetFragment : BaseFragment<BottomSheetDialogDirectionBinding>() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_direction

    override fun getLifeCycleOwner(): LifecycleOwner = this

    private var directionType: String = DIRECT_FROM_CURRENT_LOCATION_TYPE

    override fun initData() {
        super.initData()
        directionType = arguments?.getString(DIRECTION_KEY).toString()
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)

        with(binding) {
            when (directionType) {
                DIRECT_FROM_CURRENT_LOCATION_TYPE -> {
                    groupDirectToMyLocation.isVisible = true
                    groupDirectToFirePlace.isVisible = false
                }

                DIRECT_FROM_FIRE_PLACE_TYPE -> {
                    groupDirectToMyLocation.isVisible = false
                    groupDirectToFirePlace.isVisible = true
                }
            }
        }
    }

    override fun initActions() {
        super.initActions()

        binding.ivClose.setOnSafeClickListener {
            (parentFragment as? MainFragment)?.hideBottomSheet()
            mainViewModel.updateUiState { copy(isNavigationActive = false) }
        }

        binding.btnStartNavigation.setOnSafeClickListener {
            (parentFragment as? MainFragment)?.hideBottomSheet()
            mainViewModel.updateUiState { copy(isNavigationActive = true) }
        }

        binding.llCoordinates.setOnSafeClickListener {
            mainViewModel.goToSearchScreen(isFromSearchBar = false)
            mainViewModel.updateUiState { copy(isNavigationActive = false) }
        }
    }

    override fun initObserver() {
        super.initObserver()

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentRoute.destination },
        ) { destination ->
            if (!mainViewModel.uiState.value.currentRoute.destinationName.isNullOrEmpty()) return@observe
            binding.tvCoordinates.text = getString(
                R.string.text_lat_long,
                destination?.latitude,
                destination?.longitude,
            )
        }

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentRoute.destinationName },
        ) { destinationName ->
            if (destinationName.isNullOrEmpty()) return@observe
            binding.tvCoordinates.text = destinationName
        }

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentRoute.duration },
        ) { duration ->
            binding.tvDuration.text = duration.toFormattedDurationMin()
            binding.tvDurationFirePlace.text = duration.toFormattedDurationMin()
        }

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentRoute.distance },
        ) { distance ->
            binding.llRouteInfo.isVisible = distance > 0 && directionType == DIRECT_FROM_CURRENT_LOCATION_TYPE
            binding.btnStartNavigation.isVisible = distance > 0 && directionType == DIRECT_FROM_CURRENT_LOCATION_TYPE
            binding.tvCoordinates.isVisible = distance > 0 && directionType == DIRECT_FROM_CURRENT_LOCATION_TYPE
            binding.tvCoordinatesHint.isGone = distance > 0 && directionType == DIRECT_FROM_CURRENT_LOCATION_TYPE

            binding.tvDistance.text = getString(
                R.string.text_distance_brackets,
                distance.toFormattedDistanceKm(),
            )
            binding.tvDistanceFirePlace.text = distance.toFormattedDistanceKm()
        }
    }

    companion object {
        const val DIRECTION_KEY = "DIRECTION_KEY"
        const val DIRECT_FROM_CURRENT_LOCATION_TYPE = "DIRECT_FROM_CURRENT_LOCATION_TYPE"
        const val DIRECT_FROM_FIRE_PLACE_TYPE = "DIRECT_FROM_FIRE_PLACE_TYPE"
    }
}