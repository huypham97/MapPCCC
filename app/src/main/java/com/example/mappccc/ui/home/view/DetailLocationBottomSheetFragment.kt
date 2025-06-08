package com.example.mappccc.ui.home.view

import android.os.Bundle
import androidx.lifecycle.LifecycleOwner
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailLocationBinding
import com.example.mappccc.ui.base.BaseFragment
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailLocationBottomSheetFragment :
    BaseFragment<BottomSheetDialogFragmentDetailLocationBinding>() {

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_detail_location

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
        arguments?.let {
            val latLng: LatLng? = it.getParcelable("latLng") // Lấy LatLng.
            val title: String? = it.getString("title") // Lấy tiêu đề.

            // Hiển thị tọa độ nếu có.
            if (latLng != null) {
                binding.tvLatlnText.text =
                    getString(R.string.text_lat_long, latLng.latitude, latLng.longitude)
            }
            // Hiển thị tiêu đề vị trí.
            binding.tvLocationTitle.text = title
        }
    }
}