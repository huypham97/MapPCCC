package com.example.mappccc.data.repository.navigation

import com.example.mappccc.domain.model.NavigationState
import com.example.mappccc.domain.model.Route
import kotlinx.coroutines.flow.Flow

/**
 * Interface for abstracting navigation-related services (e.g., Google Maps Directions API).
 * This service would interact directly with the Google Navigation SDK.
 */
interface NavigationRepository {
    suspend fun startNavigation(route: Route)

    suspend fun stopNavigation()

    fun observeNavigationState(): Flow<NavigationState>

//    fun observeCurrentRoadSnappedLocation(): Flow<Location>

    fun initializeNavigationSdk()
}