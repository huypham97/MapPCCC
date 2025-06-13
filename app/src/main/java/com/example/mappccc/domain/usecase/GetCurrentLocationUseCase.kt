package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.location.LocationRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.LocationDomainEntity
import com.example.mappccc.domain.model.Location
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface GetCurrentLocationUseCase : BaseUseCase<Location, Unit>

class GetCurrentLocationUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val locationRepository: LocationRepository,
) : GetCurrentLocationUseCase {
    override suspend fun execute(params: Unit): Location {
        return locationRepository.getCurrentLocation()
    }

}