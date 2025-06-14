package com.example.mappccc.ui.direction

import android.os.Bundle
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
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DirectionBottomSheetFragment : BaseFragment<BottomSheetDialogDirectionBinding>() {

    private val mainViewModel: MainViewModel by activityViewModels()

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_direction

    override fun getLifeCycleOwner(): LifecycleOwner = this

    private var type: String = DIRECT_FROM_CURRENT_LOCATION_TYPE

    override fun initData() {
        super.initData()
        type = arguments?.getString(DIRECTION_KEY).toString()
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)

        with(binding) {
            when (type) {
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
        }

        binding.btnStartNavigation.setOnSafeClickListener {
            // start navigate mode demo
        }
    }

    override fun initObserver() {
        super.initObserver()

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentDestination },
        ) { destination ->
            binding.tvCoordinates.text = getString(
                R.string.text_lat_long,
                destination?.latitude,
                destination?.longitude,
            )
        }

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentRouteDuration },
        ) { duration ->
            binding.tvDuration.text = getString(
                R.string.text_duration,
                duration.toFormattedDurationMin(),
            )
            binding.tvDurationFirePlace.text = getString(
                R.string.text_duration,
                duration.toFormattedDurationMin(),
            )
        }

        mainViewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.currentRouteDistance },
        ) { distance ->
            binding.tvDistance.text = getString(
                R.string.text_distance,
                distance.toFormattedDistanceKm(),
            )
            binding.tvDistanceFirePlace.text = getString(
                R.string.text_distance,
                distance.toFormattedDistanceKm(),
            )
        }
    }

    private fun convertToMin(second: Int?): Int {
        return if (second != null) {
            return second / 60
        } else {
            0
        }
    }

    private fun convertToKm(meter: Int?): Float {
        return if (meter != null) {
            return meter.toFloat() / 1000
        } else {
            0F
        }
    }

    companion object {
        const val DIRECTION_KEY = "DIRECTION_KEY"
        const val DIRECT_FROM_CURRENT_LOCATION_TYPE = "DIRECT_FROM_CURRENT_LOCATION_TYPE"
        const val DIRECT_FROM_FIRE_PLACE_TYPE = "DIRECT_FROM_FIRE_PLACE_TYPE"
    }
}