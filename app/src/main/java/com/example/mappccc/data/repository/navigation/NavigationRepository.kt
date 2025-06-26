package com.example.mappccc.data.repository.navigation

import com.example.mappccc.domain.model.Location
import com.example.mappccc.domain.model.NavigationStatus
import com.example.mappccc.domain.model.Route
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for navigation operations
 */
interface NavigationRepository {
    suspend fun getCurrentLocation(): Location
    suspend fun startNavigation(route: Route)
    suspend fun stopNavigation()
    suspend fun setAudioGuidance(enabled: Boolean)
    suspend fun enableSimulation(speedMultiplier: Float = 1.0f)
    suspend fun initializeNavigationSdk()
    suspend fun isNavigatorReady(): Boolean
    fun observeNavigationStatus(): Flow<NavigationStatus>
    fun isNavigationActive(): Boolean
}