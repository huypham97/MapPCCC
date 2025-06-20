package com.example.mappccc.ui.home.router

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.navigation.navOptions
import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.base.showErrorNotification
import com.example.mappccc.ui.base.showSuccessNotification
import com.example.mappccc.ui.base.showWarningNotification
import com.example.mappccc.ui.home.view.MainFragmentDirections
import com.example.mappccc.ui.login.view.LoginActivity
import com.example.mappccc.ui.maptype.view.MapTypeBottomSheetFragment
import com.example.mappccc.ui.setting.view.SettingBottomSheetDialogFragment
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.extentions.TAG
import java.lang.System.exit
import javax.inject.Inject

interface MainRouter {
    fun showNetworkConnectionError()

    suspend fun goToSearchScreen(requestKey: String): Bundle

    fun showMapTypeDialog(mapType: Int, key: String)

    fun showMarkFirePlaceDialog(
        onPositiveClick: () -> Unit,
        onNegativeClick: () -> Unit,
    )

    fun showWarningNotification()

    fun showNoFiresMessageAlertDialog()

    fun showSuccessFireExtinguishNotification()

    fun showErrorNotFindMyLocation()

    fun showSettingDialog()

    fun goToLoginScreen()
}

class MainRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
) : MainRouter {
    override fun showNetworkConnectionError() {
        Toast.makeText(
            routerManager.activity,
            CommonUtils.getString(R.string.notify_no_internet_connection),
            Toast.LENGTH_LONG,
        ).show()
    }

    override suspend fun goToSearchScreen(requestKey: String): Bundle {
        val navOptions = navOptions {
            anim {
                enter = R.anim.fade_in
                exit = R.anim.fade_out
                popEnter = R.anim.fade_in
                popExit = R.anim.fade_out
            }
        }
        return routerManager.navigateForResultSuspend(
            navDirections = MainFragmentDirections.actionMainFragmentToSearchFragment(),
            requestKey = requestKey,
            navOptions = navOptions,
        )
    }

    override fun showMapTypeDialog(mapType: Int, key: String) {
        val fragment = MapTypeBottomSheetFragment()
        routerManager.showBottomSheetDialogFragment(
            fragment = fragment,
            tag = fragment.TAG,
            args = Bundle().apply {
                putInt(key, mapType)
            },
        )
    }

    override fun showMarkFirePlaceDialog(
        onPositiveClick: () -> Unit,
        onNegativeClick: () -> Unit
    ) {
        routerManager.activity?.let { context ->
            routerManager.showAlertDialog(
                context = context,
                title = CommonUtils.getString(R.string.title_mark_fire),
                message = CommonUtils.getString(R.string.message_mark_string),
                positiveButtonText = CommonUtils.getString(R.string.text_yes),
                onPositiveButtonClick = onPositiveClick,
                negativeButtonText = CommonUtils.getString(R.string.text_no),
                onNegativeButtonClick = onNegativeClick,
                isCancelable = false,
            )
        }
    }

    override fun showWarningNotification() {
        routerManager.showWarningNotification(CommonUtils.getString(R.string.notify_remove_old_fire_point))
    }

    override fun showNoFiresMessageAlertDialog() {
        routerManager.activity?.let { context ->
            routerManager.showAlertDialog(
                context = context,
                titleResId = R.string.title_no_fires,
                messageResId = null,
                isCancelable = false,
            )
        }
    }

    override fun showSuccessFireExtinguishNotification() {
        routerManager.showSuccessNotification(CommonUtils.getString(R.string.notify_fire_extinguish_success))
    }

    override fun showErrorNotFindMyLocation() {
        routerManager.showErrorNotification(CommonUtils.getString(R.string.notify_error_cannot_find_my_location))
    }

    override fun showSettingDialog() {
        val fragment = SettingBottomSheetDialogFragment()
        routerManager.showBottomSheetDialogFragment(
            fragment = fragment,
            tag = fragment.TAG,
            args = null,
        )
    }

    override fun goToLoginScreen() {
        routerManager.startActivity(
            LoginActivity::class.java,
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK,
            finishCurrent = true,
        )
    }
}