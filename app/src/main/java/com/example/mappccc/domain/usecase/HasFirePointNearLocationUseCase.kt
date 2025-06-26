package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for checking if fire point exists near a location
 */
interface HasFirePointNearLocationUseCase :
    BaseUseCase<Boolean, HasFirePointNearLocationUseCase.Params> {
    data class Params(
        val latitude: Double,
        val longitude: Double,
        val toleranceMeters: Float = 50f
    )
}

class HasFirePointNearLocationUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
) : HasFirePointNearLocationUseCase {

    override suspend fun execute(params: HasFirePointNearLocationUseCase.Params): Boolean {
        return firePointRepository.hasFirePointNearLocation(
            params.latitude,
            params.longitude,
            params.toleranceMeters
        )
    }
}