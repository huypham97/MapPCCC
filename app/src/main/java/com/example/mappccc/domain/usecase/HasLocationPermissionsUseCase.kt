package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for checking location permissions
 */
interface HasLocationPermissionsUseCase : BaseUseCase<Boolean, Unit>

class HasLocationPermissionsUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val locationRepository: LocationRepository,
) : HasLocationPermissionsUseCase {

    override suspend fun execute(params: Unit): Boolean {
        return locationRepository.hasLocationPermissions()
    }
}