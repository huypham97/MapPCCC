package com.example.mappccc.data.repository.location

import com.example.mappccc.domain.model.Location
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for location operations following Clean Architecture
 */
interface LocationRepository {

    suspend fun getCurrentLocation(): Location
    suspend fun requestLocationUpdates(intervalMs: Long = 5000L): Flow<Location>
    fun observeLocationUpdates(): Flow<Location>
    fun stopLocationUpdates()
    fun isLocationServicesEnabled(): Boolean
    fun hasLocationPermissions(): Boolean
}