package com.example.mappccc.ui.setting.viewmodel

import com.example.mappccc.domain.usecase.RemoveAccessTokenUseCase
import com.example.mappccc.ui.base.BaseViewModel
import com.example.mappccc.ui.setting.router.SettingRouter
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

class SettingBottomSheetViewState

sealed class SettingBottomSheetEvent

@HiltViewModel
class SettingBottomSheetViewModel @Inject constructor(
    private val settingRouter: SettingRouter,
    private val removeAccessTokenUseCase: RemoveAccessTokenUseCase,
) :
    BaseViewModel<SettingBottomSheetViewState, SettingBottomSheetEvent>() {

    override val initialUiState: SettingBottomSheetViewState
        get() = SettingBottomSheetViewState()

    fun performLogout() {
        settingRouter.showLogoutAlertDialog {
            removeAccessTokenUseCase.invoke(Unit)
            settingRouter.goToLoginScreen()
        }
    }
}