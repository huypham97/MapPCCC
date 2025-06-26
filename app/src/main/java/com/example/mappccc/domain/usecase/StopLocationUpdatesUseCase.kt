package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for stopping location updates
 */
interface StopLocationUpdatesUseCase : BaseUseCase<Unit, Unit>

class StopLocationUpdatesUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val locationRepository: LocationRepository,
) : StopLocationUpdatesUseCase {

    override suspend fun execute(params: Unit) {
        locationRepository.stopLocationUpdates()
    }
}