package com.example.mappccc.ui.login.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.mappccc.data.network.common.NetworkResponseError.HttpError
import com.example.mappccc.data.network.common.NetworkResponseError.NetworkError
import com.example.mappccc.data.network.common.NoConnectivityException
import com.example.mappccc.domain.usecase.LoginUseCase
import com.example.mappccc.ui.base.BaseViewModel
import com.example.mappccc.ui.login.router.LoginRouter
import com.example.mappccc.utils.Constant
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginViewState(
    val username: String = Constant.EMPTY,
    val password: String = Constant.EMPTY,
    val isLoginButtonValid: Boolean = false,
    val isLoading: Boolean = false,
)

sealed class LoginEvent

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val router: LoginRouter,
    private val loginUseCase: LoginUseCase,
) : BaseViewModel<LoginViewState, LoginEvent>() {
    override val initialUiState: LoginViewState
        get() = LoginViewState()

    fun onUsernameChanged(username: String) {
        updateUiState { copy(username = username) }
        validateUsernameAndPassword()
    }

    fun onPasswordChanged(password: String) {
        updateUiState { copy(password = password) }
        validateUsernameAndPassword()
    }

    private fun validateUsernameAndPassword() {
        val username = uiState.value.username
        val password = uiState.value.password
        if (username.isNotEmpty() && password.isNotEmpty()) {
            updateUiState { copy(isLoginButtonValid = true) }
        } else {
            updateUiState { copy(isLoginButtonValid = false) }
        }
    }

    fun onLoginClicked() {
        viewModelScope.launch {
            updateUiState { copy(isLoading = true) }
            loginUseCase.invoke(
                LoginUseCase.Params(
                    uiState.value.username,
                    uiState.value.password,
                )
            ).onSuccess {
                Logger.d(this@LoginViewModel.TAG, "Login success")
                updateUiState { copy(isLoading = false) }
                router.goToMainScreen()
            }.onFailure {
                Logger.e(this@LoginViewModel.TAG, "Login failed")
                updateUiState { copy(isLoading = false) }

                when (it) {
                    is NoConnectivityException, is NetworkError -> {
                        router.showNetworkConnectionError()
                    }

                    is HttpError -> {
                        router.showLoginError()
                    }
                }
            }
        }
    }
}