package com.example.mappccc.ui.setting.view

import androidx.fragment.app.viewModels
import com.example.mappccc.R
import com.example.mappccc.databinding.BottomSheetDialogFragmentSettingBinding
import com.example.mappccc.ui.base.BaseBottomSheetDialogFragment
import com.example.mappccc.ui.home.view.MainFragment
import com.example.mappccc.ui.setting.viewmodel.SettingBottomSheetViewModel
import com.example.mappccc.utils.extentions.setOnSafeClickListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingBottomSheetDialogFragment :
    BaseBottomSheetDialogFragment<BottomSheetDialogFragmentSettingBinding>() {

    private val viewModel: SettingBottomSheetViewModel by viewModels()

    override val isCancelableOnTouchOutSide: Boolean = true

    override fun getLayoutResId(): Int = R.layout.bottom_sheet_dialog_fragment_setting

    override fun initActions() {
        super.initActions()

        binding.ivClose.setOnSafeClickListener {
            dismiss()
        }

        binding.llContainerButtonLogout.setOnSafeClickListener {
            viewModel.performLogout()
        }
    }
}