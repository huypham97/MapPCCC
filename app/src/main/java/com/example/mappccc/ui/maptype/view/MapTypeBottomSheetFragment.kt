package com.example.mappccc.ui.maptype.view

import androidx.fragment.app.activityViewModels
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentMapTypeBinding
import com.example.mappccc.ui.base.BaseBottomSheetDialogFragment
import com.example.mappccc.ui.home.view.MainFragment
import com.example.mappccc.ui.maptype.viewmodel.MapTypeBottomSheetViewModel
import com.example.mappccc.utils.extentions.observe
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import com.google.android.gms.maps.GoogleMap
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MapTypeBottomSheetFragment :
    BaseBottomSheetDialogFragment<BottomSheetDialogFragmentMapTypeBinding>() {

    private val viewModel: MapTypeBottomSheetViewModel by activityViewModels()

    override val isCancelableOnTouchOutSide: Boolean = true

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_map_type

    override fun initViews() {
        super.initViews()
        updateStrokeSelection(viewModel.uiState.value.mapType)
    }

    override fun initData() {
        super.initData()

        viewModel.updateUiState {
            copy(
                mapType = arguments?.getInt(MainFragment.MAP_TYPE_KEY) ?: GoogleMap.MAP_TYPE_NORMAL,
            )
        }
    }

    override fun initObservers() {
        super.initObservers()

        viewModel.uiState.observe(
            lifecycleOwner = viewLifecycleOwner,
            mapper = { it.mapType },
        ) { mapType ->
            updateStrokeSelection(mapType)
        }
    }

    override fun initActions() {
        super.initActions()

        binding.ivClose.setOnSafeClickListener {
            onBackPressed()
        }

        binding.llMapTypeNormal.setOnSafeClickListener {
            viewModel.updateUiState {
                copy(mapType = GoogleMap.MAP_TYPE_NORMAL)
            }
        }

        binding.llMapTypeSatellite.setOnSafeClickListener {
            viewModel.updateUiState {
                copy(mapType = GoogleMap.MAP_TYPE_SATELLITE)
            }
        }
    }

    private fun updateStrokeSelection(selectedMapType: Int) {
        when (selectedMapType) {
            GoogleMap.MAP_TYPE_NORMAL -> {
                mapNormalSelector(true)
                mapSatelliteSelector(false)
            }

            GoogleMap.MAP_TYPE_SATELLITE -> {
                mapNormalSelector(false)
                mapSatelliteSelector(true)
            }
        }
    }

    private fun mapNormalSelector(isSelect: Boolean) {
        binding.ivMapTypeNormal.isSelected = isSelect
        binding.tvMapTypeNormal.isSelected = isSelect
    }

    private fun mapSatelliteSelector(isSelect: Boolean) {
        binding.ivMapTypeSatellite.isSelected = isSelect
        binding.tvMapTypeSatellite.isSelected = isSelect
    }
}