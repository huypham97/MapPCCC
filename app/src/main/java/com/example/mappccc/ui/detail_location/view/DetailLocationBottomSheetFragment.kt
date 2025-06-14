package com.example.mappccc.ui.detail_location.view

import android.os.Bundle
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.LifecycleOwner
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailLocationBinding
import com.example.mappccc.ui.base.BaseFragment
import com.example.mappccc.ui.home.view.MainFragment
import com.example.mappccc.ui.home.viewmodel.MainEvent
import com.example.mappccc.ui.home.viewmodel.MainViewModel
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailLocationBottomSheetFragment :
    BaseFragment<BottomSheetDialogFragmentDetailLocationBinding>() {

    private val mainViewModel: MainViewModel by activityViewModels()

    private var selectedLocation: LatLng? = null

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_detail_location

    override fun getLifeCycleOwner(): LifecycleOwner = this

    override fun initActions() {
        super.initActions()

        binding.ivClose.setOnSafeClickListener {
            (parentFragment as? MainFragment)?.hideBottomSheet()
        }

        binding.llButtonDirection.setOnSafeClickListener {
            mainViewModel.emitEvent(MainEvent.DirectToCurrentLocationEvent(selectedLocation))
        }

        binding.llButtonFireMark.setOnSafeClickListener {
            mainViewModel.emitEvent(MainEvent.AddFirePointAtSelectedLocationEvent(selectedLocation))
        }
    }

    override fun initViews(savedInstanceState: Bundle?) {
        super.initViews(savedInstanceState)
        arguments?.let {
            val latLng: LatLng? = it.getParcelable("latLng")
            val title: String? = it.getString("title")

            if (latLng != null) {
                selectedLocation = latLng
                binding.tvLatlnText.text =
                    getString(R.string.text_lat_long, latLng.latitude, latLng.longitude)
            }
            binding.tvLocationTitle.text = title
        }
    }
}