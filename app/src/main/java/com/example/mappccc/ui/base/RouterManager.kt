package com.example.mappccc.ui.base

import android.app.Activity
import android.content.Context
import android.os.Bundle
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import com.example.tachiyomi_clone.common.widget.BaseBottomSheetDialogFragment

interface RouterManager {

    val activity: FragmentActivity?

    val currentFragment: Fragment?
    
    val navController: NavController?

    abstract fun initNavController(navController: NavController?)

    abstract fun initActivity(activity: FragmentActivity?)

    abstract fun setCurrentFragment(fragment: Fragment)

    abstract fun getCurrentFragment(): BaseFragment<*>?
    
    abstract fun showDialogFragmentNonSuspend(
        fragment: BaseDialogFragment<*>,
        tag: String,
        args: Bundle?,
        isRemoveFromBackStackOnDismiss: Boolean,
    )
    
    abstract fun showBottomSheetDialogFragment(
        fragment: BaseBottomSheetDialogFragment<*>,
        tag: String,
        args: Bundle?,
    )
    
    abstract fun removeFragment(
        tag: String,
        enterAnimation: Int,
        exitAnimation: Int,
    )
    
    abstract fun showDialogFragment(
        fragment: BaseDialogFragment<*>,
        tag: String,
        args: Bundle?,
        isRemoveFromBackStackOnDismiss: Boolean,
    )

    abstract fun addFragment(
        containerId: Int,
        fragment: Fragment,
        tag: String,
    )
    
    abstract fun addFragment(
        containerId: Int,
        fragment: Fragment,
        args: Bundle?,
        tag: String,
    )
    
    abstract fun addOrReplaceFragment(
        containerId: Int,
        fragment: Fragment,
        tag: String,
    )

    abstract fun navigateToActivity(
        targetActivityClass: Class<out Activity>,
        extras: Bundle? = null,
        flags: Int? = null,
    )

    abstract fun navigateToActivityForResult(
        targetActivityClass: Class<out Activity>,
        requestCode: Int,
        extras: Bundle? = null,
    )

    abstract fun navigate(
        @IdRes destinationId: Int,
        args: Bundle?,
        navOptions: NavOptions?,
        useDefaultAnimation: Boolean,
    )

    abstract fun navigate(
        @IdRes destinationId: Int,
        args: Bundle?,
    )

    abstract fun navigateUp(): Boolean

    abstract fun popBackStackToDestination(): Boolean

    abstract fun popBackStackToDestination(@IdRes destinationId: Int, inclusive: Boolean): Boolean

    abstract fun showAlertDialog(
        context: Context,
        @StringRes titleResId: Int,
        @StringRes messageResId: Int,
        @StringRes positiveButtonTextResId: Int = android.R.string.ok,
        onPositiveButtonClick: (() -> Unit)? = null,
        @StringRes negativeButtonTextResId: Int? = android.R.string.cancel,
        onNegativeButtonClick: (() -> Unit)? = null,
        isCancelable: Boolean = true
    )

    abstract fun showAlertDialog(
        context: Context,
        title: String,
        message: String,
        positiveButtonText: String = context.getString(android.R.string.ok),
        onPositiveButtonClick: (() -> Unit)? = null,
        negativeButtonText: String? = context.getString(android.R.string.cancel),
        onNegativeButtonClick: (() -> Unit)? = null,
        isCancelable: Boolean = true
    )

    abstract fun clearVariable()
}