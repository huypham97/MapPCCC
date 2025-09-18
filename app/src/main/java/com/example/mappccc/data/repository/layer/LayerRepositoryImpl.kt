package com.example.mappccc.data.repository.layer

import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.domain.model.LayerState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LayerRepositoryImpl @Inject constructor() : LayerRepository {

    private val _layerStates = MutableStateFlow<Map<String, LayerState>>(emptyMap())

    override fun getLayerKey(layerType: LayerTypeDomainEntity): String {
        return when (layerType) {
            is LayerLevel2TypeDomainEntity -> layerType.id
            else -> layerType.id
        }
    }

    override fun getLayerState(layerKey: String): LayerState {
        return _layerStates.value[layerKey] ?: LayerState()
    }

    override fun updateLayerState(layerKey: String, state: LayerState) {
        val currentStates = _layerStates.value.toMutableMap()
        currentStates[layerKey] = state
        _layerStates.value = currentStates
    }

    override fun observeLayerStates(): Flow<Map<String, LayerState>> {
        return _layerStates.asStateFlow()
    }

    override fun clearAllLayers() {
        val currentStates = _layerStates.value.toMutableMap()
        val clearedStates = currentStates.mapValues { (_, _) ->
            LayerState(
                isEnabled = false,
                points = emptyList(),
                shouldClearMarkers = true
            )
        }
        _layerStates.value = clearedStates
    }

    override fun resetClearMarkersFlag(layerKey: String) {
        val currentStates = _layerStates.value.toMutableMap()
        val currentState = currentStates[layerKey]
        if (currentState != null) {
            currentStates[layerKey] = currentState.copy(shouldClearMarkers = false)
            _layerStates.value = currentStates
        }
    }

    override fun addPointToLayer(layerId: String, point: MapPointDomainEntity) {
        val currentStates = _layerStates.value.toMutableMap()
        val currentState = currentStates[layerId] ?: LayerState()

        val pointExists = currentState.points.any {
            it.id == point.id &&
                    it.latitude == point.latitude &&
                    it.longitude == point.longitude
        }

        if (!pointExists) {
            val updatedPoints = currentState.points.toMutableList().apply {
                add(point)
            }

            val updatedState = currentState.copy(
                points = updatedPoints,
                isEnabled = true
            )

            currentStates[layerId] = updatedState
            _layerStates.value = currentStates
        }
    }
}