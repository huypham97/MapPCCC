package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.FirePoint
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for adding a fire point at current location
 */
interface AddFirePointAtCurrentLocationUseCase : BaseUseCase<Unit, Unit>

class AddFirePointAtCurrentLocationUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
    private val getCurrentLocationUseCase: GetCurrentLocationUseCase
) : AddFirePointAtCurrentLocationUseCase {
    
    override suspend fun execute(params: Unit) {
        val currentLocation = getCurrentLocationUseCase.execute(Unit)
        val firePoint = FirePoint(
            latitude = currentLocation.latitude,
            longitude = currentLocation.longitude,
            description = "Fire point at current location"
        )
        firePointRepository.addFirePoint(firePoint)
    }
}