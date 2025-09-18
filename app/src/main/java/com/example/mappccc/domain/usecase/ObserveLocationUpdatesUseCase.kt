package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.Location
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing location updates
 */
interface ObserveLocationUpdatesUseCase : BaseUseCase<Flow<Location>, Unit>

class ObserveLocationUpdatesUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val locationRepository: LocationRepository,
) : ObserveLocationUpdatesUseCase {
    
    override suspend fun execute(params: Unit): Flow<Location> {
        return locationRepository.observeLocationUpdates()
    }
}