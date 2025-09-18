package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.layer.LayerRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.model.LayerState
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

interface ToggleLayerUseCase : BaseUseCase<LayerState, ToggleLayerUseCase.Params> {
    data class Params(val layerType: LayerTypeDomainEntity)
}

class ToggleLayerUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val layerRepository: LayerRepository,
    private val requestGeoJsonUseCase: RequestGeoJsonUseCase
) : ToggleLayerUseCase {

    override suspend fun execute(params: ToggleLayerUseCase.Params): LayerState {
        val layerKey = layerRepository.getLayerKey(params.layerType)
        val currentState = layerRepository.getLayerState(layerKey)

        return if (currentState.isEnabled) {
            // Disable layer
            val newState = LayerState(
                isEnabled = false,
                points = emptyList(),
                shouldClearMarkers = true
            )
            layerRepository.updateLayerState(layerKey, newState)
            newState
        } else {
            // Enable layer - load data
            val loadingState = LayerState(
                isEnabled = true,
                points = emptyList(),
                shouldClearMarkers = false
            )
            layerRepository.updateLayerState(layerKey, loadingState)

            try {
                val points = requestGeoJsonUseCase.execute(params.layerType)
                val enabledState = LayerState(
                    isEnabled = true,
                    points = points,
                    shouldClearMarkers = false
                )
                layerRepository.updateLayerState(layerKey, enabledState)
                enabledState
            } catch (e: Exception) {
                val errorState = LayerState(
                    isEnabled = false,
                    points = emptyList(),
                    shouldClearMarkers = true
                )
                layerRepository.updateLayerState(layerKey, errorState)
                throw e
            }
        }
    }
}