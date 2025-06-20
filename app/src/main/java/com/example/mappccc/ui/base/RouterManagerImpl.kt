package com.example.mappccc.ui.base

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.NavDirections
import androidx.navigation.NavOptions
import androidx.navigation.navOptions
import com.example.mappccc.R
import com.example.mappccc.utils.CommonUtils
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import javax.inject.Inject
import kotlin.coroutines.resumeWithException

open class RouterManagerImpl @Inject constructor() : RouterManager {
    override val activity: FragmentActivity?
        get() = activityRef?.get()

    override val currentFragment: Fragment?
        get() = currentFragmentRef?.get()

    protected open val fragmentManager: FragmentManager?
        get() = activity?.supportFragmentManager

    private var activityRef: WeakReference<FragmentActivity>? = null

    private var currentFragmentRef: WeakReference<Fragment>? = null

    private var navControllerRef: WeakReference<NavController>? = null

    override val navController: NavController?
        get() = navControllerRef?.get()

    private val pendingContinuations = mutableMapOf<String, CancellableContinuation<Bundle>>()

    override fun initNavController(navController: NavController?) {
        Logger.d(TAG, "RouterManager: Initializing NavController")
        navControllerRef = navController?.let { WeakReference(it) }
    }

    override fun initActivity(activity: FragmentActivity?) {
        val activityName = activity?.javaClass?.simpleName ?: "null"
        Logger.d(TAG, "RouterManager: Initializing Activity - $activityName")

        // Only update if this is a different activity or if current is null
        val currentActivity = this.activity
        if (currentActivity == null || currentActivity != activity) {
            activityRef = activity?.let { WeakReference(it) }
            Logger.d(TAG, "RouterManager: Activity reference updated to $activityName")
        } else {
            Logger.d(TAG, "RouterManager: Same activity instance, keeping existing reference")
        }
    }

    override fun setCurrentFragment(fragment: Fragment) {
        if (isFragmentChanged(fragment)) {
            Logger.d(
                TAG,
                "RouterManager: Setting current fragment - ${fragment.javaClass.simpleName}"
            )
            currentFragmentRef = WeakReference(fragment)
        }
    }

    override fun getCurrentFragment(): BaseFragment<*>? {
        return currentFragment as? BaseFragment<*>
    }

    override fun showDialogFragmentNonSuspend(
        fragment: BaseDialogFragment<*>,
        tag: String,
        args: Bundle?,
        isRemoveFromBackStackOnDismiss: Boolean
    ) = ensureStarted {
        currentFragment?.childFragmentManager?.let { fragmentManager ->
            fragment.apply {
                if (args != null) {
                    arguments = args
                }
                show(fragmentManager, tag)
            }
        } ?: kotlin.run {
            Logger.e(errorString = "childFragmentManager has not been initialized")
        }
    }

    override fun showBottomSheetDialogFragment(
        fragment: BaseBottomSheetDialogFragment<*>,
        tag: String,
        args: Bundle?
    ) = ensureStarted {
        currentFragment?.childFragmentManager?.let { fragmentManager ->
            fragment.apply {
                if (args != null) {
                    arguments = args
                }
                show(fragmentManager, tag)
            }
        } ?: kotlin.run {
            Logger.e(errorString = "childFragmentManager has not been initialized")
        }
    }

    override fun removeFragment(tag: String, enterAnimation: Int, exitAnimation: Int) {
        try {
            fragmentManager?.let { fragmentManager ->
                val fragment = fragmentManager.findFragmentByTag(tag)
                fragment?.let {
                    fragmentManager
                        .beginTransaction()
                        .setCustomAnimations(enterAnimation, exitAnimation)
                        .remove(fragment)
                        .commit()
                } ?: kotlin.run {
                    Logger.d(debugString = "Fragment not found")
                }
            } ?: kotlin.run {
                Logger.e(errorString = "Activity has not been initialized.")
            }

            currentFragment?.childFragmentManager?.let { fragmentManager ->
                val fragment = fragmentManager.findFragmentByTag(tag)
                fragment?.let {
                    fragmentManager
                        .beginTransaction()
                        .setCustomAnimations(enterAnimation, exitAnimation)
                        .remove(fragment)
                        .commit()
                } ?: kotlin.run {
                    Logger.d(debugString = "Fragment not found")
                }
            } ?: kotlin.run {
                Logger.e(errorString = "Activity has not been initialized.")
            }
        } catch (ex: IllegalStateException) {
            Logger.e(errorString = "Error message: ${ex.message}")
        }
    }

    override fun showDialogFragment(
        fragment: BaseDialogFragment<*>,
        tag: String,
        args: Bundle?,
        isRemoveFromBackStackOnDismiss: Boolean
    ) = ensureStarted {
        currentFragment?.childFragmentManager?.let { fragmentManager ->
            if (fragmentManager.findFragmentByTag(tag) == null) {
                args?.let { bundle ->
                    fragment.arguments = bundle
                }
                fragment.show(fragmentManager, tag)
            } else {
                Logger.d(debugString = "DialogFragment $tag already shown.")
            }
        } ?: Logger.e(errorString = "FragmentManager is null, cannot show DialogFragment $tag")
    }

    override fun addFragment(containerId: Int, fragment: Fragment, tag: String) {
        fragmentManager?.let { fragmentManager ->
            if (fragmentManager.findFragmentByTag(tag) == null) {
                fragmentManager
                    .beginTransaction()
                    .add(containerId, fragment, tag)
                    .commit()
            }
        } ?: kotlin.run {
            Logger.e(errorString = "Activity is null, cannot add fragment.")
        }
    }

    override fun addFragment(containerId: Int, fragment: Fragment, args: Bundle?, tag: String) {
        ensureStarted {
            fragmentManager?.let { fragmentManager ->
                if (fragmentManager.findFragmentByTag(tag) == null) {
                    fragmentManager
                        .beginTransaction()
                        .add(containerId, fragment.javaClass, args, tag)
                        .commit()
                }
            } ?: kotlin.run {
                Logger.e(errorString = "Activity is null, cannot add fragment.")
            }
        }
    }

    override fun addOrReplaceFragment(containerId: Int, fragment: Fragment, tag: String) {
        fragmentManager?.let { fragmentManager ->
            if (fragmentManager.findFragmentByTag(tag) == null) {
                fragmentManager
                    .beginTransaction()
                    .add(containerId, fragment, tag)
                    .commit()
            } else {
                fragmentManager
                    .beginTransaction()
                    .replace(containerId, fragment, tag)
                    .commit()
            }
        } ?: kotlin.run {
            Logger.e(errorString = "Activity is null, cannot add fragment.")
        }
    }

    override fun startActivity(
        targetActivityClass: Class<out Activity>,
        extras: Bundle?,
        flags: Int?,
        finishCurrent: Boolean,
    ) {
        val currentActivity = getValidActivity()
        if (currentActivity == null) {
            Logger.e(
                TAG,
                "Cannot start activity ${targetActivityClass.simpleName}: No valid activity context"
            )
            return
        }

        try {
            Logger.d(
                TAG,
                "Starting activity ${targetActivityClass.simpleName} from ${currentActivity.javaClass.simpleName}"
            )

            val intent = Intent(currentActivity, targetActivityClass).apply {
                extras?.let { putExtras(it) }
                flags?.let { this.flags = it }
            }

            currentActivity.startActivity(intent)

            if (finishCurrent) {
                Logger.d(TAG, "Finishing current activity: ${currentActivity.javaClass.simpleName}")
                currentActivity.finish()
            }

            Logger.d(TAG, "Activity ${targetActivityClass.simpleName} started successfully")

        } catch (e: Exception) {
            Logger.e(
                TAG,
                "Failed to start activity ${targetActivityClass.simpleName}: ${e.message}"
            )
        }
    }

    override fun startActivity(intent: Intent, finishCurrent: Boolean) {
        val currentActivity = getValidActivity()
        if (currentActivity == null) {
            Logger.e(TAG, "Cannot start activity: No valid activity context")
            return
        }

        try {
            Logger.d(
                TAG,
                "Starting activity with intent from ${currentActivity.javaClass.simpleName}"
            )

            currentActivity.startActivity(intent)

            if (finishCurrent) {
                Logger.d(TAG, "Finishing current activity: ${currentActivity.javaClass.simpleName}")
                currentActivity.finish()
            }

            Logger.d(TAG, "Activity started successfully with intent")

        } catch (e: Exception) {
            Logger.e(TAG, "Failed to start activity with intent: ${e.message}")
        }
    }

    override fun startActivityForResult(
        targetActivityClass: Class<out Activity>,
        requestCode: Int,
        extras: Bundle?
    ) {
        val currentActivity = getValidActivity()
        if (currentActivity == null) {
            Logger.e(TAG, "Cannot start activity for result: No valid activity context")
            return
        }

        try {
            val intent = Intent(currentActivity, targetActivityClass).apply {
                extras?.let { putExtras(it) }
            }

            @Suppress("DEPRECATION")
            currentActivity.startActivityForResult(intent, requestCode)

        } catch (e: Exception) {
            Logger.e(TAG, "Failed to start activity for result: ${e.message}")
        }
    }

    override fun startActivityWithAnimation(
        targetActivityClass: Class<out Activity>,
        extras: Bundle?,
        flags: Int?,
        finishCurrent: Boolean,
        animationType: AnimationType
    ) {
        val currentActivity = getValidActivity()
        if (currentActivity == null) {
            Logger.e(
                TAG,
                "Cannot start activity ${targetActivityClass.simpleName}: No valid activity context"
            )
            return
        }

        try {
            Logger.d(
                TAG,
                "Starting activity ${targetActivityClass.simpleName} with animation $animationType"
            )

            val intent = Intent(currentActivity, targetActivityClass).apply {
                extras?.let { putExtras(it) }
                flags?.let { this.flags = it }
            }

            currentActivity.startActivity(intent)
            applyTransition(currentActivity, animationType)
        } catch (e: Exception) {
            Logger.e(
                TAG,
                "Failed to start activity ${targetActivityClass.simpleName}: ${e.message}"
            )
        }
    }

    private fun applyTransition(
        activity: FragmentActivity,
        animationType: AnimationType,
    ) {
        when (animationType) {
            AnimationType.SLIDE_LEFT_TO_RIGHT -> {
                activity.overridePendingTransition(
                    R.anim.slide_in_right,
                    R.anim.slide_out_left,
                )
            }

            AnimationType.SLIDE_RIGHT_TO_LEFT -> {
                activity.overridePendingTransition(
                    R.anim.slide_in_left,
                    R.anim.slide_out_right,
                )
            }

            AnimationType.SLIDE_UP_FROM_BOTTOM -> {
                activity.overridePendingTransition(
                    R.anim.slide_up_from_bottom,
                    R.anim.fade_out,
                )
            }

            AnimationType.SLIDE_DOWN_TO_BOTTOM -> {
                activity.overridePendingTransition(
                    R.anim.fade_in,
                    R.anim.slide_down_to_bottom,
                )
            }

            AnimationType.FADE -> {
                activity.overridePendingTransition(
                    R.anim.fade_in,
                    R.anim.fade_out,
                )
            }

            AnimationType.ZOOM_IN -> {
                activity.overridePendingTransition(
                    R.anim.zoom_in,
                    R.anim.zoom_out,
                )
            }

            AnimationType.ZOOM_OUT -> {
                activity.overridePendingTransition(
                    R.anim.zoom_out,
                    R.anim.zoom_in,
                )
            }

            AnimationType.NONE -> {
                // No animation
            }
        }
    }

    override fun navigate(
        destinationId: Int,
        args: Bundle?,
        navOptions: NavOptions?,
        useDefaultAnimation: Boolean
    ) {
        navigateSafety(
            destinationResId = destinationId,
            args = args,
            navOptions = navOptions,
            useDefaultAnimation = useDefaultAnimation,
        )
    }

    override fun navigate(destinationId: Int, args: Bundle?) {
        navigate(
            destinationId = destinationId,
            args = args,
            navOptions = null,
            useDefaultAnimation = true,
        )
    }

    override fun navigate(destinationId: Int, useDefaultAnimation: Boolean) {
        navigateSafety(
            destinationResId = destinationId,
            useDefaultAnimation = useDefaultAnimation,
        )
    }

    override fun navigate(navDirections: NavDirections, useDefaultAnimation: Boolean) {
        navigateSafety(
            destinationResId = navDirections.actionId,
            args = navDirections.arguments,
            useDefaultAnimation = useDefaultAnimation,
        )
    }

    override suspend fun navigateForResultSuspend(
        destinationId: Int,
        args: Bundle?,
        requestKey: String,
    ): Bundle = suspendCancellableCoroutine { continuation ->
        ensureStarted {
            try {
                // Store the continuation
                pendingContinuations[requestKey] = continuation

                // Set up result listener
                setupSuspendResultListener(requestKey)

                // Navigate normally
                navigateSafety(
                    destinationResId = destinationId,
                    args = args,
                    useDefaultAnimation = true
                )

                // Set up cancellation
                continuation.invokeOnCancellation {
                    Logger.d(debugString = "Navigation result request cancelled for key: $requestKey")
                    cleanupResultRequest(requestKey)
                }

            } catch (e: Exception) {
                Logger.e(errorString = "Error in navigateForResultSuspend: ${e.message}")
                pendingContinuations.remove(requestKey)
                if (continuation.isActive) {
                    continuation.resumeWithException(e)
                }
            }
        }
    }

    override suspend fun navigateForResultSuspend(
        navDirections: NavDirections,
        requestKey: String
    ): Bundle {
        return navigateForResultSuspend(
            destinationId = navDirections.actionId,
            args = navDirections.arguments,
            requestKey = requestKey
        )
    }

    override suspend fun navigateForResultSuspend(
        navDirections: NavDirections,
        requestKey: String,
        navOptions: NavOptions?
    ): Bundle = suspendCancellableCoroutine { continuation ->
        ensureStarted {
            try {
                pendingContinuations[requestKey] = continuation

                setupSuspendResultListener(requestKey)

                navigateSafety(
                    destinationResId = navDirections.actionId,
                    args = navDirections.arguments,
                    navOptions = navOptions,
                    useDefaultAnimation = false,
                )

                continuation.invokeOnCancellation {
                    Logger.d(debugString = "Navigation result request cancelled for key: $requestKey")
                    cleanupResultRequest(requestKey)
                }

            } catch (e: Exception) {
                Logger.e(errorString = "Error in navigateForResultSuspendWithOptions: ${e.message}")
                pendingContinuations.remove(requestKey)
                if (continuation.isActive) {
                    continuation.resumeWithException(e)
                }
            }
        }
    }

    private fun setupSuspendResultListener(requestKey: String) {
        currentFragment?.parentFragmentManager?.setFragmentResultListener(
            requestKey,
            currentFragment!!.viewLifecycleOwner
        ) { _, result ->
            Logger.d(debugString = "Fragment result received for key: $requestKey")

            val continuation = pendingContinuations[requestKey]
            if (continuation != null && continuation.isActive) {
                continuation.resume(result) {
                    Logger.e(errorString = "Error in setResultAndBack: ${it.message}")
                }
                cleanupResultRequest(requestKey)
            } else {
                Logger.w(warningString = "Received result but no active continuation for key: $requestKey")
            }
        }
    }

    override fun backToPreviousScreen(): Boolean {
        return ensureStartedWithResult(false) {
            navController?.navigateUp() ?: false.also {
                Logger.w(warningString = "RouterManager: NavController is null, cannot navigateUp.")
            }
        }
    }

    override fun backToScreen(): Boolean {
        return ensureStartedWithResult(false) {
            navController?.popBackStack() ?: false.also {
                Logger.w(warningString = "RouterManager: NavController is null, cannot popBackStack.")
            }
        }
    }

    override fun backToScreen(destinationId: Int, inclusive: Boolean): Boolean {
        return ensureStartedWithResult(false) {
            navController?.popBackStack(destinationId, inclusive) ?: false.also {
                Logger.w(warningString = "RouterManager: NavController is null, cannot popBackStack to destination.")
            }
        }
    }

    override fun showAlertDialog(
        context: Context,
        titleResId: Int,
        messageResId: Int?,
        positiveButtonTextResId: Int,
        onPositiveButtonClick: (() -> Unit)?,
        isCancelable: Boolean,
    ) {
        AlertDialog.Builder(context)
            .setTitle(titleResId)
            .setPositiveButton(positiveButtonTextResId) { dialog, _ ->
                onPositiveButtonClick?.invoke()
                dialog.dismiss()
            }.apply {
                if (messageResId != null) {
                    setMessage(messageResId)
                }
            }
            .setCancelable(isCancelable)
    }

    override fun showAlertDialog(
        context: Context,
        titleResId: Int,
        messageResId: Int,
        positiveButtonTextResId: Int,
        onPositiveButtonClick: (() -> Unit)?,
        negativeButtonTextResId: Int?,
        onNegativeButtonClick: (() -> Unit)?,
        isCancelable: Boolean
    ) {
        AlertDialog.Builder(context)
            .setTitle(titleResId)
            .setMessage(messageResId)
            .setPositiveButton(positiveButtonTextResId) { dialog, _ ->
                onPositiveButtonClick?.invoke()
                dialog.dismiss()
            }
            .apply {
                if (negativeButtonTextResId != null) {
                    setNegativeButton(negativeButtonTextResId) { dialog, _ ->
                        onNegativeButtonClick?.invoke()
                        dialog.dismiss()
                    }
                }
            }
            .setCancelable(isCancelable)
            .show()
    }

    override fun showAlertDialog(
        context: Context,
        title: String,
        message: String,
        positiveButtonText: String,
        onPositiveButtonClick: (() -> Unit)?,
        negativeButtonText: String?,
        onNegativeButtonClick: (() -> Unit)?,
        isCancelable: Boolean
    ) {
        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton(positiveButtonText) { dialog, _ ->
                onPositiveButtonClick?.invoke()
                dialog.dismiss()
            }
            .apply {
                if (negativeButtonText != null) {
                    setNegativeButton(negativeButtonText) { dialog, _ ->
                        onNegativeButtonClick?.invoke()
                        dialog.dismiss()
                    }
                }
            }
            .setCancelable(isCancelable)
            .show()
    }

    protected fun isFragmentChanged(fragment: Fragment): Boolean {
        return fragment != currentFragment && fragment.activity == activity
    }

    private fun navigateSafety(
        destinationResId: Int,
        args: Bundle? = null,
        navOptions: NavOptions? = null,
        useDefaultAnimation: Boolean = true,
    ) = ensureStarted {
        try {
            val navController = navController ?: return@ensureStarted
            val myNavOptions = if (useDefaultAnimation) {
                navOptions {
                    val options = navOptions ?: navController
                        .graph
                        .getAction(destinationResId)
                        ?.navOptions
                    options?.popUpToId?.let { popUpToId ->
                        popUpTo(popUpToId) {
                            inclusive = options.isPopUpToInclusive()
                            saveState = options.shouldPopUpToSaveState()
                        }
                    }
                    anim {
                        enter = R.anim.slide_in_right
                        exit = R.anim.slide_out_left
                        popEnter = R.anim.slide_in_left
                        popExit = R.anim.slide_out_right
                    }
                }
            } else {
                navOptions
            }
            navController.navigate(
                resId = destinationResId,
                args = args,
                navOptions = myNavOptions,
            )
        } catch (ex: IllegalStateException) {
            Logger.e(errorString = "Error message: ${ex.message}")
        } catch (ex: IllegalArgumentException) {
            Logger.e(errorString = "Error message: ${ex.message}")
        }
    }

    private fun ensureStarted(block: () -> Unit) {
        if (currentFragment?.isStateSaved == true) {
            currentFragment?.lifecycleScope?.launchWhenStarted {
                block()
            }
        } else {
            block()
        }
    }

    private fun <T> ensureStartedWithResult(defaultValue: T, block: () -> T): T {
        val fragment = currentFragment
        return if (fragment != null && !fragment.isStateSaved && fragment.isAdded && fragment.viewLifecycleOwner.lifecycle.currentState.isAtLeast(
                Lifecycle.State.STARTED
            )
        ) {
            block()
        } else {
            Logger.w(warningString = "RouterManager: ensureStartedWithResult executed when fragment not in optimal state.")
            try {
                block()
            } catch (e: Exception) {
                Logger.e(errorString = "RouterManager: Error in ensureStartedWithResult: ${e.message}")
                defaultValue
            }
        }
    }

    override fun clearVariable() {
        val currentActivity = activity
        val activityName = currentActivity?.javaClass?.simpleName ?: "null"

        Logger.d(TAG, "RouterManager: Clear request from activity: $activityName")

        // Only clear if the activity is actually finishing/destroyed
        // This prevents clearing when switching between activities
        if (currentActivity == null || currentActivity.isFinishing || currentActivity.isDestroyed) {
            Logger.d(TAG, "RouterManager: Clearing variables - activity finishing/destroyed")

            activityRef?.clear()
            currentFragmentRef?.clear()
            navControllerRef?.clear()

            activityRef = null
            currentFragmentRef = null
            navControllerRef = null

            // Clear pending continuations
            pendingContinuations.clear()
        } else {
            Logger.d(TAG, "RouterManager: Activity $activityName not finishing, keeping variables")
        }
    }

    override fun setResultAndBack(requestKey: String, result: Bundle) {
        setResult(requestKey, result)
        backToPreviousScreen()
    }

    override fun setResult(requestKey: String, result: Bundle) {
        ensureStarted {
            Logger.d(debugString = "Setting result for key: $requestKey")

            // Resume the suspended function
            val continuation = pendingContinuations[requestKey]
            if (continuation != null && continuation.isActive) {
                continuation.resume(result) {
                    Logger.e(errorString = "Error in setResultAndBack: ${it.message}")
                }
                cleanupResultRequest(requestKey)
            } else {
                Logger.w(warningString = "No active continuation found for key: $requestKey")
                // Fallback to Fragment Result API
                currentFragment?.parentFragmentManager?.setFragmentResult(requestKey, result)
            }
        }
    }

    private fun cleanupResultRequest(requestKey: String) {
        pendingContinuations.remove(requestKey)
        currentFragment?.parentFragmentManager?.clearFragmentResultListener(requestKey)
    }

    override fun showTopNotification(
        message: String,
        backgroundColor: Int?,
        textColor: Int?,
        iconResId: Int?
    ) {
        ensureStarted {
            try {
                // Get the root view from current fragment or activity
                val rootView = getCurrentRootView()
                if (rootView != null) {
                    val snackbar = Snackbar.make(rootView, message, Snackbar.LENGTH_SHORT)
                    val view = snackbar.view
                    val textView =
                        view.findViewById<TextView>(com.google.android.material.R.id.snackbar_text)

                    // Configure snackbar to appear at top
                    val params = view.layoutParams as ViewGroup.MarginLayoutParams
                    params.setMargins(16, 16, 16, 0)
                    view.layoutParams = params

                    // Apply custom colors if provided
                    backgroundColor?.let { bgColor ->
                        val drawable = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            setColor(CommonUtils.getColor(bgColor))
                            cornerRadii = floatArrayOf(
                                24f, 24f,
                                24f, 24f,
                                0f, 0f,
                                0f, 0f,
                            )
                        }
                        view.background = drawable
                    } ?: run {
                        val drawable = GradientDrawable().apply {
                            shape = GradientDrawable.RECTANGLE
                            setColor(CommonUtils.getColor(R.color.black))
                            cornerRadii = floatArrayOf(
                                24f, 24f,
                                24f, 24f,
                                0f, 0f,
                                0f, 0f,
                            )
                        }
                        view.background = drawable
                    }

                    textColor?.let { txtColor ->
                        textView.setTextColor(ContextCompat.getColor(view.context, txtColor))
                    }

                    // Add icon if provided
                    iconResId?.let { iconId ->
                        val drawable = ContextCompat.getDrawable(view.context, iconId)
                        drawable?.let {
                            // Tint icon to match text color if specified
                            textColor?.let { color ->
                                DrawableCompat.setTint(
                                    it,
                                    ContextCompat.getColor(view.context, color)
                                )
                            }

                            // Set compound drawable to the left of text
                            textView.setCompoundDrawablesWithIntrinsicBounds(it, null, null, null)
                            textView.compoundDrawablePadding = 16
                        }
                    }

                    // Remove anchor to show at top instead of bottom
                    snackbar.setAnchorView(null)

                    // Customize appearance for top notification
                    view.translationY = -view.height.toFloat()
                    view.animate()
                        .translationY(0f)
                        .setDuration(300)
                        .start()

                    snackbar.show()

                    // Auto dismiss after 2 seconds
                    view.postDelayed({
                        if (snackbar.isShown) {
                            snackbar.dismiss()
                        }
                    }, 2000)
                } else {
                    Logger.w(warningString = "Cannot show notification: No root view available")
                }
            } catch (e: Exception) {
                Logger.e(errorString = "Error showing top notification: ${e.message}")
            }
        }
    }

    private fun getCurrentRootView(): View? {
        return try {
            currentFragment?.view ?: activity?.findViewById(android.R.id.content)
        } catch (e: Exception) {
            Logger.e(TAG, "Error getting root view: ${e.message}")
            null
        }
    }

    /**
     * Get valid activity với proper lifecycle checking
     * This is the key fix for the NullPointerException
     */
    private fun getValidActivity(): FragmentActivity? {
        val currentActivity = activity

        return when {
            currentActivity == null -> {
                Logger.w(TAG, "RouterManager: Activity reference is null")
                null
            }

            currentActivity.isFinishing -> {
                Logger.w(
                    TAG,
                    "RouterManager: Activity ${currentActivity.javaClass.simpleName} is finishing"
                )
                null
            }

            currentActivity.isDestroyed -> {
                Logger.w(
                    TAG,
                    "RouterManager: Activity ${currentActivity.javaClass.simpleName} is destroyed"
                )
                null
            }

            else -> {
                Logger.d(
                    TAG,
                    "RouterManager: Using valid activity: ${currentActivity.javaClass.simpleName}"
                )
                currentActivity
            }
        }
    }

}