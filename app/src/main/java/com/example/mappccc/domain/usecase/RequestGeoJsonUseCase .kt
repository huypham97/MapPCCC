package com.example.mappccc.domain.usecase

import com.example.mappccc.data.di.qualifier.IoDispatcher
import com.example.mappccc.data.repository.home.HomeRepository
import com.example.mappccc.domain.base.BaseUseCase
import com.example.mappccc.domain.entities.GeoJsonDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.MapPointDomainEntity
import com.example.mappccc.utils.Constant
import kotlinx.coroutines.CoroutineDispatcher
import javax.inject.Inject

abstract class RequestGeoJsonUseCase :
    BaseUseCase<List<MapPointDomainEntity>, LayerTypeDomainEntity>

class RequestGeoJsonUseCaseImpl @Inject constructor(
    @IoDispatcher override var dispatcher: CoroutineDispatcher,
    private val homeRepository: HomeRepository,
) : RequestGeoJsonUseCase() {
    override suspend fun execute(params: LayerTypeDomainEntity): List<MapPointDomainEntity> {
        val geoJsonData = fetchGeoJsonData(params.id)
        return processGeoJsonToMapPoints(geoJsonData, params)
    }

    private suspend fun fetchGeoJsonData(layerTypeId: String): GeoJsonDomainEntity {
        return when (layerTypeId) {
            Constant.FIRE_HYDRANT_TYPE -> homeRepository.requestGeoJsonTypeFireHydrant()
            Constant.WATER_SOURCE_TYPE -> homeRepository.requestGeoJsonTypeWaterSource()
            Constant.FIRE_POLICE_TYPE -> homeRepository.requestGeoJsonTypeFirePolice()
            Constant.LOCAL_POLICE_TYPE -> homeRepository.requestGeoJsonTypeLocalPolice()
            Constant.SPECIALIZED_FIREFIGHTING_TEAM_TYPE -> homeRepository.requestGeoJsonTypeSpecializedFirefightingTeam()
            Constant.ELECTRICITY_UNIT_TYPE -> homeRepository.requestGeoJsonTypeElectricityUnit()
            Constant.MEDICAL_FACILITY_TYPE -> homeRepository.requestGeoJsonTypeMedicalFacility()
            Constant.WATER_SUPPLY_UNIT_TYPE -> homeRepository.requestGeoJsonTypeWaterSupplyUnit()
            Constant.FIRE_PUMP_TYPE -> homeRepository.requestGeoJsonTypeFirePump()
            Constant.CRANE_TRUCK_TYPE -> homeRepository.requestGeoJsonTypeCraneTruck()
            Constant.EXCAVATOR_TYPE -> homeRepository.requestGeoJsonTypeExcavator()
            Constant.MOTORBOAT_TYPE -> homeRepository.requestGeoJsonTypeMotorboat()
            Constant.HIGH_RISK_RESIDENTIAL_AREA_TYPE -> homeRepository.requestGeoJsonTypeHighRiskResidentialArea()
            Constant.FIRE_EXPLOSION_HAZARD_FACILITY_TYPE -> homeRepository.requestGeoJsonTypeFireExplosionHazardFacility()
            else -> throw IllegalArgumentException("Unknown layer type: $layerTypeId")
        }
    }

    private fun processGeoJsonToMapPoints(
        geoJsonData: GeoJsonDomainEntity,
        layerType: LayerTypeDomainEntity,
    ): List<MapPointDomainEntity> {
        val mapPoints = mutableListOf<MapPointDomainEntity>()

        geoJsonData.featureCollection?.features?.forEach { feature ->
            val properties = feature.properties
            val geometry = feature.geometry

            // Lấy tọa độ từ properties (latitude, longitude)
            val latitude = properties?.latitude
            val longitude = properties?.longitude
            val type = properties?.type

            // Hoặc lấy từ geometry coordinates nếu properties không có
            val coordinates = geometry?.coordinates

            // Ưu tiên sử dụng coordinates từ properties
            val finalLat = latitude ?: coordinates?.getOrNull(1)
            val finalLng = longitude ?: coordinates?.getOrNull(0)
            val finalType = type ?: 0

            if (finalLat != null && finalLng != null) {
                mapPoints.add(
                    MapPointDomainEntity(
                        latitude = finalLat,
                        longitude = finalLng,
                        type = finalType,
                        name = properties?.name,
                        id = properties?.id,
                        iconPoi = layerType.iconPoi,
                        note = properties?.note,
                        code = properties?.code,
                        status = properties?.status,
                    )
                )
            }
        }

        return mapPoints
    }
}