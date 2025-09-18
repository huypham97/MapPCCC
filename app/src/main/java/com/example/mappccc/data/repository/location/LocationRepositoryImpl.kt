package com.example.mappccc.data.repository.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import android.os.Looper
import com.example.mappccc.data.permission.PermissionManager
import com.example.mappccc.domain.model.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of LocationRepository
 * Handles all location-related data operations
 */
@Singleton
@SuppressLint("MissingPermission")
class LocationRepositoryImpl @Inject constructor(
    @ApplicationContext val context: Context,
    private val permissionManager: PermissionManager,
) : LocationRepository {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    private val defaultLocationRequest: LocationRequest = LocationRequest.Builder(
        Priority.PRIORITY_HIGH_ACCURACY,
        5000L,
    ).apply {
        setMinUpdateDistanceMeters(10f)
        setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
        setWaitForAccurateLocation(true)
    }.build()

    private var locationCallback: LocationCallback? = null
    private val _locationUpdates = MutableSharedFlow<Location>(
        replay = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )

    override suspend fun getCurrentLocation(): Location {
        validateLocationAccess()

        return try {
            // Try to get last known location first (faster)
            val lastLocation = fusedLocationClient.lastLocation.await()
            lastLocation?.let {
                return Location(it.latitude, it.longitude)
            }

            // If no last location, request current location (might take longer)
            val currentLocation = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null // cancellation token
            ).await()

            currentLocation?.let {
                Location(it.latitude, it.longitude)
            } ?: throw LocationException("Unable to get current location. Ensure GPS is enabled.")

        } catch (e: Exception) {
            throw LocationException("Failed to get current location: ${e.message}", e)
        }
    }

    override fun observeLocationUpdates(): Flow<Location> {
        return _locationUpdates.asSharedFlow()
    }

    override suspend fun requestLocationUpdates(intervalMs: Long): Flow<Location> {
        validateLocationAccess()

        if (locationCallback == null) {
            val customLocationRequest = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                intervalMs,
            ).apply {
                setMinUpdateDistanceMeters(10f)
                setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
                setWaitForAccurateLocation(true)
            }.build()

            return callbackFlow {
                locationCallback = object : LocationCallback() {
                    override fun onLocationResult(locationResult: LocationResult) {
                        locationResult.lastLocation?.let { androidLocation ->
                            val location = Location(
                                androidLocation.latitude,
                                androidLocation.longitude,
                            )
                            trySend(location)
                            _locationUpdates.tryEmit(location)
                        }
                    }
                }

                try {
                    fusedLocationClient.requestLocationUpdates(
                        customLocationRequest,
                        locationCallback!!,
                        Looper.getMainLooper(),
                    )
                } catch (e: Exception) {
                    close(LocationException("Failed to start location updates: ${e.message}", e))
                }

                awaitClose {
                    stopLocationUpdates()
                }
            }.flowOn(Dispatchers.Main)
        } else {
            // If already observing, just return the existing shared flow
            return _locationUpdates.asSharedFlow()
        }
    }

    override fun stopLocationUpdates() {
        locationCallback?.let { callback ->
            fusedLocationClient.removeLocationUpdates(callback)
            locationCallback = null
        }
    }

    override fun isLocationServicesEnabled(): Boolean {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        return locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    override fun hasLocationPermissions(): Boolean {
        return permissionManager.hasLocationPermissions()
    }

    private fun validateLocationAccess() {
        if (!hasLocationPermissions()) {
            throw SecurityException("Location permission not granted")
        }
        if (!isLocationServicesEnabled()) {
            throw LocationException("Location services are disabled on the device.")
        }
    }

    /**
     * Custom exception for location-related errors
     */
    class LocationException(message: String, cause: Throwable? = null) : Exception(message, cause)
}