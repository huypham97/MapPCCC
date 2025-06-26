package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for checking if fire point exists
 */
interface HasFirePointUseCase : BaseUseCase<Boolean, Unit>

class HasFirePointUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
) : HasFirePointUseCase {
    
    override suspend fun execute(params: Unit): Boolean {
        return firePointRepository.hasFirePoint()
    }
}
