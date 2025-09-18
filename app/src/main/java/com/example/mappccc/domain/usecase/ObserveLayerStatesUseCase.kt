package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.layer.LayerRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.model.LayerState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Use case for observing layer states
 */
interface ObserveLayerStatesUseCase : BaseUseCase<Flow<Map<String, LayerState>>, Unit>

class ObserveLayerStatesUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val layerRepository: LayerRepository
) : ObserveLayerStatesUseCase {
    override suspend fun execute(params: Unit): Flow<Map<String, LayerState>> {
        return layerRepository.observeLayerStates()
    }
}