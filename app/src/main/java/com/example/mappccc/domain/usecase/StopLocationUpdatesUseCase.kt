package com.example.mappccc.domain.usecase

import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.domain.base.BaseNonSuspendUseCase
import javax.inject.Inject

/**
 * Use case to stop continuous location updates.
 */
interface StopLocationUpdatesUseCase : BaseNonSuspendUseCase<Unit, Unit>

class StopLocationUpdatesUseCaseImpl @Inject constructor(
    private val locationRepository: LocationRepository,
) : StopLocationUpdatesUseCase {

    override fun execute(params: Unit) {
        locationRepository.stopLocationUpdates()
    }
}