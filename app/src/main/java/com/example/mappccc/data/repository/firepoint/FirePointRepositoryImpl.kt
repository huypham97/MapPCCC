package com.example.mappccc.data.repository.firepoint

import android.location.Location
import com.example.mappccc.domain.model.FirePoint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of FirePointRepository
 * Manages fire point state in memory
 */
@Singleton
class FirePointRepositoryImpl @Inject constructor() : FirePointRepository {

    private val _currentFirePoint = MutableStateFlow<FirePoint?>(null)

    override suspend fun addFirePoint(firePoint: FirePoint) {
        _currentFirePoint.value = firePoint
    }

    override suspend fun removeFirePoint() {
        _currentFirePoint.value = null
    }

    override suspend fun hasFirePoint(): Boolean {
        return _currentFirePoint.value != null
    }

    override suspend fun getCurrentFirePoint(): FirePoint? {
        return _currentFirePoint.value
    }

    override suspend fun hasFirePointNearLocation(
        latitude: Double,
        longitude: Double,
        toleranceMeters: Float
    ): Boolean {
        val currentFirePoint = _currentFirePoint.value ?: return false

        val distance = FloatArray(1)
        Location.distanceBetween(
            latitude, longitude,
            currentFirePoint.latitude, currentFirePoint.longitude,
            distance
        )

        return distance[0] <= toleranceMeters
    }

    override fun observeFirePoint(): Flow<FirePoint?> {
        return _currentFirePoint.asStateFlow()
    }
}