package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.FirePoint
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for getting current fire point
 */
interface GetFirePointUseCase : BaseUseCase<FirePoint?, Unit>

class GetFirePointUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
) : GetFirePointUseCase {
    
    override suspend fun execute(params: Unit): FirePoint? {
        return firePointRepository.getCurrentFirePoint()
    }
}