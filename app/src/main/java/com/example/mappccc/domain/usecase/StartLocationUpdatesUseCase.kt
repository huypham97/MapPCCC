package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.Location
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for starting location updates
 */
interface StartLocationUpdatesUseCase : BaseUseCase<Flow<Location>, Long?>

class StartLocationUpdatesUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val locationRepository: LocationRepository,
) : StartLocationUpdatesUseCase {

    override suspend fun execute(params: Long?): Flow<Location> {
        val intervalMs = params ?: 5000L
        return locationRepository.requestLocationUpdates(intervalMs)
    }
}