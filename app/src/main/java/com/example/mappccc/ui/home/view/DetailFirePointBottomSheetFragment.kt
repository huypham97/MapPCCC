package com.example.mappccc.ui.home.view

import androidx.lifecycle.LifecycleOwner
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailFirePointBinding
import com.example.mappccc.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailFirePointBottomSheetFragment :
    BaseFragment<BottomSheetDialogFragmentDetailFirePointBinding>() {

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_detail_fire_point

    override fun getLifeCycleOwner(): LifecycleOwner = this
}