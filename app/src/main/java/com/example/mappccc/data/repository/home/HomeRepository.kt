package com.example.mappccc.data.repository.home

import com.example.mappccc.data.model.request.DirectionsRequest
import com.example.mappccc.data.model.request.NearbyLocationsRequest
import com.example.mappccc.domain.entities.DestinationNearbyListDomainEntity
import com.example.mappccc.domain.entities.GeoJsonDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.RouteResponseDomainEntity

interface HomeRepository {

    fun getAllLayers(): List<LayerTypeDomainEntity>

    suspend fun requestGeoJsonTypeFireHydrant(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeWaterSource(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeFirePolice(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeLocalPolice(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeSpecializedFirefightingTeam(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeElectricityUnit(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeMedicalFacility(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeWaterSupplyUnit(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeFirePump(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeCraneTruck(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeExcavator(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeMotorboat(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeHighRiskResidentialArea(): GeoJsonDomainEntity

    suspend fun requestGeoJsonTypeFireExplosionHazardFacility(): GeoJsonDomainEntity

    suspend fun getNearbyFireSupportLocations(request: NearbyLocationsRequest): DestinationNearbyListDomainEntity

    suspend fun getDirections(request: DirectionsRequest): RouteResponseDomainEntity
}