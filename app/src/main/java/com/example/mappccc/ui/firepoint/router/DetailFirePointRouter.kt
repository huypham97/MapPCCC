package com.example.mappccc.ui.firepoint.router

import com.example.mappccc.R
import com.example.mappccc.ui.base.RouterManager
import com.example.mappccc.utils.CommonUtils
import javax.inject.Inject

interface DetailFirePointRouter {
    fun showFireExtinguishDialog(
        onPositiveClick: () -> Unit,
    )
}

class DetailFirePointRouterImpl @Inject constructor(
    private val routerManager: RouterManager,
) : DetailFirePointRouter {

    override fun showFireExtinguishDialog(
        onPositiveClick: () -> Unit,
    ) {
        routerManager.activity?.let { context ->
            routerManager.showAlertDialog(
                context = context,
                title = CommonUtils.getString(R.string.title_mark_fire_extinguished),
                message = CommonUtils.getString(R.string.message_mark_fire_extinguished),
                positiveButtonText = CommonUtils.getString(R.string.text_yes),
                onPositiveButtonClick = onPositiveClick,
                negativeButtonText = CommonUtils.getString(R.string.text_no),
                isCancelable = false,
            )
        }
    }

}