package com.example.mappccc.ui.home.router

import android.os.Bundle
import android.widget.Toast
import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.base.showWarningNotification
import com.example.mappccc.ui.home.view.MainFragmentDirections
import com.example.mappccc.ui.maptype.view.MapTypeBottomSheetFragment
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.extentions.TAG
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
}

class MainRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
) : MainRouter {
    override fun showNetworkConnectionError() {
        Toast.makeText(
            routerManager.activity,
            CommonUtils.getString(R.string.message_no_internet_connection),
            Toast.LENGTH_LONG,
        ).show()
    }

    override suspend fun goToSearchScreen(requestKey: String): Bundle {
        return routerManager.navigateForResultSuspend(
            navDirections = MainFragmentDirections.actionMainFragmentToSearchFragment(),
            requestKey = requestKey,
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
                title = context.getString(R.string.title_mark_fire),
                message = context.getString(R.string.message_mark_string),
                positiveButtonText = context.getString(R.string.text_yes),
                onPositiveButtonClick = onPositiveClick,
                negativeButtonText = context.getString(R.string.text_no),
                onNegativeButtonClick = onNegativeClick,
                isCancelable = true,
            )
        }
    }

    override fun showWarningNotification() {
        routerManager.showWarningNotification(CommonUtils.getString(R.string.notify_remove_old_fire_point))
    }
}