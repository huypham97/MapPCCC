package com.example.mappccc.data.repository.home

import com.example.mappccc.data.model.request.DirectionsRequest
import com.example.mappccc.data.model.request.NearbyLocationsRequest
import com.example.mappccc.data.network.service.HomeService
import com.example.mappccc.data.provider.ApiKeyProvider
import com.example.mappccc.domain.entities.DestinationNearbyListDomainEntity
import com.example.mappccc.domain.entities.GeoJsonDomainEntity
import com.example.mappccc.domain.entities.LayerTypeDomainEntity
import com.example.mappccc.domain.entities.RouteResponseDomainEntity
import com.example.mappccc.domain.utilities.LayerFactory
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val layerFactory: LayerFactory,
    private val homeService: HomeService,
    private val apiKeyProvider: ApiKeyProvider,
) : HomeRepository {
    override fun getAllLayers(): List<LayerTypeDomainEntity> {
        return layerFactory.createAllLayerTypes()
    }

    override suspend fun requestGeoJsonTypeFireHydrant(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeFireHydrant().toDomain()
    }

    override suspend fun requestGeoJsonTypeWaterSource(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeWaterSource().toDomain()
    }

    override suspend fun requestGeoJsonTypeFirePolice(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeFirePolice().toDomain()
    }

    override suspend fun requestGeoJsonTypeLocalPolice(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeLocalPolice().toDomain()
    }

    override suspend fun requestGeoJsonTypeSpecializedFirefightingTeam(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeSpecializedFirefightingTeam().toDomain()
    }

    override suspend fun requestGeoJsonTypeElectricityUnit(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeElectricityUnit().toDomain()
    }

    override suspend fun requestGeoJsonTypeMedicalFacility(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeMedicalFacility().toDomain()
    }

    override suspend fun requestGeoJsonTypeWaterSupplyUnit(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeWaterSupplyUnit().toDomain()
    }

    override suspend fun requestGeoJsonTypeFirePump(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeFirePump().toDomain()
    }

    override suspend fun requestGeoJsonTypeCraneTruck(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeCraneTruck().toDomain()
    }

    override suspend fun requestGeoJsonTypeExcavator(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeExcavator().toDomain()
    }

    override suspend fun requestGeoJsonTypeMotorboat(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeMotorboat().toDomain()
    }

    override suspend fun requestGeoJsonTypeHighRiskResidentialArea(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeHighRiskResidentialArea().toDomain()
    }

    override suspend fun requestGeoJsonTypeFireExplosionHazardFacility(): GeoJsonDomainEntity {
        return homeService.requestGeoJsonTypeFireExplosionHazardFacility().toDomain()
    }

    override suspend fun getNearbyFireSupportLocations(request: NearbyLocationsRequest): DestinationNearbyListDomainEntity {
        return homeService.getNearbyFireSupportLocations(request).toDomain()
    }

    override suspend fun getDirections(request: DirectionsRequest): RouteResponseDomainEntity {
        return homeService.requestDirections(request).toDomain()
    }
}