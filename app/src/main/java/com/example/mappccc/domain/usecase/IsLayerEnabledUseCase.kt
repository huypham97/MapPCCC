package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.layer.LayerRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

/**
 * Use case for checking if a layer is enabled
 */
interface IsLayerEnabledUseCase : BaseUseCase<Boolean, IsLayerEnabledUseCase.Params> {
    data class Params(val layerType: LayerTypeDomainEntity)
}

class IsLayerEnabledUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val layerRepository: LayerRepository
) : IsLayerEnabledUseCase {
    
    override suspend fun execute(params: IsLayerEnabledUseCase.Params): Boolean {
        val layerKey = layerRepository.getLayerKey(params.layerType)
        return layerRepository.getLayerState(layerKey).isEnabled
    }
}