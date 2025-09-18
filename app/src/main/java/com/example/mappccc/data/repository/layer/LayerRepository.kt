package com.example.mappccc.data.repository.layer

import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.domain.model.LayerState
import kotlinx.coroutines.flow.Flow

interface LayerRepository {
    fun getLayerKey(layerType: LayerTypeDomainEntity): String
    fun getLayerState(layerKey: String): LayerState
    fun updateLayerState(layerKey: String, state: LayerState)
    fun observeLayerStates(): Flow<Map<String, LayerState>>
    fun clearAllLayers()
    fun resetClearMarkersFlag(layerKey: String)
    fun addPointToLayer(layerId: String, point: MapPointDomainEntity)
}