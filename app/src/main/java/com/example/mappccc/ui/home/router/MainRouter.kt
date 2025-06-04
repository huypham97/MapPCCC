package com.example.mappccc.ui.home.router

import android.widget.Toast
import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.ui.home.view.MainFragmentDirections
import com.example.mappccc.utils.CommonUtils
import javax.inject.Inject

interface MainRouter {
    fun showNetworkConnectionError()

    fun goToSearchScreen()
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

    override fun goToSearchScreen() {
        routerManager.navigate(
            navDirections = MainFragmentDirections.actionMainFragmentToSearchFragment(),
            useDefaultAnimation = true,
        )
    }
}