package com.example.mappccc.ui.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.NavOptions
import com.example.mappccc.R
import com.example.mappccc.utils.CommonUtils

interface RouterManager {

    val activity: FragmentActivity?

    val currentFragment: Fragment?

    val navController: NavController?

    fun initNavController(navController: NavController?)

    fun initActivity(activity: FragmentActivity?)

    fun setCurrentFragment(fragment: Fragment)

    fun getCurrentFragment(): BaseFragment<*>?

    fun showDialogFragmentNonSuspend(
        fragment: BaseDialogFragment<*>,
        tag: String,
        args: Bundle?,
        isRemoveFromBackStackOnDismiss: Boolean,
    )

    fun showBottomSheetDialogFragment(
        fragment: BaseBottomSheetDialogFragment<*>,
        tag: String,
        args: Bundle?,
    )

    fun removeFragment(
        tag: String,
        enterAnimation: Int,
        exitAnimation: Int,
    )

    fun showDialogFragment(
        fragment: BaseDialogFragment<*>,
        tag: String,
        args: Bundle?,
        isRemoveFromBackStackOnDismiss: Boolean,
    )

    fun addFragment(
        containerId: Int,
        fragment: Fragment,
        tag: String,
    )

    fun addFragment(
        containerId: Int,
        fragment: Fragment,
        args: Bundle?,
        tag: String,
    )

    fun addOrReplaceFragment(
        containerId: Int,
        fragment: Fragment,
        tag: String,
    )

    fun startActivity(
        targetActivityClass: Class<out Activity>,
        extras: Bundle? = null,
        flags: Int? = null,
        finishCurrent: Boolean,
    )

    fun startActivity(
        intent: Intent,
        finishCurrent: Boolean,
    )

    fun startActivityForResult(
        targetActivityClass: Class<out Activity>,
        requestCode: Int,
        extras: Bundle? = null,
    )

    fun startActivityWithAnimation(
        targetActivityClass: Class<out Activity>,
        extras: Bundle? = null,
        flags: Int? = null,
        finishCurrent: Boolean = false,
        animationType: AnimationType = AnimationType.SLIDE_LEFT_TO_RIGHT
    )

    fun navigate(
        @IdRes destinationId: Int,
        args: Bundle?,
        navOptions: NavOptions?,
        useDefaultAnimation: Boolean,
    )

    fun navigate(
        @IdRes destinationId: Int,
        args: Bundle?,
    )

    fun navigate(
        @IdRes destinationId: Int,
        useDefaultAnimation: Boolean,
    )

    fun navigate(
        navDirections: NavDirections,
        useDefaultAnimation: Boolean,
    )

    suspend fun navigateForResultSuspend(
        destinationId: Int,
        args: Bundle? = null,
        requestKey: String,
    ): Bundle

    suspend fun navigateForResultSuspend(
        navDirections: NavDirections,
        requestKey: String,
    ): Bundle

    suspend fun navigateForResultSuspend(
        navDirections: NavDirections,
        requestKey: String,
        navOptions: NavOptions? = null
    ): Bundle

    fun backToPreviousScreen(): Boolean

    fun backToScreen(): Boolean

    fun backToScreen(@IdRes destinationId: Int, inclusive: Boolean): Boolean

    fun showAlertDialog(
        context: Context,
        @StringRes titleResId: Int,
        @StringRes messageResId: Int?,
        @StringRes positiveButtonTextResId: Int = android.R.string.ok,
        onPositiveButtonClick: (() -> Unit)? = null,
        isCancelable: Boolean = true,
    )

    fun showAlertDialog(
        context: Context,
        @StringRes titleResId: Int,
        @StringRes messageResId: Int,
        @StringRes positiveButtonTextResId: Int = android.R.string.ok,
        onPositiveButtonClick: (() -> Unit)? = null,
        @StringRes negativeButtonTextResId: Int? = android.R.string.cancel,
        onNegativeButtonClick: (() -> Unit)? = null,
        isCancelable: Boolean = true,
    )

    fun showAlertDialog(
        context: Context,
        title: String,
        message: String,
        positiveButtonText: String = CommonUtils.getString(android.R.string.ok),
        onPositiveButtonClick: (() -> Unit)? = null,
        negativeButtonText: String? = CommonUtils.getString(android.R.string.cancel),
        onNegativeButtonClick: (() -> Unit)? = null,
        isCancelable: Boolean = true,
    )

    fun clearVariable()

    fun setResultAndBack(requestKey: String, result: Bundle)

    fun setResult(requestKey: String, result: Bundle)

    fun showTopNotification(
        message: String,
        backgroundColor: Int? = null,
        textColor: Int? = null,
        iconResId: Int? = null,
    )
}

fun RouterManager.showSuccessNotification(message: String) {
    showTopNotification(
        message = message,
        backgroundColor = R.color.color_61A119,
        textColor = R.color.white,
        iconResId = R.drawable.ic_check,
    )
}

fun RouterManager.showErrorNotification(message: String) {
    showTopNotification(
        message = message,
        backgroundColor = R.color.color_F94230,
        textColor = R.color.white,
        iconResId = R.drawable.ic_close,
    )
}

fun RouterManager.showWarningNotification(message: String) {
    showTopNotification(
        message = message,
        backgroundColor = R.color.color_F7C42B,
        textColor = R.color.white,
        iconResId = R.drawable.ic_warning,
    )
}

enum class AnimationType {
    SLIDE_LEFT_TO_RIGHT,
    SLIDE_RIGHT_TO_LEFT,
    SLIDE_UP_FROM_BOTTOM,
    SLIDE_DOWN_TO_BOTTOM,
    FADE,
    ZOOM_IN,
    ZOOM_OUT,
    NONE
}