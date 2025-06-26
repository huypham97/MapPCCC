package com.example.mappccc.data.repository.firepoint

import com.example.mappccc.domain.model.FirePoint
import kotlinx.coroutines.flow.Flow

interface FirePointRepository {
    suspend fun addFirePoint(firePoint: FirePoint)
    suspend fun removeFirePoint()
    suspend fun hasFirePoint(): Boolean
    suspend fun getCurrentFirePoint(): FirePoint?
    suspend fun hasFirePointNearLocation(
        latitude: Double,
        longitude: Double,
        toleranceMeters: Float
    ): Boolean
    fun observeFirePoint(): Flow<FirePoint?>
}