package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.layer.LayerRepository
import com.example.mappccc.domain.base.BaseUseCase
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for clearing all layers
 */
interface ClearAllLayersUseCase : BaseUseCase<Unit, Unit>

class ClearAllLayersUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val layerRepository: LayerRepository
) : ClearAllLayersUseCase {
    
    override suspend fun execute(params: Unit) {
        layerRepository.clearAllLayers()
    }
}