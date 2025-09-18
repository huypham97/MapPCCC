package com.example.mappccc.ui.base

import android.annotation.SuppressLint
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.ActivityResultLauncher
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import com.example.mappccc.R
import com.example.mappccc.data.permission.PermissionManager
import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.ui.common.NavigationManager
import com.example.mappccc.ui.home.model.MapConfig
import com.example.mappccc.ui.home.view.MainActivity
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.libraries.navigation.SupportNavigationFragment
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Base fragment for displaying Google Map with minimal responsibilities:
 * - Map initialization and setup
 * - Permission handling
 * - Basic map configurations
 * - Navigation callbacks delegation
 */
abstract class BaseMapFragment<B : ViewDataBinding> : BaseFragment<B>(),
    OnMapReadyCallback,
    NavigationManager.NavigationCallback,
    NavigationManager.RouteCallback,
    NavigationManager.LocationCallback {

    @Inject
    lateinit var permissionManager: PermissionManager

    protected abstract val viewModel: BaseMapViewModel<*, *>
    protected var googleMap: GoogleMap? = null
    protected lateinit var navigationFragment: SupportNavigationFragment
    protected open val mapConfig = MapConfig()

    private lateinit var requestLocationPermissionsLauncher: ActivityResultLauncher<Array<String>>
    protected lateinit var navigationManager: NavigationManager
    private var locationPermissionGranted = false
    private var isFirstTimeInitialization = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupLocationPermissionLauncher()
        initNavFragment()
        setupNavigationManager()
    }

    private fun setupNavigationManager() {
        navigationManager = NavigationManager.getInstance().apply {
            initialize(this@BaseMapFragment.requireActivity(), this@BaseMapFragment)
            setLocationCallback(this@BaseMapFragment)
        }
    }

    private fun initNavFragment() {
        navigationFragment = SupportNavigationFragment.newInstance()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val rootView = super.onCreateView(inflater, container, savedInstanceState)
        initializeAppWithLocationCheck()
        return rootView
    }

    private fun initializeAppWithLocationCheck() {
        locationPermissionGranted = permissionManager.hasLocationPermissions()
        viewModel.onLocationPermissionChanged(locationPermissionGranted)

        if (locationPermissionGranted) {
            Log.d(TAG, "Location permission already granted")
            handleLocationPermissionGranted()
        } else {
            Log.d(TAG, "Requesting location permissions")
            requestLocationPermissions()
        }
    }

    private fun handleLocationPermissionGranted() {
        setupMapFragment()
        viewModel.initializeNavigationSdk()
        onLocationPermissionChanged(true)
    }

    private fun handleLocationPermissionDenied() {
        setupMapFragment()
        onLocationPermissionChanged(false)
    }

    private fun setupMapFragment() {
        val mapContainerId = getMapContainerId()
        if (!navigationFragment.isAdded) {
            childFragmentManager.beginTransaction()
                .replace(mapContainerId, navigationFragment)
                .commitAllowingStateLoss()
            navigationFragment.getMapAsync(this)
        }
    }

    private fun setupLocationPermissionLauncher() {
        requestLocationPermissionsLauncher = permissionManager.registerForMultiplePermissions(
            this,
            onResult = { granted, denied, permanentlyDenied ->
                val wasLocationGranted =
                    granted.contains(PermissionManager.ACCESS_FINE_LOCATION) ||
                            granted.contains(PermissionManager.ACCESS_COARSE_LOCATION)

                locationPermissionGranted = wasLocationGranted
                viewModel.onLocationPermissionChanged(locationPermissionGranted)

                if (wasLocationGranted) {
                    Log.d(TAG, "Location permissions granted.")
                    handleLocationPermissionGranted()
                } else {
                    Log.w(
                        TAG,
                        "Location permissions denied. Denied: $denied, Permanently: $permanentlyDenied",
                    )
                    handleLocationPermissionDenied()
                    handleLocationPermissionDeniedDialog(permanentlyDenied)
                }
            }
        )
    }

    private fun handleLocationPermissionDeniedDialog(permanentlyDenied: List<String>) {
        if (permanentlyDenied.isNotEmpty()) {
            permissionManager.showPermanentlyDeniedDialog(
                requireActivity(),
                permanentlyDenied,
                message = getString(R.string.message_permission_grant),
            )
        } else {
            displayMessage("Location permission needed to show the map centered on you.")
        }
    }

    protected fun handleMyLocationButtonClick() {
        if (locationPermissionGranted) {
            Log.d(TAG, "My location button clicked - getting current location")
            viewModel.getCurrentLocation()
        } else {
            Log.d(TAG, "My location button clicked - no permission, showing settings dialog")
            permissionManager.showPermanentlyDeniedDialog(
                requireActivity(),
                listOf(
                    PermissionManager.ACCESS_FINE_LOCATION,
                    PermissionManager.ACCESS_COARSE_LOCATION,
                ),
                message = getString(R.string.message_permission_grant),
            )
        }
    }

    override fun onMapReady(map: GoogleMap) {
        if (googleMap != null) return
        this.googleMap = map
        Log.d(TAG, "GoogleMap is ready.")

        viewModel.onMapReady(map, locationPermissionGranted)

        if (locationPermissionGranted && isFirstTimeInitialization) {
            viewModel.getCurrentLocation()
            isFirstTimeInitialization = false
        }
    }

    override fun initObserver() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.navigationState.collectLatest { state ->
                onNavigationStateChanged(state)
            }
        }
    }

    private fun requestLocationPermissions() {
        val permissions = arrayOf(
            PermissionManager.ACCESS_FINE_LOCATION,
            PermissionManager.ACCESS_COARSE_LOCATION
        )
        requestLocationPermissionsLauncher.launch(permissions)
    }

    override fun onResume() {
        super.onResume()
        checkPermissionStatusOnResume()
    }

    private fun checkPermissionStatusOnResume() {
        val currentPermissionStatus = permissionManager.hasLocationPermissions()

        if (!locationPermissionGranted && currentPermissionStatus) {
            Log.d(TAG, "Location permission granted via Settings - initializing location features")
            locationPermissionGranted = true
            viewModel.onLocationPermissionChanged(locationPermissionGranted)
            onLocationPermissionChanged(locationPermissionGranted)
            handleLocationPermissionGrantedFromSettings()
        } else if (locationPermissionGranted && !currentPermissionStatus) {
            Log.d(TAG, "Location permission revoked via Settings")
            locationPermissionGranted = false
            viewModel.onLocationPermissionChanged(locationPermissionGranted)
            onLocationPermissionChanged(locationPermissionGranted)
            handleLocationPermissionRevoked()
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleLocationPermissionGrantedFromSettings() {
        lifecycleScope.launch {
            try {
                googleMap?.let { map ->
                    viewModel.onMapReady(map, true)
                    navigationManager.navigatorReady.await()
                    navigationFragment.let { navFragment ->
                        navigationManager.setNavigationFragment(navFragment)
                        map.followMyLocation(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
                        navFragment.isNavigationUiEnabled = false
                    }
                }
                viewModel.getCurrentLocation()
                Log.d(
                    TAG,
                    "Location features successfully initialized after permission grant via Settings"
                )
            } catch (e: Exception) {
                Log.e(
                    TAG,
                    "Error initializing location features after Settings permission grant: ${e.message}",
                    e
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun handleLocationPermissionRevoked() {
        googleMap?.isMyLocationEnabled = false
        viewModel.stopLocationUpdates()
        Log.d(TAG, "Location features disabled due to permission revocation")
    }

    override fun onDestroy() {
        super.onDestroy()
        if (navigationManager.getNavigator() != null) {
            navigationManager.getNavigator()?.stopGuidance()
        }
        navigationManager.cleanup()
        googleMap = null
    }

    protected open fun showLoading() {
        (activity as? MainActivity)?.showLoading()
    }

    protected open fun hideLoading() {
        (activity as? MainActivity)?.hideLoading()
    }

    private fun displayMessage(message: String) {
        Log.d(TAG, message)
    }

    /**
     * NavigationManager.NavigationCallback implementation
     */
    override fun onNavigatorReady(navigator: com.google.android.libraries.navigation.Navigator) {
        viewModel.onNavigatorReady()
    }

    override fun onError(error: NavigationManager.NavigationError, message: String) {
        viewModel.onNavigationError(error, message)
    }

    override fun onArrival(waypointTitle: String, isFinalDestination: Boolean) {
        viewModel.onArrival(waypointTitle, isFinalDestination)
        if (isFinalDestination) {
            stopNavigationMode()
        }
    }

    override fun onRouteChanged(currentWaypoint: String, duration: Int, distance: Int) {
        viewModel.onRouteChanged(currentWaypoint, duration, distance)
    }

    override fun onRemainingTimeOrDistanceChanged() {
        viewModel.onRemainingTimeOrDistanceChanged()
    }

    override fun onNavigationStopped() {
        viewModel.onNavigationStopped()
        stopNavigationMode()
    }

    /**
     * NavigationManager.RouteCallback implementation
     */
    override fun onRouteReady(duration: Int, distance: Int, bounds: LatLngBounds?) {
        // Default implementation - can be overridden by subclasses
        Log.d(TAG, "Route ready: duration=$duration, distance=$distance")
        startNavigationMode()
    }

    override fun onRouteError(error: NavigationManager.NavigationError, message: String) {
        // Default implementation - can be overridden by subclasses
        Log.e(TAG, "Route error: $error - $message")
        stopNavigationMode()
    }

    /**
     * NavigationManager.LocationCallback implementation
     */
    override fun onRoadSnappedLocationChanged(location: android.location.Location) {
        viewModel.onRoadSnappedLocationChanged(location)
    }

    override fun onRawLocationChanged(location: android.location.Location) {
        viewModel.onRawLocationChanged(location)
    }

    /**
     * Abstract methods to be implemented by concrete fragments
     */
    abstract fun getMapContainerId(): Int
    abstract fun hasFirePointMarker(): Boolean
    abstract fun addFirePointMarker(position: LatLng): Boolean

    /**
     * Virtual methods that can be overridden by subclasses
     */
    protected open fun onNavigationStateChanged(state: NavigationState) {}
    protected open fun onLocationPermissionChanged(hasPermission: Boolean) {}

    /**
     * Navigation mode management - Core logic from original
     */
    @SuppressLint("MissingPermission")
    protected open fun startNavigationMode() {
        Logger.d(TAG, "Base startNavigationMode called")
        if (locationPermissionGranted && ::navigationManager.isInitialized) {
            googleMap?.followMyLocation(GoogleMap.CameraPerspective.TILTED)
            navigationManager.setAudioGuidance(true)
            navigationFragment.apply {
                isNavigationUiEnabled = true
                setupNavigationModeInsets(true)
            }
            // Enable simulation for debug
            navigationManager.enableSimulation()
        }
    }

    @SuppressLint("MissingPermission")
    protected open fun stopNavigationMode() {
        Logger.d(TAG, "Base stopNavigationMode called")
        if (::navigationManager.isInitialized) {
            val navigator = navigationManager.getNavigator()
            navigator?.let { nav ->
                nav.stopGuidance()
                nav.clearDestinations()
                nav.simulator?.unsetUserLocation()
            }

            try {
                googleMap?.followMyLocation(GoogleMap.CameraPerspective.TOP_DOWN_NORTH_UP)
            } catch (e: Exception) {
                Logger.e(TAG, "Error following my location: ${e.message}")
            }

            navigationManager.apply {
                setAudioGuidance(false)
                stopNavigationAndReturnToMapMode()
            }
        }

        // Reset navigation fragment UI
        if (::navigationFragment.isInitialized && navigationFragment.isAdded) {
            navigationFragment.apply {
                isNavigationUiEnabled = false
                setupNavigationModeInsets(false)
            }
        }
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
            is androidx.viewpager2.widget.ViewPager2 -> {
                view.updatePadding(top = statusBarHeight)
                return
            }

            is ViewGroup -> {
                for (i in 0 until view.childCount) {
                    findAndPaddingNavigationHeader(view.getChildAt(i), statusBarHeight)
                }
            }
        }
    }

    companion object {
        const val DEFAULT_ZOOM_LEVEL = 15f
        const val MIN_ZOOM_PREFERENCE = 6.0f
        const val MAX_ZOOM_PREFERENCE = 20.0f
        const val PADDING_100 = 100
        const val WIDTH_10 = 10F
        const val DURATION_1500 = 1500
    }
}