package com.example.mappccc.ui.common

import android.view.LayoutInflater
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.mappccc.R
import com.google.android.libraries.navigation.CustomControlPosition
import com.google.android.libraries.navigation.SupportNavigationFragment

/**
 * Manages navigation mode UI changes and configurations
 * Separates navigation mode logic from Fragment
 */
class NavigationModeManager(
    private val fragment: Fragment,
    private val navigationFragment: SupportNavigationFragment,
    private val mapController: MapController
) {

    private var cancelNavigationControl: View? = null
    private var onStopNavigationCallback: (() -> Unit)? = null

    fun setOnStopNavigationCallback(callback: () -> Unit) {
        onStopNavigationCallback = callback
    }

    /**
     * Enter navigation mode
     */
    fun enterNavigationMode() {
        // Setup navigation UI
        navigationFragment.apply {
            isNavigationUiEnabled = true
            setupNavigationModeInsets(true)
        }

        // Setup cancel control
        setupCancelNavigationControl()

        // Set camera to navigation perspective
        mapController.followMyLocation(com.google.android.gms.maps.GoogleMap.CameraPerspective.TILTED)
    }

    /**
     * Exit navigation mode
     */
    fun exitNavigationMode() {
        // Reset navigation UI
        navigationFragment.apply {
            isNavigationUiEnabled = false
            setupNavigationModeInsets(false)
            cancelNavigationControl?.let { control ->
                setCustomControl(null, CustomControlPosition.BOTTOM_END_BELOW)
            }
        }

        // Reset camera to normal perspective
        mapController.followMyLocation(com.google.android.gms.maps.GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)

        // Clean up controls
        cancelNavigationControl = null
    }

    private fun setupCancelNavigationControl() {
        cancelNavigationControl = createCancelNavigationControl()
        cancelNavigationControl?.let { control ->
            navigationFragment.setCustomControl(control, CustomControlPosition.BOTTOM_END_BELOW)
        }
    }

    private fun createCancelNavigationControl(): View {
        val controlView = LayoutInflater.from(fragment.requireContext())
            .inflate(R.layout.view_cancel_navigation_control, null)

        controlView.setOnClickListener {
            onStopNavigationCallback?.invoke()
        }

        return controlView
    }

    private fun setupNavigationModeInsets(isNavigation: Boolean) {
        navigationFragment.view?.let { navView ->
            ViewCompat.setOnApplyWindowInsetsListener(navView) { view, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                if (isNavigation) {
                    applyHeaderPadding(view, systemBars.top)
                }
                insets
            }
            ViewCompat.requestApplyInsets(navView)
        }
    }

    private fun applyHeaderPadding(navView: View, statusBarHeight: Int) {
        findAndPaddingNavigationHeader(navView, statusBarHeight)
    }

    private fun findAndPaddingNavigationHeader(view: View, statusBarHeight: Int) {
        when (view) {
            is ViewPager2 -> {
                view.updatePadding(top = statusBarHeight)
                return
            }
            is android.view.ViewGroup -> {
                // Recursively check children
                for (i in 0 until view.childCount) {
                    findAndPaddingNavigationHeader(view.getChildAt(i), statusBarHeight)
                }
            }
        }
    }
}