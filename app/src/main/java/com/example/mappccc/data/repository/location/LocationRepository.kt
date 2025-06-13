package com.example.mappccc.data.repository.location

import com.example.mappccc.domain.model.Location
import kotlinx.coroutines.flow.Flow

/**
 * Interface for abstracting location-related services.
 */
interface LocationRepository {

    /**
     * Gets the current location.
     * @throws SecurityException if location permission is not granted.
     * @throws Exception if unable to get current location.
     */
    suspend fun getCurrentLocation(): Location

    /**
     * Observes continuous location updates. This flow is a SharedFlow
     * that emits location updates that are being requested by other parts of the app.
     * It's suitable for multiple consumers.
     */
    fun observeLocationUpdates(): Flow<Location>

    suspend fun requestLocationUpdates(intervalMs: Long = 5000L): Flow<Location>

    fun stopLocationUpdates()

    fun isLocationServicesEnabled(): Boolean
}