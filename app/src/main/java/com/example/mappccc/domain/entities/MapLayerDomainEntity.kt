package com.example.mappccc.domain.entities

data class MapLayerDomainEntity(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: LayerTypeDomainEntity,
    val isActive: Boolean = false,
    val optionStates: Map<LayerLevel2TypeDomainEntity, Boolean> = emptyMap(),
) {
    fun toggleOption(option: LayerLevel2TypeDomainEntity): MapLayerDomainEntity {
        val newStates = optionStates.toMutableMap()
        newStates[option] = newStates[option] != true
        return copy(optionStates = newStates)
    }

    fun toggleActive(): MapLayerDomainEntity {
        return copy(isActive = !isActive)
    }

    fun isOptionActive(option: LayerLevel2TypeDomainEntity): Boolean {
        return optionStates[option] == true
    }
}