package com.example.mappccc.ui.setting.router

import android.content.Intent
import com.example.mappccc.R
import com.example.mappccc.ui.base.AnimationType
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.login.view.LoginActivity
import com.example.mappccc.utils.CommonUtils
import javax.inject.Inject

interface SettingRouter {

    fun showLogoutAlertDialog(onPositiveClick: () -> Unit)

    fun goToLoginScreen()
}

class SettingRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
) : SettingRouter {

    override fun goToLoginScreen() {
        routerManager.startActivityWithAnimation(
            LoginActivity::class.java,
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
            finishCurrent = true,
            animationType = AnimationType.SLIDE_RIGHT_TO_LEFT,
        )
    }

    override fun showLogoutAlertDialog(onPositiveClick: () -> Unit) {
        routerManager.activity?.let { context ->
            routerManager.showAlertDialog(
                context = context,
                title = CommonUtils.getString(R.string.title_logout),
                message = CommonUtils.getString(R.string.message_logout),
                positiveButtonText = CommonUtils.getString(R.string.title_logout),
                onPositiveButtonClick = onPositiveClick,
                negativeButtonText = CommonUtils.getString(R.string.text_no),
                isCancelable = false,
            )
        }
    }
}