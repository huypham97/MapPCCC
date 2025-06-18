package com.example.mappccc.ui.login.router

import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.base.showErrorNotification
import com.example.mappccc.ui.base.showWarningNotification
import com.example.mappccc.ui.home.view.MainActivity
import com.example.mappccc.utils.CommonUtils
import javax.inject.Inject

interface LoginRouter {

    fun goToMainScreen()

    fun showNetworkConnectionError()

    fun showLoginError()
}

class LoginRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
) : LoginRouter {

    override fun goToMainScreen() {
        routerManager.startActivity(MainActivity::class.java, finishCurrent = true)
    }

    override fun showNetworkConnectionError() {
        routerManager.showWarningNotification(CommonUtils.getString(R.string.notify_no_internet_connection))
    }

    override fun showLoginError() {
        routerManager.showErrorNotification(CommonUtils.getString(R.string.notify_error_wrong_account))
    }

}