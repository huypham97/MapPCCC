package com.example.mappccc.ui.home.router

import android.widget.Toast
import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.utils.CommonUtils
import javax.inject.Inject

interface MainRouter {
    fun showNetworkConnectionError()
}

class MainRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
) : MainRouter {
    override fun showNetworkConnectionError() {
        Toast.makeText(
            routerManager.activity,
            CommonUtils.getString(R.string.no_connect_internet_message_text),
            Toast.LENGTH_LONG,
        ).show()
    }
}