package com.example.mappccc.ui.login.router

import android.content.Intent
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
        routerManager.startActivity(
            MainActivity::class.java,
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
            finishCurrent = true,
        )
    }

    override fun showNetworkConnectionError() {
        routerManager.showWarningNotification(CommonUtils.getString(R.string.notify_no_internet_connection))
    }

    override fun showLoginError() {
        routerManager.showErrorNotification(CommonUtils.getString(R.string.notify_error_wrong_account))
    }

}