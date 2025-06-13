package com.example.mappccc.data.repository.navigation

import android.app.Application
import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.domain.model.Route
import com.example.mappccc.utils.Logger
import com.example.mappccc.utils.extentions.TAG
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.RoadSnappedLocationProvider
import com.google.android.libraries.navigation.Waypoint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.collect
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavigationRepositoryImpl @Inject constructor(
    private val application: Application,
) : NavigationRepository {

    private val _navigationState = MutableStateFlow(NavigationState())
    private val _roadSnappedLocationUpdates = MutableStateFlow<Location?>(null)

    private var navigator: Navigator? = null
    private var roadSnappedLocationProvider: RoadSnappedLocationProvider? = null

    // Listeners to manage lifecycle of SDK callbacks
    private var arrivalListener: Navigator.ArrivalListener? = null
    private var routeChangedListener: Navigator.RouteChangedListener? = null
    private var remainingTimeOrDistanceChangedListener: Navigator.RemainingTimeOrDistanceChangedListener? =
        null
    private var locationListener: RoadSnappedLocationProvider.LocationListener? = null

    override fun initializeNavigationSdk() {
        if (navigator != null) return

        NavigationApi.getNavigator(application, object : NavigationApi.NavigatorListener {
            override fun onError(errorCode: Int) {
//                close(Exception("Failed to initialize Navigation API. Error code: $errorCode"))
                Logger.e(TAG, "Failed to initialize Navigation API. Error code: $errorCode")
            }

            override fun onNavigatorReady(navigator: Navigator?) {
                this@NavigationRepositoryImpl.navigator = navigator
                roadSnappedLocationProvider =
                    NavigationApi.getRoadSnappedLocationProvider(application)
//                trySend(Unit)
//                channel.close()
            }

        })
    }

    override suspend fun startNavigation(route: Route) {
        val currentNavigator =
            navigator ?: throw IllegalStateException("Navigation SDK not initialized.")

        // Convert domain Location to Google Navigation SDK Waypoint
        val waypoints =
            route.points.map { Waypoint.builder().setLatLng(it.latitude, it.longitude).build() }
        if (waypoints.isEmpty()) {
            throw IllegalArgumentException("Route must contain at least one point to navigate.")
        }

        val pendingRoute = currentNavigator.setDestinations(waypoints)

        callbackFlow<Unit> {
            pendingRoute.setOnResultListener { routeStatus ->
                when (routeStatus) {
                    Navigator.RouteStatus.OK -> {
                        currentNavigator.startGuidance()
                        // Register SDK-specific listeners
                        registerNavigationListeners()
                        _navigationState.value = NavigationState(
                            isNavigating = true,
                            currentRoute = route,
                            remainingDistance = route.distance,
                            remainingTime = route.duration,
                        )
                        trySend(Unit)
                        channel.close()
                    }

                    else -> {
                        close(Exception("Route calculation failed: $routeStatus"))
                    }
                }
            }
        }.collect()

        // Simulate for debug builds (keep this logic in the service if you want to control simulation from data layer)
        // If BuildConfig.DEBUG is not accessible here, pass a debug flag from app module.
        // if (BuildConfig.DEBUG) { // Assuming BuildConfig is accessible or pass a flag
        //    currentNavigator.simulator?.simulateLocationsAlongExistingRoute(
        //        SimulationOptions().speedMultiplier(5.0f)
        //    )
        // }
    }

    override suspend fun stopNavigation() {
        val currentNavigator = navigator ?: return

        unregisterNavigationListeners()
        currentNavigator.stopGuidance()
        currentNavigator.clearDestinations()

        _navigationState.value = NavigationState(isNavigating = false)
    }

    override fun observeNavigationState(): Flow<NavigationState> {
        return _navigationState.asStateFlow()
    }

    private fun registerNavigationListeners() {
        val currentNavigator = navigator ?: return
        val currentRoadSnappedLocationProvider = roadSnappedLocationProvider ?: return

        // Arrival listener
        arrivalListener = Navigator.ArrivalListener { arrivalEvent ->
            if (arrivalEvent.isFinalDestination) {
                // Navigation finished
                _navigationState.value = _navigationState.value.copy(
                    isNavigating = false,
                    remainingDistance = 0.0,
                    remainingTime = 0L,
                )
                unregisterNavigationListeners()
            } else {
                currentNavigator.continueToNextDestination()
                currentNavigator.startGuidance()
                // Update navigation state with next leg info if available
                currentNavigator.timeAndDistanceList.firstOrNull()?.let {
                    _navigationState.value = _navigationState.value.copy(
                        remainingDistance = it.meters.toDouble(),
                        remainingTime = it.seconds.toLong()
                    )
                }
            }
        }
        currentNavigator.addArrivalListener(arrivalListener)

        // Route changed listener
        routeChangedListener = Navigator.RouteChangedListener {
            // Re-evaluate current route and remaining info
            val timeAndDistanceList = currentNavigator.timeAndDistanceList
            val totalRemaining = timeAndDistanceList.firstOrNull()

            val firstSegment = currentNavigator.routeSegments.firstOrNull()
            val newPoints =
                firstSegment?.latLngs?.map { Location(it.latitude, it.longitude) } ?: emptyList()

            val newDistance =
                totalRemaining?.meters?.toDouble() ?: _navigationState.value.remainingDistance
            val newDuration =
                totalRemaining?.seconds?.toLong() ?: _navigationState.value.remainingTime

            currentNavigator.routeSegments?.let { sdkRoute ->
                _navigationState.value = _navigationState.value.copy(
                    currentRoute = Route(
                        points = newPoints,
                        distance = newDistance,
                        duration = newDuration,
                    )
                )
            }
        }
        currentNavigator.addRouteChangedListener(routeChangedListener)

        // Remaining time/distance listener
        remainingTimeOrDistanceChangedListener = Navigator.RemainingTimeOrDistanceChangedListener {
            currentNavigator.timeAndDistanceList.firstOrNull()?.let {
                _navigationState.value = _navigationState.value.copy(
                    remainingDistance = it.meters.toDouble(),
                    remainingTime = it.seconds.toLong()
                )
            }
        }
        // Set update frequency, e.g., update every 5 seconds or 50 meters
        currentNavigator.addRemainingTimeOrDistanceChangedListener(
            5,
            50,
            remainingTimeOrDistanceChangedListener,
        )

        // Road snapped location listener
        locationListener = object : RoadSnappedLocationProvider.LocationListener {
            override fun onLocationChanged(location: android.location.Location) {
                _roadSnappedLocationUpdates.value = Location(location.latitude, location.longitude)
            }

            override fun onRawLocationUpdate(location: android.location.Location) {
                // Handle raw location if needed, but road-snapped is usually preferred for navigation display
            }
        }
        currentRoadSnappedLocationProvider.addLocationListener(locationListener)
    }

    private fun unregisterNavigationListeners() {
        val currentNavigator = navigator ?: return
        val currentRoadSnappedLocationProvider = roadSnappedLocationProvider ?: return

        arrivalListener?.let { currentNavigator.removeArrivalListener(it) }
        routeChangedListener?.let { currentNavigator.removeRouteChangedListener(it) }
        remainingTimeOrDistanceChangedListener?.let {
            currentNavigator.removeRemainingTimeOrDistanceChangedListener(
                it
            )
        }
        locationListener?.let { currentRoadSnappedLocationProvider.removeLocationListener(it) }

        arrivalListener = null
        routeChangedListener = null
        remainingTimeOrDistanceChangedListener = null
        locationListener = null
    }
}