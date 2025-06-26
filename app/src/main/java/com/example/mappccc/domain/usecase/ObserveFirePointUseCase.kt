package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.FirePoint
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing fire point changes
 */
interface ObserveFirePointUseCase : BaseUseCase<Flow<FirePoint?>, Unit>

class ObserveFirePointUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
) : ObserveFirePointUseCase {
    
    override suspend fun execute(params: Unit): Flow<FirePoint?> {
        return firePointRepository.observeFirePoint()
    }
}