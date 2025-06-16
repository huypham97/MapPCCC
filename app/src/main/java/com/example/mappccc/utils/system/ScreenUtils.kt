package com.example.mappccc.utils.system

import android.content.Context
import android.graphics.Color
import android.graphics.Point
import android.os.Build
import android.util.TypedValue
import android.view.View
import android.view.Window
import android.view.WindowManager

/**
 * Utility object for screen-related operations.
 */
object ScreenUtils {

    /**
     * Applies window settings for a full-screen layout with a transparent status bar.
     *
     * @param window The window to apply settings to.
     */
    fun applyWindow(window: Window) {
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        window.statusBarColor = Color.TRANSPARENT
    }

    /**
     * Converts density-independent pixels (dp) to pixels (px).
     *
     * @param context The context to access resources.
     * @param dpValue The value in dp to convert.
     * @return The equivalent value in pixels.
     */
    fun dpToPx(context: Context, dpValue: Float): Int { // Changed to Float for applyDimension
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dpValue,
            context.resources.displayMetrics
        ).toInt()
    }

    /**
     * Gets the height of the status bar.
     *
     * @param context The context to access resources.
     * @return The height of the status bar in pixels, or 0 if not found.
     */
    fun getStatusBarHeight(context: Context): Int {
        val resources = context.resources
        val resourceId = resources.getIdentifier("status_bar_height", "dimen", "android")
        return if (resourceId > 0) resources.getDimensionPixelSize(resourceId) else 0
    }

    /**
     * Gets the height of the app bar (action bar).
     *
     * This method attempts to resolve the `actionBarSize` attribute from the current theme.
     * If the attribute is not found, it returns 0.
     *
     * @param context The context to access theme and resources.
     * @return The height of the app bar in pixels, or 0 if the `actionBarSize`
     *         attribute is not defined in the current theme.
     */
    fun getAppBarHeight(context: Context): Int {
        val tv = TypedValue()
        return if (context.theme.resolveAttribute(
                android.R.attr.actionBarSize,
                tv,
                true
            )
        ) TypedValue.complexToDimensionPixelSize(tv.data, context.resources.displayMetrics) else 0
    }

    /**
     * Gets the total height of the screen.
     *
     * @param context The context to access window manager.
     * @return The height of the screen in pixels.
     */
    fun getScreenHeight(context: Context): Int {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.currentWindowMetrics.bounds.height()
        } else {
            val display = windowManager.defaultDisplay
            val size = Point()
            display.getSize(size)
            size.y
        }
    }

    /**
     * Gets the height of the navigation bar.
     *
     * @param context The context to access resources.
     * @return The height of the navigation bar in pixels, or 0 if not found.
     */
    fun getNavigationBarHeight(context: Context): Int {
        val resources = context.resources
        val resourceId = resources.getIdentifier("navigation_bar_height", "dimen", "android")
        if (resourceId > 0) {
            return resources.getDimensionPixelSize(resourceId)
        }
        return 0
    }

    /**
     * Gets the screen height excluding the status bar height.
     *
     * @param context The context to access screen and status bar information.
     * @return The screen height minus the status bar height, in pixels.
     */
    fun getScreenHeightWithoutStatusBarHeight(context: Context): Int {
        return getScreenHeight(context) - getStatusBarHeight(context)
    }
}