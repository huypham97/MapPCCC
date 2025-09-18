package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.FirePoint
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for adding a fire point at a specific location
 */
interface AddFirePointUseCase : BaseUseCase<Unit, AddFirePointUseCase.Params> {
    data class Params(
        val latitude: Double,
        val longitude: Double,
        val description: String? = null
    )
}

class AddFirePointUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
) : AddFirePointUseCase {
    
    override suspend fun execute(params: AddFirePointUseCase.Params) {
        val firePoint = FirePoint(
            latitude = params.latitude,
            longitude = params.longitude,
            description = params.description
        )
        firePointRepository.addFirePoint(firePoint)
    }
}