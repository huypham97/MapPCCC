package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.firepoint.FirePointRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for removing fire point
 */
interface RemoveFirePointUseCase : BaseUseCase<Unit, Unit>

class RemoveFirePointUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val firePointRepository: FirePointRepository,
) : RemoveFirePointUseCase {

    override suspend fun execute(params: Unit) {
        firePointRepository.removeFirePoint()
    }
}