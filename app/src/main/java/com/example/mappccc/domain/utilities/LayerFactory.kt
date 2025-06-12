package com.example.mappccc.domain.utilities

import com.example.mappccc.domain.entities.LayerLevel2TypeDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.MapLayerDomainEntity
import javax.inject.Inject

class LayerFactory @Inject constructor() {
    fun createAllLayerTypes(): List<LayerTypeDomainEntity> {
        return listOf(
            LayerTypeDomainEntity.WaterSource,
            LayerTypeDomainEntity.FireHydrant,
            LayerTypeDomainEntity.Organization(createOrganizationSubTypes()),
            LayerTypeDomainEntity.Vehicle(createVehicleSubTypes()),
            LayerTypeDomainEntity.ManagementObject(createManagementObjectSubTypes()),
        )
    }

    fun createDefaultLayers(): List<MapLayerDomainEntity> {
        return createAllLayerTypes().map { layerType ->
            val defaultOptionStates = when (layerType) {
                is LayerTypeDomainEntity.Organization -> layerType.subTypes.associateWith { false }
                is LayerTypeDomainEntity.Vehicle -> layerType.subTypes.associateWith { false }
                is LayerTypeDomainEntity.ManagementObject -> layerType.subTypes.associateWith { false }
                else -> emptyMap()
            }

            MapLayerDomainEntity(
                type = layerType,
                isActive = false,
                optionStates = defaultOptionStates,
            )
        }
    }

    private fun createOrganizationSubTypes(): List<LayerLevel2TypeDomainEntity> {
        return listOf(
            LayerLevel2TypeDomainEntity.FirePolice,
            LayerLevel2TypeDomainEntity.LocalPolice,
            LayerLevel2TypeDomainEntity.SpecializedFirefightingTeam,
            LayerLevel2TypeDomainEntity.ElectricityUnit,
            LayerLevel2TypeDomainEntity.MedicalFacility,
            LayerLevel2TypeDomainEntity.WaterSupplyUnit,
        )
    }

    private fun createVehicleSubTypes(): List<LayerLevel2TypeDomainEntity> {
        return listOf(
            LayerLevel2TypeDomainEntity.FirePump,
            LayerLevel2TypeDomainEntity.CraneTruck,
            LayerLevel2TypeDomainEntity.Excavator,
            LayerLevel2TypeDomainEntity.Motorboat,
        )
    }

    private fun createManagementObjectSubTypes(): List<LayerLevel2TypeDomainEntity> {
        return listOf(
            LayerLevel2TypeDomainEntity.HighRiskResidentialArea,
            LayerLevel2TypeDomainEntity.FireExplosionHazardFacility,
        )
    }
}