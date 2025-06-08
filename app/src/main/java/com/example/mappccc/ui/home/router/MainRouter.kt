package com.example.mappccc.ui.home.router

import android.os.Bundle
import android.widget.Toast
import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.home.view.MainFragmentDirections
import com.example.mappccc.ui.maptype.view.MapTypeBottomSheetFragment
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.extentions.TAG
import javax.inject.Inject

interface MainRouter {
    fun showNetworkConnectionError()

    suspend fun goToSearchScreen(requestKey: String): Bundle

    fun showMapTypeDialog(mapType: Int, key: String)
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
}