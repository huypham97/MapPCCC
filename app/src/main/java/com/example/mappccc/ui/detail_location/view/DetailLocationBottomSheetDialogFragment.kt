package com.example.mappccc.ui.detail_location.view

import android.view.View
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentDetailLocationBinding
import com.example.mappccc.ui.base.BaseBottomSheetDialogFragment
import com.example.tachiyomi_clone.utils.view.setOnSafeClickListener
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailLocationBottomSheetDialogFragment: BaseBottomSheetDialogFragment<BottomSheetDialogFragmentDetailLocationBinding>() {

    override val isFullScreen: Boolean = false
    override val isDragging: Boolean = false
    override val isCancelableOnTouchOutSide: Boolean = true
    override val animId: Int = -1
    override val styleResId: Int? = null
    override val isDraggable: Boolean = true
    override val peekHeight: Int? = null
    override val skipCollapsed: Boolean = false

    override fun initData() {
        // do nothing
    }

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_detail_location

    override fun initActions() {
        super.initActions()

        binding.ivClose.setOnSafeClickListener {
            dismiss()
        }
    }

    override fun onTouchOutSide() {
        val dialog = dialog as? BottomSheetDialog
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_COLLAPSED
        }
    }

    override fun onBackPressed() {
        val dialog = dialog as? BottomSheetDialog
        val bottomSheet = dialog?.findViewById<View>(com.google.android.material.R.id.design_bottom_sheet)
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            if (behavior.state == BottomSheetBehavior.STATE_EXPANDED) {
                behavior.state = BottomSheetBehavior.STATE_COLLAPSED
            } else {
                dismiss()
            }
        } ?: dismiss()
    }
}