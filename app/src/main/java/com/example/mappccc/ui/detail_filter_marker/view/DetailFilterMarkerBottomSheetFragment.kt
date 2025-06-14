package com.example.mappccc.ui.detail_filter_marker.view

import android.os.Bundle
import androidx.lifecycle.LifecycleOwner
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailFilterMarkerBinding
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.home.view.MainFragment
import com.example.mappccc.utils.extentions.getParcelableCompat
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailFilterMarkerBottomSheetFragment :
    BaseFragment<BottomSheetDialogFragmentDetailFilterMarkerBinding>() {

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_detail_filter_marker

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun initActions() {
        super.initActions()

        binding.ivClose.setOnSafeClickListener {
            // Close the bottom sheet by calling the parent fragment's method
            (parentFragment as? MainFragment)?.hideBottomSheet()
        }
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        val mapPoint =
            arguments?.getParcelableCompat<MapPointDomainEntity>(DETAIL_FILTER_MARKER_KEY)
        mapPoint?.let {
            binding.tvHydrantName.text = it.name
            binding.tvHydrantType.text = it.note
            binding.tvCoordinates.text =
                getString(R.string.text_lat_long, it.latitude, it.longitude)
            binding.tvHydrantCode.text = it.code
        }
    }

    companion object {
        const val DETAIL_FILTER_MARKER_KEY = "DETAIL_FILTER_MARKER_KEY"
    }
}