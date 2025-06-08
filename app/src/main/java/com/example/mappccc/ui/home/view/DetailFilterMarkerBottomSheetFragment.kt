package com.example.mappccc.ui.home.view

import android.os.Bundle
import androidx.lifecycle.LifecycleOwner
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailFilterMarkerBinding
import com.example.mappccc.ui.base.BaseBottomSheetDialogFragment
import com.example.mappccc.ui.base.BaseFragment
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailFilterMarkerBottomSheetFragment: BaseFragment<BottomSheetDialogFragmentDetailFilterMarkerBinding>() {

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

    }
}